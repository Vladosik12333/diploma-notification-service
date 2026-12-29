package by.vb.diplomanotificationservice.client.mail;

public interface MailClient {
	void send(String to, String subject, String text);
}
