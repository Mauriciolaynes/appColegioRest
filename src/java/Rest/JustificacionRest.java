package Rest;

import DAO.JustificacionDAO;
import Model.Justificacion;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("justificaciones")
public class JustificacionRest {

    JustificacionDAO dao = new JustificacionDAO();

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String responder(Justificacion j) {
        if (dao.procesar(j)) {
            return "{\"res\":\"Estado actualizado correctamente\"}";
        } else {
            return "{\"res\":\"Error al procesar la justificación\"}";
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String solicitar(Justificacion j) {
        return dao.guardar(j) ? "{\"res\":\"Justificación enviada\"}" : "{\"res\":\"Error al enviar\"}";
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Justificacion> listar() {
        return dao.listarTodas();
    }
}
