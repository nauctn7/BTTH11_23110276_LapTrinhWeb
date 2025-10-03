package vn.iotstar.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import java.io.IOException;
import vn.iotstar.service.UserInfoDetailService;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final UserInfoDetailService uds;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @SuppressWarnings("deprecation")
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider(); // Spring Boot 3.5 may mark as deprecated but still supported
        p.setUserDetailsService(uds);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authenticationProvider(daoAuthenticationProvider());
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/hello", "/user/new").permitAll() // mở root + hello + thêm user
                .requestMatchers("/customers/all", "/customer/all").hasRole("ADMIN")
                .requestMatchers("/customer/**", "/customers/**").authenticated()
                .anyRequest().authenticated()
            )
            // Mặc định giữ SavedRequest; thêm successHandler để khi login trực tiếp thì điều hướng theo role
            .formLogin(form -> form
                .successHandler(roleBasedSuccessHandler())
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
    return (HttpServletRequest _request, HttpServletResponse response, Authentication authentication) -> {
            // Nếu có SavedRequest, Spring sẽ tự redirect; ở đây xử lý trường hợp login trực tiếp
            var isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            try {
                if (isAdmin) {
                    response.sendRedirect("/customers/all");
                } else {
                    // Lấy id người dùng để điều hướng tới /customers/{id}
                    Object principal = authentication.getPrincipal();
                    String target = "/hello";
                    if (principal instanceof vn.iotstar.service.UserInfoUserDetails details) {
                        Long id = details.getId();
                        String code = id != null ? String.format("%03d", id) : "000";
                        target = "/customers/" + code;
                    }
                    response.sendRedirect(target);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        };
    }
}
