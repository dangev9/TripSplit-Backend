package com.dangev.tripsplit.auth.service;


import com.dangev.tripsplit.dto.requests.RegisterRequest;
import com.dangev.tripsplit.dto.requests.LoginRequest;
import com.dangev.tripsplit.dto.responses.AuthResponse;


public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
