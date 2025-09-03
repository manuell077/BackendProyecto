
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Factura {
    private Integer idFactura;
    private String fecha;
    private int medioDePago;
    private Integer iva;
    private int valorTotal;
    private Integer fkPedido;
    
    
    public Factura(){}
    
    public Factura(Integer idFactura, String fecha, int medioDePago, Integer iva, int valorTotal,Integer fkPedido) {
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.medioDePago = medioDePago;
        this.iva = iva;
        this.valorTotal = valorTotal;
        this.fkPedido = fkPedido;
        
    }
    
       // Getters y Setters
    public Integer getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(Integer idFactura) {
        this.idFactura = idFactura;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getMedioDePago() {
        return medioDePago;
    }

    public void setMedioDePago(int medioDePago) {
        this.medioDePago = medioDePago;
    }

    public Integer getIva() {
        return iva;
    }

    public void setIva(Integer iva) {
        this.iva = iva;
    }

    public int getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(int valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Integer getFkPedido() {
        return fkPedido;
    }

    public void setFkPedido(Integer fkPedido) {
        this.fkPedido = fkPedido;
    }

    
    
    
}
