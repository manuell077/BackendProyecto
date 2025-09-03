/**
 * Paquete que contiene las clases de controladores REST para la gestión de pedidos.
 */
package CONTROLADOR;

import MODELO.PedidosDAO;
import MODELO.PedidoInfo;
import MODELO.PedidoVenta;
import MODELO.Pedidos;
import MODELO.Secured;
import MODELO.TienePermiso;
import java.util.List;
import java.util.Map;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Controlador REST para gestionar operaciones CRUD y consultas relacionadas con pedidos.
 * Proporciona endpoints para crear, actualizar, eliminar y consultar pedidos, así como obtener estadísticas y pedidos específicos.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
@Path("/pedidos")
@Secured
public class PedidosControlador {
    
    PedidosDAO pedidosDAO = new PedidosDAO();
    
    /**
     * Endpoint REST para crear un nuevo pedido (POST).
     * 
     * @param pedido Objeto Pedidos con los datos del pedido a crear.
     * @return Respuesta HTTP con estado 201 (CREATED) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("pedidos.crear")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response insertarPedido(Pedidos pedido) {
        try {
            pedidosDAO.insertar(pedido);
            return Response.status(Response.Status.CREATED)
                    .entity("{\"message\":\"Pedido creado correctamente\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al crear pedido: %s\"}" + e.getMessage()+ "\"}")
                    .build();
        }
    }
    
    /**
     * Endpoint REST para obtener todos los pedidos sin factura asociada (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de pedidos sin factura,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("factura.index")
    @GET
    @Path("/sin-factura")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerPedidosSinFactura() {
        try {
            List<Pedidos> pedidos = pedidosDAO.obtenerPedidosSinFactura();
            return Response.ok(pedidos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\":\"Error al obtener pedidos: %s\"}" + e.getMessage() + "\"}")
                           .build();
        }
    }
    
   
    
     /**
     * Endpoint REST para actualizar completamente un pedido existente (PUT).
     * 
     * @param id Identificador único del pedido a actualizar, obtenido de la URL.
     * @param pedido Objeto Pedidos con los datos actualizados.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("pedidos.modificar")
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarPedidoCompleto(@PathParam("id") int id, Pedidos pedido) {
        try {
            // Establecer el ID del objeto
            pedido.setIdPedido(id);

            pedidosDAO.actualizarCompleto(pedido);
            return Response.ok("{\"message\":\"Pedido actualizado completamente\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al actualizar pedido completamente: %s\"}" + e.getMessage() + "\"}")
                    .build();
        }
    }
    
     /**
     * Endpoint REST para eliminar un pedido (DELETE).
     * 
     * @param id Identificador único del pedido a eliminar.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("pedidos.eliminar")
    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminarPedido(@PathParam("id") int id) {
        try {
            pedidosDAO.eliminar(id);
            return Response.ok("{\"message\":\"Pedido eliminado correctamente\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al eliminar pedido: " + e.getMessage() + "\"}")
                    .build();
        }
    }
    
    
    
    /**
     * Endpoint REST para obtener todos los pedidos registrados (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de todos los pedidos,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerTodosPedidos() {
        try {
            List<Pedidos> pedidos = pedidosDAO.obtenerTodos();
            return Response.ok(pedidos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al obtener todos los pedidos: " + e.getMessage() + "\"}")
                    .build();
        }
    }
    
    /**
     * Endpoint REST para obtener la cantidad de pedidos no terminados agrupados por fecha (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y una lista de mapas con la cantidad de pedidos no terminados por fecha,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("pedidos.index")
    @GET
    @Path("/no-terminados-por-fecha")
    @Produces(MediaType.APPLICATION_JSON)
   public Response obtenerCantidadNoTerminadosPorFecha() {
    try {
        
        List<Map<String, Object>> resultado = pedidosDAO.obtenerCantidadNoTerminadosPorFecha();
        return Response.ok(resultado).build();
    } catch (Exception e) {
        e.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                       .entity("{\"error\":\"Error al obtener la cantidad de pedidos no terminados por fecha: " 
                               + e.getMessage() + "\"}")
                       .build();
    }
}   
   
   /**
     * Endpoint REST para obtener la cantidad de pedidos terminados agrupados por fecha (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y una lista de mapas con la cantidad de pedidos terminados por fecha,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
   @TienePermiso("pedidos.index")
   @GET
   @Path("/terminados-fecha")
   @Produces(MediaType.APPLICATION_JSON)
   public Response obtenerCantidadTerminadosPorFecha() {
    try {
        
        List<Map<String, Object>> resultado = pedidosDAO.obtenerCantidadTerminadaPorFecha();
        return Response.ok(resultado).build();
    } catch (Exception e) {
        e.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                       .entity("{\"error\":\"Error al obtener la cantidad de pedidos  terminados por fecha: " 
                               + e.getMessage() + "\"}")
                       .build();
    }
}   
   
   
     
    /**
     * Endpoint REST para obtener pedidos por fecha específica (GET).
     * 
     * @param fecha Fecha en formato de cadena para filtrar los pedidos.
     * @return Respuesta HTTP con estado 200 (OK) y una lista de objetos PedidoInfo,
     *         o 500 (INTERNAL_SERVER_ERROR) con un mensaje JSON si ocurre un error.
     */
     @TienePermiso("pedidos.index")
     @GET
    @Path("/por-fecha/{fecha}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerPedidosPorFecha(@PathParam("fecha") String fecha) {
    try {
    List<PedidoInfo> pedidos = pedidosDAO.obtenerPorFecha(fecha);
    return Response.ok(pedidos).build();
    
    } catch (Exception e) {
    e.printStackTrace();
    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
               .entity("{\"error\":\"Error al obtener los pedidos por fecha.\"}")
               .type(MediaType.APPLICATION_JSON)
               .build();
    }
}   
    /**
     * Endpoint REST para obtener un pedido específico por su ID (GET).
     * Nota: Este endpoint tiene el mismo nombre que 'obtenerPedidosPorFecha' pero usa un ID en lugar de una fecha.
     * 
     * @param id Identificador único del pedido.
     * @return Respuesta HTTP con estado 200 (OK) y una lista de objetos PedidoInfo,
     *         o 500 (INTERNAL_SERVER_ERROR) con un mensaje JSON si ocurre un error.
     */
    @TienePermiso("pedidos.index")
    @GET
    @Path("/modificar/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerPedidosPorFecha(@PathParam("id") int id) {
    try {
    List<PedidoInfo> pedidos = pedidosDAO.obtenerPorId(id);
    return Response.ok(pedidos).build();
    
    } catch (Exception e) {
    e.printStackTrace();
    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
               .entity("{\"error\":\"Error al obtener los pedidos por fecha.\"}")
               .type(MediaType.APPLICATION_JSON)
               .build();
    }
}
    /**
     * Endpoint REST para obtener un pedido específico por su ID y estado (GET).
     * 
     * @param idPedido Identificador único del pedido.
     * @return Respuesta HTTP con estado 200 (OK) y una lista de objetos PedidoVenta si se encuentra,
     *         404 (NOT_FOUND) si no se encuentra un pedido con estado 1,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("pedidos.index")
     @GET
    @Path("/pedidoVenta/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerPedidoPorId(@PathParam("id") int idPedido) {
        PedidosDAO dao = new PedidosDAO();

        try {
            List<PedidoVenta> lista = dao.obtenerPedidoPorIdYEstado(idPedido);

            if (lista.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"mensaje\":\"No se encontró un pedido con estado 1 para ese ID\"}")
                        .build();
            }

            return Response.ok(lista).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al obtener pedido: " + e.getMessage() + "\"}")
                    .build();
        }
    }
    
    
    
    
    
    
}
