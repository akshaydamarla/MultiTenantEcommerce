package soa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
        		List.of(
        		        "http://localhost:5173",
        		        "https://multitenantecommerce.vercel.app"
        		    )
        );

        configuration.setAllowedMethods(
        	    List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        	);

        configuration.setAllowedHeaders(
                List.of("*")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
    
    @Bean
    CorsFilter corsFilter(
            @Qualifier("corsConfigurationSource") CorsConfigurationSource source)  {
        return new CorsFilter(source);
    }
}