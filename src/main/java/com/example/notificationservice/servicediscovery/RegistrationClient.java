package com.example.notificationservice.servicediscovery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.Map;

@Component
@EnableScheduling
public class RegistrationClient implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(RegistrationClient.class);

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${spring.application.name}")
    private String serviceId;

    @Value("${server.port}")
    private int port;

    @Value("${discovery.server.url}")
    private String discoveryServerUrl;

    private String getServiceAddress() {
        return "http://" + serviceId + ":" + port;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            String registrationUrl = discoveryServerUrl + "/registry/register";
            Map<String, Object> payload = Map.of(
                    "serviceId", serviceId,
                    "address", getServiceAddress()
            );
            restTemplate.postForEntity(registrationUrl, payload, Void.class);
            log.info("Успешно зарегистрирован на discovery-сервере: {}", serviceId);
        } catch (Exception e) {
            log.error("Не удалось зарегистрироваться на discovery-сервере", e);
        }
    }

    @Scheduled(fixedRate = 15000)
    public void sendHeartbeat() {
        try {
            String heartbeatUrl = UriComponentsBuilder.fromHttpUrl(discoveryServerUrl + "/registry/heartbeat")
                    .queryParam("serviceId", serviceId)
                    .queryParam("address", getServiceAddress())
                    .toUriString();

            restTemplate.postForEntity(heartbeatUrl, null, Void.class);
            log.debug("Heartbeat успешно отправлен для {}", serviceId);
        } catch (Exception e) {
            log.warn("Не удалось отправить heartbeat для {}: {}", serviceId, e.getMessage());
        }
    }
}