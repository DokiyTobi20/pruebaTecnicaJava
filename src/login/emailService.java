package login;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class emailService {

    private static final String EMAIL_HOST = "smtp.gmail.com";
    private static final String EMAIL_PORT = "587";
    private static final String EMAIL_USER = "victortsunaferia@gmail.com";
    private static final String EMAIL_PASSWORD = "flem york noge yujs";
    
    public boolean sendPasswordResetEmail(String toEmail, String username, String verificationCode) {
        try {

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", EMAIL_HOST);
            props.put("mail.smtp.port", EMAIL_PORT);
            props.put("mail.smtp.ssl.trust", EMAIL_HOST);
            
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_USER, EMAIL_PASSWORD);
                }
            });
            
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_USER));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Recuperación de Contraseña - Sistema de Login");
            
            String htmlContent = createPasswordResetEmailContent(username, verificationCode);
            message.setContent(htmlContent, "text/html; charset=utf-8");
            
            Transport.send(message);
            
            System.out.println("Email de recuperación enviado exitosamente a: " + toEmail);
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al enviar email de recuperación: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean sendLoginConfirmationEmail(String toEmail, String username) {
        try {

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", EMAIL_HOST);
            props.put("mail.smtp.port", EMAIL_PORT);
            props.put("mail.smtp.ssl.trust", EMAIL_HOST);
            
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_USER, EMAIL_PASSWORD);
                }
            });
            
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_USER));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Confirmación de Login - Sistema de Login");
            
            String htmlContent = createLoginConfirmationEmailContent(username);
            message.setContent(htmlContent, "text/html; charset=utf-8");
            
            Transport.send(message);
            
            System.out.println("Email de confirmación enviado exitosamente a: " + toEmail);
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al enviar email de confirmación: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private String createPasswordResetEmailContent(String username, String verificationCode) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head>" +
               "<meta charset='UTF-8'>" +
               "<style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #2c3e50; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               ".button { display: inline-block; background-color: #3498db; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; margin: 10px 0; }" +
               ".footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
               "</style>" +
               "</head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>Recuperación de Contraseña</h1>" +
               "</div>" +
               "<div class='content'>" +
               "<h2>Hola " + username + ",</h2>" +
               "<p>Has solicitado recuperar tu contraseña. Usa el siguiente código de verificación:</p>" +
               "<div style='background-color: #f0f0f0; padding: 20px; text-align: center; margin: 20px 0; border-radius: 5px;'>" +
               "<h1 style='color: #2c3e50; font-size: 36px; margin: 0; letter-spacing: 5px;'>" + verificationCode + "</h1>" +
               "</div>" +
               "<p><strong>Este código expirará en 10 minutos por motivos de seguridad.</strong></p>" +
               "<p>Ingresa este código en la aplicación para continuar con el proceso de recuperación.</p>" +
               "<p>Si no solicitaste este cambio, puedes ignorar este email.</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>Sistema de Login - " + java.time.LocalDateTime.now().toString() + "</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
    
    private String createLoginConfirmationEmailContent(String username) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head>" +
               "<meta charset='UTF-8'>" +
               "<style>" +
               "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
               ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
               ".header { background-color: #27ae60; color: white; padding: 20px; text-align: center; }" +
               ".content { padding: 20px; background-color: #f9f9f9; }" +
               ".footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
               "</style>" +
               "</head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>Confirmación de Login</h1>" +
               "</div>" +
               "<div class='content'>" +
               "<h2>Hola " + username + ",</h2>" +
               "<p>Se ha detectado un inicio de sesión exitoso en tu cuenta.</p>" +
               "<p><strong>Detalles del acceso:</strong></p>" +
               "<ul>" +
               "<li>Usuario: " + username + "</li>" +
               "<li>Fecha y hora: " + java.time.LocalDateTime.now().toString() + "</li>" +
               "<li>Estado: Exitoso</li>" +
               "</ul>" +
               "<p>Si no fuiste tú quien inició sesión, por favor contacta al administrador del sistema.</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>Sistema de Login - " + java.time.LocalDateTime.now().toString() + "</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
}