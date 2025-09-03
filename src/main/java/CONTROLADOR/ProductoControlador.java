/**
 * Paquete que contiene las clases de controladores REST para la gestión de productos.
 */
package CONTROLADOR;

import MODELO.ProductoDAO;
import MODELO.Empresa;
import MODELO.Producto;
import MODELO.ProductoValidaciones;
import MODELO.Secured;
import MODELO.TienePermiso;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import javax.servlet.ServletContext;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import static org.glassfish.jersey.internal.Errors.error;



/**
 * Controlador REST para gestionar operaciones CRUD y consultas relacionadas con productos.
 * Proporciona endpoints para crear, actualizar, eliminar y consultar productos, incluyendo el manejo de imágenes subidas.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
@Path("/productos")
@Secured
public class ProductoControlador {
     
    
    
    ProductoDAO productoDAO = new ProductoDAO();
    
    
    /**
     * Endpoint REST para crear un nuevo producto con una imagen (POST).
     * Recibe datos multipart/form-data, guarda la imagen en disco y registra el producto en la base de datos.
     * 
     * @param fileInputStream Flujo de entrada con los bytes de la imagen.
     * @param fileMetaData Metadatos de la imagen, incluyendo el nombre del archivo.
     * @param nombreStr Nombre del producto.
     * @param pesoStr Peso del producto como cadena.
     * @param cantidadStr Cantidad en stock del producto como cadena.
     * @param precioStr Precio del producto como cadena.
     * @param context Contexto del servlet para acceder a la configuración del servidor.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         400 (BAD_REQUEST) si la validación falla, o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("productos.crear")
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON) //Como se le va hacer una peticion de FormData entonces necesitamos recibir parametros del tipo form data
    public Response insertarProducto(@FormDataParam("imagen") InputStream fileInputStream, //Aca se obtiene como tal la imagen en bytes 
            @FormDataParam("imagen") FormDataContentDisposition fileMetaData, //Aca se obtienen los metadatos 
            @FormDataParam("nombre") String nombreStr,
            @FormDataParam("peso") String pesoStr, //Se obtiene el peso 
            @FormDataParam("cantidad") String cantidadStr, //Se obtiene la cantidad 
            @FormDataParam("precio") String precioStr,
            @Context ServletContext context) {   //Se obtiene el precio 
            
                 
                    
             try {
            // 1. Guardar imagen
            String ruta = "D:/ImagenesGuardadas/";
            String nombreArchivo = System.currentTimeMillis() + "_" + fileMetaData.getFileName(); //Devuelve el tiempo actual en milisegundos(para obtener un valor unico) se concatena con "_" y despues el nombre del archivo 
            String rutaFinal = ruta + nombreArchivo; //Se almacena la ruta final 
            
           
            
            File archivo = new File(rutaFinal); //Define como se va a llamar el archivo y donde se va a guardar 
            
            // Guardar la imagen en disco
            Files.copy(fileInputStream, Paths.get(rutaFinal), StandardCopyOption.REPLACE_EXISTING);
            
            String urlImagen = "http://localhost:8080/imagenes_externas/" + nombreArchivo;
            
            // 3. Convertir valores numéricos
            int peso = Integer.parseInt(pesoStr);
            int cantidad = Integer.parseInt(cantidadStr);
            double precio = Double.parseDouble(precioStr);
           

            // 4. Guardar en la base de datos
            String respuesta = productoDAO.insertarProducto(urlImagen,nombreStr, peso, cantidad, precio);

            if(respuesta != ""){
              
                throw new IllegalArgumentException(respuesta);
            }
            
            return Response.ok("{\"message\": \"Producto registrado correctamente\"}").build();

        } catch (Exception e) {
            return Response.status(500).entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }
        
    }
    
    
    
    /**
     * Endpoint REST para actualizar completamente un producto existente (PUT).
     * 
     * @param id Identificador único del producto a actualizar, obtenido de la URL.
     * @param producto Objeto Producto con los datos actualizados.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("productos.modificar")
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response actualizarProductoCompleto(@PathParam("id") int id, Producto producto) {
        try {
            // Establecer el ID del objeto
            producto.setIdProducto(id);
              
            
            
            
            productoDAO.actualizarCompleto(producto);
            return Response.ok("{\"message\":\"Producto actualizado completamente\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al actualizar producto completamente: %s\"}" + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Endpoint REST para eliminar un producto (DELETE).
     * Verifica si el producto tiene ventas asociadas antes de eliminarlo.
     * 
     * @param id Identificador único del producto a eliminar.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         400 (BAD_REQUEST) si el producto tiene ventas asociadas,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("producto.eliminar")
    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response eliminarProducto(@PathParam("id") int id) {
        try {
            boolean resultado = productoDAO.eliminar(id);
            
            if(resultado == false){
              return Response.status(400)
                    .entity("{\"error\": \"No se puede eliminar un producto si tiene una venta asociada\"} ")
                    .build();
            }
            
            
            return Response.ok("{\"message\": \"Producto eliminado correctamente\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error al eliminar producto: " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Endpoint REST para obtener todos los productos registrados (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de productos,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("productos.index")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerTodosProductos() {
        try {
            List<Producto> productos = productoDAO.obtenerTodos();
            return Response.ok(productos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener todos los productos: " + e.getMessage())
                    .build();
        }
    }
    
     /**
     * Endpoint REST para obtener un producto específico por su ID (GET).
     * 
     * @param id Identificador único del producto.
     * @return Respuesta HTTP con estado 200 (OK) y la lista de productos (que debería contener un solo producto),
     *         404 (NOT_FOUND) si no se encuentra, o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("productos.index")
   @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerProductoPorId(@PathParam("id") int id) {
        try {
            List<Producto> producto = productoDAO.obtenerPorId(id);
            
            if (producto == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Producto no encontrada con ID: " + id)
                        .build();
            }
            return Response.ok(producto).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener empresa: " + e.getMessage())
                    .build();
        }
    }
    
    

    private ProductoDAO dao = new ProductoDAO();
    @TienePermiso("productos.index")
    @GET
    @Path("/estado1")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerProductosEstado1() {
        List<Producto> productos = dao.obtenerProductosEstado1();
        return Response.ok(productos).build();
    }

    
    
    
    
}
