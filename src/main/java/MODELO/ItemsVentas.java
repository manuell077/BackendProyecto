
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class ItemsVentas {
     
    private int idProducto;
    private int cantidad;
    private String nombre;
    private int estado; 
    
    public ItemsVentas() {
    }

    
    public ItemsVentas(int idProducto, int cantidad, String nombre) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.nombre = nombre;
    }

    // Getters y Setters
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
     public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public int getEstado() {
    return estado;
    }

    public void setEstado(int estado) {
    this.estado = estado;
    }

}
