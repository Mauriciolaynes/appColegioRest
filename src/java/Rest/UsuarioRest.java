package Rest;

import DAO.UsuarioDAO;
import Model.Usuario;
import java.util.List;
import java.util.Collections;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRest {

    UsuarioDAO dao = new UsuarioDAO();

    @GetMapping
    public List<Usuario> getUsuarios() {
        return dao.listar();
    }

    @GetMapping("/grado/{id}")
    public List<Usuario> getAlumnosPorGrado(@PathVariable("id") int id) {
        return dao.listarAlumnosPorCurso(id);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario credenciales) {
        Usuario user = dao.login(credenciales.getCodigo(), credenciales.getPassword());

        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("error", "Usuario o contraseña incorrectos"));
        }
    }
}
