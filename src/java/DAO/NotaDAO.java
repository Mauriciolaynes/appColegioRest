package DAO;

import Model.Nota;
import DBase.ConnectionDB;
import java.sql.*;
import java.util.ArrayList; 
import java.util.List;

public class NotaDAO {
    public boolean guardar(Nota n) {
        String sql = "INSERT INTO notas (id_alumno, id_curso, calificacion, unidad) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, n.getId_alumno());
            ps.setInt(2, n.getId_curso());
            ps.setDouble(3, n.getCalificacion());
            ps.setInt(4, n.getUnidad());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean editar(Nota n) {
        String sql = "UPDATE notas SET calificacion = ?, unidad = ? WHERE id_nota = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setDouble(1, n.getCalificacion());
            ps.setInt(2, n.getUnidad());
            ps.setInt(3, n.getId_nota()); 
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean eliminar(int idNota) {
        String sql = "DELETE FROM notas WHERE id_nota = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idNota);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public Nota buscar(int idNota) {
        Nota n = null;
        String sql = "SELECT * FROM notas WHERE id_nota = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idNota);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                n = new Nota();
                n.setId_nota(rs.getInt("id_nota"));
                n.setId_alumno(rs.getInt("id_alumno"));
                n.setId_curso(rs.getInt("id_curso"));
                n.setCalificacion(rs.getDouble("calificacion"));
                n.setUnidad(rs.getInt("unidad"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return n;
    }

    public List<Nota> listarTodos() {
        List<Nota> lista = new ArrayList<>();
        String sql = "SELECT * FROM notas";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Nota n = new Nota();
                n.setId_nota(rs.getInt("id_nota"));
                n.setId_alumno(rs.getInt("id_alumno"));
                n.setId_curso(rs.getInt("id_curso"));
                n.setCalificacion(rs.getDouble("calificacion"));
                n.setUnidad(rs.getInt("unidad"));
                
                lista.add(n);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }
}