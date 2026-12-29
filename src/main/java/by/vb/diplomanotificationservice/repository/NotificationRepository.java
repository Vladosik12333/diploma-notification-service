package by.vb.diplomanotificationservice.repository;

import by.vb.diplomanotificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
	boolean existsByEventId(UUID eventId);
}
