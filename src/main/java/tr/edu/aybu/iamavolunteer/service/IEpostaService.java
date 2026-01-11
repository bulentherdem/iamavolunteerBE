package tr.edu.aybu.iamavolunteer.service;

import javax.mail.MessagingException;
import javax.mail.internet.AddressException;

public interface IEpostaService {

	void sendSimpleMessage( String to, String subject, String text);

	void sendMessageWithAttachment(String to, String subject, String text, String pathToAttachment);

	void sendHtmlEmail(String toAddress, String subject, String message) throws AddressException, MessagingException;

	
}
