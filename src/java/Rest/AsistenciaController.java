package Rest;

import Model.Asistencia;
import Service.AsistenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    @Autowired
    private AsistenciaService service;

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Asistencia a) {
        AsistenciaService.RegistroResponse respuesta = service.registrar(a);
        return ResponseEntity
                .status(respuesta.getStatus())
                .body(Collections.singletonMap("res", respuesta.getMensaje()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Asistencia a) {
        AsistenciaService.RegistroResponse respuesta = service.editar(id, a);
        return ResponseEntity
                .status(respuesta.getStatus())
                .body(Collections.singletonMap("res", respuesta.getMensaje()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Asistencia> visualizar(@PathVariable int id) {
        return service.buscar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        boolean eliminado = service.eliminar(id);
        if (eliminado) {
            return ResponseEntity.ok(Collections.singletonMap("res", "Eliminada"));
        }
        return ResponseEntity.status(500).body(Collections.singletonMap("res", "Error al eliminar"));
    }

    @GetMapping("/clase/{idClase}")
    public List<Asistencia> listarPorClase(@PathVariable int idClase) {
        return service.listarPorClase(idClase);
    }
}
