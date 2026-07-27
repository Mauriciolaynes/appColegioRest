package DAO;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import Model.Usuario;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class UsuarioDAOH2Test {

    @BeforeAll
    public static void setup() throws Exception {
        // configurar H2 en memoria para ConnectionDB usando propiedades del sistema
        System.setProperty("jdbc.url", "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL");
        System.setProperty("jdbc.user", "sa");
        System.setProperty("jdbc.pass", "");

        // ejecutar script schema-h2.sql
        try (Connection cn = DBase.ConnectionDB.getConexion(); Statement st = cn.createStatement()) {
            java.nio.file.Path path = java.nio.file.Paths.get("src/test/resources/schema-h2.sql");
            String sql = new String(java.nio.file.Files.readAllBytes(path));
            for (String stmt : sql.split(";")) {
                String s = stmt.trim();
                if (!s.isEmpty()) {
                    st.execute(s);
                }
            }
        }
    }

    @Test
    public void crearYBuscarUsuario_porCodigo() {
        UsuarioDAO dao = new UsuarioDAO();
        Usuario nuevo = new Usuario();
        nuevo.setCodigo("AP002");
        nuevo.setNombre("Miguel");
        nuevo.setEmail("miguel@local");
        nuevo.setPassword("p");
        nuevo.setId_rol(3);
        nuevo.setEstado(true);

        int id = dao.crearUsuario(nuevo);
        assertTrue(id > 0);

        Usuario buscado = dao.buscarUsuarioPorCodigo("AP002");
        assertNotNull(buscado);
        assertEquals("Miguel", buscado.getNombre());
    }

    @Test
    public void existeUsuarioPorCodigo_y_listarHijosPorApoderado() {
        UsuarioDAO dao = new UsuarioDAO();
        boolean existe = dao.existeUsuarioPorCodigo("AP001");
        assertTrue(existe);

        List<Usuario> hijos = dao.listarHijosPorApoderado(1); // apoderado id 1
        assertNotNull(hijos);
        assertTrue(hijos.size() >= 1);
    }
}
