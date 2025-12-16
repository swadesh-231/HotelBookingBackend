package com.hotelbookingbackend.service.impl;

import com.hotelbookingbackend.dto.RoomDTO;
import com.hotelbookingbackend.entity.Hotel;
import com.hotelbookingbackend.entity.Room;
import com.hotelbookingbackend.entity.User;
import com.hotelbookingbackend.exception.ResourceNotFoundException;
import com.hotelbookingbackend.exception.UnAuthorisedException;
import com.hotelbookingbackend.repository.HotelRepository;
import com.hotelbookingbackend.repository.RoomRepository;
import com.hotelbookingbackend.service.InventoryService;
import com.hotelbookingbackend.service.RoomService;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public RoomDTO createNewRoom(Long hotelId, RoomDTO roomDto) {
       Hotel hotel = hotelRepository.findById(hotelId)
               .orElseThrow(()->new ResourceNotFoundException("Hotel", "id", hotelId));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
       Room room = modelMapper.map(roomDto, Room.class);
       room.setHotel(hotel);
       roomRepository.save(room);
        if (hotel.getActive()){
            inventoryService.initializeRoomForAYear(room);
        }
       return modelMapper.map(room, RoomDTO.class);
    }

    @Override
    public List<RoomDTO> getAllRoomsInHotel(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(()->new ResourceNotFoundException("Hotel", "id", hotelId));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(hotel.getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
        return hotel.getRooms().stream()
                .map(room -> modelMapper.map(room, RoomDTO.class))
                .toList();
    }

    @Override
    public RoomDTO getRoomById(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", roomId));
        return modelMapper.map(room, RoomDTO.class);
    }

    @Override
    @Transactional
    public void deleteRoomById(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", roomId));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!user.equals(room.getHotel().getOwner())) {
            throw new UnAuthorisedException("User is unauthorized to view hotel");
        }
        inventoryService.deleteAllInventories(room);
        roomRepository.delete(room);
    }
    @Override
    public RoomDTO updateRoomById(Long hotelId, Long roomId, RoomDTO roomDto) {
        return null;
    }
}
