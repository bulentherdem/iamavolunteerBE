package tr.edu.aybu.iamavolunteer.service;

import java.io.File;
import java.util.Date;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import tr.edu.aybu.iamavolunteer.config.Consts;

@Component
public class EpostaService implements IEpostaService {

	    @Autowired
	    private JavaMailSender emailSender;

	    @Override
	    public void sendSimpleMessage( String to, String subject, String text) {

	        SimpleMailMessage message = new SimpleMailMessage(); 
	        message.setFrom("noreply@baeldung.com");
	        message.setTo(to); 
	        message.setSubject(subject); 
	        message.setText(text);
	        emailSender.send(message);
	    }
	 
	    @Override
	    public void sendMessageWithAttachment( String to, String subject, String text, String pathToAttachment) {
	        // ...
	        
	        MimeMessage message = emailSender.createMimeMessage();
	         
	        MimeMessageHelper helper;
			try {
				helper = new MimeMessageHelper(message, true);
				
		        helper.setFrom("noreply@baeldung.com");
		        helper.setTo(to);
		        helper.setSubject(subject);
		        helper.setText(text);
		            
		        FileSystemResource file 
		          = new FileSystemResource(new File(pathToAttachment));
		        helper.addAttachment("Invoice", file);

		        emailSender.send(message);				
				
		        
			} catch (MessagingException e) {
				e.printStackTrace();
			}
	        
	    }	    
	    
	    @Override
	    public void sendHtmlEmail(String toAddress,
	            String subject, String message) throws AddressException,
	            MessagingException {
	 
	        // sets SMTP server properties
	        Properties properties = new Properties();
	        properties.put("mail.smtp.host", Consts.Eposta.host);
	        properties.put("mail.smtp.port", Consts.Eposta.port);
	        properties.put("mail.smtp.auth", "true");
	        properties.put("mail.smtp.starttls.enable", "true");
	 
	        // creates a new session with an authenticator
	        Authenticator auth = new Authenticator() {
	            public PasswordAuthentication getPasswordAuthentication() {
	                return new PasswordAuthentication(Consts.Eposta.userName, Consts.Eposta.password);
	            }
	        };
	 
	        Session session = Session.getInstance(properties, auth);
	 
	        // creates a new e-mail message
	        Message msg = new MimeMessage(session);
	 
	        msg.setFrom(new InternetAddress(Consts.Eposta.userName));
	        InternetAddress[] toAddresses = { new InternetAddress(toAddress) };
	        msg.setRecipients(Message.RecipientType.TO, toAddresses);
	        msg.setSubject(subject);
	        msg.setSentDate(new Date());
	        
	        // set plain text message
	        msg.setContent(message, "text/html; charset=utf-8");
	 
	        // sends the e-mail
	        Transport.send(msg);
	 
	    }

 
	    
}