package com.hotelbookingbackend.service;

import com.hotelbookingbackend.dto.BookingDto;
import com.hotelbookingbackend.dto.BookingRequest;
import com.hotelbookingbackend.dto.GuestDto;

import java.util.List;

public interface BookingService {
    BookingDto initialiseBooking(BookingRequest bookingRequest);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);
}
