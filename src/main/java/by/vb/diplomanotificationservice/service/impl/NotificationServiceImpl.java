package by.vb.diplomanotificationservice.service.impl;

import by.vb.diplomanotificationservice.entity.Notification;
import by.vb.diplomanotificationservice.entity.NotificationType;
import by.vb.diplomanotificationservice.entity.Recipient;
import by.vb.diplomanotificationservice.repository.NotificationRepository;
import by.vb.diplomanotificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {
	private final NotificationRepository notificationRepository;

	@Override
	public boolean isSent(final UUID eventId) {
		return notificationRepository.existsByEventId(eventId);
	}

	@Override
	@Transactional
	public void create(final UUID eventId, final Recipient recipient, final NotificationType type) {
		final Notification notification = new Notification();

		notification.setEventId(eventId);
		notification.setRecipient(recipient);
		notification.setType(type);

		final Notification savedNotification = notificationRepository.save(notification);

		log.info("Created notification. notificationId={}, eventId={}, type={}", savedNotification.getId(), eventId,
				type);
	}
}
