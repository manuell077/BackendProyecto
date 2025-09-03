/**
 * Paquete que contiene las clases de controladores REST para la gestión de relaciones entre productos y pedidos.
 */

package CONTROLADOR;

import MODELO.ProductoPedidoDAO;
import MODELO.ProductoPedido;
import MODELO.Secured;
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
 * Controlador REST para gestionar operaciones CRUD relacionadas con la relación entre productos y pedidos.
 * Proporciona endpoints para crear, actualizar (parcial y completamente), eliminar y consultar relaciones producto-pedido.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
@Path("/producto-pedido")
@Secured
public class ProductoPedidoControlador {
    
    ProductoPedidoDAO productoPedidoDAO = new ProductoPedidoDAO();
    
    // Instancia del DAO

    /**
     * Endpoint REST para crear una nueva relación producto-pedido (POST).
     * 
     * @param productoPedido Objeto ProductoPedido con los datos de la relación a crear.
     * @return Respuesta HTTP con estado 201 (CREATED) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response insertarProductoPedido(ProductoPedido productoPedido) {
        try {
            productoPedidoDAO.insertar(productoPedido);
            return Response.status(Response.Status.CREATED)
                    .entity("Relación producto-pedido creada correctamente")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al crear relación producto-pedido: " + e.getMessage())
                    .build();
        }
    }

        /**
     * Endpoint REST para actualizar parcialmente una relación producto-pedido existente (PATCH).
     * Valida que al menos un campo esté presente para la actualización.
     * 
     * @param fkProducto Identificador del producto, obtenido de la URL.
     * @param fkPedidos Identificador del pedido, obtenido de la URL.
     * @param productoPedido Objeto ProductoPedido con los datos a actualizar.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         400 (BAD_REQUEST) si no se proporciona un campo para actualizar,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @PATCH
    @Path("/{fkProducto}/{fkPedidos}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarProductoPedidoParcial(@PathParam("fkProducto") int fkProducto, 
                                                   @PathParam("fkPedidos") int fkPedidos, 
                                                   ProductoPedido productoPedido) {
        try {
            // Establecer los IDs del objeto
            productoPedido.setFkProducto(fkProducto);
            productoPedido.setFkPedidos(fkPedidos);

            // Validar que al menos un campo esté presente para actualizar
            if (productoPedido.getCantidad() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Se debe proporcionar al menos un campo para actualizar")
                        .build();
            }

            productoPedidoDAO.actualizarParcialmente(productoPedido);
            return Response.ok("Relación producto-pedido actualizada correctamente").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al actualizar relación producto-pedido: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Endpoint REST para actualizar completamente una relación producto-pedido existente (PUT).
     * 
     * @param fkProducto Identificador del producto, obtenido de la URL.
     * @param fkPedidos Identificador del pedido, obtenido de la URL.
     * @param productoPedido Objeto ProductoPedido con los datos actualizados.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @PUT
    @Path("/{fkProducto}/{fkPedidos}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarProductoPedidoCompleto(@PathParam("fkProducto") int fkProducto, 
                                                    @PathParam("fkPedidos") int fkPedidos, 
                                                    ProductoPedido productoPedido) {
        try {
            // Establecer los IDs del objeto
            productoPedido.setFkProducto(fkProducto);
            productoPedido.setFkPedidos(fkPedidos);

            productoPedidoDAO.actualizarCompleto(productoPedido);
            return Response.ok("Relación producto-pedido actualizada completamente").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al actualizar relación producto-pedido completamente: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Endpoint REST para eliminar una relación producto-pedido (DELETE).
     * 
     * @param fkProducto Identificador del producto, obtenido de la URL.
     * @param fkPedidos Identificador del pedido, obtenido de la URL.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @DELETE
    @Path("/{fkProducto}/{fkPedidos}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminarProductoPedido(@PathParam("fkProducto") int fkProducto, 
                                          @PathParam("fkPedidos") int fkPedidos) {
        try {
            productoPedidoDAO.eliminar(fkProducto, fkPedidos);
            return Response.ok("Relación producto-pedido eliminada correctamente").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al eliminar relación producto-pedido: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Endpoint REST para obtener una relación producto-pedido por sus IDs (GET).
     * 
     * @param fkProducto Identificador del producto, obtenido de la URL.
     * @param fkPedidos Identificador del pedido, obtenido de la URL.
     * @return Respuesta HTTP con estado 200 (OK) y el objeto ProductoPedido si se encuentra,
     *         404 (NOT_FOUND) si no se encuentra, o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @GET
    @Path("/{fkProducto}/{fkPedidos}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerProductoPedidoPorId(@PathParam("fkProducto") int fkProducto, 
                                              @PathParam("fkPedidos") int fkPedidos) {
        try {
            ProductoPedido productoPedido = productoPedidoDAO.obtenerPorId(fkProducto, fkPedidos);
            if (productoPedido == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Relación producto-pedido no encontrada con fk_producto: " + fkProducto + 
                                " y fk_pedidos: " + fkPedidos)
                        .build();
            }
            return Response.ok(productoPedido).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener relación producto-pedido: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Endpoint REST para obtener todas las relaciones producto-pedido registradas (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de relaciones producto-pedido,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerTodosProductoPedidos() {
        try {
            List<ProductoPedido> productoPedidos = productoPedidoDAO.obtenerTodos();
            return Response.ok(productoPedidos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener todas las relaciones producto-pedido: " + e.getMessage())
                    .build();
        }
    }
    
    
}
