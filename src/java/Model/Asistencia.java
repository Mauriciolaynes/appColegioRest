package Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.sql.Date;

public class Asistencia {
    private int id_asistencia;
    private int id_clase;
    private int id_alumno;

    // @JsonFormat le dice a Jackson el formato exacto para serializar/deserializar
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date fecha;

    private String tipo;
    private String observacion;

    public Asistencia() {}

    public int getId_asistencia() { return id_asistencia; }
    public void setId_asistencia(int id_asistencia) { this.id_asistencia = id_asistencia; }

    public int getId_clase() { return id_clase; }
    public void setId_clase(int id_clase) { this.id_clase = id_clase; }

    public int getId_alumno() { return id_alumno; }
    public void setId_alumno(int id_alumno) { this.id_alumno = id_alumno; }

    public Date getFecha() { return fecha; }

    public void setFecha(Date fecha) { this.fecha = fecha; }

    /**
     * Setter adicional que acepta un String "yyyy-MM-dd" desde el JSON.
     * Jackson primero intenta setFecha(Date), si falla usa este.
     */
    public void setFecha(String fechaStr) {
        if (fechaStr != null && !fechaStr.isEmpty()) {
            try {
                this.fecha = Date.valueOf(fechaStr); // acepta "yyyy-MM-dd"
            } catch (Exception e) {
                this.fecha = null;
            }
        }
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
