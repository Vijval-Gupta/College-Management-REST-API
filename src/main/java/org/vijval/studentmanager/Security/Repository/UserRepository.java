package org.vijval.studentmanager.Security.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vijval.studentmanager.Security.Entity_DTO.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByProviderAndProviderUserId(
            String provider,
            String providerUserId
    );
}
