package Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
public class WhatsAppService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.whatsapp-number}")
    private String twilioWhatsappNumber;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
    }

    /**
     * Envía un mensaje de WhatsApp al número indicado usando Twilio.
     *
     * @param telefonoDestino  Número con código de país (ej: 51999888777)
     * @param mensaje          Texto del mensaje a enviar
     * @return true si el mensaje fue enviado correctamente
     */
    public boolean enviar(String telefonoDestino, String mensaje) {
        if (telefonoDestino == null || telefonoDestino.isBlank() || mensaje == null || mensaje.isBlank()) {
            return false;
        }

        try {
            // Twilio requiere el formato "whatsapp:+51999888777"
            String toFormateado = "whatsapp:+" + telefonoDestino;

            Message message = Message.creator(
                    new PhoneNumber(toFormateado),
                    new PhoneNumber(twilioWhatsappNumber),
                    mensaje
            ).create();

            System.out.println("[WhatsAppService] Mensaje enviado SID: " + message.getSid());
            return true;

        } catch (Exception e) {
            System.err.println("[WhatsAppService] Error enviando WhatsApp con Twilio: " + e.getMessage());
            return false;
        }
    }

    /**
     * Construye el mensaje de notificación según el tipo de asistencia.
     */
    public String construirMensaje(String nombreAlumno, String tipo, String fecha) {
        String emoji;
        String estado;
        switch (tipo.toUpperCase()) {
            case "ASISTIO":
                emoji = "✅";
                estado = "asistió con normalidad";
                break;
            case "TARDE":
                emoji = "⏰";
                estado = "llegó tarde";
                break;
            case "FALTO":
                emoji = "❌";
                estado = "faltó a clases";
                break;
            default:
                emoji = "📋";
                estado = tipo;
        }
        return String.format(
            "🏫 *Notificación Escolar*\n\n" +
            "%s *%s* %s el día %s.\n\n" +
            "_Este mensaje fue enviado automáticamente._",
            emoji, nombreAlumno, estado, fecha
        );
    }
}
