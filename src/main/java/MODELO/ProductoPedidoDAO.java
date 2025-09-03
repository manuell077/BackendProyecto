/**
 * Paquete que contiene las clases de acceso a datos para la gestión de relaciones entre productos y pedidos.
 */
package MODELO;

import MODELO.ProductoPedido;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD y consultas relacionadas con la tabla de relaciones entre productos y pedidos en la base de datos.
 * Proporciona métodos para insertar, actualizar, eliminar y consultar registros de la relación producto-pedido.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class ProductoPedidoDAO {
    // Instancia de la conexión a la base de datos
    conexion con = new conexion();
    // Objeto para trabajar con sentencias SQL
    PreparedStatement sql;
    
    
    /**
     * Inserta una nueva relación producto-pedido en la base de datos.
     * 
     * @param productoPedido Objeto ProductoPedido que contiene la información de la relación a insertar.
     */
    public void insertar(ProductoPedido productoPedido) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "INSERT INTO producto_pedidos (fk_producto, fk_pedidos, cantidad) " +
                "VALUES (?, ?, ?)");
            sql.setObject(1, productoPedido.getFkProducto());
            sql.setObject(2, productoPedido.getFkPedidos());
            sql.setObject(3, productoPedido.getCantidad());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al insertar relación producto-pedido: " + ex.getMessage());
        }
    }

    /**
     * Actualiza parcialmente una relación producto-pedido en la base de datos.
     * Solo actualiza los campos no nulos proporcionados en el objeto ProductoPedido.
     * 
     * @param productoPedido Objeto ProductoPedido con los datos a actualizar.
     */
    public void actualizarParcialmente(ProductoPedido productoPedido) {
        try {
            // Crear un mapa de campos no nulos
            Map<String, Object> fields = new HashMap<>();
            if (productoPedido.getCantidad() != null) fields.put("cantidad", productoPedido.getCantidad());

            // Si no hay campos para actualizar, salir
            if (fields.isEmpty()) {
                System.out.println("No hay campos para actualizar");
                return;
            }

            // Construir la consulta SQL dinámica
            String setClause = fields.keySet().stream()
                .map(field -> field + " = ?")
                .collect(Collectors.joining(", "));
            String query = "UPDATE producto_pedidos SET " + setClause + " WHERE fk_producto = ? AND fk_pedidos = ?";

            // Preparar y ejecutar la consulta
            con.MetodoConectar();
            sql = con.con.prepareStatement(query);
            int index = 1;
            for (Object value : fields.values()) {
                sql.setObject(index++, value);
            }
            sql.setInt(index++, productoPedido.getFkProducto());
            sql.setInt(index, productoPedido.getFkPedidos());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al actualizar relación producto-pedido: " + ex.getMessage());
        }
    }

    /**
     * Actualiza completamente una relación producto-pedido en la base de datos.
     * 
     * @param productoPedido Objeto ProductoPedido con la información actualizada de la relación.
     */
    public void actualizarCompleto(ProductoPedido productoPedido) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "UPDATE producto_pedidos SET cantidad = ? WHERE fk_producto = ? AND fk_pedidos = ?");
            sql.setObject(1, productoPedido.getCantidad());
            sql.setInt(2, productoPedido.getFkProducto());
            sql.setInt(3, productoPedido.getFkPedidos());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al actualizar relación producto-pedido completamente: " + ex.getMessage());
        }
    }

    /**
     * Elimina una relación producto-pedido de la base de datos.
     * 
     * @param fkProducto Identificador del producto asociado.
     * @param fkPedidos Identificador del pedido asociado.
     */
    public void eliminar(int fkProducto, int fkPedidos) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("DELETE FROM producto_pedidos WHERE fk_producto = ? AND fk_pedidos = ?");
            sql.setInt(1, fkProducto);
            sql.setInt(2, fkPedidos);
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al eliminar relación producto-pedido: " + ex.getMessage());
        }
    }

    /**
     * Obtiene una relación producto-pedido específica por sus IDs.
     * 
     * @param fkProducto Identificador del producto asociado.
     * @param fkPedidos Identificador del pedido asociado.
     * @return Objeto ProductoPedido con la información de la relación, o null si no se encuentra.
     */
    public ProductoPedido obtenerPorId(int fkProducto, int fkPedidos) {
        ProductoPedido productoPedido = null;
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM producto_pedidos WHERE fk_producto = ? AND fk_pedidos = ?");
            sql.setInt(1, fkProducto);
            sql.setInt(2, fkPedidos);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                productoPedido = new ProductoPedido(
                    rs.getInt("fk_producto"),
                    rs.getInt("fk_pedidos"),
                    rs.getInt("cantidad")
                );
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener relación producto-pedido: " + ex.getMessage());
        }
        return productoPedido;
    }

    /**
     * Obtiene todas las relaciones producto-pedido registradas en la base de datos.
     * 
     * @return Lista de objetos ProductoPedido con la información de todas las relaciones.
     */
    public List<ProductoPedido> obtenerTodos() {
        List<ProductoPedido> productoPedidosList = new ArrayList<>();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM producto_pedidos");
            ResultSet rs = sql.executeQuery();
            while (rs.next()) {
                ProductoPedido productoPedido = new ProductoPedido(
                    rs.getInt("fk_producto"),
                    rs.getInt("fk_pedidos"),
                    rs.getInt("cantidad")
                );
                productoPedidosList.add(productoPedido);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener todas las relaciones producto-pedido: " + ex.getMessage());
        }
        return productoPedidosList;
    }
    
}
