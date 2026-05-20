package com.portfolio.chat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

  @Value("${cors.allowed.origins:*}")
  private String allowedOrigins;

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    var mapping =
        registry
            .addMapping("/api/**")
            .allowedMethods("GET", "POST", "OPTIONS")
            .allowedHeaders("*");

    if ("*".equals(allowedOrigins.trim())) {
      mapping.allowedOriginPatterns("*");
    } else {
      mapping.allowedOrigins(allowedOrigins.split("\\s*,\\s*"));
    }
  }
}
