package Service;

import DAO.CursoDAO;
import DAO.MatriculaDAO;
import DAO.UsuarioDAO;
import Model.Curso;
import Model.MatriculaRequest;
import Model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class MatriculaService {

    private final UsuarioDAO usuarioDao = new UsuarioDAO();
    private final CursoDAO cursoDao = new CursoDAO();
    private final MatriculaDAO matriculaDao = new MatriculaDAO();

    @Autowired
    private EmailService emailService;

    @Autowired
    private WhatsAppService whatsAppService;

    public static class RegistroResponse {
        private final String mensaje;
        private final HttpStatus status;
        private final Object data;

        public RegistroResponse(String mensaje, HttpStatus status, Object data) {
            this.mensaje = mensaje;
            this.status = status;
            this.data = data;
        }

        public String getMensaje() { return mensaje; }
        public HttpStatus getStatus() { return status; }
        public Object getData() { return data; }
    }

    public RegistroResponse registrarApoderado(Usuario apoderado) {
        if (apoderado == null || apoderado.getCodigo() == null || apoderado.getCodigo().isBlank()
                || apoderado.getNombre() == null || apoderado.getNombre().isBlank()
                || apoderado.getPassword() == null || apoderado.getPassword().isBlank()) {
            return new RegistroResponse("Datos de apoderado incompletos", HttpStatus.BAD_REQUEST, Collections.emptyMap());
        }

        if (usuarioDao.existeUsuarioPorCodigo(apoderado.getCodigo())) {
            return new RegistroResponse("Ya existe un apoderado registrado con ese código", HttpStatus.CONFLICT, Collections.emptyMap());
        }

        if (apoderado.getEmail() != null && !apoderado.getEmail().isBlank() && usuarioDao.existeUsuarioPorEmail(apoderado.getEmail())) {
            return new RegistroResponse("Ya existe un usuario registrado con ese correo electrónico", HttpStatus.CONFLICT, Collections.emptyMap());
        }

        apoderado.setId_rol(3);
        apoderado.setEstado(true);

        int idGenerado = usuarioDao.crearUsuario(apoderado);
        if (idGenerado > 0) {
            apoderado.setId_usuario(idGenerado);
            enviarNotificacionRegistroApoderado(apoderado);
            apoderado.setPassword(null);
            return new RegistroResponse("Apoderado registrado correctamente", HttpStatus.CREATED, apoderado);
        }
        return new RegistroResponse("Error creando el apoderado", HttpStatus.INTERNAL_SERVER_ERROR, Collections.emptyMap());
    }

    public RegistroResponse matricularAlumno(MatriculaRequest request) {
        if (request == null || request.getApoderado() == null || request.getAlumno() == null) {
            return new RegistroResponse("Solicitud de matrícula inválida", HttpStatus.BAD_REQUEST, Collections.emptyMap());
        }

        Usuario apoderado = request.getApoderado();
        Usuario alumno = request.getAlumno();
        int idGrado = request.getId_grado();

        Usuario padreExistente = null;
        if (apoderado.getId_usuario() > 0) {
            padreExistente = usuarioDao.buscarUsuarioPorId(apoderado.getId_usuario());
        }
        if (padreExistente == null && apoderado.getCodigo() != null && !apoderado.getCodigo().isBlank()) {
            padreExistente = usuarioDao.buscarUsuarioPorCodigo(apoderado.getCodigo());
        }
        if (padreExistente == null && apoderado.getEmail() != null && !apoderado.getEmail().isBlank()) {
            padreExistente = usuarioDao.buscarUsuarioPorEmail(apoderado.getEmail());
        }

        if (padreExistente == null) {
            return new RegistroResponse("No se encontró el apoderado. Regístrelo primero", HttpStatus.NOT_FOUND, Collections.emptyMap());
        }
        if (padreExistente.getId_rol() != 3) {
            return new RegistroResponse("El usuario encontrado no es un apoderado", HttpStatus.BAD_REQUEST, Collections.emptyMap());
        }

        if (alumno.getCodigo() == null || alumno.getCodigo().isBlank()
                || alumno.getNombre() == null || alumno.getNombre().isBlank()
                || alumno.getPassword() == null || alumno.getPassword().isBlank()) {
            return new RegistroResponse("Datos del alumno incompletos", HttpStatus.BAD_REQUEST, Collections.emptyMap());
        }

        if (!cursoDao.existeCurso(idGrado)) {
            return new RegistroResponse("El grado seleccionado no existe", HttpStatus.BAD_REQUEST, Collections.emptyMap());
        }

        if (usuarioDao.existeUsuarioPorCodigo(alumno.getCodigo())) {
            return new RegistroResponse("Ya existe un alumno registrado con ese código", HttpStatus.CONFLICT, Collections.emptyMap());
        }
        if (alumno.getEmail() != null && !alumno.getEmail().isBlank() && usuarioDao.existeUsuarioPorEmail(alumno.getEmail())) {
            return new RegistroResponse("Ya existe un usuario registrado con ese correo electrónico", HttpStatus.CONFLICT, Collections.emptyMap());
        }

        alumno.setId_rol(2);
        alumno.setEstado(true);

        int idAlumno = usuarioDao.crearUsuario(alumno);
        if (idAlumno == 0) {
            return new RegistroResponse("Error creando el alumno", HttpStatus.INTERNAL_SERVER_ERROR, Collections.emptyMap());
        }

        boolean matriculado = matriculaDao.crearAlumno(idAlumno, idGrado, padreExistente.getId_usuario());
        if (!matriculado) {
            return new RegistroResponse("Error registrando la matrícula del alumno", HttpStatus.INTERNAL_SERVER_ERROR, Collections.emptyMap());
        }

        enviarNotificacionMatricula(padreExistente, alumno, idGrado);
        return new RegistroResponse("Alumno matriculado correctamente", HttpStatus.CREATED, Collections.singletonMap("id_alumno", idAlumno));
    }

    public List<Curso> listarGradosDisponibles() {
        return cursoDao.listarTodos();
    }

    public List<Usuario> listarHijosPorApoderado(int idApoderado) {
        return usuarioDao.listarHijosPorApoderado(idApoderado);
    }

    private void enviarNotificacionRegistroApoderado(Usuario apoderado) {
        if (apoderado.getEmail() != null && !apoderado.getEmail().isBlank()) {
            String asunto = "Bienvenido a la App del Colegio";
            String cuerpo = "<html><body>" +
                    "<p>Hola " + apoderado.getNombre() + ",</p>" +
                    "<p>Tu cuenta de apoderado ha sido creada exitosamente.</p>" +
                    "<p>Ahora puedes matricular a tu hijo en el grado asignado para el primer año de secundaria.</p>" +
                    "</body></html>";
            emailService.enviar(apoderado.getEmail(), asunto, cuerpo);
        }
    }

    private void enviarNotificacionMatricula(Usuario apoderado, Usuario alumno, int idGrado) {
        Curso curso = cursoDao.buscarPorId(idGrado);
        String nombreGrado = curso != null ? curso.getNombre() : "el grado seleccionado";

        if (apoderado.getEmail() != null && !apoderado.getEmail().isBlank()) {
            String asunto = "Matrícula registrada con éxito";
            String cuerpo = "<html><body>" +
                    "<p>Hola " + apoderado.getNombre() + ",</p>" +
                    "<p>Se ha matriculado a <strong>" + alumno.getNombre() + "</strong> en <strong>" + nombreGrado + "</strong>.</p>" +
                    "<p>Este registro corresponde a la matrícula inicial para primer año de secundaria.</p>" +
                    "</body></html>";
            emailService.enviar(apoderado.getEmail(), asunto, cuerpo);
        }

        if (apoderado.getTelefono_whatsapp() != null && !apoderado.getTelefono_whatsapp().isBlank()) {
            String mensaje = "🏫 Matrícula exitosa:\n" +
                    "Alumno: " + alumno.getNombre() + "\n" +
                    "Grado: " + nombreGrado + "\n" +
                    "Gracias por matricular a tu hijo en la app.";
            whatsAppService.enviar(apoderado.getTelefono_whatsapp(), mensaje);
        }
    }
}
