package DAO;

import DBase.ConnectionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class MatriculaDAO {

    public boolean crearAlumno(int idAlumno, int idGrado, int idApoderado) {
        String sql = "INSERT INTO alumnos (id_alumno, id_curso, id_apoderado) VALUES (?, ?, ?)";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idAlumno);
            ps.setInt(2, idGrado);
            ps.setInt(3, idApoderado);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
