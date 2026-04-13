package Rest;

import DAO.NotaDAO;
import Model.Nota;
import java.util.List; 
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("notas")
public class NotaRest {
    NotaDAO dao = new NotaDAO();

    @POST 
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String guardar(Nota n) {
        return dao.guardar(n) ? "{\"res\":\"Nota Guardada\"}" : "{\"res\":\"Error al guardar\"}";
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String editar(Nota n) {
        return dao.editar(n) ? "{\"res\":\"Nota Actualizada\"}" : "{\"res\":\"Error al editar\"}";
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String eliminar(@PathParam("id") int id) {
        return dao.eliminar(id) ? "{\"res\":\"Eliminada\"}" : "{\"res\":\"Error\"}";
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Nota visualizar(@PathParam("id") int id) {
        return dao.buscar(id);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Nota> listarTodas() {
        return dao.listarTodos();
    }
}