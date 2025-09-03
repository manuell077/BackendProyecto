/**
 * Paquete que contiene las clases de validación para la gestión de empresas.
 */
package MODELO;

/**
 * Clase de validación para verificar los datos de una empresa.
 * Utiliza expresiones regulares para validar el formato de NIT, nombre, línea de atención y correo electrónico.
 * 
 * @author User
 * @version 1.0
 * @since 17 de agosto de 2025
 */
import java.util.regex.Pattern;

public class EmpresaValidador {
    // Expresión regular para validar que el nombre solo contiene letras, espacios, puntos y guiones
     private static final Pattern SOLO_LETRAS_PATTERN = Pattern.compile("^[a-zA-Z\\s.-]+$"); 
     // Expresión regular para validar que el NIT y la línea de atención solo contienen números
    private static final Pattern SOLO_NUMEROS_PATTERN = Pattern.compile("^[0-9]+$"); 
    // Expresión regular para validar el formato de un correo electrónico
    private static final Pattern CORREO_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"); 

        /**
     * Valida los datos de una empresa para el registro o actualización.
     * Verifica el formato y la validez de NIT, nombre, dirección, línea de atención y correo electrónico.
     * 
     * @param empresa Objeto Empresa con la información de la empresa a validar.
     * @param empresaDao Objeto EmpresaDAO para verificar datos en la base de datos (no utilizado en este método).
     * @return Mensaje de error si la validación falla, o null si todos los datos son válidos.
     */
    public static String validarEmpresa(Empresa empresa, EmpresaDAO empresaDao) {
        // Validar que el NIT no sea nulo ni vacío
        if (empresa.getNit() == null || empresa.getNit().trim().isEmpty()) {
            return "El NIT no puede estar vacío.";
        }

        // Validar que el NIT contenga solo números
        if (!SOLO_NUMEROS_PATTERN.matcher(empresa.getNit()).matches()) {
            return "El NIT solo puede contener números.";
        }

        // Validar longitud del NIT (8 a 10 dígitos)
        if (empresa.getNit().length() < 8 || empresa.getNit().length() > 10) {
            return "El NIT debe tener entre 8 y 10 dígitos.";
        }

        // Validar que el nombre de la empresa no sea nulo ni vacío
        if (empresa.getNombreEmpresa() == null || empresa.getNombreEmpresa().trim().isEmpty()) {
            return "El nombre de la empresa no puede estar vacío.";
        }

        // Validar que el nombre de la empresa contenga solo letras y espacios
        if (!SOLO_LETRAS_PATTERN.matcher(empresa.getNombreEmpresa()).matches()) {
            return "El nombre de la empresa solo debe contener letras y espacios.";
        }

        

        // Validar que la línea de atención no sea nula ni vacía
        if (empresa.getLineaDeAtencion() == null || empresa.getLineaDeAtencion().trim().isEmpty()) {
            return "La línea de atención no puede estar vacía.";
        }

        // Validar que la línea de atención contenga solo números
        if (!SOLO_NUMEROS_PATTERN.matcher(empresa.getLineaDeAtencion()).matches()) {
            return "La línea de atención solo puede contener números.";
        }

        // Validar longitud de la línea de atención (10 dígitos)
        if (empresa.getLineaDeAtencion().length() != 10) {
            return "La línea de atención debe tener exactamente 10 dígitos.";
        }

        // Validar que el correo no sea nulo ni vacío
        if (empresa.getCorreoEmpresa() == null || empresa.getCorreoEmpresa().trim().isEmpty()) {
            return "El correo de la empresa no puede estar vacío.";
        }

        // Validar formato del correo
        if (!CORREO_PATTERN.matcher(empresa.getCorreoEmpresa()).matches()) {
            return "El formato del correo de la empresa no es válido.";
        }

        

        return null;
    }
}

