package by.vb.diplomanotificationservice.client.mail.impl;

import by.vb.diplomanotificationservice.client.mail.MailClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MailClientImpl implements MailClient {
	private final JavaMailSender mailSender;

	@Value("${notification.mail-from}")
	private String mailFrom;

	@Override
	public void send(final String to, final String subject, final String text) {
		final SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom(mailFrom);
		message.setTo(to);
		message.setSubject(subject);
		message.setText(text);

		mailSender.send(message);
	}
}
