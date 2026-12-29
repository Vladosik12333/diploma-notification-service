package by.vb.diplomanotificationservice.service;

import by.vb.diplomanotificationservice.entity.Recipient;

public interface RecipientService {
	Recipient getOrCreate(Long userId, String email);
}
