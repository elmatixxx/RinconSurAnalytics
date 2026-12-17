package cl.duocuc.rinconsur.usuarios.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Entrega el código por correo. Si no hay correo configurado lo escribe en la consola del servidor. */
@Component
public class NotificadorCodigo {

    private static final Logger log = LoggerFactory.getLogger(NotificadorCodigo.class);

    private final JavaMailSender mailSender;
    private final String remitente;

    public NotificadorCodigo(JavaMailSender mailSender, @Value("${spring.mail.username:}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    public void enviar(String email, String codigo) {
        if (remitente.isBlank()) {
            log.info("CODIGO DE RECUPERACION para {}: {}", email, codigo);
            return;
        }
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(email);
        mensaje.setSubject("Código de recuperación - Rincón Sur Analytics");
        mensaje.setText("Tu código es " + codigo + ". Vence en 15 minutos.\nSi no lo pediste, ignora este correo.");
        try {
            mailSender.send(mensaje);
        } catch (MailException e) {
            log.error("No se pudo enviar el correo de recuperación", e);
        }
    }
}
