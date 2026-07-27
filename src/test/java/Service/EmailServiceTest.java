package Service;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mail.javamail.JavaMailSender;
import javax.mail.internet.MimeMessage;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.util.ReflectionTestUtils;

public class EmailServiceTest {

    @Test
    public void enviar_debeRetornarTrue_siEnvioExitoso() {

        JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
        MimeMessage mime = Mockito.mock(MimeMessage.class);
        Mockito.when(mailSender.createMimeMessage()).thenReturn(mime);
        Mockito.doNothing().when(mailSender).send(Mockito.eq(mime));


        EmailService service = new EmailService();
        ReflectionTestUtils.setField(service, "mailSender", mailSender);

        boolean resultado = service.enviar("test@local", "Asunto", "<p>cuerpo</p>");
        assertTrue(resultado, "El envío debe retornar true cuando JavaMailSender funciona");
    }

    @Test
    public void enviar_debeRetornarFalse_siMailSenderLanzaExcepcion() {
        JavaMailSender mailSender = Mockito.mock(JavaMailSender.class);
        Mockito.when(mailSender.createMimeMessage()).thenThrow(new RuntimeException("SMTP down"));

        EmailService service = new EmailService();
        ReflectionTestUtils.setField(service, "mailSender", mailSender);

        boolean resultado = service.enviar("test@local", "Asunto", "cuerpo");
        assertFalse(resultado, "El envío debe retornar false cuando ocurre una excepción");
    }
}
