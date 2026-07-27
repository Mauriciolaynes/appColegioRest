package Model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OtherPojosTest {

    @Test
    public void curso_gettersSetters() {
        Curso c = new Curso();
        c.setId_curso(10); c.setNombre("X"); c.setDescripcion("D");
        assertEquals(10, c.getId_curso()); assertEquals("X", c.getNombre());
    }

    @Test
    public void nota_gettersSetters() {
        Nota n = new Nota();
        n.setId_nota(1); n.setCalificacion(18.5); n.setUnidad(1);
        assertEquals(1, n.getId_nota()); assertEquals(18.5, n.getCalificacion());
    }

    @Test
    public void justificacion_gettersSetters() {
        Justificacion j = new Justificacion();
        j.setId_justificacion(2); j.setMotivo("motivo");
        assertEquals(2, j.getId_justificacion()); assertEquals("motivo", j.getMotivo());
    }

    @Test
    public void asistencia_gettersSetters() {
        Asistencia a = new Asistencia();
        a.setId_asistencia(3); a.setTipo("ASISTIO");
        assertEquals(3, a.getId_asistencia()); assertEquals("ASISTIO", a.getTipo());
    }
}
