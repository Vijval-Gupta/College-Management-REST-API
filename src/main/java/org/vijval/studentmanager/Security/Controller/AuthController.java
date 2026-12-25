
package org.vijval.studentmanager.Security.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vijval.studentmanager.Security.Entity_DTO.AuthRequest;
import org.vijval.studentmanager.Security.Entity_DTO.AuthResponse;
import org.vijval.studentmanager.Security.Service.AuthenticationService;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody AuthRequest request) {

        AuthResponse response = authenticationService.authenticate(request);

        return ResponseEntity.ok(response);
    }
}
