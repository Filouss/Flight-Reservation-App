package flightSearch.config;

import flightSearch.model.User;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

public class WithCustomMockUserSecurityContextFactory implements WithSecurityContextFactory<WithCustomMockUser> {

    @Override
    public SecurityContext createSecurityContext(WithCustomMockUser annotation) {
        final User user = new User();
        user.setName(annotation.name());
        user.setEmail(annotation.email());
        user.setRole(annotation.role());
        return Environment.setCurrentUser(user);
    }
}

