package flightSearch.security.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthenticationStatus {

    private boolean authenticated;
    private String userEmail;
    private String error;

    public AuthenticationStatus() {
    }

    /**
     * Constructs an AuthenticationStatus.
     *
     * @param authenticated indicates if the authentication was successful.
     * @param userEmail     the email of the authenticated user; null if not authenticated.
     * @param error         the error message; null if no error.
     */
    public AuthenticationStatus(boolean authenticated, String userEmail, String error) {
        this.authenticated = authenticated;
        this.userEmail = userEmail;
        this.error = error;
    }

}
