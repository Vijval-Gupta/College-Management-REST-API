
package org.vijval.studentmanager.Security.CustomImpl;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import org.vijval.studentmanager.Security.Entity_DTO.AuthResponse;
import org.vijval.studentmanager.Security.Service.JwtService;

import java.io.IOException;

@Component
public class OAuth2AuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final JsonMapper jsonMapper;
    private final long accessTokenExpiration;

    public OAuth2AuthenticationSuccessHandler(
            JwtService jwtService,
            JsonMapper jsonMapper,
            @Value("${jwt.access-token-expiration}") long accessTokenExpiration) {

        this.jwtService = jwtService;
        this.jsonMapper = jsonMapper;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();

        String token = jwtService.generateToken(oidcUser.getEmail());

        AuthResponse authResponse =
                new AuthResponse(token, accessTokenExpiration);

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        jsonMapper.writeValue(response.getOutputStream(), authResponse);
    }
}
