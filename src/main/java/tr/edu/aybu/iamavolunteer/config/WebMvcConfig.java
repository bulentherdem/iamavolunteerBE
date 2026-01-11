package tr.edu.aybu.iamavolunteer.config;


import java.util.Properties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tr.edu.aybu.iamavolunteer.model.Kullanici;
import tr.edu.aybu.iamavolunteer.model.KullaniciBrans;
import tr.edu.aybu.iamavolunteer.util.Utils;

@Configuration
@EnableWebMvc
public class WebMvcConfig implements WebMvcConfigurer {
	
	
	@Bean("utils")
	public Utils utils() {
	    Utils util = new Utils();
	    return util;
	}

/*	
	@Bean("messageSource")
	public MessageSource messageSource() {
	    ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
	    messageSource.setBasenames("/languages/messages");
	    messageSource.setDefaultEncoding("UTF-8");
	    return messageSource;
	}

	
	@Bean(name = "localeResolver")
	public SessionLocaleResolver getSessionLocaleResolver(){
	    SessionLocaleResolver resolver = new SessionLocaleResolver();
	    resolver.setDefaultLocale(Locale.ENGLISH); //TODO: orjinali : Locale.US hata olursa kontrol et
	
	    return resolver;
	}
	
	@Bean(name = "localeChangeInterceptor")
	public LocaleChangeInterceptor getLocaleChangeInterceptor(){
	    LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
	    interceptor.setParamName("lang");
	
	    return interceptor;
	}
	
	
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
	    registry.addInterceptor(getLocaleChangeInterceptor());
	}	
*/	
	
	@Bean("kullaniciToJSON")
	public Kullanici kullanici() {
		Kullanici kullanici = new Kullanici();
	    return kullanici;
	}

	
	@Bean
	public JavaMailSender getJavaMailSender() {
	    JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
	    mailSender.setHost("smtp.gmail.com");
	    mailSender.setPort(587);
	    
	    mailSender.setUsername("dylhp01@gmail.com");
	    mailSender.setPassword("qnwvbkxzrbmwugln");
	    
	    Properties props = mailSender.getJavaMailProperties();
	    props.put("mail.transport.protocol", "smtp");
	    props.put("mail.smtp.auth", "true");
	    props.put("mail.smtp.starttls.enable", "true");
	    props.put("mail.debug", "true");
	    
	    return mailSender;
	}
	
	
	
	@Bean
	public SimpleMailMessage templateSimpleMessage() {
	    SimpleMailMessage message = new SimpleMailMessage();
	    message.setText(
	      "This is the test email template for your email:\n%s\n");
	    return message;
	}	
	
	@Bean
	public EpostaSablon epostaSablon() {
	    return new EpostaSablon();
	}	
	
	@Bean
	public KullaniciBrans kullaniciBrans() {
	    return new KullaniciBrans();
	}	
	
	
	
	
}

