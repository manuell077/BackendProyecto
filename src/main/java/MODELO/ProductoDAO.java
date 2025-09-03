/**
 * Paquete que contiene las clases de acceso a datos para la gestión de productos.
 */
package MODELO;

import MODELO.Producto;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD y consultas relacionadas con productos en la base de datos.
 * Proporciona métodos para insertar, actualizar, eliminar y consultar productos, así como verificar su estado.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class ProductoDAO {
    // Instancia de la conexión a la base de datos
    conexion con = new conexion();
    // Objeto para trabajar con sentencias SQL
    PreparedStatement sql;
    
    /**
     * Inserta un nuevo producto en la base de datos o actualiza uno existente si está inactivo.
     * Verifica si el producto ya existe por su nombre y maneja el caso según su estado.
     * 
     * @param imagenUrl URL de la imagen del producto.
     * @param nombre Nombre del producto.
     * @param peso Peso del producto.
     * @param cantidad Cantidad en stock del producto.
     * @param precio Precio del producto.
     * @return String vacío si la operación es exitosa, o el mensaje de error en caso de fallo.
     * @throws SQLException Si el producto ya existe con estado activo.
     */
    public String insertarProducto(String imagenUrl,String nombre, int peso, int cantidad, double precio) {
        String respuesta = "";
        try {
            con.MetodoConectar(); // Conexión abierta
          
            
            
            String sqlCheck = "SELECT fk_estado FROM productos_almacenados WHERE nombre = ?";
        PreparedStatement psCheck = con.con.prepareStatement(sqlCheck);
        psCheck.setString(1, nombre);
        ResultSet rs = psCheck.executeQuery();

        if (rs.next()) {
            int estado = rs.getInt("fk_estado");

            if (estado == 1) {
                // Producto activo → lanzar error
                
                throw new SQLException("El producto ya existe con estado activo (1).");
            } else if (estado == 2) {
                // Producto en estado 2 → hacer UPDATE
                String sqlUpdate = "UPDATE productos_almacenados SET imagen = ?, peso = ?, cantidad_en_stock = ?, precio = ?, fk_estado = ? WHERE nombre = ?";
                PreparedStatement psUpdate = con.con.prepareStatement(sqlUpdate);
                psUpdate.setString(1, imagenUrl);
                psUpdate.setInt(2, peso);
                psUpdate.setInt(3, cantidad);
                psUpdate.setDouble(4, precio);
                psUpdate.setInt(5, 1); // Cambiamos a activo
                psUpdate.setString(6, nombre);
                psUpdate.executeUpdate();
                
            }
        } else {
            // Producto no existe → hacer INSERT
            String sqlInsert = "INSERT INTO productos_almacenados (imagen, peso, cantidad_en_stock, precio, nombre, fk_estado) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psInsert = con.con.prepareStatement(sqlInsert);
            psInsert.setString(1, imagenUrl);
            psInsert.setInt(2, peso);
            psInsert.setInt(3, cantidad);
            psInsert.setDouble(4, precio);
            psInsert.setString(5, nombre);
            psInsert.setInt(6, 1);
            psInsert.executeUpdate();
            
            
            
        }

    } catch (SQLException ex) {
        
        respuesta = String.valueOf(ex);
        
        return respuesta;
    } 
    
    return respuesta;    
}
    
    
    /**
     * Actualiza completamente la información de un producto en la base de datos.
     * 
     * @param producto Objeto Producto con la información actualizada del producto.
     */
    public void actualizarCompleto(Producto producto) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "UPDATE productos_almacenados SET imagen = ?, peso = ?, cantidad_en_stock = ?, precio = ?, nombre = ? " +
                "WHERE id_producto = ?");
            sql.setString(1, producto.getImagen());
            sql.setObject(2, producto.getPeso());
            sql.setObject(3, producto.getCantidadEnStock());
            sql.setObject(4, producto.getPrecio());
            sql.setString(5,producto.getNombre());
            sql.setInt(6, producto.getIdProducto());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al actualizar producto completamente: " + ex.getMessage());
        }
    }
    
    /**
     * Marca un producto como inactivo (eliminación lógica) en la base de datos.
     * Verifica primero si el producto tiene ventas asociadas para evitar eliminación.
     * 
     * @param idProducto Identificador único del producto.
     * @return true si la eliminación lógica es exitosa, false si el producto tiene ventas asociadas o si ocurre un error.
     */
    public boolean eliminar(int idProducto) {
        try {
        con.MetodoConectar();

        // 1. Verificar si el producto tiene una venta asociada
        PreparedStatement checkSql = con.con.prepareStatement(
            "SELECT COUNT(*) FROM venta_productos WHERE fk_producto = ?"
        );
        checkSql.setInt(1, idProducto);
        ResultSet rs = checkSql.executeQuery();

        if (rs.next() && rs.getInt(1) > 0) {
            // Tiene ventas asociadas → No se puede eliminar
            System.out.println("El producto tiene ventas asociadas y no se puede eliminar.");
            con.cerrar();
            return false;
        }

        // 2. Si no tiene ventas asociadas → Marcar como eliminado (fk_estado = 2)
        PreparedStatement sql = con.con.prepareStatement(
            "UPDATE productos_almacenados SET fk_estado = 2 WHERE id_producto = ?"
        );
        sql.setInt(1, idProducto);
        sql.executeUpdate();

        con.cerrar();
        return true;

    } catch (SQLException ex) {
        System.out.println("Error al realizar eliminación segura de producto: " + ex.getMessage());
        return false;
    }
        
    }
    
    /**
     * Obtiene todos los productos activos (fk_estado = 1) registrados en la base de datos.
     * 
     * @return Lista de objetos Producto con la información de los productos activos.
     */
    public List<Producto> obtenerTodos() {
        List<Producto> productos = new ArrayList<>();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM productos_almacenados where fk_estado = 1");
            ResultSet rs = sql.executeQuery();
            while (rs.next()) {
                Producto producto = new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getString("imagen"),
                    rs.getInt("peso"),
                    rs.getInt("cantidad_en_stock"),
                    rs.getInt("precio"),
                    rs.getInt("fk_estado")
                );
                productos.add(producto);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener todos los productos: " + ex.getMessage());
        }
        return productos;
    }
    
    
    
     /**
     * Obtiene un producto específico por su ID.
     * 
     * @param idProducto Identificador único del producto.
     * @return Lista de objetos Producto con la información del producto, o una lista vacía si no se encuentra.
     */
    
    public List<Producto> obtenerPorId(int idProducto) {
     List<Producto> productos = new ArrayList<>();
        
    try {
        con.MetodoConectar();
        sql = con.con.prepareStatement("SELECT * FROM productos_almacenados WHERE id_producto = ?");
        sql.setInt(1, idProducto);
        ResultSet rs = sql.executeQuery();

        if (rs.next()) {
           Producto producto = new Producto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("imagen"),
                rs.getInt("peso"),
                rs.getInt("cantidad_en_stock"),
                rs.getInt("precio"),
                rs.getInt("fk_estado")
            );
           
           productos.add(producto);
        }

        rs.close();
        con.cerrar();
    } catch (SQLException ex) {
        System.out.println("Error al obtener producto por ID: " + ex.getMessage());
    }
    return productos;
}
    
    
    /**
     * Obtiene todos los productos activos (fk_estado = 1) con información básica.
     * 
     * @return Lista de objetos Producto con la información de los productos activos.
     */
    public List<Producto> obtenerProductosEstado1() {
    List<Producto> lista = new ArrayList<>();
    try {
        con.MetodoConectar(); // Conexión a la BD
        
        sql = con.con.prepareStatement(
            "SELECT * FROM productos_almacenados WHERE fk_estado = 1"
        );
        ResultSet rs = sql.executeQuery();
        
        while (rs.next()) {
            Producto p = new Producto();
            p.setIdProducto(rs.getInt("id_producto"));
            p.setNombre(rs.getString("nombre"));
            p.setPrecio(rs.getInt("precio"));
            p.setEstado(rs.getInt("fk_estado"));
            lista.add(p);
        }
        
        rs.close();
        sql.close();
        con.cerrar();
        
    } catch (SQLException ex) {
        System.out.println("Error en obtenerProductosEstado1: " + ex);
    }
    return lista;
}
    
    
    
    
}
