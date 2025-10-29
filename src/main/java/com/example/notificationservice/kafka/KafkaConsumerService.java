package com.example.notificationservice.kafka;

import com.example.notificationservice.dto.EmailNotificationDto;
import com.example.notificationservice.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final EmailService emailService;

    public KafkaConsumerService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "email-notifications", groupId = "notification-group")
    public void consumeEmailNotification(EmailNotificationDto notification) {
        log.info("Получено событие из Kafka: {}", notification);

        emailService.sendEmail(
                notification.to(),
                notification.subject(),
                notification.body()
        );
    }
}