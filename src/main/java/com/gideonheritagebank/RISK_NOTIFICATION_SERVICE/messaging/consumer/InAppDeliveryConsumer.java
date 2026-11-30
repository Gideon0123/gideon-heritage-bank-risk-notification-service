package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.messaging.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.event.NotificationDeliveryRequestedEvent;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.InAppDeliveryExecutionService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class InAppDeliveryConsumer {

    private final ObjectMapper objectMapper;
    private final InAppDeliveryExecutionService executionService;
    private final String workerId = "in-app-worker-" + UUID.randomUUID();

    @RabbitListener(
            queues = "${notification.in-app.queue:notification.delivery.in-app}",
            containerFactory = "notificationDeliveryListenerContainerFactory"
    )
    public void consume(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            NotificationDeliveryRequestedEvent event = objectMapper.readValue(
                    message.getBody(),
                    NotificationDeliveryRequestedEvent.class
            );
            validate(event);

            executionService.process(event.deliveryId(), event.notificationId(), workerId);
            channel.basicAck(deliveryTag, false);
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            log.warn("Rejecting invalid in-app delivery event. reason={}", exception.getMessage());
            channel.basicReject(deliveryTag, false);
        } catch (Exception exception) {
            log.error(
                    "In-app delivery consumer infrastructure failure. exceptionType={}",
                    exception.getClass().getSimpleName()
            );
            channel.basicNack(deliveryTag, false, true);
        }
    }

    private void validate(NotificationDeliveryRequestedEvent event) {
        if (event == null
                || event.schemaVersion() != 1
                || !"NOTIFICATION_DELIVERY_REQUESTED".equals(event.eventType())
                || event.deliveryId() == null
                || event.notificationId() == null
                || event.channel() != NotificationChannel.IN_APP) {
            throw new IllegalArgumentException("Invalid IN_APP delivery event.");
        }
    }
}
