package by.vb.diplomanotificationservice.listener;

import by.vb.diplomanotificationservice.client.mail.MailClient;
import by.vb.diplomanotificationservice.constant.EmailConstants;
import by.vb.diplomanotificationservice.constant.KafkaConstants;
import by.vb.diplomanotificationservice.dto.event.UserRegisteredEvent;
import by.vb.diplomanotificationservice.entity.NotificationType;
import by.vb.diplomanotificationservice.entity.Recipient;
import by.vb.diplomanotificationservice.service.NotificationService;
import by.vb.diplomanotificationservice.service.RecipientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventListener {
	private final NotificationService notificationService;
	private final RecipientService recipientService;
	private final MailClient mailClient;

	@KafkaListener(topics = KafkaConstants.USER_EVENTS_TOPIC)
	public void onUserRegistered(final UserRegisteredEvent event) {
		log.info("Received user registered event. eventId={}, userId={}", event.eventId(), event.userId());

		if (notificationService.isSent(event.eventId())) {
			log.info("Skipped duplicate event. eventId={}, userId={}", event.eventId(), event.userId());

			return;
		}

		final Recipient recipient = recipientService.getOrCreate(event.userId(), event.email());

		mailClient.send(recipient.getEmail(), EmailConstants.VERIFICATION_SUBJECT,
				EmailConstants.VERIFICATION_TEXT.formatted(event.verificationLink()));

		notificationService.create(event.eventId(), recipient, NotificationType.EMAIL_VERIFICATION);

		log.info("Sent email verification. eventId={}, recipientId={}", event.eventId(), recipient.getId());
	}
}
