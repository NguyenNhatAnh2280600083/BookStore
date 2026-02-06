package fit.hutech.NguyenNhatAnh;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.SecurityFilterChain;

import fit.hutech.NguyenNhatAnh.services.OAuthService;
import fit.hutech.NguyenNhatAnh.services.UserService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final OAuthService oAuthService;
    private final UserService userService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        var auth = new org.springframework.security.authentication.dao.DaoAuthenticationProvider(userService);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(@NotNull HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/", "/oauth/**", "/register", "/error", "/login/**", "/book/api-test", "/orders/confirm-payment/**", "/orders/status/**", "/orders/simulation", "/api/payment/**")
                .permitAll()
                .requestMatchers("/api/**")
                .permitAll()
                .requestMatchers("/admin/**")
                .hasAnyAuthority("ADMIN")
                .requestMatchers("/book/edit/**", "/book/add", "/book/delete")
                .hasAnyAuthority("ADMIN")
                .requestMatchers("/book")
                .permitAll()
                .requestMatchers("/cart", "/cart/**") 
                .hasAnyAuthority("ADMIN", "USER")
                .anyRequest().authenticated()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            )
            .formLogin(formLogin -> formLogin
                .loginPage("/login")
                .loginProcessingUrl("/login")
                // Sá»¬A: ÄÄƒng nháº­p thÆ°á»ng cÅ©ng vÃ o /books
                .defaultSuccessUrl("/book", true) 
                .failureUrl("/login?error")
                .permitAll()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .failureUrl("/login?error")
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(oAuthService)
                )
                .successHandler((request, response, authentication) -> {
                    var oidcUser = (DefaultOAuth2User) authentication.getPrincipal();
                    userService.saveOauthUser(oidcUser.getAttribute("email"), oidcUser.getAttribute("name"));
                    
                    // --- Sá»¬A QUAN TRá»ŒNG: Chuyá»ƒn hÆ°á»›ng vá» /books ---
                    response.sendRedirect("/book");
                })
            )   
            .rememberMe(rememberMe -> rememberMe
                .key("hutech")
                .rememberMeCookieName("hutech")
                .tokenValiditySeconds(24 * 60 * 60)
                .userDetailsService(userService)
            )
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .accessDeniedPage("/403")
            )
            .sessionManagement(sessionManagement -> sessionManagement
                .maximumSessions(1)
                .expiredUrl("/login")
            )
            .httpBasic(httpBasic -> httpBasic.realmName("hutech"))
            .build();
    }
}
