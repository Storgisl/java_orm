package ru.storgi.ormlearningplatform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI learningPlatformOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ORM Learning Platform API")
                        .version("1.0.0")
                        .description("""
                                REST API for an online learning platform.

                                The application supports users, profiles, courses,
                                categories, modules, lessons, assignments,
                                enrollments, quizzes, questions, submissions
                                and course tags.

                                Authentication and authorization are not
                                implemented in this demonstration version.
                                """));
    }
}
