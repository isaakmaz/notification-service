package com.example.notificationservice.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

public class ConfigInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        ConfigurableEnvironment environment = applicationContext.getEnvironment();

        String appName = environment.getProperty("spring.application.name");
        String profile = environment.getActiveProfiles().length > 0 ? environment.getActiveProfiles()[0] : "default";
        String configServerUrl = environment.getProperty("config.server.url");

        if (configServerUrl == null || appName == null) {
            return;
        }

        RestTemplate restTemplate = new RestTemplate();
        String url = String.format("%s/%s/%s", configServerUrl, appName, profile);

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> properties = response.getBody();
                MapPropertySource propertySource = new MapPropertySource("my-config-server", properties);
                environment.getPropertySources().addFirst(propertySource);
                System.out.println(">>> Конфигурация из my-config-server успешно загружена.");
            }
        } catch (Exception e) {
            System.err.println("!!! Не удалось загрузить конфигурацию из my-config-server: " + e.getMessage());
        }
    }
}