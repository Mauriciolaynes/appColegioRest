package Service;

import DAO.AsistenciaDAO;
import DAO.UsuarioDAO;
import Model.Asistencia;
import Model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AsistenciaService {

    private final AsistenciaDAO asistenciaDao = new AsistenciaDAO();
    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    @Autowired
    private EmailService emailService;

    @Autowired
    private WhatsAppService whatsAppService;

    // -------------------------------------------------------
    // Clase interna para retornar estado + mensaje al Controller
    // -------------------------------------------------------
    public static class RegistroResponse {
        private final String mensaje;
        private final HttpStatus status;

        public RegistroResponse(String mensaje, HttpStatus status) {
            this.mensaje = mensaje;
            this.status = status;
        }

        public String getMensaje() { return mensaje; }
        public HttpStatus getStatus() { return status; }
    }

    // -------------------------------------------------------
    // Registrar nueva asistencia
    // -------------------------------------------------------
    public RegistroResponse registrar(Asistencia a) {
        if (!validarTipo(a.getTipo())) {
            return new RegistroResponse("Tipo de asistencia inválido. Use: ASISTIO, TARDE o FALTO", HttpStatus.BAD_REQUEST);
        }
        // Verificar duplicado antes de insertar
        if (asistenciaDao.existeAsistencia(a.getId_clase(), a.getId_alumno(), a.getFecha())) {
            return new RegistroResponse(
                "Ya existe una asistencia registrada para este alumno en esa clase y fecha",
                HttpStatus.CONFLICT   // HTTP 409
            );
        }
        try {
            boolean guardado = asistenciaDao.guardar(a);
            if (!guardado) {
                return new RegistroResponse("Error al guardar la asistencia", HttpStatus.INTERNAL_SERVER_ERROR);
            }
            boolean correoEnviado = enviarNotificacion(a);
            String mensaje = correoEnviado
                    ? "Asistencia guardada y notificación enviada"
                    : "Asistencia guardada, pero no se envió notificación";
            return new RegistroResponse(mensaje, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new RegistroResponse("Error al guardar la asistencia", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // -------------------------------------------------------
    // Editar asistencia existente
    // -------------------------------------------------------
    public RegistroResponse editar(int id, Asistencia a) {
        if (asistenciaDao.buscar(id) == null) {
            return new RegistroResponse("Asistencia no encontrada", HttpStatus.NOT_FOUND);
        }
        if (!validarTipo(a.getTipo())) {
            return new RegistroResponse("Tipo de asistencia inválido", HttpStatus.BAD_REQUEST);
        }
        a.setId_asistencia(id);
        try {
            boolean actualizado = asistenciaDao.editar(a);
            if (!actualizado) {
                return new RegistroResponse("Error al actualizar la asistencia", HttpStatus.INTERNAL_SERVER_ERROR);
            }
            boolean correoEnviado = enviarNotificacion(a);
            String mensaje = correoEnviado
                    ? "Asistencia actualizada y notificación enviada"
                    : "Asistencia actualizada, pero no se envió notificación";
            return new RegistroResponse(mensaje, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new RegistroResponse("Error al actualizar la asistencia", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // -------------------------------------------------------
    // Buscar por id
    // -------------------------------------------------------
    public Optional<Asistencia> buscar(int id) {
        return Optional.ofNullable(asistenciaDao.buscar(id));
    }

    // -------------------------------------------------------
    // Eliminar
    // -------------------------------------------------------
    public boolean eliminar(int id) {
        return asistenciaDao.eliminar(id);
    }

    // -------------------------------------------------------
    // Listar por clase
    // -------------------------------------------------------
    public List<Asistencia> listarPorClase(int idClase) {
        return asistenciaDao.listarPorClase(idClase);
    }

    // -------------------------------------------------------
    // Helpers privados
    // -------------------------------------------------------
    private boolean validarTipo(String tipo) {
        return tipo != null && ("ASISTIO".equalsIgnoreCase(tipo)
                || "TARDE".equalsIgnoreCase(tipo)
                || "FALTO".equalsIgnoreCase(tipo));
    }

    private boolean enviarNotificacion(Asistencia a) {
        Usuario apoderado = usuarioDao.buscarApoderadoPorAlumno(a.getId_alumno());
        if (apoderado == null) return false;

        Usuario alumno = usuarioDao.buscarUsuarioPorId(a.getId_alumno());
        String nombreAlumno = alumno != null ? alumno.getNombre() : "el alumno";
        String fecha = a.getFecha() != null ? a.getFecha().toString() : "fecha desconocida";

        boolean notificado = false;

        // 1. Notificación por correo
        if (apoderado.getEmail() != null && !apoderado.getEmail().isEmpty()) {
            String asunto = "Notificación de asistencia de " + nombreAlumno;
            String cuerpo = "<html><body>"
                    + "<p>Se registró la asistencia para <strong>" + nombreAlumno
                    + "</strong> con estado: <strong>" + a.getTipo() + "</strong></p>"
                    + "</body></html>";
            notificado = emailService.enviar(apoderado.getEmail(), asunto, cuerpo);
        }

        // 2. Notificación por WhatsApp (Twilio)
        if (apoderado.getTelefono_whatsapp() != null && !apoderado.getTelefono_whatsapp().isEmpty()) {
            String mensaje = whatsAppService.construirMensaje(nombreAlumno, a.getTipo(), fecha);
            boolean wpEnviado = whatsAppService.enviar(
                    apoderado.getTelefono_whatsapp(),
                    mensaje
            );
            notificado = notificado || wpEnviado;
        }

        return notificado;
    }
}
