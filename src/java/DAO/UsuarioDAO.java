package DAO;

import Model.Usuario;
import DBase.ConnectionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public List<Usuario> listarAlumnosPorCurso(int idCurso) {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.nombre, u.codigo FROM usuarios u "
                + "INNER JOIN alumnos a ON u.id_usuario = a.id_alumno "
                + "WHERE a.id_curso = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idCurso);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setCodigo(rs.getString("codigo"));
                lista.add(u);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

   public Usuario login(String codigo, String password) {
    Usuario u = null;
    String sql = "SELECT * FROM usuarios WHERE codigo = ? AND password = ? AND id_rol = 1"; 
    try (Connection cn = ConnectionDB.getConexion()) {
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, codigo);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            u = new Usuario();
            u.setId_usuario(rs.getInt("id_usuario"));
            u.setNombre(rs.getString("nombre"));
            u.setCodigo(rs.getString("codigo"));
            u.setEmail(rs.getString("email"));
            u.setId_rol(rs.getInt("id_rol"));
            u.setEstado(rs.getBoolean("estado"));
        }
    } catch (Exception e) { e.printStackTrace(); }
    return u;
}

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        try (Connection cn = ConnectionDB.getConexion()) {
            String sql = "SELECT * FROM usuarios";
            PreparedStatement ps = cn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setCodigo(rs.getString("codigo"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                u.setId_rol(rs.getInt("id_rol"));
                u.setEstado(rs.getBoolean("estado"));
                lista.add(u);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Usuario buscarUsuarioPorId(int idUsuario) {
        Usuario u = null;
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setCodigo(rs.getString("codigo"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                u.setId_rol(rs.getInt("id_rol"));
                u.setEstado(rs.getBoolean("estado"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return u;
    }

    public Usuario buscarApoderadoPorAlumno(int idAlumno) {
        Usuario apoderado = null;
        String sql = "SELECT u.* FROM usuarios u "
                + "INNER JOIN alumnos a ON u.id_usuario = a.id_apoderado "
                + "WHERE a.id_alumno = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idAlumno);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                apoderado = new Usuario();
                apoderado.setId_usuario(rs.getInt("id_usuario"));
                apoderado.setCodigo(rs.getString("codigo"));
                apoderado.setNombre(rs.getString("nombre"));
                apoderado.setEmail(rs.getString("email"));
                apoderado.setId_rol(rs.getInt("id_rol"));
                apoderado.setEstado(rs.getBoolean("estado"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return apoderado;
    }
}
