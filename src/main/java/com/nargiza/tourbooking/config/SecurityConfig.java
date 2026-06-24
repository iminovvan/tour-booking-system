package com.nargiza.tourbooking.config;

import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.security.DatabaseUserDetailsService;
import com.nargiza.tourbooking.security.PasswordEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    /**
     * Creates the service Spring Security uses to load user account details from the database.
     *
     * @param userDao DAO used to find users in the database
     * @return a user details service that loads users through {@code UserDao}
     */
    @Bean
    public UserDetailsService userDetailsService(UserDao userDao) {
        return new DatabaseUserDetailsService(userDao);
    }

    /**
     * Creates the authentication provider used to verify a user's login credentials.
     *
     * <p>The provider loads the user by email through the user details service and compares
     * the submitted password with the stored password hash by using the password encoder.</p>
     *
     * @param userDetailsService service used to load user account details
     * @param passwordEncoder encoder used to verify submitted passwords
     * @return an authentication provider configured with the user details service and password encoder
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * Creates the security rules for HTTP requests in the application.
     *
     * <p>Static resources, the login page, the registration page, and the forbidden page are public.
     * Creating tours and managing bookings require the {@code MANAGER} role. Creating and viewing
     * personal bookings require the {@code USER} role. Approving or rejecting tours and all admin
     * pages require the {@code ADMIN} role. Other requests require the user to be authenticated.</p>
     *
     * <p>The method also configures form login. Users log in with their email and password at
     * {@code /login}. A successful login redirects to {@code /tours}; a failed login redirects to
     * {@code /login?error}. Users without permission are sent to {@code /error/403}.</p>
     *
     * @param http builder used to define HTTP security rules
     * @param authenticationProvider provider used to authenticate submitted login credentials
     * @return the configured Spring Security filter chain
     * @throws Exception if Spring Security cannot build the filter chain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, DaoAuthenticationProvider authenticationProvider)
            throws Exception {

        return http.authenticationProvider(authenticationProvider).authorizeHttpRequests(authorize -> authorize
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/resources/**")).permitAll()
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/error/403")).permitAll()
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/login")).permitAll()
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/register")).permitAll()

                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/tours/new"))
                .hasRole("MANAGER")
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/tours"))
                .hasRole("MANAGER")

                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/bookings"))
                .hasRole("USER")
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/bookings"))
                .hasRole("USER")
                .requestMatchers(
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/bookings/*/cancel"))
                .hasRole("USER")
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/manager/bookings"))
                .hasRole("MANAGER")
                .requestMatchers(
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/bookings/*/confirm"))
                .hasRole("MANAGER")

                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/tours/*/approve"))
                .hasRole("ADMIN")
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/tours/*/reject"))
                .hasRole("ADMIN")

                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/manager/**"))
                .hasRole("MANAGER")
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/admin/**"))
                .hasRole("ADMIN")
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/admin/**"))
                .hasRole("ADMIN")

                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/")).permitAll()
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/tours")).permitAll()
                .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/tours/*"))
                .authenticated()

                .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login").usernameParameter("email")
                        .passwordParameter("password").defaultSuccessUrl("/tours", true)
                        .failureHandler((request, response, exception) -> {
                            logger.warn("Login rejected for submitted email: {}", request.getParameter("email"));
                            response.sendRedirect(request.getContextPath() + "/login?error");
                        }).permitAll())
                .exceptionHandling(exceptions -> exceptions.accessDeniedPage("/error/403")).build();
    }

}
