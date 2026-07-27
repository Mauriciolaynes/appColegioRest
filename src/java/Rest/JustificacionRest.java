package Rest;

import DAO.JustificacionDAO;
import DAO.AsistenciaDAO;
import DAO.UsuarioDAO;
import Model.Justificacion;
import Model.Asistencia;
import Model.Usuario;
import Service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Collections;

@RestController
@RequestMapping("/api/justificaciones")
public class JustificacionRest {

    JustificacionDAO dao = new JustificacionDAO();
    AsistenciaDAO asistenciaDao = new AsistenciaDAO();
    UsuarioDAO usuarioDao = new UsuarioDAO();

    @Autowired
    private EmailService emailService;

    @PutMapping
    public ResponseEntity<?> responder(@RequestBody Justificacion j) {
        // 1. Procesamos el cambio de estado en la base de datos
        boolean procesado = dao.procesar(j);

        if (procesado) {
            // 2. BUSCAMOS LA JUSTIFICACIÓN COMPLETA DESDE LA BD
            // Esto es crucial para recuperar el id_asistencia y el motivo real
            Justificacion completa = dao.buscarPorId(j.getId_justificacion());

            if (completa != null) {
                // Seteamos el estado y la respuesta actuales para el correo
                completa.setEstado(j.getEstado());
                completa.setRespuesta_profesor(j.getRespuesta_profesor());

                // 3. Identificamos la acción para el asunto del correo
                String accion = "APROBADA".equalsIgnoreCase(j.getEstado()) ? "Justificación aprobada" : "Justificación rechazada";

                // 4. Enviamos la notificación con el objeto completo
                enviarNotificacionJustificacion(completa, accion);
            }
        }
        return procesado ? ResponseEntity.ok(Collections.singletonMap("res", "Estado actualizado correctamente")) : ResponseEntity.status(500).body(Collections.singletonMap("res", "Error al procesar la justificación"));
    }

    @PostMapping
    public ResponseEntity<?> solicitar(@RequestBody Justificacion j) {
        boolean enviado = dao.guardar(j);
        if (enviado) {
            enviarNotificacionJustificacion(j, "Nueva justificación enviada");
        }
        return enviado ? ResponseEntity.ok(Collections.singletonMap("res", "Justificación enviada")) : ResponseEntity.status(500).body(Collections.singletonMap("res", "Error al enviar"));
    }

    @GetMapping
    public List<Justificacion> listar() {
        return dao.listarTodas();
    }

    private void enviarNotificacionJustificacion(Justificacion j, String accion) {
        Asistencia asistencia = asistenciaDao.buscar(j.getId_asistencia());
        if (asistencia == null) {
            return;
        }

        Usuario apoderado = usuarioDao.buscarApoderadoPorAlumno(asistencia.getId_alumno());
        if (apoderado == null || apoderado.getEmail() == null || apoderado.getEmail().isEmpty()) {
            return;
        }

        Usuario alumno = usuarioDao.buscarUsuarioPorId(asistencia.getId_alumno());
        String nombreAlumno = alumno != null ? alumno.getNombre() : "el alumno";

        String asunto = "Notificación de " + accion.toLowerCase() + " de " + nombreAlumno;
        String cuerpo = "<html><body style='font-family:Arial,Helvetica,sans-serif;background:#f2f4f8;margin:0;padding:20px;'>"
                + "<div style='max-width:600px;margin:auto;background:#ffffff;border-radius:12px;box-shadow:0 8px 24px rgba(0,0,0,0.08);overflow:hidden;'>"
                + "<div style='background:#1a73e8;color:#ffffff;padding:24px;text-align:center;'>"
                + "<h1 style='margin:0;font-size:24px;'>Notificación de justificación</h1>"
                + "<p style='margin:8px 0 0;font-size:14px;'>Colegio REST API</p>"
                + "</div>"
                + "<div style='padding:24px;color:#333333;'>"
                + "<p style='font-size:15px;margin:0 0 16px;'>Hola " + apoderado.getNombre() + ",</p>"
                + "<p style='font-size:14px;margin:0 0 16px;'>Se ha registrado la siguiente " + accion.toLowerCase() + " para <strong>" + nombreAlumno + "</strong>:</p>"
                + "<table style='width:100%;border-collapse:collapse;margin-bottom:20px;'>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Fecha de asistencia</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + asistencia.getFecha() + "</td></tr>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Motivo</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + j.getMotivo() + "</td></tr>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Estado</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + j.getEstado() + "</td></tr>"
                + (j.getRespuesta_profesor() != null ? "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Respuesta del profesor</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + j.getRespuesta_profesor() + "</td></tr>" : "")
                + "</table>"
                + "<div style='text-align:center;margin-bottom:24px;'>"
                + "<img src='https://i.imgur.com/3X6z4Xv.png' alt='Justificación' style='max-width:100%;height:auto;border-radius:10px;'/>"
                + "</div>"
                + "<p style='font-size:14px;color:#555;margin:0;'>Gracias por mantenerse informado. Si deseas, puedes revisar más detalles en el portal escolar.</p>"
                + "</div>"
                + "<div style='background:#f4f7fb;color:#55606e;padding:20px;text-align:center;font-size:13px;'>"
                + "Colegio REST API - Notificación automática"
                + "</div>"
                + "</div></body></html>";

        emailService.enviar(apoderado.getEmail(), asunto, cuerpo);
    }
}
