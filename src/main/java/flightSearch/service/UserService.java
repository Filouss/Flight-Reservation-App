package flightSearch.service;

import flightSearch.dao.*;
import flightSearch.exception.ResourceNotFoundException;
import flightSearch.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static flightSearch.util.Constants.DEFAULT;

@Service
@Transactional
public class UserService {

    private final UserDao userDao;
    private final ReservationService reservationService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserDao userDao, ReservationService reservationService, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.reservationService = reservationService;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean exists(String userEmail) {
        User user = userDao.findByEmail(userEmail);
        return user != null;
    }

    public List<Reservation> getCurrentUserReservations() {
        User currentUser = getAuthenticatedUser();
        if (currentUser == null) {
            throw new IllegalStateException("No authenticated user found in security context.");
        }

        return currentUser.getReservations();
    }

    @PreAuthorize("isAuthenticated()")
    public void createReservation(List<Flight> flights, TripType tripType, int passAmount, List<Passenger> passengers) {
        User currentUser = getAuthenticatedUser();
        if (currentUser == null) {
            throw new IllegalStateException("No authenticated user found in security context.");
        }
        reservationService.createReservation(currentUser, flights, tripType, passAmount, passengers);
    }

    @PreAuthorize("isAuthenticated()")
    public void changeUsername(Integer userId,String newUsername) {
        User user = findUserById(userId);

        if (newUsername == null || newUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty.");
        }
        user.setName(newUsername);
        userDao.save(user);
    }

    @PreAuthorize("isAuthenticated()")
    public void changeEmail(Integer userId, String newEmail) {
        if (newEmail == null || newEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }
        if (!newEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        User user = findUserById(userId);
        user.setEmail(newEmail);
        userDao.save(user);
    }

    @PreAuthorize("isAuthenticated()")
    public void changePassword(Integer userId, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }
        User user = findUserById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userDao.save(user);
    }

    public User persist(User user) {
        user.setPassword(user.getPassword());
        userDao.persist(user);
        user.setRole(DEFAULT);
        return user;
    }

    public User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new SecurityException("No authenticated user found.");
        }
        String email = auth.getName();

        User user = userDao.findByEmail(email);
        if (user == null) {
            throw new SecurityException("Current user not found in DB.");
        }
        return user;
    }


    public User findUserById(Integer userId) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return user;
    }
}
