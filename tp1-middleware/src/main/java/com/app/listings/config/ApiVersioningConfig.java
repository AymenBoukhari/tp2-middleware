package com.app.listings.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.ZonedDateTime;

@Configuration
public class ApiVersioningConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        StandardApiVersionDeprecationHandler deprecation = new StandardApiVersionDeprecationHandler();
        deprecation.configureVersion("1")
                .setDeprecationDate(ZonedDateTime.parse("2026-01-01T00:00:00Z"))
                .setSunsetDate(ZonedDateTime.parse("2027-01-01T00:00:00Z"));

        configurer
                .useQueryParam("version")
                .addSupportedVersions("1", "2")
                .setDefaultVersion("1")
                .setDeprecationHandler(deprecation);
    }
}