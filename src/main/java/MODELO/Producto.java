
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Producto {
     
    private Integer idProducto;
    private String imagen;
    private Integer peso;
    private Integer cantidadEnStock;
    private Integer precio;
    private String nombre;
    private int estado;
    
    public Producto(){}
    
    // Constructor
    public Producto(Integer idProducto,String nombre , String imagen, Integer peso, Integer cantidadEnStock, Integer precio , Integer estado) {
        this.idProducto = idProducto;
        this.imagen = imagen;
        this.peso = peso;
        this.cantidadEnStock = cantidadEnStock;
        this.precio = precio;
        this.nombre = nombre;
        this.estado = estado;
    }

    // Getters y Setters
    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Integer getPeso() {
        return peso;
    }

    public void setPeso(Integer peso) {
        this.peso = peso;
    }

    public Integer getCantidadEnStock() {
        return cantidadEnStock;
    }

    public void setCantidadEnStock(Integer cantidadEnStock) {
        this.cantidadEnStock = cantidadEnStock;
    }

    public Integer getPrecio() {
        return precio;
    }

    public void setPrecio(Integer precio) {
        this.precio = precio;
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
