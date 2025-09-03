/**
 * Paquete que contiene las clases de controladores REST para la gestión de ventas.
 */

package CONTROLADOR;

import MODELO.VentasDAO;
import MODELO.Deudores;
import MODELO.Secured;
import MODELO.TienePermiso;
import MODELO.Venta;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Controlador REST para gestionar operaciones CRUD y consultas relacionadas con ventas.
 * Proporciona endpoints para crear, actualizar, eliminar y consultar ventas, así como obtener información de deudores y ventas sin pedido.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
@Path("/ventas")
@Secured
public class VentasControlador {
        
    VentasDAO ventasDAO = new VentasDAO();
    
    /**
     * Endpoint REST para obtener todas las ventas asociadas a un usuario específico (GET).
     * 
     * @param fkUsuario Identificador del usuario.
     * @return Respuesta HTTP con estado 200 (OK) y la lista de ventas si se encuentran,
     *         404 (NOT_FOUND) si no hay ventas para el usuario,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.index")
    @GET
    @Path("/usuario/{fkUsuario}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerVentasPorUsuario(@PathParam("fkUsuario") int fkUsuario) {
        try {
            List<Venta> ventas = ventasDAO.obtenerTodas(fkUsuario);

            if (ventas.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                               .entity("{\"error\":\"No se encontraron ventas para este usuario\"}")
                               .build();
            }

            return Response.ok(ventas).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\":\"Error en el servidor: " + e.getMessage() + "\"}")
                           .build();
        }
    }
    
    
    /**
     * Endpoint REST para obtener todas las ventas registradas (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de todas las ventas si se encuentran,
     *         404 (NOT_FOUND) si no hay ventas,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.index")
    @GET
    @Path("/todas")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerTodasVentas() {
    try {
        List<Venta> ventas = ventasDAO.obtenerTodasVentas();

        if (ventas.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                           .entity("{\"error\":\"No se encontraron ventas\"}")
                           .build();
        }

        return Response.ok(ventas).build();

    } catch (Exception e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                       .entity("{\"error\":\"Error en el servidor: " + e.getMessage() + "\"}")
                       .build();
    }
}
    
    /**
     * Endpoint REST para crear una nueva venta (POST).
     * 
     * @param venta Objeto Venta con los datos de la venta a registrar.
     * @return Respuesta HTTP con estado 201 (CREATED) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.crear")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response insertarVenta(Venta venta) {
       try {
            
            ventasDAO.insertar(venta);
            return Response.status(Response.Status.CREATED)
                           .entity("{\"message\":\"Venta registrada correctamente\"}").build();
        } catch (Exception e) {
            
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\":\"Error al registrar la venta: %s\"}" + e.getMessage()).build();
        }
    }
    
    
    
    
     /**
     * Endpoint REST para eliminar una venta (DELETE).
     * 
     * @param id Identificador único de la venta a eliminar.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.eliminar")
    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminarVenta(@PathParam("id") int id) {
    try {
        ventasDAO.eliminar(id);
        return Response.ok("{\"message\":\"Venta eliminada correctamente\"}").build();
    } catch (Exception e) {
        String errorJson = String.format("{\"error\":\"Error al eliminar venta: %s\"}", e.getMessage());
        return Response.status(500).entity(errorJson).build();
    }
}
    
    
    /**
     * Endpoint REST para actualizar completamente una venta existente (PUT).
     * 
     * @param id Identificador único de la venta, obtenido de la URL.
     * @param venta Objeto Venta con los datos actualizados.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.modificar")
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarVenta(@PathParam("id") int id, Venta venta) {
        try {
            // Establecer el ID del objeto
            venta.setIdVenta(id);

           
            ventasDAO.actualizar(venta);
            return Response.ok("{\"message\":\"Venta actualizada correctamente\"}").build();
        } catch (Exception e) {
            return Response.status(500)
                    .entity("{\"error\":\"Error al registrar la venta: %s\"}" + e.getMessage())
                    .build();
        }
    }
    
    
    /**
     * Endpoint REST para obtener una venta específica por su ID (GET).
     * 
     * @param id Identificador único de la venta.
     * @return Respuesta HTTP con estado 200 (OK) y la lista de ventas (que debería contener una sola venta),
     *         404 (NOT_FOUND) si no se encuentra, o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.index")
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
   public Response obtenerVentaPorId(@PathParam("id") int id) {
    try {
        VentasDAO ventaDAO = new VentasDAO();
        List<Venta> venta = ventaDAO.obtenerPorId(id);

        if (venta == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Venta no encontrada con ID: " + id)
                    .build();
        }

        return Response.ok(venta).build();

    } catch (Exception e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Error al obtener la venta: " + e.getMessage())
                .build();
    }
} 
   /**
     * Endpoint REST para obtener la lista de deudores (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de deudores,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */ 
   @TienePermiso("deudores.index")
   @GET
    @Path("/deudores")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerDeudas() {
    try {
        VentasDAO ventaDAO = new VentasDAO();
        List<Deudores> deudores = ventaDAO.obtenerDeudores();

        
        return Response.ok(deudores).build();

    } catch (Exception e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("\"message\":\"Error al obtener los deudores: " + e.getMessage() + "\"")
                .build();
    }
} 
    
    /**
     * Endpoint REST para obtener las ventas sin pedido asociadas a un usuario (GET).
     * 
     * @param fkUsuario Identificador del usuario.
     * @return Respuesta HTTP con estado 200 (OK) y la lista de ventas sin pedido,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("ventas.crear")
     @GET
    @Path("/sin-pedido/{fkUsuario}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerVentasSinPedido(@PathParam("fkUsuario") int fkUsuario) {
        try {
            VentasDAO ventaDAO = new VentasDAO();
            List<Venta> ventas = ventaDAO.obtenerVentasSinPedido(fkUsuario);

            return Response.ok(ventas).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener ventas sin pedido: " + e.getMessage())
                    .build();
        }
    }
   

    
}
