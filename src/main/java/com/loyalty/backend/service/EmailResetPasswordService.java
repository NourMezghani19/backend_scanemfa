package com.loyalty.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailResetPasswordService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    @Async
    public void envoyerCodeReinitialisation(String destinataire, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress, "SCANEMFA");
            helper.setTo(destinataire);
            helper.setSubject("Réinitialisation de votre mot de passe — SCANEMFA");
            helper.setText(buildHtmlBody(code), true);
            mailSender.send(message);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Échec de l'envoi du code de réinitialisation à : " + destinataire, e);
        }
    }

    private String buildHtmlBody(String code) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 480px; margin: auto;">
              <div style="background-color:#0F1E3D; padding:24px; border-radius:12px 12px 0 0;">
                <h2 style="color:#ffffff; margin:0;">SCAN<span style="color:#2FBF8F;">EMFA</span></h2>
              </div>
              <div style="border:1px solid #eef1f5; border-top:none; padding:24px; border-radius:0 0 12px 12px;">
                <p>Bonjour,</p>
                <p>Vous avez demandé la réinitialisation de votre mot de passe. Voici votre code de vérification :</p>

                <div style="text-align:center; margin:24px 0;">
                  <span style="display:inline-block; background-color:#f8fafc; color:#0F1E3D;
                               font-size:32px; font-weight:bold; letter-spacing:8px;
                               padding:16px 24px; border-radius:8px; border:1px solid #eef1f5;">
                    %s
                  </span>
                </div>

                <p style="color:#64748b; font-size:14px;">
                  Ce code est valable pendant <strong>3 minutes</strong>. Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.
                </p>
              </div>
            </div>
            """.formatted(code);
    }
}