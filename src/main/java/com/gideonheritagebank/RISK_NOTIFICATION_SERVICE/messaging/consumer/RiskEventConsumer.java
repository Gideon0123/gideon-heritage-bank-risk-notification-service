package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.messaging.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskAssessmentRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.RiskAssessmentService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class RiskEventConsumer {

    private final ObjectMapper mapper;
    private final Validator validator;
    private final RiskAssessmentService assessmentService;

    @RabbitListener(
            queues = "${risk.messaging.queue:risk.assessment.events}",
            containerFactory = "riskEventListenerContainerFactory"
    )
    public void consume(Message message) {
        if (message == null || message.getBody().length == 0) {
            throw new AmqpRejectAndDontRequeueException("Risk event payload is empty.");
        }
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);
        final RiskAssessmentRequest request;
        try {
            request = mapper.readValue(payload, RiskAssessmentRequest.class);
        } catch (JsonProcessingException exception) {
            throw new AmqpRejectAndDontRequeueException("Risk event payload is not valid JSON.", exception);
        }

        if (request == null) {
            throw new AmqpRejectAndDontRequeueException("Risk event payload must not be JSON null.");
        }

        Set<ConstraintViolation<RiskAssessmentRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new AmqpRejectAndDontRequeueException("Risk event does not satisfy the event contract.");
        }

        try {
            var result = assessmentService.assess(request);
            log.info(
                    "Risk event assessed. assessmentId={}, sourceService={}, sourceEventId={}, level={}, decision={}",
                    result.id(), result.sourceService(), result.sourceEventId(), result.riskLevel(), result.decision()
            );
        } catch (IllegalArgumentException exception) {
            throw new AmqpRejectAndDontRequeueException("Risk event contains invalid assessment data.", exception);
        } catch (Exception exception) {
            log.error("Risk event processing failed; configured retry and dead-letter policy will handle it. exceptionType={}",
                    exception.getClass().getSimpleName());
            throw new IllegalStateException("Risk event processing failed.", exception);
        }
    }
}
