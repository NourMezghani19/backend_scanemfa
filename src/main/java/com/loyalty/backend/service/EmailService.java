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
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;
    @Value("${app.partenaire.login-url}")
    private String partenaireLoginUrl;

    @Async
    public void envoyerIdentifiantsPartenaire(String destinataire, String nomEtablissement, String motDePasseClair) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress, "SCANEMFA");
            helper.setTo(destinataire);
            helper.setSubject("Bienvenue sur SCANEMFA — vos identifiants d'accès");
            helper.setText(buildHtmlBodyIdentifiants(nomEtablissement, destinataire, motDePasseClair), true);
            mailSender.send(message);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Échec de l'envoi de l'email au partenaire : " + destinataire, e);
        }
    }

    @Async
    public void envoyerConfirmationChangementMotDePasse(String destinataire, String nomEtablissement) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress, "SCANEMFA");
            helper.setTo(destinataire);
            helper.setSubject("SCANEMFA — Confirmation de modification de votre mot de passe");
            helper.setText(buildHtmlBodyChangementMotDePasse(nomEtablissement), true);
            mailSender.send(message);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Échec de l'envoi de la confirmation par email à : " + destinataire, e);
        }
    }

    private String buildHtmlBodyIdentifiants(String nom, String email, String motDePasse) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 480px; margin: auto;">
              <div style="background-color:#0F1E3D; padding:24px; border-radius:12px 12px 0 0;">
                <h2 style="color:#ffffff; margin:0;">SCAN<span style="color:#2FBF8F;">EMFA</span></h2>
              </div>
              <div style="border:1px solid #eef1f5; border-top:none; padding:24px; border-radius:0 0 12px 12px;">
                <p>Bonjour <strong>%s</strong>,</p>
                <p>Votre compte partenaire a été créé avec succès sur la plateforme SCANEMFA. Voici vos identifiants de connexion :</p>
                <table style="width:100%%; margin:16px 0; font-size:14px;">
                  <tr><td style="color:#64748b; padding:4px 0;">Identifiant&nbsp;:</td><td><strong>%s</strong></td></tr>
                  <tr><td style="color:#64748b; padding:4px 0;">Mot de passe&nbsp;:</td><td><strong>%s</strong></td></tr>
                </table>

                <div style="text-align:center; margin:24px 0;">
                  <a href="%s"
                     style="background-color:#2FBF8F; color:#ffffff; text-decoration:none;
                            padding:12px 28px; border-radius:8px; font-weight:bold; font-size:14px;
                            display:inline-block;">
                    Se connecter à mon espace partenaire
                  </a>
                </div>

                <p style="color:#64748b; font-size:13px; background-color:#f8fafc; padding:12px 14px; border-radius:8px;">
                  Ce mot de passe a été généré automatiquement et n'est pas facile à retenir.
                  Si vous souhaitez le modifier, vous pouvez le faire à tout moment depuis votre profil,
                  une fois connecté.
                </p>

                <p style="color:#94a3b8; font-size:12px; margin-top:20px;">
                  Cet email a été généré automatiquement, merci de ne pas y répondre.
                </p>
              </div>
            </div>
            """.formatted(nom, email, motDePasse, partenaireLoginUrl);
    }

    private String buildHtmlBodyChangementMotDePasse(String nom) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 480px; margin: auto;">
              <div style="background-color:#0F1E3D; padding:24px; border-radius:12px 12px 0 0;">
                <h2 style="color:#ffffff; margin:0;">SCAN<span style="color:#2FBF8F;">EMFA</span></h2>
              </div>
              <div style="border:1px solid #eef1f5; border-top:none; padding:24px; border-radius:0 0 12px 12px;">
                <p>Bonjour <strong>%s</strong>,</p>
                <p>Nous vous confirmons que le mot de passe de votre compte partenaire SCANEMFA a été modifié avec succès.</p>

                <p style="color:#64748b; font-size:13px; background-color:#fff5f5; border:1px solid #fed7d7; color:#c53030; padding:12px 14px; border-radius:8px; margin:20px 0;">
                  Si vous n'êtes pas à l'origine de cette modification, veuillez contacter immédiatement l'administrateur de la plateforme pour sécuriser votre compte.
                </p>

                <p style="color:#94a3b8; font-size:12px; margin-top:20px;">
                  Cet email a été généré automatiquement, merci de ne pas y répondre.
                </p>
              </div>
            </div>
            """.formatted(nom);
    }
}