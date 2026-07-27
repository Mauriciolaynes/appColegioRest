package DAO;

import Model.Curso;
import DBase.ConnectionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CursoDAO {
    public List<Curso> listarPorProfesor(int idProfesor) {
        List<Curso> lista = new ArrayList<>();
        String sql = "SELECT * FROM cursos WHERE id_profesor = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idProfesor);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Curso c = new Curso();
                c.setId_curso(rs.getInt("id_curso"));
                c.setNombre(rs.getString("nombre"));
                lista.add(c);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    public List<Curso> listarTodos() {
        List<Curso> lista = new ArrayList<>();
        String sql = "SELECT * FROM cursos";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Curso c = new Curso();
                c.setId_curso(rs.getInt("id_curso"));
                c.setNombre(rs.getString("nombre"));
                lista.add(c);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    public Curso buscarPorId(int idCurso) {
        Curso curso = null;
        String sql = "SELECT * FROM cursos WHERE id_curso = ?";
        try (Connection cn = ConnectionDB.getConexion()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1, idCurso);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                curso = new Curso();
                curso.setId_curso(rs.getInt("id_curso"));
                curso.setNombre(rs.getString("nombre"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return curso;
    }

    public boolean existeCurso(int idCurso) {
        return buscarPorId(idCurso) != null;
    }
}