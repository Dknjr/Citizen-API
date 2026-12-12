package com.spirit.Citizen.config;

import com.spirit.Citizen.services.storage.LocalFileStorageService;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    // Présent seulement quand les fichiers sont stockés en local (sans Google Cloud)
    private final Optional<LocalFileStorageService> localStorage;

    public WebConfig(Optional<LocalFileStorageService> localStorage) {
        this.localStorage = localStorage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        localStorage.ifPresent(storage -> registry
                .addResourceHandler(LocalFileStorageService.PUBLIC_PATH + "**")
                .addResourceLocations(storage.getRoot().toUri().toString()));
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(new MappingJackson2HttpMessageConverter());
    }

}
