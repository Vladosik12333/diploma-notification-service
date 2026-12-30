package by.vb.diplomanotificationservice.service;

import by.vb.diplomanotificationservice.entity.Recipient;

import java.util.Optional;

public interface RecipientService {
	Recipient getOrCreate(Long userId, String email);

	Optional<Recipient> find(Long userId);
}
