package com.hotelbookingbackend.security.service;

import com.hotelbookingbackend.dto.LoginDTO;
import com.hotelbookingbackend.dto.SignUpRequestDTO;
import com.hotelbookingbackend.dto.UserDTO;

public interface AuthService {
    UserDTO signUp(SignUpRequestDTO signUpRequestDto);
    String[] login(LoginDTO loginDto);
    String refreshToken(String refreshToken);
}
