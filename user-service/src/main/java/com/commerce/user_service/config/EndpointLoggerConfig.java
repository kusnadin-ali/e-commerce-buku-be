package com.commerce.user_service.config;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Map;
import java.util.logging.Logger;

@Component
public class EndpointLoggerConfig implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger LOGGER = Logger.getLogger(EndpointLoggerConfig.class.getName());

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        RequestMappingHandlerMapping handlerMapping  = event.getApplicationContext()
                .getBean(RequestMappingHandlerMapping.class);

        Map<RequestMappingInfo, HandlerMethod> handlerMethods = handlerMapping.getHandlerMethods();

        LOGGER.info("=== AVAILABLE ENDPOINTS ===");
        handlerMethods.forEach((info, method) -> {
            String url = info.getPatternValues().toString();
            String httpMethod = info.getMethodsCondition().toString();

            // Mencetak ke log
            LOGGER.info(String.format("Mapped %s %s to %s.%s",
                    httpMethod,
                    url,
                    method.getMethod().getDeclaringClass().getSimpleName(),
                    method.getMethod().getName()
            ));
        });
        LOGGER.info("===========================");
    }
}