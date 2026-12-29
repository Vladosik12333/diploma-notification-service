package by.vb.diplomanotificationservice.service;

import by.vb.diplomanotificationservice.entity.NotificationType;
import by.vb.diplomanotificationservice.entity.Recipient;

import java.util.UUID;

public interface NotificationService {
	boolean isSent(UUID eventId);

	void create(UUID eventId, Recipient recipient, NotificationType type);
}
