package cl.duoc.uc.lavanderia_espuma_sur.dao;

import cl.duoc.uc.lavanderia_espuma_sur.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao implements IClienteDao {
    @Override
    public void insertar(Cliente cliente) throws SQLException {
        //Si el rut ya existe , se rechaza con un mensaje
        if (buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con el rut " + cliente.getRut());
        }
        //los ? son parametros se llenan despues con los datos del cliente
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?,?,?)";

        //try cierra la conexion y el statement solo al terminar
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate(); // executeUpdate para INSERT, UPDATE Y DELETE
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) { //executeQuery para SELECT
                if (rs.next()) {                      //next() pasa a la primera fila, si hay
                    return armarCliente(rs);
                }
            }
        }
        return null; //no se encontro
    }

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(armarCliente(rs));
            }
        }
        return clientes;
    }

    //convierte la fila actual del ResultSet en un objeto Cliente.
    //se usa en dos métodos, por eso esta aparte asi no se repetira el codigo
    private Cliente armarCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"));
    }
}



