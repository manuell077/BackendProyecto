/**
 * Paquete que contiene las clases de acceso a datos para la gestión de facturas.
 */
package MODELO;

import MODELO.Factura;
import MODELO.FacturaCompleta;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD y consultas relacionadas con facturas en la base de datos.
 * Proporciona métodos para insertar, actualizar, consultar facturas y obtener información detallada de facturas y empleados asociados.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class FacturaDAO {
    // Instancia de la conexión a la base de datos
    conexion con = new conexion();
    // Objeto para trabajar con sentencias SQL
    PreparedStatement sql;
    // Objeto para almacenar resultados de consultas MySQL
    ResultSet rs;
    
    
    /**
     * Inserta una nueva factura en la base de datos.
     * Calcula el valor total sumando el valor de la venta asociada al pedido y el IVA proporcionado.
     * 
     * @param factura Objeto Factura que contiene la información de la factura a insertar.
     */
    public void insertar(Factura factura) {
        try {
            con.MetodoConectar();
            
            sql = con.con.prepareStatement(
            "SELECT v.valor " +
            "FROM ventas v " +
            "JOIN pedidos p ON v.id_venta = p.fk_venta " +
            "WHERE p.id_pedido = ?"
            );
           sql.setInt(1, factura.getFkPedido());
           ResultSet rs = sql.executeQuery();

        int valorVenta = 0;
        if (rs.next()) {
            valorVenta = rs.getInt("valor");
        }

        // 2️⃣ Calcular valor total = valor venta + IVA
        int valorTotal = valorVenta + factura.getIva();
            
        factura.setValorTotal(valorTotal);
            
            
            sql = con.con.prepareStatement(
                "INSERT INTO factura (fecha, fk_medio_de_pago, iva, valor_total, fk_pedido) " +
                "VALUES (?, ?, ?, ?, ?)");
            sql.setString(1, factura.getFecha());
            sql.setInt(2, factura.getMedioDePago());
            sql.setObject(3, factura.getIva());
            sql.setObject(4, factura.getValorTotal());
            sql.setObject(5, factura.getFkPedido());
            
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al insertar factura: " + ex.getMessage());
        }
    }
    
    
    
     /**
     * Actualiza completamente la información de una factura en la base de datos.
     * 
     * @param factura Objeto Factura con la información actualizada de la factura.
     */
    public void actualizarCompleto(Factura factura) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "UPDATE factura SET fecha = ?, fk_medio_de_pago = ?, iva = ?, valor_total = ?, " +
                "fk_pedido = ? WHERE id_factura = ?");
            sql.setString(1, factura.getFecha());
            sql.setObject(2, factura.getMedioDePago());
            sql.setObject(3, factura.getIva());
            sql.setObject(4, factura.getValorTotal());
            sql.setObject(5, factura.getFkPedido());
            sql.setInt(9, factura.getIdFactura());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al actualizar factura completamente: " + ex.getMessage());
        }
    }
    
    
    
    /**
     * Obtiene una factura específica por su ID.
     * 
     * @param idFactura Identificador único de la factura.
     * @return Objeto Factura con la información de la factura, o null si no se encuentra.
     */
    public Factura obtenerPorId(int idFactura) {
        Factura factura = null;
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM factura WHERE id_factura = ?");
            sql.setInt(1, idFactura);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                factura = new Factura(
                    rs.getInt("id_factura"),
                    rs.getString("fecha"),
                    rs.getInt("fk_medio_de_pago"),
                    rs.getInt("iva"),
                    rs.getInt("valor_total"),
                    rs.getInt("fk_pedido")
                    
                );
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener factura: " + ex.getMessage());
        }
        return factura;
    }
    
    /**
     * Obtiene todas las facturas registradas en la base de datos.
     * 
     * @return Lista de objetos Factura con la información de todas las facturas.
     */
    public List<Factura> obtenerTodos() {
        List<Factura> facturas = new ArrayList<>();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM factura");
            ResultSet rs = sql.executeQuery();
            while (rs.next()) {
                Factura factura = new Factura(
                    rs.getInt("id_factura"),
                    rs.getString("fecha"),
                    rs.getInt("fk_medio_de_pago"),
                    rs.getInt("iva"),
                    rs.getInt("valor_total"),
                    rs.getInt("fk_pedido")
                );
                facturas.add(factura);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener todas las facturas: " + ex.getMessage());
        }
        return facturas;
    }
    
    /**
     * Obtiene la información completa de facturas asociadas a un pedido específico.
     * Incluye detalles de la factura, empresa, venta, pedido, y productos asociados.
     * 
     * @param idPedido Identificador único del pedido.
     * @return Lista de objetos FacturaCompleta con la información detallada de las facturas.
     */
    public List<Map<String, Object>> obtenerPorPedido(int idPedido) {
        
        List<Map<String, Object>> respuesta = new ArrayList<>();
        try {
            con.MetodoConectar(); // Establece la conexión

            String query = "SELECT " +
                          "    f.id_factura, f.fecha AS fecha_factura, mp.nombre AS nombre_medio_pago, f.iva, f.valor_total, " +
                          "    e.nit, e.nombre_empresa, " +
                          "    CONCAT('Calle ', d.calle, ' #', d.numero, ', Barrio ', d.barrio, ', ', m.municipio) AS direccion_empresa, " +
                          "    e.linea_de_atencion, e.correo_empresa, " +
                          "    v.id_venta, v.nombre_cliente, v.valor, v.cantidad_abonado, v.fecha AS fecha_venta, v.saldo_total, " +
                          "    p.id_pedido, p.fecha_entrega, " +
                          "    pr.id_producto, pr.nombre AS nombre_producto, vp.cantidad AS cantidad_producto, pr.precio " +
                          "FROM pedidos p " +
                          "JOIN ventas v ON p.fk_venta = v.id_venta " +
                          "JOIN datos_usuario du ON v.fk_usuario = du.cedula " +
                          "JOIN empresa e ON du.fk_nit = e.nit " +
                          "JOIN venta_productos vp ON v.id_venta = vp.fk_venta " +
                          "JOIN productos_almacenados pr ON vp.fk_producto = pr.id_producto " +
                          "JOIN factura f ON f.fk_pedido = p.id_pedido " +
                          "LEFT JOIN medio_de_pago mp ON f.fk_medio_de_pago = mp.id_medio_de_pago " +
                          "LEFT JOIN direccion d ON e.fk_direccion = d.id_direccion " +
                          "LEFT JOIN municipios m ON d.fk_municipio = m.id_municipio " +
                          "WHERE p.id_pedido = ?";
            sql = con.con.prepareStatement(query);
            sql.setInt(1, idPedido);
            rs = sql.executeQuery();

            while (rs.next()) {
                Map<String, Object> factura = new HashMap<>();
                factura.put("id_factura", rs.getInt("id_factura"));
                factura.put("fecha_factura", rs.getString("fecha_factura"));
                factura.put("nombre_medio_pago", rs.getString("nombre_medio_pago") != null ? rs.getString("nombre_medio_pago") : "Sin medio de pago");
                factura.put("iva", rs.getDouble("iva"));
                factura.put("valor_total", rs.getDouble("valor_total"));
                factura.put("nit", rs.getString("nit"));
                factura.put("nombre_empresa", rs.getString("nombre_empresa"));
                factura.put("direccion_empresa", rs.getString("direccion_empresa") != null ? rs.getString("direccion_empresa") : "Sin dirección");
                factura.put("linea_de_atencion", rs.getString("linea_de_atencion"));
                factura.put("correo_empresa", rs.getString("correo_empresa"));
                factura.put("id_venta", rs.getInt("id_venta"));
                factura.put("nombre_cliente", rs.getString("nombre_cliente"));
                factura.put("valor", rs.getDouble("valor"));
                factura.put("cantidad_abonado", rs.getDouble("cantidad_abonado"));
                factura.put("fecha_venta", rs.getString("fecha_venta"));
                factura.put("saldo_total", rs.getDouble("saldo_total"));
                factura.put("id_pedido", rs.getInt("id_pedido"));
                factura.put("fecha_entrega", rs.getString("fecha_entrega"));
                factura.put("id_producto", rs.getInt("id_producto"));
                factura.put("nombre_producto", rs.getString("nombre_producto"));
                factura.put("cantidad_producto", rs.getInt("cantidad_producto"));
                factura.put("precio", rs.getDouble("precio"));

                respuesta.add(factura);
            }

            rs.close();
            sql.close();
            con.cerrar();

        } catch (SQLException ex) {
            System.out.println("No se ha logrado realizar la consulta GET por " + ex.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("error", ex.getMessage());
            respuesta.add(error);
        }
        return respuesta;
    }
    
    /**
     * Obtiene la información del empleado asociado a un pedido.
     * 
     * @param idPedido Identificador único del pedido.
     * @return Mapa con los datos del empleado (cédula, dirección, teléfono, correo electrónico), o un mapa con un mensaje de error si falla.
     */
    public Map<String, Object> getEmpleadoByPedido(int idPedido) {
        Map<String, Object> respuesta = null;

        try {
            con.MetodoConectar(); // Se hace referencia a la conexión

            sql = con.con.prepareStatement("SELECT du.cedula, du.telefono, du.correo_electronico, " +
                          "CONCAT('Calle ', d.calle, ' #', d.numero, ', Barrio ', d.barrio, ', ', m.municipio) AS direccion_completa " +
                          "FROM pedidos p " +
                          "JOIN ventas v ON p.fk_venta = v.id_venta " +
                          "JOIN datos_usuario du ON v.fk_usuario = du.cedula " +
                          "LEFT JOIN direccion d ON du.fk_direccion = d.id_direccion " +
                          "LEFT JOIN municipios m ON d.fk_municipio = m.id_municipio " +
                          "WHERE p.id_pedido = ?");
            sql.setInt(1, idPedido);
            rs = sql.executeQuery();

            if (rs.next()) {
                respuesta = new HashMap<>();
                respuesta.put("cedula", rs.getInt("cedula"));
                respuesta.put("direccion", rs.getString("direccion_completa"));
                respuesta.put("telefono", rs.getLong("telefono"));
                respuesta.put("correo_electronico", rs.getString("correo_electronico"));
            }

            rs.close();
            sql.close();
            con.cerrar();

        } catch (SQLException ex) {
            System.out.println("No se ha logrado realizar la consulta GET por " + ex);
            respuesta = new HashMap<>();
            respuesta.put("error", ex.getMessage());
        }

        return respuesta;
    } 
    
    
    public List<MedioDePago> obtenerMediosDePago() {
        List<MedioDePago> mediosDePago = new ArrayList<>();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT id_medio_de_pago, nombre, fk_estado FROM medio_de_pago WHERE fk_estado = ?");
            sql.setInt(1, 1); // Filtrar solo por estado activo (id_estado = 1)
            ResultSet rs = sql.executeQuery();
            while (rs.next()) {
                MedioDePago medio = new MedioDePago(
                    rs.getInt("id_medio_de_pago"),
                    rs.getString("nombre"),
                    rs.getInt("fk_estado")
                );
                mediosDePago.add(medio);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener métodos de pago: " + ex.getMessage());
        }
        return mediosDePago;
    }
    
    
    
}
