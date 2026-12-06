package cl.duoc.uc.lavanderia_espuma_sur.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    // conectandonos al servidor
    private static final String URL ="jdbc:mysql://localhost:3306/lavanderia_espuma_sur";
    private static final String USUARIO ="root";
    private static final String CLAVE = "1234";

    //statio se usa sin crear un objeto, con Conexion.getConnection()
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void main (String [] args){

        try (Connection con = getConnection()){
            System.out.println("Conexion exitosa a " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("No se pudo conectar" + e.getMessage());
        }
    }

}


