package by.vb.diplomanotificationservice.dto.event;

import java.time.LocalDate;
import java.util.UUID;

public record PlanStatusEvent(
		UUID eventId,
		Long planId,
		Long userId,
		Long tripId,
		GenerationStatus status,
		String city,
		String country,
		LocalDate startDate,
		LocalDate endDate
) {
}
