/**
 * Paquete que contiene las clases de acceso a datos para la gestión de pedidos.
 */

package MODELO;

import MODELO.PedidoInfo;
import MODELO.PedidoVenta;
import MODELO.Pedidos;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;



/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD y consultas relacionadas con pedidos en la base de datos.
 * Proporciona métodos para insertar, actualizar, eliminar, consultar pedidos y obtener información detallada de pedidos.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class PedidosDAO {
    // Instancia de la conexión a la base de datos
     conexion con = new conexion();
     // Objeto para trabajar con sentencias SQL
     PreparedStatement sql;
     
     
    /**
     * Inserta un nuevo pedido en la base de datos.
     * 
     * @param pedido Objeto Pedidos que contiene la información del pedido a insertar.
     */ 
    public void insertar(Pedidos pedido) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "INSERT INTO pedidos (fecha_entrega, terminado, fk_venta, fk_estado) " +
                "VALUES (?, ?, ?, ?)");
            sql.setString(1, pedido.getFecha());
            sql.setObject(2, pedido.getTerminado());
            sql.setObject(3, pedido.getFkVenta());
            sql.setObject(4, 1);
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al insertar pedido: " + ex.getMessage());
        }
    }

    

    /**
     * Actualiza completamente la información de un pedido en la base de datos.
     * 
     * @param pedido Objeto Pedidos con la información actualizada del pedido.
     */
    public void actualizarCompleto(Pedidos pedido) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "UPDATE pedidos SET fecha_entrega = ?,  terminado = ? WHERE id_pedido = ?");
            sql.setString(1, pedido.getFecha());
            sql.setBoolean(2, pedido.getTerminado());
            sql.setInt(3, pedido.getIdPedido());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al actualizar pedido completamente: " + ex.getMessage());
        }
    }

    /**
     * Marca un pedido como inactivo (eliminación lógica) en la base de datos.
     * Verifica primero si el pedido está asociado a una factura para evitar eliminación.
     * 
     * @param idPedido Identificador único del pedido a marcar como inactivo.
     * @throws SQLException Si el pedido está asociado a una factura o si ocurre un error en la base de datos.
     */
    public void eliminar(int idPedido) throws SQLException {
      try {
            con.MetodoConectar();

            // Verificar si el pedido está asociado a una factura
            sql = con.con.prepareStatement(
                "SELECT COUNT(*) FROM factura WHERE fk_pedido = ?"
            );
            sql.setInt(1, idPedido);
            ResultSet rs = sql.executeQuery();
            int count = 0;
            if (rs.next()) {
                count = rs.getInt(1);
            }
            rs.close();
            sql.close();

            if (count > 0) {
                throw new SQLException("No se puede marcar el pedido como inactivo porque está asociado a una factura.");
            }

            // Actualiza el campo estado a 2 para marcar el pedido como inactivo
            sql = con.con.prepareStatement(
                "UPDATE pedidos SET fk_estado = 2 WHERE id_pedido = ?"
            );
            sql.setInt(1, idPedido);
            sql.executeUpdate();

            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al realizar eliminación segura de pedido: " + ex.getMessage());
            throw ex; // Relanzar la excepción para que el llamador la maneje
        }
    }
    

    

    /**
     * Obtiene todos los pedidos activos (fk_estado = 1) registrados en la base de datos.
     * 
     * @return Lista de objetos Pedidos con la información de los pedidos activos.
     */
    public List<Pedidos> obtenerTodos() {
        List<Pedidos> pedidos = new ArrayList<>();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM pedidos where fk_estado = 1");
            ResultSet rs = sql.executeQuery();
            while (rs.next()) {
                Pedidos pedido = new Pedidos(
                    rs.getInt("id_pedido"),
                    rs.getString("fecha_entrega"),
                    rs.getBoolean("terminado"),
                    rs.getInt("fk_venta"),
                        rs.getInt("fk_estado")
                );
                pedidos.add(pedido);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener todos los pedidos: " + ex.getMessage());
        }
        return pedidos;
    }
    
    /**
     * Obtiene la cantidad de pedidos no terminados agrupados por fecha de entrega.
     * 
     * @return Lista de mapas, cada uno con la fecha de entrega y la cantidad de pedidos no terminados.
     */
    public List<Map<String, Object>> obtenerCantidadNoTerminadosPorFecha() {
    List<Map<String, Object>> resultado = new ArrayList<>();

    try {
        
        con.MetodoConectar();

        PreparedStatement ps = con.con.prepareStatement(
            "SELECT fecha_entrega, COUNT(*) AS cantidad " +
            "FROM pedidos WHERE terminado = false  and fk_estado = 1 " +
            "GROUP BY fecha_entrega"
        );

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("fecha", rs.getString("fecha_entrega")); // o rs.getDate() si prefieres
            fila.put("cantidad", rs.getInt("cantidad"));
            resultado.add(fila);
        }

        rs.close();
        ps.close();
        con.con.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    return resultado;
}
    
    
    /**
     * Obtiene información detallada de pedidos para una fecha de entrega específica.
     * Incluye el nombre del cliente, valor, productos asociados y estado del pedido.
     * 
     * @param fecha Fecha de entrega de los pedidos a consultar.
     * @return Lista de objetos PedidoInfo con la información detallada de los pedidos.
     */
    public  List<PedidoInfo> obtenerPorFecha(String fecha) {
    List<PedidoInfo> lista = new ArrayList<>();

    try {
        
        con.MetodoConectar();
        
        PreparedStatement sql = con.con.prepareStatement("SELECT p.fecha_entrega,  p.id_pedido , v.nombre_cliente, v.valor, " +
    "GROUP_CONCAT(CONCAT(vp.cantidad, ' canastas de ', pa.nombre) SEPARATOR '\n') AS productos, " +
    "p.terminado " +
    "FROM pedidos p " +
    "JOIN ventas v ON p.fk_venta = v.id_venta " +
    "JOIN venta_productos vp ON vp.fk_venta = v.id_venta " +
    "JOIN productos_almacenados pa ON vp.fk_producto = pa.id_producto " +
    "WHERE p.fecha_entrega = ? AND p.fk_estado = 1 " +
    "GROUP BY p.id_pedido" );
        sql.setString(1, fecha);
        ResultSet rs =  sql.executeQuery();

        while (rs.next()) {
            PedidoInfo pedido = new PedidoInfo();
            pedido.setCliente(rs.getString("nombre_cliente"));
            pedido.setValor(rs.getDouble("valor"));
            pedido.setProductos(rs.getString("productos")); // saltos de línea incluidos
            pedido.setTerminado(rs.getBoolean("terminado"));
            pedido.setIdPedido(rs.getInt("id_pedido"));
            pedido.setFechaEntrega(rs.getString("fecha_entrega"));

            lista.add(pedido);
        }

        rs.close();
        sql.close();
        
    } catch (Exception e) {
        e.printStackTrace();
    }

    return lista;
}
    
    /**
     * Obtiene información detallada de un pedido específico por su ID.
     * Incluye el nombre del cliente, valor, productos asociados y estado del pedido.
     * 
     * @param id Identificador único del pedido.
     * @return Lista de objetos PedidoInfo con la información detallada del pedido.
     */
    public  List<PedidoInfo> obtenerPorId(int id) {
    List<PedidoInfo> lista = new ArrayList<>();

    try {
        
        con.MetodoConectar();
        
        PreparedStatement sql = con.con.prepareStatement("SELECT p.fecha_entrega,  p.id_pedido , v.nombre_cliente, v.valor, " +
    "GROUP_CONCAT(CONCAT(vp.cantidad, ' canastas de ', pa.nombre) SEPARATOR '\n') AS productos, " +
    "p.terminado " +
    "FROM pedidos p " +
    "JOIN ventas v ON p.fk_venta = v.id_venta " +
    "JOIN venta_productos vp ON vp.fk_venta = v.id_venta " +
    "JOIN productos_almacenados pa ON vp.fk_producto = pa.id_producto " +
    "WHERE p.id_pedido = ? " +
    "GROUP BY p.id_pedido" );
        sql.setInt(1, id);
        ResultSet rs =  sql.executeQuery();

        while (rs.next()) {
            PedidoInfo pedido = new PedidoInfo();
            pedido.setCliente(rs.getString("nombre_cliente"));
            pedido.setValor(rs.getDouble("valor"));
            pedido.setProductos(rs.getString("productos")); // saltos de línea incluidos
            pedido.setTerminado(rs.getBoolean("terminado"));
            pedido.setIdPedido(rs.getInt("id_pedido"));
            pedido.setFechaEntrega(rs.getString("fecha_entrega"));

            lista.add(pedido);
        }

        rs.close();
        sql.close();
        
    } catch (Exception e) {
        e.printStackTrace();
    }

    return lista;
}
    
    /**
     * Obtiene la cantidad de pedidos terminados agrupados por fecha de entrega.
     * 
     * @return Lista de mapas, cada uno con la fecha de entrega y la cantidad de pedidos terminados.
     */
    public List<Map<String, Object>> obtenerCantidadTerminadaPorFecha() {
    List<Map<String, Object>> resultado = new ArrayList<>();

    try {
        
        con.MetodoConectar();

        PreparedStatement ps = con.con.prepareStatement(
            "SELECT fecha_entrega, COUNT(*) AS cantidad " +
            "FROM pedidos WHERE terminado = true and fk_estado = 1 " +
            "GROUP BY fecha_entrega"
        );

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("fecha", rs.getString("fecha_entrega")); // o rs.getDate() si prefieres
            fila.put("cantidad", rs.getInt("cantidad"));
            resultado.add(fila);
        }

        rs.close();
        ps.close();
        con.con.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    return resultado;
}
    
    /**
     * Obtiene información de un pedido activo por su ID, incluyendo el valor de la venta asociada.
     * 
     * @param idPedido Identificador único del pedido.
     * @return Lista de objetos PedidoVenta con la información del pedido y su valor.
     */
    public List<PedidoVenta> obtenerPedidoPorIdYEstado(int idPedido) {
        List<PedidoVenta> lista = new ArrayList<>();
        ResultSet rs;

        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "SELECT " +
                "    p.id_pedido, " +
                "    p.fecha_entrega, " +
                "    v.valor " +
                "FROM pedidos p " +
                "INNER JOIN ventas v ON p.fk_venta = v.id_venta " +
                "WHERE p.fk_estado = 1 AND p.id_pedido = ?"
            );
            sql.setInt(1, idPedido);

            rs = sql.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_pedido");
                String fechaEntrega = rs.getString("fecha_entrega");
                int valor = rs.getInt("valor");

                PedidoVenta pv = new PedidoVenta(id, fechaEntrega, valor);
                lista.add(pv);
            }

        } catch (SQLException ex) {
            System.out.println("Error al obtener pedido por ID y estado: " + ex);
        } finally {
            con.cerrar();
        }

        return lista;
    }
    
    /**
     * Obtiene los pedidos activos y terminados que no están asociados a una factura.
     * 
     * @return Lista de objetos Pedidos con la información de los pedidos sin factura.
     */
        public List<Pedidos> obtenerPedidosSinFactura() {
        List<Pedidos> pedidos = new ArrayList<>();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT p.id_pedido, p.fecha_entrega, p.terminado, p.fk_venta, p.fk_estado FROM pedidos p LEFT JOIN factura f ON p.id_pedido = f.fk_pedido WHERE f.id_factura IS NULL and p.fk_estado = 1 and terminado = 1");
            ResultSet rs = sql.executeQuery();
            
            while (rs.next()) {
                Pedidos pedido = new Pedidos(
                    rs.getInt("id_pedido"),
                    rs.getString("fecha_entrega"),
                    rs.getBoolean("terminado"),
                    rs.getInt("fk_venta"),
                    rs.getInt("fk_estado")
                );
                pedidos.add(pedido);
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener pedidos sin factura: " + ex.getMessage());
        }
        return pedidos;
    }
    
    
    
    
   
     
}
