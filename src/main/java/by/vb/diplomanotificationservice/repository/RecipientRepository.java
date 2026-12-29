package by.vb.diplomanotificationservice.repository;

import by.vb.diplomanotificationservice.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
	Optional<Recipient> findByUserId(Long userId);
}
