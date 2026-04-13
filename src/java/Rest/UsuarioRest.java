package Rest;

import DAO.UsuarioDAO;
import Model.Usuario;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("usuarios")
public class UsuarioRest {

    UsuarioDAO dao = new UsuarioDAO();

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Usuario> getUsuarios() {
        return dao.listar();
    }

    @GET
    @Path("/curso/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Usuario> getAlumnosPorCurso(@PathParam("id") int id) {
        return dao.listarAlumnosPorCurso(id);
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public javax.ws.rs.core.Response login(Usuario credenciales) {
        Usuario user = dao.login(credenciales.getCodigo(), credenciales.getPassword());

        if (user != null) {
            return javax.ws.rs.core.Response.ok(user).build();
        } else {
            return javax.ws.rs.core.Response.status(javax.ws.rs.core.Response.Status.UNAUTHORIZED)
                    .entity("{\"error\":\"Usuario o contraseña incorrectos\"}")
                    .build();
        }
    }
}
