/**
 * Paquete que contiene las clases de controladores REST para la gestión de empresas.
 */
package CONTROLADOR;

import MODELO.EmpresaDAO;
import MODELO.Empresa;
import MODELO.EmpresaValidador;
import MODELO.Secured;
import MODELO.TienePermiso;
import MODELO.UsuarioValidaciones;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Controlador REST para gestionar operaciones CRUD relacionadas con empresas.
 * Proporciona endpoints para crear, actualizar y consultar empresas en la base de datos.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
@Path("/empresas")
@Secured
public class EmpresaControlador {
    
    EmpresaDAO empresaDAO = new EmpresaDAO();
    
    /**
     * Endpoint REST para crear una nueva empresa (POST).
     * 
     * @param empresa Objeto Empresa con los datos de la empresa a crear.
     * @return Respuesta HTTP con estado 201 (CREATED) si la operación es exitosa, o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response insertarEmpresa(Empresa empresa) {
        try {
            empresaDAO.insertar(empresa);
            return Response.status(Response.Status.CREATED)
                    .entity("Empresa creada correctamente")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al crear empresa: " + e.getMessage())
                    .build();
        }
    }
    
    
    
     /**
     * Endpoint REST para actualizar completamente una empresa existente (PUT).
     * Valida los datos de la empresa antes de realizar la actualización.
     * 
     * @param nit NIT de la empresa a actualizar, obtenido de la URL.
     * @param empresa Objeto Empresa con los datos actualizados.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa, 400 (BAD_REQUEST) si los datos no son válidos,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("empresa.editar")
    @PUT
    @Path("/{nit}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarEmpresaCompleto(@PathParam("nit") String nit, Empresa empresa) {
        try {
            // Establecer el NIT del objeto
            empresa.setNit(nit);
            
            
            
            String error = EmpresaValidador.validarEmpresa(empresa, empresaDAO);
               
               if(error != null){
                   
                   return Response.status(Response.Status.BAD_REQUEST)//se retorna un estado BAD_REQUEST
                           .entity("{\"error\": \"" + error + "\"}")//con el mensaje de error
                           .build();
               }

            empresaDAO.actualizarCompleto(empresa);
            return Response.ok("{\"mensaje\":\"Empresa actualizada completamente\"}")
               .type(MediaType.APPLICATION_JSON)
               .build();
} catch (Exception e) {
    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                   .entity("{\"error\":\"Error al actualizar empresa completamente: " + e.getMessage() + "\"}")
                   .type(MediaType.APPLICATION_JSON)
                   .build();
    }
    }
    
    
    
     
    /**
     * Endpoint REST para obtener todas las empresas registradas (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de empresas,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("empresa.index")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerTodasEmpresas() {
        try {
            List<Empresa> empresas = empresaDAO.obtenerTodos();
            return Response.ok(empresas).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener todas las empresas: " + e.getMessage())
                    .build();
        }
    }
    
    
}
