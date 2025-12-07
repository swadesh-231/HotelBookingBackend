package com.hotelbookingbackend.repository;

import com.hotelbookingbackend.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
}
