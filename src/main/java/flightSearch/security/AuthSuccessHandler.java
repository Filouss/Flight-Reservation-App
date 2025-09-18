package flightSearch.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import flightSearch.security.model.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import java.io.IOException;

public class AuthSuccessHandler implements AuthenticationSuccessHandler, LogoutSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(AuthSuccessHandler.class);

    private final ObjectMapper objectMapper;

    public AuthSuccessHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Invoked when authentication is successful.
     *
     * @param request        the request during which the authentication occurred.
     * @param response       the response.
     * @param authentication the Authentication object.
     * @throws IOException in case of I/O errors.
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        String userEmail = getUsername(authentication);

        if(logger.isInfoEnabled()){
            logger.trace("User '{}' has been authenticated successfully.", userEmail);
        }

        final AuthenticationStatus authStatus = new AuthenticationStatus(true, userEmail, null);
        response.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(response.getOutputStream(), authStatus);
    }

    /**
     * Invoked when logout is successful.
     *
     * @param request        the request during which the logout occurred.
     * @param response       the response.
     * @param authentication the Authentication object.
     * @throws IOException in case of I/O errors.
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        String userEmail = getUsername(authentication);

        if(logger.isTraceEnabled()){
            logger.trace("User '{}' has been logged out successfully.", userEmail);
        }
        final AuthenticationStatus authStatus = new AuthenticationStatus(true, null, null);
        response.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(response.getOutputStream(), authStatus);
    }

    /**
     * Extracts the username from the Authentication object.
     *
     * @param authentication the Authentication object.
     * @return the username or an empty string if not available.
     */
    private String getUsername(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return "";
        }
        return ((UserDetails) authentication.getPrincipal()).getUsername();
    }
}
