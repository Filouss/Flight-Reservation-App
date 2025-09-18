package flightSearch.config;

import flightSearch.dao.UserDao;
import flightSearch.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataDumpPasswordUpdater implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(DataDumpPasswordUpdater.class);

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataDumpPasswordUpdater(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void onApplicationEvent(ApplicationReadyEvent event) {
        LOG.info("Application is ready, starting password hash update...");
        List<User> users = userDao.findAll();  // Fetch all users from the database
        LOG.info("Found {} users in the database", users.size());

        for (User user : users) {
            if (user.getPassword() != null && !isPasswordAlreadyHashed(user.getPassword())) {
                String hashedPassword = passwordEncoder.encode(user.getPassword());
                user.setPassword(hashedPassword);
                userDao.save(user);
                LOG.info("Updated password for user: {}", user.getEmail());
            }
        }
    }

    private boolean isPasswordAlreadyHashed(String password) {
        return password != null && password.startsWith("$2a$");
    }
}

