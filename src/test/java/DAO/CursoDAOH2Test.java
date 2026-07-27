package DAO;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import Model.Curso;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import TestSupport.H2TestHelper;

public class CursoDAOH2Test {

    @BeforeAll
    public static void init() throws Exception {
        H2TestHelper.ensureDatabase();
    }

    @Test
    public void listarYBuscarCurso() {
        CursoDAO dao = new CursoDAO();
        List<Curso> todos = dao.listarTodos();
        assertNotNull(todos);

        // Insertar un curso adicional para comprobar listarPorProfesor
        try (java.sql.Connection cn = DBase.ConnectionDB.getConexion(); java.sql.PreparedStatement ps = cn.prepareStatement("INSERT INTO cursos (nombre, descripcion, id_profesor) VALUES (?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, "Física"); ps.setString(2, "Curso"); ps.setInt(3, 3); ps.executeUpdate();
        } catch (Exception e) { fail(e);
        }

        List<Curso> porProf = dao.listarPorProfesor(3);
        assertNotNull(porProf);
        assertTrue(porProf.size() >= 1);

        Curso buscado = dao.buscarPorId(porProf.get(0).getId_curso());
        assertNotNull(buscado);
    }
}
