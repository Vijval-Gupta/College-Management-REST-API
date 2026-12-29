
package org.vijval.studentmanager.Security.CustomImpl;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vijval.studentmanager.Security.Entity_DTO.User;
import org.vijval.studentmanager.Security.Repository.UserRepository;

import java.util.HashSet;
import java.util.Set;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    public CustomOidcUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(userRequest);

        String providerUserId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();

        if (email == null || !Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_user_info"),
                    "Google account must have a verified email address"
            );
        }

        User user = userRepository
                .findByProviderAndProviderUserId("GOOGLE", providerUserId)
                .orElseGet(() -> {

                    if (userRepository.findByEmail(email).isPresent()) {
                        throw new OAuth2AuthenticationException(
                                new OAuth2Error("account_already_exists"),
                                "An account with this email already exists"
                        );
                    }

                    User newUser = new User();
                    newUser.setName(name != null ? name : email);
                    newUser.setEmail(email);
                    newUser.setPassword(null);
                    newUser.setProvider("GOOGLE");
                    newUser.setProviderUserId(providerUserId);
                    newUser.setRole("ROLE_USER");

                    return userRepository.save(newUser);
                });

        if (!user.isEnabled()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("account_disabled"),
                    "Your account is disabled"
            );
        }

        Set<GrantedAuthority> authorities =
                new HashSet<>(oidcUser.getAuthorities());

        authorities.add(new SimpleGrantedAuthority(user.getRole()));

        return new DefaultOidcUser(
                authorities,
                oidcUser.getIdToken(),
                oidcUser.getUserInfo(),
                "sub"
        );
    }
}
