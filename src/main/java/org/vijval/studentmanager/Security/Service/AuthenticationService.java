
package org.vijval.studentmanager.Security.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.vijval.studentmanager.Security.Entity_DTO.AuthRequest;
import org.vijval.studentmanager.Security.Entity_DTO.AuthResponse;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long accessTokenExpiration;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Value("${jwt.access-token-expiration}") long accessTokenExpiration) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    public AuthResponse authenticate(AuthRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token, accessTokenExpiration);
    }
}
