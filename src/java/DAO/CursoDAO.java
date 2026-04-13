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
}