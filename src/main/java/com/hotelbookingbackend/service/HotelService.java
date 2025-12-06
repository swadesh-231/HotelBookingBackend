package com.hotelbookingbackend.service;

import com.hotelbookingbackend.dto.HotelDTO;
import com.hotelbookingbackend.dto.HotelInfoDto;
import com.hotelbookingbackend.dto.HotelInfoRequestDto;

import java.util.List;

public interface HotelService {
    HotelDTO createHotel(HotelDTO hotelDTO);
    HotelDTO updateHotelById(Long id,HotelDTO hotelDTO);
    List<HotelDTO> findAllHotels();
    HotelDTO findHotelById(Long id);
    HotelDTO updateHotelStatus(Long id, Boolean status);
    void deleteHotelById(Long id);
    HotelInfoDto getHotelInfoById(Long hotelId, HotelInfoRequestDto hotelInfoRequestDto);
}
