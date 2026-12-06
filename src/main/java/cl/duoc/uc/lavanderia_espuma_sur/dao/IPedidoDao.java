package cl.duoc.uc.lavanderia_espuma_sur.dao;

import cl.duoc.uc.lavanderia_espuma_sur.modelo.Pedido;

import java.sql.SQLException;
import java.util.List;

public interface IPedidoDao {           //sera el contrato del dao de pedidos crud completo

    //CREATE guarda un pedido nuevo . Rechaza si el cliente ya tiene 5 pedidos
    void insertar(Pedido pedido) throws SQLException;

    //READ devuelve todos los pedidos, para llenar la tabla
    List<Pedido> listar() throws SQLException;

    //devuelve el pedido con ese codigo , o null si no existe
    Pedido buscarPorCodigo(String codigo) throws SQLException;


    //UPDATE guarda los cambios de un pedido existente
    void actualizar(Pedido pedido) throws SQLException;

    //DELETE elimina el pedido con este codigo
    void eliminar(String codigo) throws SQLException;

    // cuenta los pedidos de un cliente
    int contarPorCliente(String rut) throws SQLException;

}
