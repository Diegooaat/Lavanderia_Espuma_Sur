package cl.duoc.uc.lavanderia_espuma_sur.dao;

import cl.duoc.uc.lavanderia_espuma_sur.modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class PedidoDao implements IPedidoDao {
    //maximo de pedidos que puede tener un mismo cliente
    public static final int MAX_PEDIDOS_POR_CLIENTE = 5;

    @Override
    public void insertar(Pedido pedido) throws SQLException {
        //el codigo no se puede repetir
        if (buscarPorCodigo(pedido.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un pedido con el codigo " + pedido.getCodigo());
        }
        //si el cliente ya tiene el maximo, se rechaza con un mensaje que dice el motivo
        if (contarPorCliente(pedido.getRutCliente()) >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + pedido.getRutCliente()
                    + " ya tiene " + MAX_PEDIDOS_POR_CLIENTE + " pedidos: no se puede registrar otro");
        }


        String sql = "INSERT INTO pedido (codigo, rut_cliente, tipo, descripcion, fecha_ingreso,"
                + "cantidad_piezas, estado, peso_kilos , tipo_lavado, plazas , incluye_cobertor,"
                + "metros_cuadrados, material) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            //datos comunes que son  los que estan en la clase pedido
            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getRutCliente());
            ps.setString(3, aBd(pedido.getTipo()));
            ps.setString(4, pedido.getDescripcion());
            ps.setDate(5, Date.valueOf(pedido.getFechaIngreso()));
            ps.setInt(6, pedido.getPiezas());
            ps.setString(7, pedido.getEstado().name());
            //datos propios de cada tipo
            llenarDatosPropios(ps, pedido, 8);
            ps.executeUpdate();
        }
    }

    @Override
    public int contarPorCliente(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedido WHERE rut_cliente = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                      //count (*) siempre devuelve una fila
                return rs.getInt(1); // columna 1 es la cantidad
            }
        }
    }


    @Override
    public List<Pedido> listar() throws SQLException {
        String sql = "SELECT * FROM pedido ORDER BY codigo";
        List<Pedido> lista = new ArrayList<>();

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {           //una vuelta por cada fila de la tabla
                lista.add(armarPedido(rs));
            }
        }
        return lista;
    }

    @Override
    public Pedido buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM pedido WHERE codigo = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return armarPedido(rs);
                }
                return null;               //no existe ese codigo
            }
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws SQLException {
        //Sólo se actualiza lo que se puede cambiar: codigo rut tipo y fecha no se tocan
        String sql = "UPDATE pedido SET descripcion =? , cantidad_piezas = ? , estado = ?, "
                + "peso_kilos = ?, tipo_lavado= ?, plazas = ? , incluye_cobertor = ?, "
                + "metros_cuadrados = ? , material = ? WHERE codigo = ? ";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pedido.getDescripcion());
            ps.setInt(2, pedido.getPiezas());
            ps.setString(3, pedido.getEstado().name());
            //datos propios
            llenarDatosPropios(ps, pedido, 4);
            //el WHERE va al final
            ps.setString(10, pedido.getCodigo());

            //executeUpdate devuelve cuantas filas cambio si es 0 , ese codigo no existe
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un pedido con el codigo " + pedido.getCodigo());
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM pedido WHERE codigo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un pedido con el codigo " + codigo);
            }
        }
    }

    //metodos de apoyo
    //convierte el texto de java al formato del enum de mysql :"en seco a EN_SECO"
    private String aBd(String texto) {
        return texto.toUpperCase().replace(" ", "_");
    }

    //conversion "EN_SECO" de mysql a "en seco " de java , camino inverso de aBd
    private String deBd(String texto) {
        String t = texto.toLowerCase().replace("_", " ");
        return t.substring(0, 1).toUpperCase() + t.substring(1); // "EN_SECO" a "En seco"
    }

    //llena los 6 datos propios empezando en la posicion i del prepared statement
    private void llenarDatosPropios(PreparedStatement ps, Pedido pedido, int i) throws SQLException {
        //primero todo en null la tabla es una sola para los 3 tipos
        ps.setNull(i, Types.INTEGER);                       //peso_kilos
        ps.setNull(i + 1, Types.VARCHAR);    //tipo_lavado
        ps.setNull(i + 2, Types.INTEGER);    //plazas
        ps.setNull(i + 3, Types.TINYINT);    //incluye_cobertor
        ps.setNull(i + 4, Types.INTEGER);    //metros_cuadrados
        ps.setNull(i + 5, Types.VARCHAR);    //material

        //despues se llenan solo los del tipo real del pedido
        if (pedido instanceof Ropa) {
            Ropa ropa = (Ropa) pedido;
            ps.setInt(i, ropa.getPesoKilos());
            ps.setString(i + 1, aBd(ropa.getTipoLavado()));
        } else if (pedido instanceof RopaDeCama) {
            RopaDeCama cama = (RopaDeCama) pedido;
            ps.setInt(i + 2, cama.getPlazas());
            ps.setBoolean(i + 3, cama.isIncluyeCobertor());
        } else if (pedido instanceof Alfombra) {
            Alfombra alfombra = (Alfombra) pedido;
            ps.setInt(i + 4, alfombra.getMetros2());
            ps.setString(i + 5, aBd(alfombra.getMaterial()));
        }
    }

    //lee la fila actual del resultset y crea el objeto del tipo correcto
    private Pedido armarPedido(ResultSet rs) throws SQLException {
        //datos comunes
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();   //java.sql.Date aLocalDate
        int piezas = rs.getInt("cantidad_piezas");
        EstadoPedido estado = EstadoPedido.valueOf(rs.getString("estado"));
        Cliente cliente = new ClienteDao().buscarPorRut(rs.getString("rut_cliente"));

        //segun la columna tipo se decide cual clase crear
        String tipo = rs.getString("tipo");
        if (tipo.equals("ROPA")) {
            return new Ropa(codigo, descripcion, fecha, piezas, estado, cliente,
                    rs.getInt("peso_kilos"), deBd(rs.getString("tipo_lavado")));

        } else if (tipo.equals("ROPA_DE_CAMA")) {
            return new RopaDeCama(codigo, descripcion, fecha, piezas, estado, cliente,
                    rs.getInt("plazas"), rs.getBoolean("incluye_cobertor"));
        } else {
            return new Alfombra(codigo, descripcion, fecha, piezas, estado, cliente,
                    rs.getInt("metros_cuadrados"), deBd(rs.getString("material")));
        }
    }
}
