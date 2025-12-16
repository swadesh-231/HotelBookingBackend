package com.hotelbookingbackend.service.impl;

import com.hotelbookingbackend.dto.*;
import com.hotelbookingbackend.entity.Hotel;
import com.hotelbookingbackend.entity.Room;
import com.hotelbookingbackend.entity.User;
import com.hotelbookingbackend.exception.DuplicateResourceException;
import com.hotelbookingbackend.exception.ResourceNotFoundException;
import com.hotelbookingbackend.exception.UnAuthorisedException;
import com.hotelbookingbackend.repository.HotelRepository;
import com.hotelbookingbackend.repository.InventoryRepository;
import com.hotelbookingbackend.repository.RoomRepository;
import com.hotelbookingbackend.service.HotelService;
import com.hotelbookingbackend.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {
    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    @Override
    @Transactional
    public HotelDTO createHotel(HotelDTO hotelDTO) {
        if (hotelRepository.existsByNameAndCity(hotelDTO.getName(), hotelDTO.getCity())) {
            throw new DuplicateResourceException(
                    "Hotel with name '" + hotelDTO.getName()
                            + "' already exists in city '" + hotelDTO.getCity() + "'"
            );
        }
        Hotel hotel = modelMapper.map(hotelDTO, Hotel.class);
        // Always inactive on creation
        hotel.setActive(false);
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        hotel.setOwner(user);
        Hotel savedHotel = hotelRepository.save(hotel);
        return modelMapper.map(savedHotel, HotelDTO.class);
    }
    @Override
    @Transactional
    public HotelDTO updateHotelById(Long id, HotelDTO hotelDTO) {
        Hotel existingHotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(existingHotel.getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
        existingHotel.setName(hotelDTO.getName());
        existingHotel.setCity(hotelDTO.getCity());
        existingHotel.setPhotos(hotelDTO.getPhotos());
        existingHotel.setAmenities(hotelDTO.getAmenities());
        existingHotel.getContactInfo().setEmail(hotelDTO.getContactInfo().getEmail());
        existingHotel.getContactInfo().setPhoneNumber(hotelDTO.getContactInfo().getPhoneNumber());
        existingHotel.getContactInfo().setAddress(hotelDTO.getContactInfo().getAddress());
        existingHotel.getContactInfo().setLocation(hotelDTO.getContactInfo().getLocation());
        Hotel updatedHotel = hotelRepository.save(existingHotel);
        return modelMapper.map(updatedHotel, HotelDTO.class);
    }
    @Override
    public List<HotelDTO> findAllHotels() {
        List<Hotel> hotels = hotelRepository.findAll();
        return hotels.stream()
                .map(hotel -> modelMapper.map(hotel, HotelDTO.class))
                .toList();
    }
    @Override
    public HotelDTO findHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id).orElseThrow(()
                ->new ResourceNotFoundException("Hotel","id",id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
        return modelMapper.map(hotel, HotelDTO.class);
    }
    @Override
    @Transactional
    public HotelDTO updateHotelStatus(Long id, Boolean status) {
        // Fetch existing hotel
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
        // Update only active flag
        hotel.setActive(status);

        // assuming only do it once
        for (Room room : hotel.getRooms()) {
            inventoryService.initializeRoomForAYear(room);
        }
        Hotel updatedHotel = hotelRepository.save(hotel);
        return modelMapper.map(updatedHotel, HotelDTO.class);
    }
    @Override
    @Transactional
    public void deleteHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
        for (Room room : hotel.getRooms()) {
            inventoryService.deleteAllInventories(room);
            roomRepository.deleteById(room.getId());
        }
        hotelRepository.delete(hotel);
    }

    @Override
    public HotelInfoDto getHotelInfoById(Long hotelId) {
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        List<RoomDTO> rooms = hotel.getRooms()
                .stream()
                .map((element) -> modelMapper.map(element, RoomDTO.class))
                .toList();

        return new HotelInfoDto(modelMapper.map(hotel, HotelDTO.class), rooms);
    }

}
