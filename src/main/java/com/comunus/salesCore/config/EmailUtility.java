package com.comunus.salesCore.config;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class EmailUtility {
	
	private static String mailUserName;
	
	@Autowired
	JdbcTemplate jdbcTemplate;

	
	
	public JavaMailSenderImpl mailProperities(String domainName) throws Exception {	
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		Properties prop = mailSender.getJavaMailProperties();
		try {
			List<Map<String, Object>> data = jdbcTemplate.queryForList("SELECT * FROM sales_mast_company WHERE COMPANY_DOMAIN = ?", domainName);	
			if(data!=null) {
				data.stream().forEach(ob->{
					mailSender.setUsername(Optional.ofNullable(ob.get("MAILID")).map(Object::toString).orElse(null));
					mailSender.setPassword(Optional.ofNullable(ob.get("MAILPASSWORD")).map(Object::toString).orElse(null));
					mailSender.setHost(Optional.ofNullable(ob.get("HOST")).map(Object::toString).orElse(null));
				//	mailSender.setProtocol(Optional.ofNullable(ob.get("protocol")).map(Object::toString).orElse(null));
				//	mailSender.setPort(Optional.ofNullable(ob.get("port")).map(Object::toString).map(Integer::valueOf).orElse(null));
					
					prop.put("mail.smtp.auth", "true");
					prop.put("mail.smtp.socketFactory.port", "465");
					prop.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
					prop.put("mail.smtp.starttls.enable", "false"); 
				});
				mailUserName=mailSender.getUsername();
			}
		}catch(EmptyResultDataAccessException e) {
			log.error(e.getMessage());
			throw new Exception("No URLS mapped in master_url table.");
		} 
		catch (Exception e) {
			e.printStackTrace();
			log.error(e.getMessage());
		}
		return mailSender;
	}	
	
	public void sendEmail(String to, String subject, String text, String domainName) {
		try {
			JavaMailSender mailSender = mailProperities(domainName);

			SimpleMailMessage message = new SimpleMailMessage();
			message.setTo(to);
			message.setSubject(subject);
			message.setText(text);
			message.setFrom(mailUserName);

			// Send the email
			mailSender.send(message);
			System.out.println("Email sent successfully to " + to);
		} catch (Exception e) {
			// Handle errors gracefully
			e.printStackTrace();
			System.out.println("Failed to send email to " + to);
		}
	}


}