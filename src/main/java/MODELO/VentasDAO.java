/**
 * Paquete que contiene las clases de acceso a datos para la gestión de ventas.
 */
package MODELO;

import MODELO.Deudores;
import MODELO.ItemsVentas;
import MODELO.Venta;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD y consultas relacionadas con ventas en la base de datos.
 * Proporciona métodos para insertar, actualizar, eliminar y consultar ventas, así como obtener información de deudores y ventas sin pedidos asociados.
 * 
 * @author User
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class VentasDAO {
     
    conexion con = new conexion();
    
    PreparedStatement sql;
    
   
    
     /**
     * Inserta una nueva venta en la base de datos, incluyendo los productos asociados y actualizando el stock.
     * Calcula el valor total y el saldo total basado en los productos y la cantidad abonada.
     * 
     * @param venta Objeto Venta que contiene la información de la venta a insertar, incluyendo los productos asociados.
     */
    public void insertar(Venta venta) {
         
         try {
        con.MetodoConectar();

        // 1. Calcular saldo total
        int saldoTotal = 0;
        int valorTotal = 0;

    for (ItemsVentas item : venta.getProductos()) {
    int idProducto = item.getIdProducto();
    int cantidad = item.getCantidad();

    // Consulta el precio unitario desde la base de datos
    sql = con.con.prepareStatement("SELECT precio FROM productos_almacenados WHERE id_producto = ?");
    sql.setInt(1, idProducto);
    ResultSet rs = sql.executeQuery();
    
    if (rs.next()) {
        double precioUnitario = rs.getDouble("precio");

        double subtotal = precioUnitario * cantidad;
        valorTotal += subtotal;
        
     
    }
    venta.setValor(valorTotal);
    } 
    
    int cantidadAbonado = venta.getCantidadAbonado();
    System.out.print(cantidadAbonado);
    saldoTotal = valorTotal - cantidadAbonado;
        
    venta.setSaldoTotal(saldoTotal);
        
        
        
        
        // 2. Insertar en ventas_del_dia
        sql = con.con.prepareStatement(
            "INSERT INTO ventas(valor, cantidad_abonado, fecha, fk_usuario, saldo_total, nombre_cliente , fk_estado) VALUES (?, ?, ?, ?, ?, ?, ?)", 
            PreparedStatement.RETURN_GENERATED_KEYS
        );

        sql.setDouble(1, venta.getValor());
        sql.setInt(2, venta.getCantidadAbonado());
        sql.setString(3, venta.getFechaHora());
        sql.setInt(4, venta.getFkUsuarios());
        sql.setDouble(5, venta.getSaldoTotal()); // Usamos el saldo calculado
        sql.setString(6, venta.getNombreCliente());
        sql.setInt(7, 1);

        sql.executeUpdate();
   
        // 3. Obtener ID generado
        ResultSet rs = sql.getGeneratedKeys();
        int idVentaGenerado = 0;
        if (rs.next()) {
            idVentaGenerado = rs.getInt(1);
        }
        
        // 4. Insertar productos vendidos
        for (ItemsVentas item : venta.getProductos()) {
            PreparedStatement psDetalle = con.con.prepareStatement(
                "INSERT INTO venta_productos (fk_venta, fk_producto, cantidad) VALUES (?, ?, ?)"
            );
            psDetalle.setInt(1, idVentaGenerado);
            psDetalle.setInt(2, item.getIdProducto());
            psDetalle.setInt(3, item.getCantidad());
            psDetalle.executeUpdate();
            
            // Actualizar stock en productos_almacenados
            PreparedStatement psUpdateStock = con.con.prepareStatement(
                "UPDATE productos_almacenados SET cantidad_en_stock = cantidad_en_stock - ? WHERE id_producto = ?"
            );
            psUpdateStock.setInt(1, item.getCantidad());
            psUpdateStock.setInt(2, item.getIdProducto());
            psUpdateStock.executeUpdate();
        }
        
        

        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("Error al insertar venta: " + ex.getMessage());
    }
            
            
        
    }
    
    /**
     * Actualiza una venta existente en la base de datos, incluyendo los productos asociados y ajustando el stock.
     * 
     * @param venta Objeto Venta con la información actualizada de la venta.
     */
    public void actualizar(Venta venta) {
        try {
            con.MetodoConectar();
             
             con.MetodoConectar();

        // 1️⃣ Obtener cantidades viejas antes de borrar
        Map<Integer, Integer> cantidadesViejas = new HashMap<>();
        PreparedStatement psCantidades = con.con.prepareStatement(
            "SELECT fk_producto, cantidad FROM venta_productos WHERE fk_venta = ?"
        );
        psCantidades.setInt(1, venta.getIdVenta());
        ResultSet rsCant = psCantidades.executeQuery();
        while (rsCant.next()) {
            cantidadesViejas.put(rsCant.getInt("fk_producto"), rsCant.getInt("cantidad"));
        }
        rsCant.close();
        psCantidades.close();

        // 2️⃣ Calcular valor total y saldo total
        int valorTotal = 0;
        for (ItemsVentas item : venta.getProductos()) {
            PreparedStatement psPrecio = con.con.prepareStatement(
                "SELECT precio FROM productos_almacenados WHERE id_producto = ?"
            );
            psPrecio.setInt(1, item.getIdProducto());
            ResultSet rsPrecio = psPrecio.executeQuery();

            if (rsPrecio.next()) {
                double precioUnit = rsPrecio.getDouble("precio");
                valorTotal += precioUnit * item.getCantidad();
            }
            rsPrecio.close();
            psPrecio.close();
        }
        venta.setValor(valorTotal);
        venta.setSaldoTotal(valorTotal - venta.getCantidadAbonado());

        // 3️⃣ Actualizar la venta principal
        PreparedStatement psVenta = con.con.prepareStatement(
            "UPDATE ventas SET valor = ?, cantidad_abonado = ?, fecha = ?, fk_usuario = ?, saldo_total = ?, nombre_cliente = ? WHERE id_venta = ?"
        );
        psVenta.setDouble(1, venta.getValor());
        psVenta.setInt(2, venta.getCantidadAbonado());
        psVenta.setString(3, venta.getFechaHora());
        psVenta.setInt(4, venta.getFkUsuarios());
        psVenta.setInt(5, venta.getSaldoTotal());
        psVenta.setString(6, venta.getNombreCliente());
        psVenta.setInt(7, venta.getIdVenta());
        psVenta.executeUpdate();
        psVenta.close();

        // 4️⃣ Borrar productos antiguos
        PreparedStatement psDelete = con.con.prepareStatement(
            "DELETE FROM venta_productos WHERE fk_venta = ?"
        );
        psDelete.setInt(1, venta.getIdVenta());
        psDelete.executeUpdate();
        psDelete.close();

        // 5️⃣ Insertar productos nuevos y ajustar stock
        for (ItemsVentas item : venta.getProductos()) {
            PreparedStatement psInsert = con.con.prepareStatement(
                "INSERT INTO venta_productos (fk_venta, fk_producto, cantidad, fk_estado) VALUES (?, ?, ?, ?)"
            );
            psInsert.setInt(1, venta.getIdVenta());
            psInsert.setInt(2, item.getIdProducto());
            psInsert.setInt(3, item.getCantidad());
            psInsert.setInt(4, 1);
            psInsert.executeUpdate();
            psInsert.close();

            // Calcular diferencia de stock
            int cantidadVieja = cantidadesViejas.getOrDefault(item.getIdProducto(), 0);
            int diferencia = item.getCantidad() - cantidadVieja;

            PreparedStatement psAjustarStock = con.con.prepareStatement(
                "UPDATE productos_almacenados SET cantidad_en_stock = cantidad_en_stock - ? WHERE id_producto = ?"
            );
            psAjustarStock.setInt(1, diferencia);
            psAjustarStock.setInt(2, item.getIdProducto());
            psAjustarStock.executeUpdate();
            psAjustarStock.close();
        }

        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("Error al actualizar venta: " + ex.getMessage());
    }
    }
    
    
    /**
     * Marca una venta como inactiva (eliminación lógica) en la base de datos.
     * Verifica primero si la venta está asociada a un pedido para evitar eliminación.
     * 
     * @param idVenta Identificador único de la venta a marcar como inactiva.
     * @throws SQLException Si la venta está asociada a un pedido o si ocurre un error en la base de datos.
     */
        public void eliminar(int idVenta) throws SQLException {
        try {
            con.MetodoConectar();

            // Verificar si la venta está asociada a un pedido
            sql = con.con.prepareStatement(
                "SELECT COUNT(*) FROM pedidos WHERE fk_venta = ?"
            );
            sql.setInt(1, idVenta);
            ResultSet rs = sql.executeQuery();
            int count = 0;
            if (rs.next()) {
                count = rs.getInt(1);
            }
            rs.close();
            sql.close();

            if (count > 0) {
                throw new SQLException("No se puede marcar la venta como inactiva porque está asociada a un pedido.");
            }

            // Actualiza el campo estado a 2 para marcar la venta como inactiva
            sql = con.con.prepareStatement(
                "UPDATE ventas SET fk_estado = 2 WHERE id_venta = ?"
            );
            sql.setInt(1, idVenta);
            sql.executeUpdate();

            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al realizar eliminación segura de venta: " + ex.getMessage());
            throw ex; // Relanzar la excepción para que el llamador la maneje
        }
    }

    
    
    /**
     * Obtiene todas las ventas activas (fk_estado = 1) asociadas a un usuario específico.
     * 
     * @param fkUsuario Identificador del usuario cuyas ventas se desean consultar.
     * @return Lista de objetos Venta con la información de las ventas activas, incluyendo los productos asociados.
     */
    public List<Venta> obtenerTodas(int fkUsuario) {
        ProductoVentaDAO productoVenta = new ProductoVentaDAO();
        List<Venta> ventas = new ArrayList<>();
        
        try {
            con.MetodoConectar();
            
            sql = con.con.prepareStatement("SELECT * FROM ventas where fk_estado = 1 and fk_usuario = ? ");
            sql.setInt(1,fkUsuario);
            ResultSet rs = sql.executeQuery();
            while (rs.next()) {
                Venta venta = new Venta(
                    rs.getInt("id_venta"),
                    rs.getInt("valor"),
                    rs.getInt("cantidad_abonado"),
                    rs.getString("fecha"),
                    rs.getInt("fk_usuario"),
                    rs.getInt("saldo_total"),
                    rs.getString("nombre_cliente"),
                    rs.getInt("fk_estado")
                        
                );
                
                List<ItemsVentas> productos = productoVenta.obtenerProductosPorVenta(venta.getIdVenta());
                venta.setProductos(productos);
               
                ventas.add(venta);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener todas las ventas: " + ex.getMessage());
        }
        return ventas;
    }
    
    /**
     * Obtiene todas las ventas activas (fk_estado = 1) registradas en la base de datos.
     * 
     * @return Lista de objetos Venta con la información de todas las ventas activas, incluyendo los productos asociados.
     */
    public List<Venta> obtenerTodasVentas() {
    ProductoVentaDAO productoVenta = new ProductoVentaDAO();
    List<Venta> ventas = new ArrayList<>();
    
    try {
        con.MetodoConectar();
        
        // Consulta SQL para obtener todas las ventas
        sql = con.con.prepareStatement("SELECT * FROM ventas where fk_estado = 1");
        ResultSet rs = sql.executeQuery();
        while (rs.next()) {
            Venta venta = new Venta(
                rs.getInt("id_venta"),
                rs.getInt("valor"),
                rs.getInt("cantidad_abonado"),
                rs.getString("fecha"),
                rs.getInt("fk_usuario"),
                rs.getInt("saldo_total"),
                rs.getString("nombre_cliente"),
                rs.getInt("fk_estado")
            );
            
            // Obtener los productos asociados a la venta
            List<ItemsVentas> productos = productoVenta.obtenerProductosPorVenta(venta.getIdVenta());
            venta.setProductos(productos);
            
            ventas.add(venta);
        }
        rs.close();
        con.cerrar();
    } catch (SQLException ex) {
        System.out.println("Error al obtener todas las ventas: " + ex.getMessage());
    }
    return ventas;
}
    
    /**
     * Obtiene una venta específica por su ID.
     * 
     * @param idVenta Identificador único de la venta.
     * @return Lista de objetos Venta con la información de la venta, incluyendo los productos asociados, o una lista vacía si no se encuentra.
     */
     public List<Venta> obtenerPorId(int idVenta) {
          List<Venta> ventas = new ArrayList<>();
          ProductoVentaDAO productoVenta = new ProductoVentaDAO();
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT * FROM ventas WHERE id_venta = ?");
            sql.setInt(1, idVenta);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
               Venta venta = new Venta(
                    rs.getInt("id_venta"),
                    rs.getInt("valor"),
                    rs.getInt("cantidad_abonado"),
                    rs.getString("fecha"),
                    rs.getInt("fk_usuario"),
                    rs.getInt("saldo_total"),
                    rs.getString("nombre_cliente"),
                         rs.getInt("fk_estado")
                );
               
               List<ItemsVentas> productos = productoVenta.obtenerProductosPorVenta(venta.getIdVenta());
               venta.setProductos(productos);
               
            ventas.add(venta);
            }
            
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener venta: " + ex.getMessage());
        }
        return ventas;
    }
     
     /**
     * Obtiene la lista de clientes con deudas (saldo total mayor a 0) agrupados por nombre.
     * 
     * @return Lista de objetos Deudores con el nombre del cliente y el total de su deuda.
     */
    public List<Deudores> obtenerDeudores() {
    List<Deudores> deudores = new ArrayList<>();
    try {
        con.MetodoConectar();
        System.out.println("Obteniendo lista de deudores...");

        sql = con.con.prepareStatement(
            "SELECT nombre_cliente, SUM(saldo_total) AS deuda " +
            "FROM ventas " +
            "WHERE saldo_total > 0 AND fk_estado = 1 " +
            "GROUP BY nombre_cliente"
        );

        ResultSet rs = sql.executeQuery();
        while (rs.next()) {
            Deudores deudor = new Deudores(
                rs.getString("nombre_cliente"),
                rs.getInt("deuda")
            );
            deudores.add(deudor);
        }

        rs.close();
        con.cerrar();
    } catch (SQLException ex) {
        System.out.println("Error al obtener deudores: " + ex.getMessage());
    }
    return deudores;
}
    
    /**
     * Obtiene todas las ventas activas (fk_estado = 1) de un usuario que no están asociadas a un pedido.
     * 
     * @param fkUsuario Identificador del usuario cuyas ventas se desean consultar.
     * @return Lista de objetos Venta con la información de las ventas sin pedidos asociados, incluyendo los productos.
     */
public List<Venta> obtenerVentasSinPedido(int fkUsuario) {
    ProductoVentaDAO productoVenta = new ProductoVentaDAO();
    List<Venta> ventas = new ArrayList<>();

    try {
        con.MetodoConectar();

        // Consulta: trae ventas activas (fk_estado = 1), del usuario dado,
        // que no estén en la tabla pedidos
        sql = con.con.prepareStatement(
            "SELECT v.* " +
            "FROM ventas v " +
            "LEFT JOIN pedidos p ON v.id_venta = p.fk_venta " +
            "WHERE p.fk_venta IS NULL AND v.fk_estado = 1 AND v.fk_usuario = ?"
        );
        sql.setInt(1, fkUsuario);
        ResultSet rs = sql.executeQuery();

        while (rs.next()) {
            Venta venta = new Venta(
                rs.getInt("id_venta"),
                rs.getInt("valor"),
                rs.getInt("cantidad_abonado"),
                rs.getString("fecha"),
                rs.getInt("fk_usuario"),
                rs.getInt("saldo_total"),
                rs.getString("nombre_cliente"),
                rs.getInt("fk_estado")
            );

            // Obtener productos asociados a esta venta
            List<ItemsVentas> productos = productoVenta.obtenerProductosPorVenta(venta.getIdVenta());
            venta.setProductos(productos);

            ventas.add(venta);
        }

        rs.close();
        con.cerrar();
    } catch (SQLException ex) {
        System.out.println("Error al obtener ventas sin pedido: " + ex.getMessage());
    }
    return ventas;
}
     
     
}
