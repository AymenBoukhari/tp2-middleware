package com.app.listings.config;

import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;

@Configuration
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi listingsV1() {
        return GroupedOpenApi.builder()
                .group("listings-v1")
                .addOpenApiMethodFilter(method -> belongsTo(method, "1"))
                .addOpenApiCustomizer(openApi -> openApi.info(
                        new Info().title("Listings API V1").version("1")))
                .build();
    }

    @Bean
    public GroupedOpenApi listingsV2() {
        return GroupedOpenApi.builder()
                .group("listings-v2")
                .addOpenApiMethodFilter(method -> belongsTo(method, "2"))
                .addOpenApiCustomizer(openApi -> openApi.info(
                        new Info().title("Listings API V2").version("2")))
                .build();
    }

    /** A method with no declared version (delete, /auth) belongs to both documents. */
    private boolean belongsTo(Method method, String version) {
        RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
        if (mapping == null || mapping.version().isEmpty()) {
            return true;
        }
        return mapping.version().equals(version);
    }
}