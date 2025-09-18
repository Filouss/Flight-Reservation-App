package flightSearch.rest;

import flightSearch.model.User;
import flightSearch.rest.util.RestUtils;
import flightSearch.security.model.UserDetails;
import flightSearch.service.UserService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("isAnonymous() || hasRole('ROLE_ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        userService.persist(user);
        logger.debug("User {} successfully registered.", user);
        final HttpHeaders headers = RestUtils.createLocationHeaderFromCurrentUri("/current");
        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> userExists(@RequestParam @Email(message = "Invalid email format") String email) {
        boolean exists = userService.exists(email);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/current")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDetails> getCurrentUser(@AuthenticationPrincipal UserDetails userPrincipal) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("SecurityContext Authentication: " + authentication);
        return ResponseEntity.ok(userPrincipal);
    }

    @PatchMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            @RequestParam @NotBlank(message = "New password cannot be blank") String newPassword) {
        User currentUser = userService.getAuthenticatedUser();
        userService.changePassword(currentUser.getId(), newPassword);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/email")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changeEmail(
            @RequestParam @NotBlank(message = "New email cannot be blank") @Email(message = "Invalid email format") String newEmail) {
        User currentUser = userService.getAuthenticatedUser();
        userService.changeEmail(currentUser.getId(), newEmail);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/username")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changeUsername(
            @RequestParam @NotBlank(message = "New username cannot be blank") String newUsername) {
        User currentUser = userService.getAuthenticatedUser();
        userService.changeUsername(currentUser.getId(),newUsername);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDetails> getUserDetails(@PathVariable Long userId) {
        User user = userService.findUserById(Math.toIntExact(userId));
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        UserDetails userDetails = new UserDetails(user); // Assuming your UserDetails object is constructed like this
        return ResponseEntity.ok(userDetails);
    }

}
