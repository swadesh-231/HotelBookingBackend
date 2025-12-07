package com.hotelbookingbackend.service;

import com.hotelbookingbackend.dto.HotelDTO;
import com.hotelbookingbackend.dto.HotelPriceResponseDto;
import com.hotelbookingbackend.dto.HotelSearchRequest;
import com.hotelbookingbackend.entity.Room;
import org.springframework.data.domain.Page;

public interface InventoryService {
    void initializeRoomForAYear(Room room);

    void deleteAllInventories(Room room);
    Page<HotelDTO> searchHotels(HotelSearchRequest hotelSearchRequest);
}
