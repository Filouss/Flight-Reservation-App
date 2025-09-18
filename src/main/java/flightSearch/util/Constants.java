package flightSearch.util;

import flightSearch.model.UserRole;

public class Constants {

    public static final String DEFAULT_ADMIN_EMAIL = "admin1@fs.com";
    public static final String DEFAULT_ADMIN_PSWD = "admin123"; // or read from config

    public static final UserRole DEFAULT = UserRole.ROLE_CUSTOMER;

    public static final int MINIMUM_WEEKS_BEFORE_CANCEL = 2;
    public static final int MINIMUM_WEEKS_BEFORE_RESCHEDULE = 2;

    public static final String USERNAME_FIELD = "email";


    private Constants() {
        throw new AssertionError();
    }

}
