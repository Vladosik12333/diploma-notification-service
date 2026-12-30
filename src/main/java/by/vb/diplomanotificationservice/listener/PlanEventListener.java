package by.vb.diplomanotificationservice.listener;

import by.vb.diplomanotificationservice.client.mail.MailClient;
import by.vb.diplomanotificationservice.constant.EmailConstants;
import by.vb.diplomanotificationservice.constant.KafkaConstants;
import by.vb.diplomanotificationservice.constant.NotificationConstants;
import by.vb.diplomanotificationservice.dto.event.PlanStatusEvent;
import by.vb.diplomanotificationservice.entity.NotificationType;
import by.vb.diplomanotificationservice.entity.Recipient;
import by.vb.diplomanotificationservice.service.NotificationService;
import by.vb.diplomanotificationservice.service.RecipientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlanEventListener {
	private final NotificationService notificationService;
	private final RecipientService recipientService;
	private final MailClient mailClient;

	@Value("${notification.client-url}")
	private String clientUrl;

	@KafkaListener(topics = KafkaConstants.PLAN_EVENTS_TOPIC)
	public void onPlanStatus(final PlanStatusEvent event) {
		log.info("Received plan status event. eventId={}, planId={}, status={}", event.eventId(),
				event.planId(), event.status());

		if (notificationService.isSent(event.eventId())) {
			log.info("Skipped duplicate event. eventId={}, planId={}", event.eventId(),
					event.planId());

			return;
		}

		final Optional<Recipient> recipient = recipientService.find(event.userId());

		if (recipient.isEmpty()) {
			log.warn("Skipped plan status event, no recipient. eventId={}, userId={}",
					event.eventId(), event.userId());

			return;
		}

		final String text = EmailConstants.PLAN_UPDATED_TEXT.formatted(event.city(), event.country(),
				NotificationConstants.DATE_FORMAT.format(event.startDate()),
				NotificationConstants.DATE_FORMAT.format(event.endDate()),
				event.status().getLabel(),
				NotificationConstants.TRIP_LINK_TEMPLATE.formatted(clientUrl,
						event.tripId()));

		final String subject = EmailConstants.PLAN_UPDATED_SUBJECT.formatted(event.city());

		mailClient.send(recipient.get().getEmail(), subject, text);

		notificationService.create(event.eventId(), recipient.get(), NotificationType.PLAN_UPDATED);

		log.info("Sent plan status email. eventId={}, recipientId={}", event.eventId(),
				recipient.get().getId());
	}
}
