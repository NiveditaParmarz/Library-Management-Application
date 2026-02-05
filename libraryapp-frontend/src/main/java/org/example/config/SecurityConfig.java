package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers(new AntPathRequestMatcher("/resources/**"), 
                new AntPathRequestMatcher("/css/**"), 
                new AntPathRequestMatcher("/js/**")).permitAll() //static resources are publicly accessible
                .requestMatchers(new AntPathRequestMatcher("/books/**")).authenticated()
                .anyRequest().permitAll()     
            )
                .formLogin(f -> f.loginPage("/login").permitAll())
                .logout(l -> l.permitAll());
        return http.build();
    }

    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        var uds = new InMemoryUserDetailsManager();
        uds.createUser(User.withUsername("admin").password(encoder.encode("adminpass")).roles("ADMIN_LIBRARIAN").build());
        uds.createUser(User.withUsername("librarian").password(encoder.encode("libpass")).roles("LIBRARIAN").build());
        return uds;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InternalResourceViewResolver defaultViewResolver() { //Converts logical view names into actual JSP files
        var resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/jsp/");
        resolver.setSuffix(".jsp");
        return resolver;
    }
}
