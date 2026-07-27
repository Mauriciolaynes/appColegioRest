package DAO;

import Model.Asistencia;
import DBase.ConnectionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AsistenciaDAO {

    public boolean guardar(Asistencia a) {
        String sql = "INSERT INTO asistencias (id_clase, id_alumno, fecha, tipo, observacion) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, a.getId_clase());
            ps.setInt(2, a.getId_alumno());
            ps.setDate(3, a.getFecha());
            ps.setString(4, a.getTipo());
            ps.setString(5, a.getObservacion());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Verifica si ya existe una asistencia para el mismo alumno, clase y fecha.
     * Permite detectar duplicados antes de intentar insertar.
     */
    public boolean existeAsistencia(int idClase, int idAlumno, java.sql.Date fecha) {
        String sql = "SELECT COUNT(*) FROM asistencias WHERE id_clase = ? AND id_alumno = ? AND fecha = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idClase);
            ps.setInt(2, idAlumno);
            ps.setDate(3, fecha);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean editar(Asistencia a) {
        String sql = "UPDATE asistencias SET tipo = ?, observacion = ? WHERE id_asistencia = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, a.getTipo());
            ps.setString(2, a.getObservacion());
            ps.setInt(3, a.getId_asistencia());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Asistencia buscar(int idAsistencia) {
        Asistencia a = null;
        String sql = "SELECT * FROM asistencias WHERE id_asistencia = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idAsistencia);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                a = new Asistencia();
                a.setId_asistencia(rs.getInt("id_asistencia"));
                a.setId_clase(rs.getInt("id_clase"));
                a.setId_alumno(rs.getInt("id_alumno"));
                a.setFecha(rs.getDate("fecha"));
                a.setTipo(rs.getString("tipo"));
                a.setObservacion(rs.getString("observacion"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return a;
    }

    public boolean eliminar(int idAsistencia) {
        String sql = "DELETE FROM asistencias WHERE id_asistencia = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idAsistencia);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Asistencia> listarPorClase(int idClase) {
        List<Asistencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM asistencias WHERE id_clase = ? ORDER BY fecha";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idClase);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistencia a = new Asistencia();
                a.setId_asistencia(rs.getInt("id_asistencia"));
                a.setId_clase(rs.getInt("id_clase"));
                a.setId_alumno(rs.getInt("id_alumno"));
                a.setFecha(rs.getDate("fecha"));
                a.setTipo(rs.getString("tipo"));
                a.setObservacion(rs.getString("observacion"));
                lista.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
        
    }
    
    
}
