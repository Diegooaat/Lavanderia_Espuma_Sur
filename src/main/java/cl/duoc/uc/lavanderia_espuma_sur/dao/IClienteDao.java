package cl.duoc.uc.lavanderia_espuma_sur.dao;

import cl.duoc.uc.lavanderia_espuma_sur.modelo.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface IClienteDao {
    //guardara un cliente nuevo en la tabla cliente
    void insertar (Cliente cliente) throws SQLException;

    //devolvera el cliente con ese rut, o null si no existe
    Cliente buscarPorRut(String rut) throws SQLException;

    //leera las filas de la tabla y las devolvera como una lista de objetos
    List<Cliente> listar () throws SQLException;
}
