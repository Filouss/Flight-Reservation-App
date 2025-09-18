package flightSearch.rest;

import flightSearch.model.User;
import flightSearch.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void registerUser_ShouldReturn201() throws Exception {
        User user = new User();
        user.setId(100);
        user.setEmail("test@e.com");
        when(userService.persist(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/api/users").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
              {
                "email": "test@example.com",
                "password": "secret123",
                "name": "TestUser"
              }
            """))
                .andExpect(status().isCreated());
    }


    @Test
    @WithMockUser
    void userExists_ShouldReturnTrueOrFalse() throws Exception {
        when(userService.exists("ex@ex")).thenReturn(true);

        mockMvc.perform(get("/api/users/exists").with(csrf())
                        .param("email", "ex@ex"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(userService).exists("ex@ex");
    }

    @Test
    void getCurrentUser_ShouldReturnUserIfAuthenticated() throws Exception {
        User user = new User();
        user.setId(999);
        user.setEmail("test@a.com");

        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(user);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(get("/api/users/current").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void changePassword_ShouldReturnOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(999);

        when(userService.getAuthenticatedUser()).thenReturn(mockUser);
        doNothing().when(userService).changePassword(anyInt(), eq("newPass"));

        mockMvc.perform(patch("/api/users/password").with(csrf())
                        .param("newPassword", "newPass"))
                .andExpect(status().isOk());

        verify(userService).changePassword(anyInt(), eq("newPass"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void changeEmail_ShouldReturnOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(999);

        when(userService.getAuthenticatedUser()).thenReturn(mockUser);
        doNothing().when(userService).changePassword(anyInt(), eq("bob@example.com"));

        mockMvc.perform(patch("/api/users/email").with(csrf())
                        .param("newEmail", "bob@example.com"))
                .andExpect(status().isOk());

        verify(userService).changeEmail(anyInt(), eq("bob@example.com"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void changeUsername_ShouldReturnOk() throws Exception {
        User mockUser = new User();
        mockUser.setId(999);
        mockUser.setName("OldUsername");

        when(userService.getAuthenticatedUser()).thenReturn(mockUser);
        doNothing().when(userService).changeUsername(anyInt(),eq("NewUserName"));


        mockMvc.perform(patch("/api/users/username").with(csrf())
                        .param("newUsername", "NewUserName"))
                .andExpect(status().isOk());

        verify(userService).changeUsername(anyInt(),eq("NewUserName"));
    }

}
