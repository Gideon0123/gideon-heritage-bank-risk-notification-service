package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskDecisionOutbox;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RiskDecisionOutboxPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${risk.outbox.confirm-timeout-seconds:10}")
    private long confirmTimeoutSeconds;

    public void publish(RiskDecisionOutbox outbox) {
        CorrelationData correlationData = new CorrelationData(outbox.getEventId().toString());

        Message message = MessageBuilder
                .withBody(outbox.getPayload().getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding(StandardCharsets.UTF_8.name())
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .setMessageId(outbox.getEventId().toString())
                .setHeader("eventType", "RISK_ASSESSMENT_COMPLETED")
                .build();

        try {
            rabbitTemplate.send(
                    outbox.getExchangeName(),
                    outbox.getRoutingKey(),
                    message,
                    correlationData
            );

            CorrelationData.Confirm confirm = correlationData.getFuture().get(
                    confirmTimeoutSeconds,
                    TimeUnit.SECONDS
            );

            if (!confirm.ack() || correlationData.getReturned() != null) {
                throw new IllegalStateException("Risk decision event was not routed and confirmed by RabbitMQ.");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing a risk decision event.", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Risk decision event publication failed.", exception);
        }
    }
}
