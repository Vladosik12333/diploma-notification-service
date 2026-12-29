package by.vb.diplomanotificationservice.dto.event;

import java.util.UUID;

public record UserRegisteredEvent(
		UUID eventId,
		Long userId,
		String email,
		String verificationLink
) {
}
