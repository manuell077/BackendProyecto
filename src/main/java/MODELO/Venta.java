package MODELO;

import java.util.List;

/**
 *
 * @author Manuel Ardila
 */
public class Venta {
    
    private Integer idVenta;
    private Integer valor;
    private Integer cantidadAbonado;
    private String fechaHora;
    private Integer fkUsuarios;
    private Integer saldoTotal;
    private List<ItemsVentas> productos;
    private String nombreCliente; 
    private Integer estado;
    
    
    
    //Constructor vacio
    public Venta(){}
    
    
    
    // Constructor solo para consultas de la tabla ventas_del_dia
    public Venta(int idVenta, int valor, int cantidadAbonado, String fechaHora, int fkUsuarios, int saldoTotal, String nombreCliente , int estado) {
        this.idVenta = idVenta;
        this.valor = valor;
        this.cantidadAbonado = cantidadAbonado;
        this.fechaHora = fechaHora;
        this.fkUsuarios = fkUsuarios;
        this.saldoTotal = saldoTotal;
        this.nombreCliente = nombreCliente;
        this.estado = estado;
    }
    
    
    public Venta(Integer idVenta, int valor, Integer cantidadAbonado, String fechaHora, Integer fkUsuarios, Integer saldoTotal , List<ItemsVentas> productos , int estado){
        this.idVenta = idVenta;
        this.valor = valor;
        this.cantidadAbonado = cantidadAbonado;
        this.fechaHora = fechaHora;
        this.fkUsuarios = fkUsuarios;
        this.saldoTotal = saldoTotal;
        this.productos = productos;
        this.estado = estado;
    }
    
    // Getters y Setters
    public Integer getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(Integer idVenta) {
        this.idVenta = idVenta;
    }

    public Integer getValor() {
        return valor;
    }

    public void setValor(Integer valor) {
        this.valor = valor;
    }

    public Integer getCantidadAbonado() {
        return cantidadAbonado;
    }

    public void setCantidadAbonado(Integer cantidadAbonado) {
        this.cantidadAbonado = cantidadAbonado;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Integer getFkUsuarios() {
        return fkUsuarios;
    }

    public void setFkUsuarios(Integer fkUsuarios) {
        this.fkUsuarios = fkUsuarios;
    }

    public Integer getSaldoTotal() {
        return saldoTotal;
    }

    public void setSaldoTotal(Integer saldoTotal) {
        this.saldoTotal = saldoTotal;
    }
    
    public List<ItemsVentas> getProductos() {
        return productos;
    }

    public void setProductos(List<ItemsVentas> productos) {
        this.productos = productos;
    }
    
    public String getNombreCliente() {
    return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
    this.nombreCliente = nombreCliente;
    }
    
    public int getEstado() {
    return estado;
    }

   public void setEstado(int estado) {
    this.estado = estado;
   }

    
    
    
}
