package com.taxes.taxBackend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.taxes.taxBackend.jwt.filters.JwtRequestFilter;

@Configuration
public class SecurityConfig {

	private final JwtRequestFilter jwtFilter;

	@Autowired
	public SecurityConfig(JwtRequestFilter jwtFilter) {
		this.jwtFilter = jwtFilter;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	/**
	 * Configures the security settings for the application.
	 *
	 * @param http
	 *            The HttpSecurity object used to configure web-based security for HTTP requests.
	 * @return A SecurityFilterChain bean that contains the configured security settings.
	 * @throws Exception
	 *             If an error occurs while configuring security settings.
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				// Disable CSRF (Cross-Site Request Forgery) protection.
				.csrf(AbstractHttpConfigurer::disable)

				// Configure authorization for HTTP requests.
				.authorizeHttpRequests(authorize -> authorize
						// Define specific URL patterns and access rules if needed.
						.requestMatchers("/tax/**").authenticated()
						.anyRequest().permitAll())
				// Configure session management to use stateless sessions.
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				// Add the JWT filter before the UsernamePasswordAuthenticationFilter
				.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
