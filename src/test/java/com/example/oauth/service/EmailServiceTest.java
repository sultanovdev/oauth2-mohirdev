package com.example.oauth.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    void sendLoginNotificationBuildsAndSendsExpectedMessage() {
        emailService.sendLoginNotification("user@gmail.com", "Ali Valiyev");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage message = messageCaptor.getValue();
        assertThat(message.getTo()).containsExactly("user@gmail.com");
        assertThat(message.getSubject()).isEqualTo("Tizimga kirish xabarnomasi");
        assertThat(message.getText()).isEqualTo("Ushbu akkount Ali Valiyev tizimdan avtorizatsiyadan o'tdi");
    }

    @Test
    void sendLoginNotificationSkipsBlankEmail() {
        emailService.sendLoginNotification(" ", "Ali Valiyev");

        verifyNoInteractions(mailSender);
    }

    @Test
    void sendLoginNotificationSkipsNullUserName() {
        emailService.sendLoginNotification("user@gmail.com", null);

        verifyNoInteractions(mailSender);
    }

    @Test
    void sendLoginNotificationSwallowsMailSenderFailure() {
        doThrow(new MailSendException("SMTP unavailable")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendLoginNotification("user@gmail.com", "Ali Valiyev");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
