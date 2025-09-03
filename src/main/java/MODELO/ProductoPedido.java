package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class ProductoPedido {
    
    private Integer fkProducto;
    private Integer fkPedidos;
    private Integer cantidad;
   
    public ProductoPedido(){}
    // Constructor
    public ProductoPedido(Integer fkProducto, Integer fkPedidos, Integer cantidad) {
        this.fkProducto = fkProducto;
        this.fkPedidos = fkPedidos;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public Integer getFkProducto() {
        return fkProducto;
    }

    public void setFkProducto(Integer fkProducto) {
        this.fkProducto = fkProducto;
    }

    public Integer getFkPedidos() {
        return fkPedidos;
    }

    public void setFkPedidos(Integer fkPedidos) {
        this.fkPedidos = fkPedidos;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
