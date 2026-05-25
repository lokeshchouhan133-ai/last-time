package com.finance.manager.service;

import com.finance.manager.dto.request.LoginRequest;
import com.finance.manager.dto.request.RegisterRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.RegisterResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Service interface for user authentication operations.
 */
public interface AuthService {

    /**
     * Registers a new user.
     */
    RegisterResponse register(RegisterRequest request);

    /**
     * Authenticates a user and creates a session.
     */
    MessageResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    /**
     * Invalidates the current user session.
     */
    MessageResponse logout(HttpServletRequest request, HttpServletResponse response);
}
