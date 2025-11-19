package com.taxes.taxBackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration class for Cross-Origin Resource Sharing (CORS).
 *
 * This class defines the CORS policy for the application, specifying
 * the origins, headers, and methods that are allowed in cross-origin requests.
 */
@Configuration
public class CorsConfig {

    // The URL of the frontend application that is allowed to make cross-origin requests
    public static final String FRONTEND_URL = "http://localhost:4200";

    /**
     * Creates a CorsFilter bean that applies the CORS configuration to all incoming requests.
     *
     * @return A CorsFilter bean with the specified CORS settings.
     */
    @Bean
    CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        // Allow credentials such as cookies, authorization headers, or TLS client certificates.
        corsConfiguration.setAllowCredentials(true);

        // Specify the allowed origins for cross-origin requests.
        corsConfiguration.setAllowedOrigins(List.of(FRONTEND_URL));

        // Define the headers that are allowed in cross-origin requests.
        corsConfiguration.setAllowedHeaders(
                Arrays.asList(
                        "Origin",
                        "Access-Control-Allow-Origin",
                        "Content-Type",
                        "Accept",
                        "Authorization",
                        "Origin, Accept",
                        "X-Requested-With",
                        "Access-Control-Request-Method",
                        "Access-Control-Request-Headers"
                )
        );

        // Specify which headers can be exposed to the client in the response.
        corsConfiguration.setExposedHeaders(
                Arrays.asList(
                        "Origin",
                        "Content-Type",
                        "Accept",
                        "Authorization",
                        "Access-Control-Allow-Origin",
                        "Access-Control-Allow-Credentials"
                )
        );

        // Define the HTTP methods that are allowed in cross-origin requests.
        corsConfiguration.setAllowedMethods(
                Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        // Apply the CORS configuration to all URL patterns.
        UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new UrlBasedCorsConfigurationSource();
        urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);

        // Return the CorsFilter bean with the configured CORS settings.
        return new CorsFilter(urlBasedCorsConfigurationSource);
    }
}
