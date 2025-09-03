/**
 * Paquete que contiene las clases de validación para la gestión de usuarios.
 */
package MODELO;

import java.util.regex.Pattern;

/**
 * Clase de validación para verificar los datos de usuarios en diferentes escenarios (registro, login y actualización).
 * Utiliza expresiones regulares para validar formatos de nombre, cédula, contraseña, teléfono y correo electrónico.
 * 
 * @author User
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class UsuarioValidaciones {
     
    
    // Expresión regular para validar que el nombre solo contiene letras y espacios
    private static final Pattern SOLO_LETRAS_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$"); 
    // Expresión regular para validar que la cédula y el teléfono solo contienen números
    private static final Pattern SOLO_NUMEROS_PATTERN = Pattern.compile("^[0-9]+$");
    // Expresión regular para validar que la contraseña tiene al menos 6 caracteres, con letras y números
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*[0-9]).{6,}$");
    // Expresión regular para validar el formato de un correo electrónico
    private static final Pattern CORREO_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    
    /**
     * Valida los datos de un usuario para el registro.
     * Verifica el formato y la unicidad de los datos (nombre, cédula, contraseña, teléfono, correo, dirección).
     * 
     * @param usuario Objeto Datos con la información del usuario a validar.
     * @param usuarioDao Objeto DatosDAO para verificar la existencia de cédula, correo y teléfono en la base de datos.
     * @return Mensaje de error si la validación falla, o null si todos los datos son válidos.
     */
     public static String validarUsuario(Datos usuario , DatosDAO usuarioDao){
         
          // Validar que el nombre no sea nulo ni vacío
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()){
            return "El nombre no puede estar vacío.";}
        
        if(!SOLO_LETRAS_PATTERN.matcher(usuario.getNombre()).matches()){
            return "El nombre solo debe contener letras.";}
        
        
        if(!SOLO_NUMEROS_PATTERN.matcher(String.valueOf(usuario.getCedula())).matches()){
            return "La cedula solo puede contener numeros.";
        }
        
        String cedulastr = String.valueOf(usuario.getCedula());
        
        if( cedulastr.length() < 8 || cedulastr.length() > 10 ){
            
            System.out.println(cedulastr.length());
            
           return "La cedula tiene que tener entre 8 a 10 caracteres";
        }
             
        // Validar que el documento sea un número positivo
        if (usuario.getCedula() <= 0){
            return "la cedula debe ser un número positivo.";
        }
        
        if(!PASSWORD_PATTERN.matcher(String.valueOf(usuario.getPassword())).matches()){
            return "La contraseña debe tener 6 digitos y por lo menos un numero";
        }
        
        String telefonostr = String.valueOf(usuario.getTelefono());
        if(telefonostr.length() != 10){
           return "El telefono debe tener exactamente 10 digitos";
        }
        
        
        if(!CORREO_PATTERN.matcher(String.valueOf(usuario.getCorreo_electronico())).matches()){
            return "El formato de correo tiene que ser valido";
        }
        
        // Validar barrio
        if (usuario.getBarrio() == null || usuario.getBarrio().trim().isEmpty()) {
            return "El barrio no puede estar vacío.";
        }
        
        // Validar número
        String numeroStr = String.valueOf(usuario.getNumero());
        if (usuario.getNumero() <= 0) {
            return "El número debe ser un número positivo.";
        }
        
        // Validar calle
        String calleStr = String.valueOf(usuario.getCalle());
        if (usuario.getCalle() <= 0) {
            return "La calle debe ser un número positivo.";
        }
        
        // Validar municipio
        if (usuario.getFkMunicipio()<= 0) {
            return "Debe seleccionar un municipio válido.";
        }
        
        
        if(usuarioDao.correoExiste(usuario.getCorreo_electronico()) == true ){
              
            return "El correo ya existe";
        }
        
        if(usuarioDao.cedulaExiste(usuario.getCedula()) == true){
            
            return "La cedula ya esta registrada";
        }
        
        if(usuarioDao.telefonoExiste(usuario.getTelefono()) == true){
            
            return "El telefono ya existe";
        }
        
        
        
        return null;
        
        
         
     }
     
     /**
     * Valida los datos de un usuario para el inicio de sesión.
     * Verifica el formato de la cédula y la contraseña.
     * 
     * @param usuario Objeto Datos con la cédula y contraseña del usuario.
     * @param usuarioDao Objeto DatosDAO (no utilizado en este método, pero incluido por consistencia).
     * @return Mensaje de error si la validación falla, o null si los datos son válidos.
     */
     public static String validarLogin(Datos usuario , DatosDAO usuarioDao){
         
          
        
       
        
        
        if(!SOLO_NUMEROS_PATTERN.matcher(String.valueOf(usuario.getCedula())).matches()){
            return "La cedula solo puede contener numeros.";
        }
        
        String cedulastr = String.valueOf(usuario.getCedula());
        
        if( cedulastr.length() < 8 || cedulastr.length() > 10 ){
            
            System.out.println(cedulastr.length());
            
           return "La cedula tiene que tener entre 8 a 10 caracteres";
        }
             
        // Validar que el documento sea un número positivo
        if (usuario.getCedula() <= 0){
            return "la cedula debe ser un número positivo.";
        }
        
        if(!PASSWORD_PATTERN.matcher(String.valueOf(usuario.getPassword())).matches()){
            return "La contraseña debe tener 6 digitos y por lo menos un numero";
        }
        
        
        
        
   
        
        
        return null;
        
        
         
     }
     
     /**
     * Valida los datos de un usuario para la actualización.
     * Verifica el formato y la unicidad de los datos, permitiendo que el usuario mantenga su propio correo, cédula o teléfono.
     * 
     * @param usuario Objeto Datos con la información actualizada del usuario.
     * @param usuarioDao Objeto DatosDAO para verificar la existencia de cédula, correo y teléfono en la base de datos.
     * @return Mensaje de error si la validación falla, o null si todos los datos son válidos.
     */
         public static String validarUsuarioActualizacion(Datos usuario , DatosDAO usuarioDao){
         
          // Validar que el nombre no sea nulo ni vacío
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()){
            return "El nombre no puede estar vacío.";}
        
        if(!SOLO_LETRAS_PATTERN.matcher(usuario.getNombre()).matches()){
            return "El nombre solo debe contener letras.";}
        
        
        if(!SOLO_NUMEROS_PATTERN.matcher(String.valueOf(usuario.getCedula())).matches()){
            return "La cedula solo puede contener numeros.";
        }
        
        String cedulastr = String.valueOf(usuario.getCedula());
        
        if( cedulastr.length() < 8 || cedulastr.length() > 10 ){
            
            System.out.println(cedulastr.length());
            
           return "La cedula tiene que tener entre 8 a 10 caracteres";
        }
             
        // Validar que el documento sea un número positivo
        if (usuario.getCedula() <= 0){
            return "la cedula debe ser un número positivo.";
        }
        
        if (usuario.getPassword() != null && !usuario.getPassword().trim().isEmpty()) {
            if (!PASSWORD_PATTERN.matcher(usuario.getPassword()).matches()) {
                return "La contraseña debe tener 6 dígitos y por lo menos un número";
            }
        }
        
        String telefonostr = String.valueOf(usuario.getTelefono());
        if(telefonostr.length() != 10){
           return "El telefono debe tener exactamente 10 digitos";
        }
        
        
        if(!CORREO_PATTERN.matcher(String.valueOf(usuario.getCorreo_electronico())).matches()){
            return "El formato de correo tiene que ser valido";
        }
        
        
        
        // Validar el correo: permitir si pertenece al mismo usuario, rechazar si pertenece a otro
        if (usuarioDao.correoExisteActualizar(usuario.getCorreo_electronico())) {
            String cedulaPorCorreo = usuarioDao.obtenerCedulaPorCorreo(usuario.getCorreo_electronico());
            if (!String.valueOf(usuario.getCedula()).equals(cedulaPorCorreo)) {
                return "El correo ya existe";
            }
        }

        // Validar que la cédula no esté registrada para otro usuario
        if (usuarioDao.cedulaExisteActualizar(usuario.getCedula())) {
            String cedulaActual = String.valueOf(usuario.getCedula());
            String cedulaPorCedula = usuarioDao.obtenerCedulaPorCedula(usuario.getCedula());
            if (!cedulaActual.equals(cedulaPorCedula)) {
                return "La cédula ya está registrada";
            }
        }

        // Validar que el teléfono no esté registrado para otro usuario
        if (usuarioDao.telefonoExisteActualizar(usuario.getTelefono())) {
            String cedulaPorTelefono = usuarioDao.obtenerCedulaPorTelefono(usuario.getTelefono());
            if (!String.valueOf(usuario.getCedula()).equals(cedulaPorTelefono)) {
                return "El teléfono ya existe";
            }
        }
        
        
        return null;
        
        
         
     }
    
    
    
}
