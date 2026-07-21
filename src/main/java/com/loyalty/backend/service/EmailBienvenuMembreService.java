package com.loyalty.backend.service;

import com.loyalty.backend.model.Utilisateur;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EmailBienvenuMembreService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Async
    public void envoyerBienvenueMembre(Utilisateur utilisateur) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress, "SCANEMFA");
            helper.setTo(utilisateur.getEmail());
            helper.setSubject("Bienvenue sur SCANEMFA !");
            helper.setText(buildHtmlBody(
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getDateInscription()
            ), true);
            mailSender.send(message);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Échec de l'envoi de l'email de bienvenue à : " + utilisateur.getEmail(), e);
        }
    }

    private String buildHtmlBody(String nom, String prenom, java.time.LocalDateTime dateInscription) {
        String dateFormatee = dateInscription != null ? dateInscription.format(DATE_FORMATTER) : "";

        return """
            <div style="font-family: Arial, sans-serif; max-width: 480px; margin: auto;">
              <div style="background-color:#0F1E3D; padding:24px; border-radius:12px 12px 0 0;">
                <h2 style="color:#ffffff; margin:0;">SCAN<span style="color:#2FBF8F;">EMFA</span></h2>
              </div>
              <div style="border:1px solid #eef1f5; border-top:none; padding:24px; border-radius:0 0 12px 12px;">
                <p>Bonjour <strong>%s %s</strong>,</p>
                <p>Bienvenue sur SCANEMFA ! Votre compte a été créé avec succès.</p>
                <p>Vous pouvez dès maintenant ouvrir l'application et profiter de tous nos avantages fidélité.</p>

                <table style="width:100%%; margin:16px 0; font-size:14px;">
                  <tr><td style="color:#64748b; padding:4px 0;">Date de création&nbsp;:</td><td><strong>%s</strong></td></tr>
                </table>
              </div>
            </div>
            """.formatted(prenom, nom, dateFormatee);
    }
}