package com.ali.deliverymanagementsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final CustomerSessionInterceptor customerSessionInterceptor;
    private final PartnerRiderSessionInterceptor partnerRiderSessionInterceptor;

    public WebConfig(
            CustomerSessionInterceptor customerSessionInterceptor,
            PartnerRiderSessionInterceptor partnerRiderSessionInterceptor) {

        this.customerSessionInterceptor = customerSessionInterceptor;
        this.partnerRiderSessionInterceptor = partnerRiderSessionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(customerSessionInterceptor)
                .addPathPatterns("/api/customers/**");

        registry.addInterceptor(partnerRiderSessionInterceptor)
                .addPathPatterns("/api/partner-rider/**");
    }
}