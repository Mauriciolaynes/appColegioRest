package DBase;

public class ConnectionTest {
    public static void main(String[] args) {
        if (ConnectionDB.getConexion() != null) {
            System.out.println("Conexión exitosa a la base de datos 'colegio'");
        } else {
            System.out.println("Error: No se pudo conectar");
        }
    }
}