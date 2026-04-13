package Model;

import java.sql.Timestamp;

public class Justificacion {
    private int id_justificacion;
    private int id_asistencia;
    private String motivo;
    private String estado;
    private String respuesta_profesor;
    private Timestamp fecha_solicitud;

    public Justificacion() {}

    public int getId_justificacion() { return id_justificacion; }
    public void setId_justificacion(int id_justificacion) { this.id_justificacion = id_justificacion; }

    public int getId_asistencia() { return id_asistencia; }
    public void setId_asistencia(int id_asistencia) { this.id_asistencia = id_asistencia; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getRespuesta_profesor() { return respuesta_profesor; }
    public void setRespuesta_profesor(String respuesta_profesor) { this.respuesta_profesor = respuesta_profesor; }

    public Timestamp getFecha_solicitud() { return fecha_solicitud; }
    public void setFecha_solicitud(Timestamp fecha_solicitud) { this.fecha_solicitud = fecha_solicitud; }
}