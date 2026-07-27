package Model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UsuarioTest {

    @Test
    public void gettersYSetters_debenFuncionar() {
        Usuario u = new Usuario();
        u.setId_usuario(42);
        u.setCodigo("DNI123");
        u.setNombre("Test Nombre");
        u.setEmail("test@example.com");
        u.setPassword("pass");
        u.setId_rol(3);
        u.setEstado(true);
        u.setTelefono_whatsapp("51999999999");
        u.setWhatsapp_apikey("apikey");

        assertEquals(42, u.getId_usuario());
        assertEquals("DNI123", u.getCodigo());
        assertEquals("Test Nombre", u.getNombre());
        assertEquals("test@example.com", u.getEmail());
        assertEquals("pass", u.getPassword());
        assertEquals(3, u.getId_rol());
        assertTrue(u.isEstado());
        assertEquals("51999999999", u.getTelefono_whatsapp());
        assertEquals("apikey", u.getWhatsapp_apikey());
    }
}
