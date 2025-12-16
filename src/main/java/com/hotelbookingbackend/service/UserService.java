package com.hotelbookingbackend.service;

import com.hotelbookingbackend.dto.ProfileUpdateRequestDto;
import com.hotelbookingbackend.dto.UserDTO;
import com.hotelbookingbackend.entity.User;

public interface UserService {

    User getUserById(Long id);

    void updateProfile(ProfileUpdateRequestDto profileUpdateRequestDto);

    UserDTO getMyProfile();
}