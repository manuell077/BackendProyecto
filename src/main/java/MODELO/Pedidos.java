package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Pedidos {
    private Integer idPedido;
    private String fecha;
    
    private Boolean terminado;
    private Integer fkVenta;
    private Integer estado;
    
    
    public Pedidos(){}
    // Constructor
    public Pedidos(Integer idPedido, String fecha,  Boolean terminado, Integer fkVenta , Integer estado) {
        this.idPedido = idPedido;
        this.fecha = fecha;
       this.estado = estado;
        this.terminado = terminado;
        this.fkVenta = fkVenta;
    }

    // Getters y Setters
    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }


    public Boolean getTerminado() {
        return terminado;
    }

    public void setTerminado(Boolean terminado) {
        this.terminado = terminado ;
    }
  
    public Integer getEstado() {
    return estado;
    }

    public void setEstado(int estado) {
    this.estado = estado;
    }
    
    
    public Integer getFkVenta() {
        return fkVenta;
    }

    public void setFkVenta(Integer fkVenta) {
        this.fkVenta = fkVenta;
    }
}
