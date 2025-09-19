package com.ms.email.services;

import com.ms.email.enums.StatusEmail;
import com.ms.email.models.EmailModel;
import com.ms.email.repositories.EmailRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EmailService {

    final EmailRepository emailRepository;
    final JavaMailSender javaMailSender;
    public EmailService(EmailRepository emailRepository, JavaMailSender javaMailSender) {
        this.emailRepository = emailRepository;
        this.javaMailSender = javaMailSender;
    }

    

    @Value(value = "${spring.mail.username}")
    private String emailFrom;

    @Transactional
    public EmailModel sendEmail(EmailModel userEmail) {
        try{
            userEmail.setSendDateEmail(LocalDateTime.now());
            userEmail.setEmailFrom(emailFrom);

            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(userEmail.getEmailTo());
            mailMessage.setSubject(userEmail.getSubject());
            mailMessage.setText(userEmail.getText());
            mailMessage.setFrom(userEmail.getEmailFrom());
            javaMailSender.send(mailMessage);

            userEmail.setStatusEmail(StatusEmail.SENT);
        }catch (MailException ex){
            userEmail.setStatusEmail(StatusEmail.ERROR);
        }finally {
            return emailRepository.save(userEmail);
        }
    }
}
