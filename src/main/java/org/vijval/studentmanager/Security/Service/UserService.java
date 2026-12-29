
package org.vijval.studentmanager.Security.Service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.vijval.studentmanager.Security.Entity_DTO.RegisterRequest;
import org.vijval.studentmanager.Security.Repository.UserRepository;
import org.vijval.studentmanager.Security.Entity_DTO.User;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getName(),
                request.getEmail(),
                encodedPassword
        );

        user.setProvider("LOCAL");
        user.setRole("ROLE_USER");

        userRepository.save(user);
    }
}
