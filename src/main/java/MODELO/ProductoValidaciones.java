/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

/**
 *
 * @author User
 */
import java.util.regex.Pattern;

public class ProductoValidaciones {
    
    private static final Pattern SOLO_LETRAS_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$"); 
    private static final Pattern SOLO_NUMEROS_PATTERN = Pattern.compile("^[0-9]+$"); 

    public static String validarProducto(Producto producto) {
        
        // Validar nombre (no vacío y solo letras)
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            return "El nombre no puede estar vacío.";
        }
        if (!SOLO_LETRAS_PATTERN.matcher(producto.getNombre()).matches()) {
            return "El nombre solo debe contener letras y espacios.";
        }

        // Validar peso (solo números y positivo)
        if (producto.getPeso() == null || !SOLO_NUMEROS_PATTERN.matcher(String.valueOf(producto.getPeso())).matches()) {
            return "El peso debe contener solo números.";
        }
        if (producto.getPeso() <= 0) {
            return "El peso debe ser mayor que 0.";
        }

        // Validar cantidad en stock (solo números y positivo)
        if (producto.getCantidadEnStock() == null || !SOLO_NUMEROS_PATTERN.matcher(String.valueOf(producto.getCantidadEnStock())).matches()) {
            return "La cantidad debe contener solo números.";
        }
        if (producto.getCantidadEnStock() < 0) {
            return "La cantidad no puede ser negativa.";
        }

        // Validar precio (solo números y positivo)
        if (producto.getPrecio() == null || !SOLO_NUMEROS_PATTERN.matcher(String.valueOf(producto.getPrecio())).matches()) {
            return "El precio debe contener solo números.";
        }
        if (producto.getPrecio() <= 0) {
            return "El precio debe ser mayor que 0.";
        }

        // Si todo está bien
        return null;
    }
}
