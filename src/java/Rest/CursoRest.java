
package Rest;

import DAO.CursoDAO;
import Model.Curso;
import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("cursos")
public class CursoRest {
    CursoDAO dao = new CursoDAO();
    @GET
    @Path("/profesor/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Curso> listar(@PathParam("id") int id) {
        return dao.listarPorProfesor(id);
    }
}
