package com.dtx.fms.controller;

import com.dtx.fms.dto.APIResponse;
import com.dtx.fms.dto.AuthRequest;
import com.dtx.fms.dto.AuthResponse;
import com.dtx.fms.dto.RefreshTokenRequest;
import com.dtx.fms.service.CustomUserDetailsService;
import com.dtx.fms.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication APIs")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticate user with username and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<APIResponse> login(@RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        
        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationInSeconds())
                .username(userDetails.getUsername())
                .issuedAt(System.currentTimeMillis())
                .build();
        
        return ResponseEntity.ok(APIResponse.success("Login successful", authResponse));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Get new access token using refresh token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid refresh token"),
            @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<APIResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        
        // Validate that this is actually a refresh token
        if (!jwtService.isRefreshToken(refreshToken)) {
            return ResponseEntity.status(401).body(APIResponse.unauthorized("Invalid token type. Refresh token required."));
        }
        
        // Extract username from refresh token
        String username = jwtService.extractUsername(refreshToken);
        
        // Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        // Validate refresh token
        if (jwtService.isTokenValid(refreshToken, userDetails)) {
            // Generate new access token
            String newAccessToken = jwtService.generateAccessToken(userDetails);
            
            AuthResponse authResponse = AuthResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken) // Keep the same refresh token
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getAccessTokenExpirationInSeconds())
                    .username(userDetails.getUsername())
                    .issuedAt(System.currentTimeMillis())
                    .build();
            
            return ResponseEntity.ok(APIResponse.success("Token refreshed successfully", authResponse));
        }
        
        return ResponseEntity.status(401).body(APIResponse.unauthorized("Invalid refresh token"));
    }
}
