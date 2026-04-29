package com.example.blog.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI blogOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("个人博客系统 API")
                        .description("个人博客系统后端接口文档")
                        .version("1.0.0")
                        .contact(new Contact().name("blog-system"))
                        .license(new License().name("Apache 2.0")))
                .externalDocs(new ExternalDocumentation().description("GitHub").url("https://github.com"));
    }
}
