package com.hotelbookingbackend.service;

import com.hotelbookingbackend.dto.BookingDto;
import com.hotelbookingbackend.dto.BookingRequest;

public interface BookingService {
    BookingDto initialiseBooking(BookingRequest bookingRequest);
}
