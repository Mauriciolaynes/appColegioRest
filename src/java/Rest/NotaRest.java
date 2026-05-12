package Rest;

import DAO.NotaDAO;
import DAO.UsuarioDAO;
import Model.Nota;
import Model.Usuario;
import Util.EmailService;
import java.util.List; 
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("notas")
public class NotaRest {
    NotaDAO dao = new NotaDAO();
    UsuarioDAO usuarioDao = new UsuarioDAO();

    @POST 
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String guardar(Nota n) {
        boolean guardado = dao.guardar(n);
        if (guardado) {
            enviarNotificacionNota(n, "Nueva nota registrada");
        }
        return guardado ? "{\"res\":\"Nota Guardada\"}" : "{\"res\":\"Error al guardar\"}";
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String editar(Nota n) {
        boolean editado = dao.editar(n);
        if (editado) {
            enviarNotificacionNota(n, "Nota actualizada");
        }
        return editado ? "{\"res\":\"Nota Actualizada\"}" : "{\"res\":\"Error al editar\"}";
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String eliminar(@PathParam("id") int id) {
        Nota nota = dao.buscar(id);
        boolean eliminado = dao.eliminar(id);
        if (eliminado && nota != null) {
            enviarNotificacionNota(nota, "Nota eliminada");
        }
        return eliminado ? "{\"res\":\"Eliminada\"}" : "{\"res\":\"Error\"}";
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Nota visualizar(@PathParam("id") int id) {
        return dao.buscar(id);
    }


    private void enviarNotificacionNota(Nota n, String accion) {
        Usuario apoderado = usuarioDao.buscarApoderadoPorAlumno(n.getId_alumno());
        if (apoderado == null || apoderado.getEmail() == null || apoderado.getEmail().isEmpty()) {
            return;
        }

        Usuario alumno = usuarioDao.buscarUsuarioPorId(n.getId_alumno());
        String nombreAlumno = alumno != null ? alumno.getNombre() : "el alumno";

        String asunto = "Notificación de " + accion.toLowerCase() + " de " + nombreAlumno;
        String cuerpo = "<html><body style='font-family:Arial,Helvetica,sans-serif;background:#f2f4f8;margin:0;padding:20px;'>"
                + "<div style='max-width:600px;margin:auto;background:#ffffff;border-radius:12px;box-shadow:0 8px 24px rgba(0,0,0,0.08);overflow:hidden;'>"
                + "<div style='background:#1a73e8;color:#ffffff;padding:24px;text-align:center;'>"
                + "<h1 style='margin:0;font-size:24px;'>Notificación de nota</h1>"
                + "<p style='margin:8px 0 0;font-size:14px;'>Colegio REST API</p>"
                + "</div>"
                + "<div style='padding:24px;color:#333333;'>"
                + "<p style='font-size:15px;margin:0 0 16px;'>Hola " + apoderado.getNombre() + ",</p>"
                + "<p style='font-size:14px;margin:0 0 16px;'>Se ha registrado la siguiente " + accion.toLowerCase() + " para <strong>" + nombreAlumno + "</strong>:</p>"
                + "<table style='width:100%;border-collapse:collapse;margin-bottom:20px;'>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Unidad</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + n.getUnidad() + "</td></tr>"
                + "<tr><td style='padding:10px;border:1px solid #e0e4ea;font-weight:600;'>Calificación</td><td style='padding:10px;border:1px solid #e0e4ea;'>" + n.getCalificacion() + "</td></tr>"
                + "</table>"
                + "<div style='text-align:center;margin-bottom:24px;'>"
                + "<img src='https://i.imgur.com/3X6z4Xv.png' alt='Nota' style='max-width:100%;height:auto;border-radius:10px;'/>"
                + "</div>"
                + "<p style='font-size:14px;color:#555;margin:0;'>Gracias por mantenerse informado. Si deseas, puedes revisar más detalles en el portal escolar.</p>"
                + "</div>"
                + "<div style='background:#f4f7fb;color:#55606e;padding:20px;text-align:center;font-size:13px;'>"
                + "Colegio REST API - Notificación automática"
                + "</div>"
                + "</div></body></html>";

        EmailService.enviar(apoderado.getEmail(), asunto, cuerpo);
    }
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Nota> listarTodas() {
        return dao.listarTodos();
    }
}