package Model;

public class Curso {
    private int id_curso;
    private String nombre;
    private String descripcion;
    private int id_profesor;

    public Curso() {}
    public int getId_curso() { return id_curso; }
    public void setId_curso(int id_curso) { this.id_curso = id_curso; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getId_profesor() { return id_profesor; }
    public void setId_profesor(int id_profesor) { this.id_profesor = id_profesor; }
}