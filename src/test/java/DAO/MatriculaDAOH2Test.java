package DAO;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import TestSupport.H2TestHelper;

public class MatriculaDAOH2Test {

    @BeforeAll
    public static void init() throws Exception {
        H2TestHelper.ensureDatabase();
    }

    @Test
    public void crearAlumno_debeInsertar() {
        MatriculaDAO dao = new MatriculaDAO();
        // insertar un usuario que será alumno
        try (java.sql.Connection cn = DBase.ConnectionDB.getConexion(); java.sql.PreparedStatement ps = cn.prepareStatement("INSERT INTO usuarios (codigo,nombre,password,id_rol) VALUES (?,?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, "A100"); ps.setString(2, "Alumno Test"); ps.setString(3, "p"); ps.setInt(4, 2); ps.executeUpdate();
            java.sql.ResultSet rs = ps.getGeneratedKeys();
            int idAlumno = 0;
            if (rs.next()) idAlumno = rs.getInt(1);
            // crear matrícula
            boolean creado = dao.crearAlumno(idAlumno, 1, 1);
            assertTrue(creado);
        } catch (Exception e) { fail(e); }
    }
}
