package Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
public class WhatsAppService {

    // Credenciales de tu cuenta Twilio
    public static final String ACCOUNT_SID = "AC10b759e813f06cba99594d39c8071b47";
    public static final String AUTH_TOKEN = "7adec4ad73b2958c596647d69d566c2b";
    public static final String TWILIO_WHATSAPP_NUMBER = "whatsapp:+14155238886"; // Este es el predeterminado de Twilio Sandbox

    public WhatsAppService() {
        // Inicializamos la librería de Twilio al arrancar el servicio
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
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
                    new PhoneNumber(TWILIO_WHATSAPP_NUMBER),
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
