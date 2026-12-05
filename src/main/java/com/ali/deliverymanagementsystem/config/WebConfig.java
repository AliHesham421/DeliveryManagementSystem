package com.ali.deliverymanagementsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final CustomerSessionInterceptor customerSessionInterceptor;

    public WebConfig(CustomerSessionInterceptor customerSessionInterceptor) {

        this.customerSessionInterceptor = customerSessionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(customerSessionInterceptor)
                .addPathPatterns("/api/customers/**");

    }
}
