package by.vb.diplomanotificationservice.dto.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.Set;

@Getter
@RequiredArgsConstructor
public enum GenerationStatus {
	PENDING("Pending"), GENERATING("Generating"), OPTIMIZING("Optimizing"), REVIEWING(
			"Reviewing"), DONE("Ready"), FAILED("Failed");

	private final String label;

	public static final Set<GenerationStatus> FINAL_STATUSES = Set.of(DONE, FAILED);

	public boolean isFinal() {
		return FINAL_STATUSES.contains(this);
	}
}
