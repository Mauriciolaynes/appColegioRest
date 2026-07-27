package integration;

import TestSupport.H2TestHelper;
import Model.Usuario;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TestSupport.TestAppConfig.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UsuarioRestIntegrationTest {

    @BeforeAll
    public static void setup() throws Exception {
        H2TestHelper.ensureDatabase();
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void listarUsuarios_y_login() {
        String base = "http://localhost:" + port + "/api/usuarios";
        ResponseEntity<String> r = restTemplate.getForEntity(base, String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertTrue(r.getBody().length() > 0);

        // probar login con usuario creado en schema-h2.sql (codigo A001, password 'pass')
        Usuario cred = new Usuario(); cred.setCodigo("A001"); cred.setPassword("pass");
        HttpHeaders headers = new HttpHeaders(); headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Usuario> entity = new HttpEntity<>(cred, headers);
        ResponseEntity<String> rl = restTemplate.postForEntity(base + "/login", entity, String.class);
        assertEquals(HttpStatus.OK, rl.getStatusCode());
    }
}
