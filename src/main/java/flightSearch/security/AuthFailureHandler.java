package flightSearch.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import flightSearch.util.Constants;
import flightSearch.security.model.AuthenticationStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;

public class AuthFailureHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(AuthFailureHandler.class);

    private final ObjectMapper objectMapper;

    public AuthFailureHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Invoked when authentication fails.
     *
     * @param request   the request during which the authentication attempt occurred.
     * @param response  the response.
     * @param exception the exception which was thrown to reject the authentication.
     * @throws IOException in case of I/O errors.
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
            throws IOException {
        String attemptedUser = request.getParameter(Constants.USERNAME_FIELD);
        logger.warn("Authentication attempt failed for user: {}", attemptedUser);

        AuthenticationStatus authStatus = new AuthenticationStatus(false, null, exception.getMessage());
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        objectMapper.writeValue(response.getOutputStream(), authStatus);
    }
}
