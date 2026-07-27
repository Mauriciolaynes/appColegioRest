package integration;

import TestSupport.H2TestHelper;
import Model.Usuario;
import Model.MatriculaRequest; // Asegúrate que este import exista
import Service.EmailService;
import Service.WhatsAppService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = TestSupport.TestAppConfig.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MatriculaRestIntegrationTest {

    @BeforeAll
    public static void setup() throws Exception {
        H2TestHelper.ensureDatabase();
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private EmailService emailService;

    @MockBean
    private WhatsAppService whatsAppService;

    @Test
    public void flujoCompleto_registrarApoderadoYMatricularAlumno() {
        // Mockear envíos
        when(emailService.enviar(anyString(), anyString(), anyString())).thenReturn(true);
        when(whatsAppService.enviar(anyString(), anyString())).thenReturn(true);

        String base = "http://localhost:" + port + "/api/matriculas";

        Usuario ap = new Usuario();
        ap.setCodigo("AP-INTEG-1"); ap.setNombre("Integracion Apoderado"); ap.setPassword("p"); ap.setEmail("ap@local");

        ResponseEntity<Usuario> resp = restTemplate.postForEntity(base + "/apoderados", ap, Usuario.class);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        Usuario creado = resp.getBody();
        assertNotNull(creado);
        assertTrue(creado.getId_usuario() > 0);

        // Matricular alumno
        Usuario alumno = new Usuario(); alumno.setCodigo("A-INTEG-1"); alumno.setNombre("Alumno Int"); alumno.setPassword("p");
        MatriculaRequest req = new MatriculaRequest();
        req.setApoderado(creado);
        req.setAlumno(alumno);
        req.setId_grado(1);

        HttpHeaders headers = new HttpHeaders(); headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<MatriculaRequest> entity = new HttpEntity<>(req, headers);

        ResponseEntity<String> respMat = restTemplate.postForEntity(base, entity, String.class);
        assertEquals(HttpStatus.CREATED, respMat.getStatusCode());
        assertTrue(respMat.getBody().contains("id_alumno"));
    }

    @Test
    public void listarGrados_y_hijosPorApoderado() {
        // Listar grados
        String base = "http://localhost:" + port + "/api/matriculas";
        ResponseEntity<String> r = restTemplate.getForEntity(base + "/grados", String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertTrue(r.getBody().length() > 0);

        // Listar hijos para apoderado 1 (creado en schema-h2.sql)
        ResponseEntity<String> rh = restTemplate.getForEntity(base + "/apoderados/1/hijos", String.class);
        assertEquals(HttpStatus.OK, rh.getStatusCode());
        assertTrue(rh.getBody().length() > 0);
    }
}
