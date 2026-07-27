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
    String sql = "SELECT * FROM usuarios WHERE codigo = ? AND password = ?";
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

    public boolean existeUsuarioPorCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE codigo = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existeUsuarioPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Usuario buscarUsuarioPorCodigo(String codigo) {
        Usuario u = null;
        String sql = "SELECT * FROM usuarios WHERE codigo = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setCodigo(rs.getString("codigo"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                u.setPassword(rs.getString("password"));
                u.setId_rol(rs.getInt("id_rol"));
                u.setEstado(rs.getBoolean("estado"));
                u.setTelefono_whatsapp(rs.getString("telefono_whatsapp"));
                u.setWhatsapp_apikey(rs.getString("whatsapp_apikey"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return u;
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        Usuario u = null;
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setCodigo(rs.getString("codigo"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                u.setPassword(rs.getString("password"));
                u.setId_rol(rs.getInt("id_rol"));
                u.setEstado(rs.getBoolean("estado"));
                u.setTelefono_whatsapp(rs.getString("telefono_whatsapp"));
                u.setWhatsapp_apikey(rs.getString("whatsapp_apikey"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return u;
    }

    public int crearUsuario(Usuario u) {
        int idGenerado = 0;
        String sql = "INSERT INTO usuarios (codigo, nombre, email, password, id_rol, estado, telefono_whatsapp, whatsapp_apikey) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getCodigo());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getPassword());
            ps.setInt(5, u.getId_rol());
            ps.setBoolean(6, u.isEstado());
            ps.setString(7, u.getTelefono_whatsapp());
            ps.setString(8, u.getWhatsapp_apikey());
            if (ps.executeUpdate() > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    idGenerado = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return idGenerado;
    }

    public List<Usuario> listarHijosPorApoderado(int idApoderado) {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.codigo, u.nombre, u.email, u.estado FROM usuarios u "
                + "INNER JOIN alumnos a ON u.id_usuario = a.id_alumno "
                + "WHERE a.id_apoderado = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idApoderado);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId_usuario(rs.getInt("id_usuario"));
                u.setCodigo(rs.getString("codigo"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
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
                u.setTelefono_whatsapp(rs.getString("telefono_whatsapp"));
                u.setWhatsapp_apikey(rs.getString("whatsapp_apikey"));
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
                apoderado.setTelefono_whatsapp(rs.getString("telefono_whatsapp"));
                apoderado.setWhatsapp_apikey(rs.getString("whatsapp_apikey"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return apoderado;
    }
}
