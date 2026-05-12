package Rest;

import DAO.AsistenciaDAO;
import DAO.UsuarioDAO;
import Model.Asistencia;
import Model.Usuario;
import Util.EmailService;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.Date;
import java.util.List;

@Path("asistencias")
public class AsistenciaRest {
    AsistenciaDAO dao = new AsistenciaDAO();
    UsuarioDAO usuarioDao = new UsuarioDAO();

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registrar(Asistencia a) {
        if (!validarTipo(a.getTipo())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"res\":\"Tipo de asistencia inválido\"}")
                    .build();
        }

        if (!dao.guardar(a)) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"res\":\"Error al guardar la asistencia\"}")
                    .build();
        }

        boolean correoEnviado = enviarNotificacion(a);
        String mensaje = correoEnviado ? "Asistencia guardada y notificación enviada" : "Asistencia guardada, pero no se envió notificación";
        return Response.ok("{\"res\":\"" + mensaje + "\"}").build();
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response editar(Asistencia a) {
        if (!validarTipo(a.getTipo())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"res\":\"Tipo de asistencia inválido\"}")
                    .build();
        }

        if (!dao.editar(a)) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"res\":\"Error al actualizar la asistencia\"}")
                    .build();
        }

        boolean correoEnviado = enviarNotificacion(a);
        String mensaje = correoEnviado ? "Asistencia actualizada y notificación enviada" : "Asistencia actualizada, pero no se envió notificación";
        return Response.ok("{\"res\":\"" + mensaje + "\"}").build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Asistencia visualizar(@PathParam("id") int id) {
        return dao.buscar(id);
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String eliminar(@PathParam("id") int id) {
        return dao.eliminar(id) ? "{\"res\":\"Eliminada\"}" : "{\"res\":\"Error\"}";
    }

    @GET
    @Path("/clase/{idClase}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Asistencia> listarPorClase(@PathParam("idClase") int idClase) {
        return dao.listarPorClase(idClase);
    }

    private boolean validarTipo(String tipo) {
        return tipo != null && ("ASISTIO".equalsIgnoreCase(tipo)
                || "TARDE".equalsIgnoreCase(tipo)
                || "FALTO".equalsIgnoreCase(tipo));
    }

    private boolean enviarNotificacion(Asistencia a) {
        Usuario apoderado = usuarioDao.buscarApoderadoPorAlumno(a.getId_alumno());
        if (apoderado == null || apoderado.getEmail() == null || apoderado.getEmail().isEmpty()) {
            return false;
        }

        Usuario alumno = usuarioDao.buscarUsuarioPorId(a.getId_alumno());
        String nombreAlumno = alumno != null ? alumno.getNombre() : "el alumno";
        String estado = traducirTipo(a.getTipo());
        String observacion = a.getObservacion() != null ? a.getObservacion() : "Sin observación";

        String asunto = "Notificación de asistencia de " + nombreAlumno;
        String cuerpo = "<html><body style='font-family:Arial,Helvetica,sans-serif;background:#f2f4f8;margin:0;padding:20px;'>"
                + "<div style='max-width:600px;margin:auto;background:#ffffff;border-radius:12px;box-shadow:0 8px 24px rgba(0,0,0,0.08);overflow:hidden;'>"
                + "<div style='background:#1a73e8;color:#ffffff;padding:24px;text-align:center;'>"
                + "<h1 style='margin:0;font-size:24px;'>Notificación de asistencia</h1>"
                + "<p style='margin:8px 0 0;font-size:14px;'>Colegio REST API</p>"
                + "</div>"
                + "<div style='padding:24px;color:#333333;'>"
                + "<p style='font-size:15px;margin:0 0 16px;'>Hola " + apoderado.getNombre() + ",</p>"
                + "<p style='font-size:14px;margin:0 0 16px;'>Se ha registrado el siguiente estado de asistencia para <strong>" + nombreAlumno + "</strong>:</p>"
                + "<table style='width:100%;border-collapse:collapse;margin-bottom:20px;'>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Fecha</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + a.getFecha() + "</td></tr>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Estado</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + estado + "</td></tr>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Observación</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + observacion + "</td></tr>"
                + "</table>"
                + "<div style='text-align:center;margin-bottom:24px;'>"
                + "<img src='https://i.imgur.com/3X6z4Xv.png' alt='Asistencia' style='max-width:100%;height:auto;border-radius:10px;'/>"
                + "</div>"
                + "<p style='font-size:14px;color:#555;margin:0;'>Gracias por mantenerse informado. Si deseas, puedes revisar más detalles en el portal escolar.</p>"
                + "</div>"
                + "<div style='background:#f4f7fb;color:#55606e;padding:20px;text-align:center;font-size:13px;'>"
                + "Colegio REST API - Notificación automática"
                + "</div>"
                + "</div></body></html>";

        return EmailService.enviar(apoderado.getEmail(), asunto, cuerpo);
    }

    private String traducirTipo(String tipo) {
        if (tipo == null) {
            return "desconocido";
        }
        switch (tipo.toUpperCase()) {
            case "ASISTIO":
                return "asistió";
            case "TARDE":
                return "llegó tarde";
            case "FALTO":
                return "faltó";
            default:
                return "desconocido";
        }
    }
}
