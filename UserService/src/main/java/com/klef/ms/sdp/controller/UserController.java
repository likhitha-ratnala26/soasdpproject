package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.dto.RegisterResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(
            UserService userService) {

        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse>
    register(
            @Valid
            @RequestBody
            RegisterRequest request) {

        return new ResponseEntity<>(
                userService.register(request),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse>
    login(
            @Valid
            @RequestBody
            LoginRequest request) {

        return ResponseEntity.ok(
                userService.login(request)
        );
    }
}