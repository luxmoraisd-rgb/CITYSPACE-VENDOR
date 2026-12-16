package app.configuration;

import app.security.JwtTokenProvider;
import app.security.VendorJwtAuthenticationFilter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Value("${CITYSPACE_ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${CITYSPACE_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtTokenProvider jwtTokenProvider
    ) throws Exception {

        VendorJwtAuthenticationFilter jwtFilter =
                new VendorJwtAuthenticationFilter(jwtTokenProvider);

        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/vendor/auth/register",
                    "/api/vendor/auth/verify-otp",
                    "/api/vendor/auth/resend-otp",
                    "/api/vendor/auth/login",
                    "/api/vendor/auth/verify-login-otp",
                    "/api/vendor/auth/google-login",
                    "/api/vendor/auth/forgot-password",
                    "/api/vendor/auth/reset-password"
                ).permitAll()

                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/vendors/withdrawals/*/status"
                ).hasRole("ADMIN")

                .requestMatchers("/api/**").authenticated()

                .anyRequest().permitAll()
            )
            .httpBasic(Customizer.withDefaults())
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder
    ) {

        InMemoryUserDetailsManager manager =
                new InMemoryUserDetailsManager();

        if (adminUsername != null && !adminUsername.isBlank()
                && adminPassword != null && !adminPassword.isBlank()) {

            UserDetails admin = User.withUsername(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .roles("ADMIN")
                    .build();

            manager.createUser(admin);
        }

        return manager;
    }
}
