
package Rest;

import DAO.CursoDAO;
import Model.Curso;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cursos")
public class CursoRest {
    CursoDAO dao = new CursoDAO();

    @GetMapping("/profesor/{id}")
    public List<Curso> listar(@PathVariable("id") int id) {
        return dao.listarPorProfesor(id);
    }
}
