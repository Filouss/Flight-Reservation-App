package flightSearch.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import flightSearch.security.AuthFailureHandler;
import flightSearch.security.AuthSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig{
    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Defines the security filter chain.
     *
     * @param http the HttpSecurity to configure
     * @return the SecurityFilterChain
     * @throws Exception in case of configuration errors
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        final AuthSuccessHandler authSuccess = authSuccessHandler();
        final AuthFailureHandler authFailure = authFailureHandler();

        http.authorizeHttpRequests((auth) -> auth.anyRequest().authenticated())
                // Return 401 by default when attempting to access a secured endpoint
                .exceptionHandling(ehc -> ehc.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .csrf(AbstractHttpConfigurer::disable)
                // Enable CORS
                .cors(conf -> conf.configurationSource(corsConfigurationSource()))
                .headers(customizer -> customizer.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .formLogin(fl -> fl.successHandler(authSuccess)
                        .failureHandler(authFailure)
                        .loginPage("/login") // login page URL
                        .usernameParameter("email") // Ensure this matches the input field name
                        .passwordParameter("password")
                        .permitAll()
                )
                .logout(lgt -> lgt.logoutSuccessHandler(authSuccess));

        return http.build();
    }

    /**
     * Defines the CORS configuration.
     *
     * @return the CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.addExposedHeader(HttpHeaders.LOCATION);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Defines the custom authentication success handler.
     *
     * @return the AuthSuccessHandler
     */
    @Bean
    public AuthSuccessHandler authSuccessHandler() {
        return new AuthSuccessHandler(objectMapper);
    }

    /**
     * Defines the custom authentication failure handler.
     *
     * @return the AuthFailureHandler
     */
    @Bean
    public AuthFailureHandler authFailureHandler() {
        return new AuthFailureHandler(objectMapper);
    }
}
