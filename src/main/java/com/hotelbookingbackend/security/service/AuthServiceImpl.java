package com.hotelbookingbackend.security.service;

import com.hotelbookingbackend.dto.LoginDTO;
import com.hotelbookingbackend.dto.SignUpRequestDTO;
import com.hotelbookingbackend.dto.UserDTO;
import com.hotelbookingbackend.entity.User;
import com.hotelbookingbackend.entity.enums.Role;
import com.hotelbookingbackend.exception.InvalidCredentialsException;
import com.hotelbookingbackend.exception.InvalidTokenException;
import com.hotelbookingbackend.exception.UserAlreadyExistsException;
import com.hotelbookingbackend.exception.UserNotFoundException;
import com.hotelbookingbackend.repository.UserRepository;
import com.hotelbookingbackend.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService{
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public UserDTO signUp(SignUpRequestDTO signUpRequestDto) {
        if (userRepository.findUserByEmail(signUpRequestDto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException(
                    "email",
                    signUpRequestDto.getEmail()
            );
        }
        User newUser = modelMapper.map(signUpRequestDto, User.class);
        newUser.setRoles(Set.of(Role.GUEST));
        newUser.setPassword(passwordEncoder.encode(signUpRequestDto.getPassword()));

        User savedUser = userRepository.save(newUser);
        return modelMapper.map(savedUser, UserDTO.class);
    }

    @Override
    public String[] login(LoginDTO loginDto) {
        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    loginDto.getEmail(),
                                    loginDto.getPassword()
                            )
                    );

            User user = (User) authentication.getPrincipal();

            return new String[]{
                    jwtService.generateAccessToken(user),
                    jwtService.generateRefreshToken(user)
            };

        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException();
        }
    }

    @Override
    public String refreshToken(String refreshToken) {
        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        Long userId = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("id", userId)
                );

        return jwtService.generateAccessToken(user);
    }
}
