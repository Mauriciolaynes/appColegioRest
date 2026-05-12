package DAO;

import Model.Justificacion;
import DBase.ConnectionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JustificacionDAO {

    public boolean guardar(Justificacion j) {
        String sql = "INSERT INTO justificaciones (id_asistencia, motivo) VALUES (?, ?)";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, j.getId_asistencia());
            ps.setString(2, j.getMotivo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean procesar(Justificacion j) {
        // SQL corregido: usa columna 'tipo' y 'id_asistencia'
        String sqlJustificacion = "UPDATE justificaciones SET estado = ?, respuesta_profesor = ? WHERE id_justificacion = ?";
        String sqlAsistencia = "UPDATE asistencias SET tipo = 'ASISTIO', observacion = 'Falta justificada' WHERE id_asistencia = (SELECT id_asistencia FROM justificaciones WHERE id_justificacion = ?)";

        Connection cn = null;
        try {
            cn = ConnectionDB.getConexion();
            cn.setAutoCommit(false); 

            try (PreparedStatement psJustificacion = cn.prepareStatement(sqlJustificacion)) {
                psJustificacion.setString(1, j.getEstado()); 
                psJustificacion.setString(2, j.getRespuesta_profesor());
                psJustificacion.setInt(3, j.getId_justificacion());
                psJustificacion.executeUpdate();
            }

            // Aceptamos tanto APROBADA (BD) como ACEPTADA (App)
            if ("APROBADA".equalsIgnoreCase(j.getEstado()) || "ACEPTADA".equalsIgnoreCase(j.getEstado())) {
                try (PreparedStatement psAsistencia = cn.prepareStatement(sqlAsistencia)) {
                    psAsistencia.setInt(1, j.getId_justificacion());
                    psAsistencia.executeUpdate();
                }
            } 
            
            cn.commit(); 
            return true;

        } catch (Exception e) {
            if (cn != null) { try { cn.rollback(); } catch (Exception ex) {} }
            e.printStackTrace();
            return false;
        } finally {
            if (cn != null) { try { cn.setAutoCommit(true); cn.close(); } catch (Exception e) {} }
        }
    }

    public Justificacion buscarPorId(int id) {
        Justificacion j = null;
        String sql = "SELECT * FROM justificaciones WHERE id_justificacion = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                j = new Justificacion();
                j.setId_justificacion(rs.getInt("id_justificacion"));
                j.setId_asistencia(rs.getInt("id_asistencia"));
                j.setMotivo(rs.getString("motivo"));
                j.setEstado(rs.getString("estado"));
                j.setRespuesta_profesor(rs.getString("respuesta_profesor"));
                j.setFecha_solicitud(rs.getTimestamp("fecha_solicitud"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return j;
    }

    public List<Justificacion> listarTodas() {
        List<Justificacion> lista = new ArrayList<>();
        String sql = "SELECT * FROM justificaciones ORDER BY fecha_solicitud DESC";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Justificacion j = new Justificacion();
                j.setId_justificacion(rs.getInt("id_justificacion"));
                j.setId_asistencia(rs.getInt("id_asistencia"));
                j.setMotivo(rs.getString("motivo"));
                j.setEstado(rs.getString("estado"));
                j.setRespuesta_profesor(rs.getString("respuesta_profesor"));
                j.setFecha_solicitud(rs.getTimestamp("fecha_solicitud"));
                lista.add(j);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }
}