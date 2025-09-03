/**
 * Paquete que contiene las clases de controladores REST para la gestión de facturas.
 */
package CONTROLADOR;

import MODELO.FacturaDAO;
import MODELO.Factura;
import MODELO.FacturaCompleta;
import MODELO.MedioDePago;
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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Controlador REST para gestionar operaciones CRUD y consultas relacionadas con facturas.
 * Proporciona endpoints para crear, actualizar y consultar facturas, así como obtener información del empleado asociado a un pedido.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
@Path("/factura")
@Secured
public class FacturaControlador {
    
    FacturaDAO facturaDAO = new FacturaDAO();
    
    /**
     * Endpoint REST para crear una nueva factura (POST).
     * 
     * @param factura Objeto Factura con los datos de la factura a crear.
     * @return Respuesta HTTP con estado 201 (CREATED) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("factura.crear")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response insertarFactura(Factura factura) {
        try {
            facturaDAO.insertar(factura);
            return Response.status(Response.Status.CREATED)
                    .entity("{\"mensaje\":\"Factura creada correctamente\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al crear factura: " + e.getMessage())
                    .build();
        }
    }
    
    
    
    
    
    
    
    /**
     * Endpoint REST para actualizar completamente una factura existente (PUT).
     * 
     * @param id Identificador único de la factura a actualizar, obtenido de la URL.
     * @param factura Objeto Factura con los datos actualizados.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarFacturaCompleto(@PathParam("id") int id, Factura factura) {
        try {
            // Establecer el ID del objeto
            factura.setIdFactura(id);

            facturaDAO.actualizarCompleto(factura);
            return Response.ok("Factura actualizada completamente").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al actualizar factura completamente: " + e.getMessage())
                    .build();
        }
    }
    
    
    
    
     /**
     * Endpoint REST para obtener todas las facturas asociadas a un pedido específico (GET).
     * 
     * @param idPedido Identificador único del pedido.
     * @return Lista de objetos FacturaCompleta con la información de las facturas asociadas al pedido,
     *         o una lista vacía si no se encuentran facturas.
     */
    
    @GET
    @Path("/{idPedido}")
    @Produces(MediaType.APPLICATION_JSON)
        public List<Map<String, Object>> obtenerFacturaPorPedido(@PathParam("idPedido")int idPedido) {
        List<Map<String, Object>>factura = null;
        try {
            factura = facturaDAO.obtenerPorPedido(idPedido);
            if (factura == null || factura.isEmpty()) {
                System.out.println("No se encontró factura para el pedido con ID: " + idPedido);
            }
        } catch (Exception e) {
            System.err.println("Error en FacturaController.obtenerFacturaPorPedido: " + e.getMessage());
            e.printStackTrace();
        }
        return factura;
    }
    @TienePermiso("factura.index")    
    @GET
    @Path("/MedioDePago")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllMediosDePago() {
        FacturaDAO  facturaDao = new FacturaDAO();

        try {
            List<MedioDePago> mediosDePago =  facturaDao.obtenerMediosDePago();
            if (mediosDePago.isEmpty()) {
                return Response.ok("[]").build(); // Devuelve array vacío si no hay datos
            }
            return Response.ok(mediosDePago).build();
        } catch (Exception e) {
           
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }    
        
        
        
       /**
     * Endpoint REST para obtener los datos del empleado asociado a un pedido (GET).
     * 
     * @param idPedido Identificador único del pedido.
     * @return Respuesta HTTP con estado 200 (OK) y los datos del empleado si se encuentra,
     *         404 (NOT_FOUND) si no se encuentra el empleado, o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("factura.index")
    @GET
    @Path("/empleado/{idPedido}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerEmpleadoPorPedido(@PathParam("idPedido") int idPedido) {
        Map<String, Object> empleado = null;
        try {
            empleado = facturaDAO.getEmpleadoByPedido(idPedido);
            if (empleado == null || empleado.isEmpty()) {
                System.out.println("No se encontró empleado para el pedido con ID: " + idPedido);
                return Response.status(Response.Status.NOT_FOUND)
                              .entity("No se encontró empleado para el pedido con ID: " + idPedido)
                              .build();
            }
            return Response.ok(empleado).build();
        } catch (Exception e) {
            System.err.println("Error en FacturaController.obtenerEmpleadoPorPedido: " + e.getMessage());
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity("Error al obtener el empleado: " + e.getMessage())
                          .build();
        }
    }    
}
