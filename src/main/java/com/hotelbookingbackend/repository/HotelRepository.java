package com.hotelbookingbackend.repository;

import com.hotelbookingbackend.entity.Hotel;
import com.hotelbookingbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByOwner(User user);
    boolean existsByNameAndCity(String name, String city);
}
