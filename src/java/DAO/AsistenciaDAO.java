package DAO;

import Model.Asistencia;
import DBase.ConnectionDB;
import java.sql.*;

public class AsistenciaDAO {

    public boolean guardar(Asistencia a) {
        String sql = "INSERT INTO asistencias (id_clase, id_alumno, asistio, observacion) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, a.getId_clase());
            ps.setInt(2, a.getId_alumno());
            ps.setBoolean(3, a.isAsistio());
            ps.setString(4, a.getObservacion());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean editar(Asistencia a) {
        String sql = "UPDATE asistencias SET asistio = ?, observacion = ? WHERE id_clase = ? AND id_alumno = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setBoolean(1, a.isAsistio());
            ps.setString(2, a.getObservacion());
            ps.setInt(3, a.getId_clase());
            ps.setInt(4, a.getId_alumno());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Asistencia buscar(int idClase, int idAlumno) {
        Asistencia a = null;
        String sql = "SELECT * FROM asistencias WHERE id_clase = ? AND id_alumno = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idClase);
            ps.setInt(2, idAlumno);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                a = new Asistencia();
                a.setId_clase(rs.getInt("id_clase"));
                a.setId_alumno(rs.getInt("id_alumno"));
                a.setAsistio(rs.getBoolean("asistio"));
                a.setObservacion(rs.getString("observacion"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return a;
    }

    public boolean eliminar(int idClase, int idAlumno) {
        String sql = "DELETE FROM asistencias WHERE id_clase = ? AND id_alumno = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idClase);
            ps.setInt(2, idAlumno);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}