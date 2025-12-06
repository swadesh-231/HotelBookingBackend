package com.hotelbookingbackend.service.impl;

import com.hotelbookingbackend.dto.BookingDto;
import com.hotelbookingbackend.dto.BookingRequest;
import com.hotelbookingbackend.entity.*;
import com.hotelbookingbackend.entity.enums.BookingStatus;
import com.hotelbookingbackend.exception.ResourceNotFoundException;
import com.hotelbookingbackend.exception.RoomNotAvailableException;
import com.hotelbookingbackend.repository.BookingRepository;
import com.hotelbookingbackend.repository.HotelRepository;
import com.hotelbookingbackend.repository.InventoryRepository;
import com.hotelbookingbackend.repository.RoomRepository;
import com.hotelbookingbackend.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public BookingDto initialiseBooking(BookingRequest bookingRequest) {
        Hotel hotel = hotelRepository.findById(bookingRequest.getHotelId()).orElseThrow(() ->
                new  ResourceNotFoundException("Hotel", "id", bookingRequest.getHotelId()));

        Room room = roomRepository.findById(bookingRequest.getRoomId()).orElseThrow(() ->
                new ResourceNotFoundException("Room", "id", bookingRequest.getRoomId()));

        List<Inventory> inventoryList = inventoryRepository.findAndLockAvailableInventory(room.getId(),
                bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate(), bookingRequest.getRoomsCount());

        long daysCount = ChronoUnit.DAYS.between(bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate())+1;

        if (inventoryList.size() != daysCount) {
            throw new RoomNotAvailableException("Requested room is not available for the full date range");
        }
        // Reserve the room/ update the booked count of inventories
        for (Inventory inventory : inventoryList) {
            inventory.setBookedCount(inventory.getBookedCount() + bookingRequest.getRoomsCount());
        }
        inventoryRepository.saveAll(inventoryList);

        User user = new User();
        user.setId(1L); //Todo dummy user right now

        //todo create dynamic pricing

        //create booking
        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequest.getCheckInDate())
                .checkOutDate(bookingRequest.getCheckOutDate())
                .user(user)
                .roomsCount(bookingRequest.getRoomsCount())
                .amount(BigDecimal.TEN)
                .build();

        bookingRepository.save(booking);
        return modelMapper.map(booking, BookingDto.class);

    }
}
