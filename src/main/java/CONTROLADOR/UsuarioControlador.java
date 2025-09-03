/**
 * Paquete que contiene las clases de controladores REST para la gestión de usuarios.
 */

package CONTROLADOR;

import MODELO.DatosDAO;
import MODELO.Datos;
import MODELO.Municipios;
import MODELO.Secured;
import MODELO.TienePermiso;
import MODELO.TokenResponse;
import MODELO.UsuarioRol;
import MODELO.UsuarioValidaciones;
import MODELO.UsuarioService;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import com.auth0.jwt.JWT;
import java.util.Date;
import org.mindrot.jbcrypt.BCrypt;
import com.auth0.jwt.algorithms.Algorithm;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.sql.SQLException;




    /**
 * Controlador REST para gestionar operaciones CRUD y autenticación de usuarios.
 * Proporciona endpoints para registrar, autenticar, actualizar, eliminar y consultar usuarios.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */


    @Path("/usuarios")
    public class UsuarioControlador {
       // Clave secreta para la generación de tokens JWT (debe cambiarse en producción)
       private static final String SECRET_KEY = "manuel270905"; // Cambia esto por una clave segura
       private static final long EXPIRATION_TIME = 1200000; // 20 minutos en milisegundos
       private static final long REFRESH_TOKEN_EXPIRY = 7 * 24 * 60 * 60 * 1000; // 7 días

    /**
     * Endpoint REST para registrar un nuevo usuario (POST).
     * Valida los datos del usuario antes de insertarlos en la base de datos.
     * 
     * @param t Objeto Datos con la información del usuario a registrar.
     * @return Respuesta HTTP con estado 200 (OK) si el registro es exitoso,
     *         400 (BAD_REQUEST) si los datos no son válidos,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */ 

        @POST
        @Path("/registro")
        @Consumes(MediaType.APPLICATION_JSON)        
        @Produces(MediaType.APPLICATION_JSON) 
        public Response registrar(Datos t){
            //Se hace isntancia de la clase tramitante 
            DatosDAO tramitante = new DatosDAO();
            
            String respuesta;
            try{
               
               
               
               String error = UsuarioValidaciones.validarUsuario(t, tramitante);
               
               if(error != null){
                   
                   return Response.status(Response.Status.BAD_REQUEST)//se retorna un estado BAD_REQUEST
                           .entity("{\"error\": \"" + error + "\"}")//con el mensaje de error
                           .build();
               }
               System.out.println("Pase del if");
               respuesta = tramitante.insertar(t); //Se llama al metodo insertar 
               
               return Response.ok("{\"mensaje\": \"Registro exitoso\"}").build();//retorna un resposne "ok" con el map 
               
               
            }catch(Exception e){ 
                
               
                return Response.status(500).entity("{\"error\": \"Error en el servidor: " + e.getMessage() + "\"}" + e).build(); //Retorna un response de estado 500 que "es error de servidor" 
            }


        }
        
    
    
    /**
     * Endpoint REST para autenticar un usuario (POST).
     * Valida las credenciales (cédula y contraseña) y devuelve los datos del usuario si son correctas.
     * 
     * @param t Objeto Datos con la cédula y contraseña del usuario.
     * @return Respuesta HTTP con estado 200 (OK) y los datos del usuario si la autenticación es exitosa,
     *         400 (BAD_REQUEST) si los datos no son válidos,
     *         401 (UNAUTHORIZED) si las credenciales son incorrectas,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Datos t) {
        
        DatosDAO tramitante = new DatosDAO();
        
        UsuarioService serviceUsuario = new UsuarioService();
        
         String error = UsuarioValidaciones.validarLogin(t, tramitante);
           
         System.out.println(error);
               if(error != null){
                   
                   return Response.status(Response.Status.BAD_REQUEST)//se retorna un estado BAD_REQUEST
                           .entity("{\"error\": \"" + error + "\"}")//con el mensaje de error
                           .build();
               }
        
        
        
        Datos usuario = serviceUsuario.validarCredenciales(t.getCedula(), t.getPassword());
         
        
        
        
        if (usuario != null) {
            
           // Generar JWT
            String token = Jwts.builder()
                    .setSubject(String.valueOf(usuario.getCedula()))
                    .claim("rol", usuario.getRol())
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                    .signWith(SignatureAlgorithm.HS256, SECRET_KEY.getBytes())
                    .compact();
            
            // Generar refresh token
            String refreshToken = Jwts.builder()
                    .setSubject(String.valueOf(usuario.getCedula()))
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_EXPIRY))
                    .signWith(SignatureAlgorithm.HS256, SECRET_KEY.getBytes())
                    .compact();
            
            List<String> permiso = tramitante.obtenerPermisosPorRol(usuario.getRol());
            
            TokenResponse response = new TokenResponse(token, usuario,refreshToken,permiso);
            return Response.ok(response).build();
      
            
        } else {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\":\"Credenciales inválidas\"}")
                    .build();
        }
    }
    
    

    

        
        
     /**
     * Endpoint REST para obtener todos los usuarios con sus roles (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de usuarios con sus roles,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
     @GET
     @Produces(MediaType.APPLICATION_JSON)
     @Secured
     public Response obtener() {
     try {
        DatosDAO tramitante = new DatosDAO(); // Instancia del DAO
        List<UsuarioRol> lista = tramitante.obtener(); // Llamada al método DAO

        return Response.ok(lista).build(); // 200 OK con la lista en JSON

    } catch (Exception e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error\":\"Error al obtener datos: " + e.getMessage() + "\"}")
                .build();
    }
}
       
        
       
          /**
     * Endpoint REST para actualizar un usuario existente (PUT).
     * Valida los datos del usuario antes de realizar la actualización.
     * 
     * @param id Cédula del usuario a actualizar, obtenida de la URL.
     * @param t Objeto Datos con los datos actualizados del usuario.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         400 (BAD_REQUEST) si los datos no son válidos,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
       @TienePermiso("usuario.modificar")
       @PUT
       @Path("/{cedula}")
       @Secured
       @Consumes(MediaType.APPLICATION_JSON)
       @Produces(MediaType.APPLICATION_JSON)
       public Response Actualizar(@PathParam("cedula") int id,Datos t){ //recibe como parametros el query params cedula y el objeto Tramitante 
           t.setCedula(id); //Se le envia al objeto tramitante la cedula 
           
           DatosDAO tramitante = new DatosDAO(); //Se realiza la instancia de la clase 
           
           try{
               
               String error = UsuarioValidaciones.validarUsuarioActualizacion(t, tramitante);
               
               if(error != null){
                   
                   return Response.status(Response.Status.BAD_REQUEST)//se retorna un estado BAD_REQUEST
                           .entity("{\"error\": \"" + error + "\"}")//con el mensaje de error
                           .build();
               }
               
               
              tramitante.actualizar(t); //Se obtiene el metodo y se le envia como argumeto el objeto 
               
               return Response.ok("{\"mensaje\": \"Se ha realizado correctamente la actualización\"}").build(); //Mensaje de que esta todo bien 
           
           }catch(Exception ex){
            
             
             return  Response.status(500).entity("{\"error\": \"Ocurrió un error en el servidor: " + ex.getMessage() + "\"}").build(); //Mensaje de que ha sucedido una excepcion 
           }
           
       
       }
       
       
       /**
     * Endpoint REST para eliminar un usuario (DELETE).
     * 
     * @param id Cédula del usuario a eliminar, obtenida de la URL.
     * @return Respuesta HTTP con estado 200 (OK) si la operación es exitosa,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
       @TienePermiso("usuario.eliminar")
       @DELETE
       @Path("/{cedula}")
       @Secured
       @Consumes(MediaType.APPLICATION_JSON) //Recibe un json 
       @Produces(MediaType.APPLICATION_JSON) //Envia  un texto plano
       public Response eliminar(@PathParam("cedula") int id){
           
           DatosDAO tramitante = new DatosDAO();//Instancia de la clase tramitante 
           try{
               
               tramitante.eliminar(id); //Se obtiene el metodo eliminar y se le pasa como argumento  la cedula
                
             return Response.ok("{ \"mensaje\": \"Se ha realizado correctamente la eliminación del registro\" }").build(); //Mensaje de que todo ha salido bien 
                   
           }catch(Exception ex){
           
              return Response.status(500).entity("{ \"error\": \"" + ex.getMessage() + "\" }").build(); //Mensaje de error en el que se ha producido una excepcion 
            
           }
           
           
       
       }       
       
       
       /**
     * Endpoint REST para obtener un usuario específico por su cédula (GET).
     * 
     * @param cedula Cédula del usuario a consultar.
     * @return Respuesta HTTP con estado 200 (OK) y los datos del usuario si se encuentra,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
      @TienePermiso("usuario.index")
      @GET
      @Path("/{cedula}")
      @Secured
      @Produces(MediaType.APPLICATION_JSON)
      public Response obtenerUsuarioPorId(@PathParam("cedula") int cedula) {
          
        DatosDAO tramitante = new DatosDAO();//Instancia de la clase tramitante 
        
        try {
            Datos usuario = tramitante.obtenerPorId(cedula);

            
                return Response.ok(usuario).build(); // 200 OK con el usuario
            

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al obtener usuario: " + e.getMessage() + "\"}")
                    .build();
        }
    }
      /**
     * Endpoint REST para obtener todos los usuarios con rol 2 (GET).
     * 
     * @return Respuesta HTTP con estado 200 (OK) y la lista de usuarios con rol 2.
     */
      
       @GET
    @Path("/rol2")
    @Secured   
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerUsuariosRol2() {
        DatosDAO dao = new DatosDAO();
        List<Datos> usuarios = dao.obtenerUsuariosRol2();
        return Response.ok(usuarios).build();
    }
    
     /**
     * Endpoint REST para obtener todos los usuarios excepto el especificado por cédula (GET).
     * 
     * @param cedula Cédula del usuario a excluir.
     * @return Respuesta HTTP con estado 200 (OK) y la lista de usuarios excluyendo el especificado,
     *         o 500 (INTERNAL_SERVER_ERROR) si ocurre un error.
     */
    @TienePermiso("usuario.index")
    @GET
    @Path("/excepto/{cedula}")
    @Secured
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenerUsuariosExcepto(@PathParam("cedula") String cedula) {
        DatosDAO dao = new DatosDAO();
        try {
            List<Datos> usuarios = dao.obtenerUsuariosExcepto(cedula);

            return Response.ok(usuarios).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al obtener usuario: " + e.getMessage() + "\"}")
                    .build();
        }
    }
    
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/municipios")
    public Response obtenerMunicicpios() {
        DatosDAO dao = new DatosDAO();
        try {
            List<Municipios> muni = dao.obtenerMunicipios();
            return Response.ok(muni).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al obtener municipios: " + e.getMessage() + "\"}")
                    .build();
        }
    }
    
    
    
    @TienePermiso("usuario.index")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/municipiosAutenticados")
    @Secured
    public Response obtenerMunicicpiosAutenticados() {
        DatosDAO dao = new DatosDAO();
        try {
            List<Municipios> muni = dao.obtenerMunicipios();
            return Response.ok(muni).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Error al obtener municipios: " + e.getMessage() + "\"}")
                    .build();
        }
    }
    @TienePermiso("usuario.crear")
        @POST
        @Path("/registro-admin")
        @Secured
        @Consumes(MediaType.APPLICATION_JSON)        
        @Produces(MediaType.APPLICATION_JSON) 
        public Response registrarAdmin(Datos t){
            //Se hace isntancia de la clase tramitante 
            DatosDAO tramitante = new DatosDAO();
            
            String respuesta;
            try{
               
               
               
               String error = UsuarioValidaciones.validarUsuario(t, tramitante);
               
               if(error != null){
                   
                   return Response.status(Response.Status.BAD_REQUEST)//se retorna un estado BAD_REQUEST
                           .entity("{\"error\": \"" + error + "\"}")//con el mensaje de error
                           .build();
               }
               System.out.println("Pase del if");
               respuesta = tramitante.insertar(t); //Se llama al metodo insertar 
               
               return Response.ok("{\"mensaje\": \"Registro exitoso\"}").build();//retorna un resposne "ok" con el map 
               
               
            }catch(Exception e){ 
                
               
                return Response.status(500).entity("{\"error\": \"Error en el servidor: " + e.getMessage() + "\"}" + e).build(); //Retorna un response de estado 500 que "es error de servidor" 
            }


        }
        
        
        @GET
    @Path("/perfil/{cedula}")
    public Response obtenerUsuariosPerfil(@PathParam("cedula") String cedula) {
        DatosDAO dao = new DatosDAO();
        try {
            List<Datos> usuarios = dao.obtenerUsuariosPerfil(cedula);
            return Response.ok(usuarios).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener usuarios perfil")
                           .build();
        }
    }
    
    

    }
