package Model;

public class Asistencia {
    private int id_clase;
    private int id_alumno;
    private boolean asistio;
    private String observacion;

    public Asistencia() {}
    public int getId_clase() { return id_clase; }
    public void setId_clase(int id_clase) { this.id_clase = id_clase; }
    public int getId_alumno() { return id_alumno; }
    public void setId_alumno(int id_alumno) { this.id_alumno = id_alumno; }
    public boolean isAsistio() { return asistio; }
    public void setAsistio(boolean asistio) { this.asistio = asistio; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}