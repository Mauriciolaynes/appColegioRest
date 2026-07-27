package Rest;

import Model.MatriculaRequest;
import Model.Usuario;
import Model.Curso;
import Service.MatriculaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaRest {

    @Autowired
    private MatriculaService matriculaService;

    @PostMapping("/apoderados")
    public ResponseEntity<?> registrarApoderado(@RequestBody Usuario apoderado) {
        MatriculaService.RegistroResponse respuesta = matriculaService.registrarApoderado(apoderado);
        if (respuesta.getData() != null) {
            return ResponseEntity.status(respuesta.getStatus()).body(respuesta.getData());
        }
        return ResponseEntity.status(respuesta.getStatus())
                .body(Collections.singletonMap("mensaje", respuesta.getMensaje()));
    }

    @PostMapping
    public ResponseEntity<?> matricularAlumno(@RequestBody MatriculaRequest request) {
        MatriculaService.RegistroResponse respuesta = matriculaService.matricularAlumno(request);
        if (respuesta.getData() != null) {
            return ResponseEntity.status(respuesta.getStatus()).body(respuesta.getData());
        }
        return ResponseEntity.status(respuesta.getStatus())
                .body(Collections.singletonMap("mensaje", respuesta.getMensaje()));
    }

    @GetMapping("/grados")
    public List<Curso> listarGradosDisponibles() {
        return matriculaService.listarGradosDisponibles();
    }

    @GetMapping("/apoderados/{id}/hijos")
    public ResponseEntity<?> listarHijosPorApoderado(@PathVariable("id") int idApoderado) {
        List<Usuario> hijos = matriculaService.listarHijosPorApoderado(idApoderado);
        return ResponseEntity.ok(hijos);
    }
}
