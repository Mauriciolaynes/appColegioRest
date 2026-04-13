package DBase;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionDB {
    public static Connection getConexion() {
        Connection cn = null;
        try {
            Class.forName("com.mysql.jdbc.Driver");
            cn = DriverManager.getConnection("jdbc:mysql://localhost:3306/colegio2", "root", "root");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cn;
    }
}