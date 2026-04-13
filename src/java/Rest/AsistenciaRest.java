package Rest;

import DAO.AsistenciaDAO;
import Model.Asistencia;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("asistencias")
public class AsistenciaRest {
    AsistenciaDAO dao = new AsistenciaDAO();

    @POST 
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String registrar(Asistencia a) {
        return dao.guardar(a) ? "{\"res\":\"Asistencia guardada\"}" : "{\"res\":\"Error\"}";
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String editar(Asistencia a) {
        return dao.editar(a) ? "{\"res\":\"Actualizada\"}" : "{\"res\":\"Error\"}";
    }

    @GET
    @Path("/{clase}/{alumno}")
    @Produces(MediaType.APPLICATION_JSON)
    public Asistencia visualizar(@PathParam("clase") int c, @PathParam("alumno") int a) {
        return dao.buscar(c, a);
    }

    @DELETE
    @Path("/{clase}/{alumno}")
    @Produces(MediaType.APPLICATION_JSON)
    public String eliminar(@PathParam("clase") int c, @PathParam("alumno") int a) {
        return dao.eliminar(c, a) ? "{\"res\":\"Eliminada\"}" : "{\"res\":\"Error\"}";
    }
}