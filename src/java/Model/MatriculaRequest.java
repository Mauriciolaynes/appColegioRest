package Model;

public class MatriculaRequest {
    private Usuario apoderado;
    private Usuario alumno;
    private int id_grado;

    public Usuario getApoderado() {
        return apoderado;
    }

    public void setApoderado(Usuario apoderado) {
        this.apoderado = apoderado;
    }

    public Usuario getAlumno() {
        return alumno;
    }

    public void setAlumno(Usuario alumno) {
        this.alumno = alumno;
    }

    public int getId_grado() {
        return id_grado;
    }

    public void setId_grado(int id_grado) {
        this.id_grado = id_grado;
    }
}