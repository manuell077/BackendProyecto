/**
 * Paquete que contiene las clases de acceso a datos para la gestión de relaciones entre productos y ventas.
 */

package MODELO;

import MODELO.ItemsVentas;
import MODELO.Producto;
import UTILS.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos (DAO) para gestionar consultas relacionadas con los productos asociados a una venta en la base de datos.
 * Proporciona métodos para obtener los productos vinculados a una venta específica.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class ProductoVentaDAO {
    // Instancia de la conexión a la base de datos
    conexion con = new conexion();
    // Objeto para trabajar con sentencias SQL
    PreparedStatement sql;
    // Objeto para almacenar resultados de consultas MySQL
    ResultSet rs;
    
    
    /**
     * Obtiene los productos asociados a una venta específica.
     * 
     * @param idVenta Identificador único de la venta.
     * @return Lista de objetos ItemsVentas con la información de los productos asociados a la venta.
     */
    public List<ItemsVentas> obtenerProductosPorVenta(int idVenta) {
      List<ItemsVentas> items = new ArrayList<>();
    

    try {
        con.MetodoConectar();
        
        sql = con.con.prepareStatement(
            "SELECT p.id_producto, p.nombre, p.precio, p.imagen, p.peso, p.cantidad_en_stock, vp.cantidad FROM venta_productos vp JOIN productos_almacenados p ON vp.fk_producto = p.id_producto WHERE vp.fk_venta = ?"
        );
        sql.setInt(1, idVenta);
        rs = sql.executeQuery();
        
        
        
        while (rs.next()) {
                
                ItemsVentas item = new ItemsVentas();
                item.setIdProducto(rs.getInt("id_producto"));  // Si tu clase ItemsVentas tiene `Producto producto`
                item.setCantidad(rs.getInt("cantidad"));
                item.setNombre(rs.getString("nombre"));
                items.add(item);
               
            
            
        }
    } catch (SQLException e) {
        System.out.println("Error al obtener productos por venta: " + e.getMessage());
    } 
        

    return items;
   }
    
    
}
