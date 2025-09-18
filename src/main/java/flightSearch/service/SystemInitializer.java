package flightSearch.service;

import flightSearch.model.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static flightSearch.util.Constants.DEFAULT_ADMIN_EMAIL;
import static flightSearch.util.Constants.DEFAULT_ADMIN_PSWD;

@Component
public class SystemInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(SystemInitializer.class);

    private final UserService userService;
    private final PlatformTransactionManager txManager;

    @Autowired
    public SystemInitializer(UserService userService, PlatformTransactionManager txManager) {
        this.userService = userService;
        this.txManager = txManager;
    }

    @PostConstruct
    private void initSystem() {
        TransactionTemplate txTemplate = new TransactionTemplate(txManager);
        txTemplate.execute(status -> {
            createAdminIfNotExists();
            return null;
        });
    }

    private void createAdminIfNotExists() {
        if (userService.exists(DEFAULT_ADMIN_EMAIL)) {
            LOG.info("Admin user already exists with email {}", DEFAULT_ADMIN_EMAIL);
            return;
        }

        User admin = new User();
        admin.setEmail(DEFAULT_ADMIN_EMAIL);
        admin.setName("System Administrator");

        admin.setPassword(DEFAULT_ADMIN_PSWD);
        

        userService.persist(admin);
        admin.setRole(UserRole.ROLE_ADMIN);
        LOG.info("Created default admin user: {} / {}", admin.getEmail(), admin.getPassword());
    }
}
