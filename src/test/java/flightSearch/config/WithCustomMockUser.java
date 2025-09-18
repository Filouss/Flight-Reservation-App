package flightSearch.config;

import flightSearch.model.UserRole;
import org.springframework.security.test.context.support.WithSecurityContext;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = WithCustomMockUserSecurityContextFactory.class)
public @interface WithCustomMockUser {

    String name() default "";

    String email() default  "";

    UserRole role() default UserRole.ROLE_CUSTOMER;
}

