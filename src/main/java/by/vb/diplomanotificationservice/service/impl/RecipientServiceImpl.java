package by.vb.diplomanotificationservice.service.impl;

import by.vb.diplomanotificationservice.entity.Recipient;
import by.vb.diplomanotificationservice.repository.RecipientRepository;
import by.vb.diplomanotificationservice.service.RecipientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RecipientServiceImpl implements RecipientService {
	private final RecipientRepository recipientRepository;

	@Override
	@Transactional
	public Recipient getOrCreate(final Long userId, final String email) {
		final Optional<Recipient> recipient = recipientRepository.findByUserId(userId);

		if (recipient.isPresent()) {
			return recipient.get();
		} else {
			final Recipient newRecipient = new Recipient();

			newRecipient.setUserId(userId);
			newRecipient.setEmail(email);

			final Recipient savedRecipient = recipientRepository.save(newRecipient);

			log.info("Created recipient. recipientId={}, userId={}", savedRecipient.getId(),
					userId);

			return savedRecipient;
		}
	}

	@Override
	public Optional<Recipient> find(final Long userId) {
		return recipientRepository.findByUserId(userId);
	}
}
