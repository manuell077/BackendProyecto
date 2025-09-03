/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

/**
 *
 * @author User
 */
public class FacturaCompleta {
         private int idFactura;
    private String fechaFactura;
    private String medioPago;
    private int iva;
    private double valorTotal;

    private int nit;
    private String nombreEmpresa;
    private String direccionEmpresa;
    private long lineaDeAtencion;
    private String correoEmpresa;

    private int idVenta;
    private String nombreCliente;
    private int valor;
    private int cantidadAbonado;
    private String fechaVenta;
    private int saldoTotal;

    private int idPedido;
    private String fechaEntrega;

    private int idProducto;
    private String nombreProducto;
    private int cantidadProducto;
    private int precio;

    public FacturaCompleta(int idFactura, String fechaFactura, String medioPago, int iva, double valorTotal,
                           int nit, String nombreEmpresa, String direccionEmpresa, long lineaDeAtencion, String correoEmpresa,
                           int idVenta, String nombreCliente, int valor, int cantidadAbonado, String fechaVenta, int saldoTotal,
                           int idPedido, String fechaEntrega, int idProducto, String nombreProducto, int cantidadProducto, int precio) {
        this.idFactura = idFactura;
        this.fechaFactura = fechaFactura;
        this.medioPago = medioPago;
        this.iva = iva;
        this.valorTotal = valorTotal;
        this.nit = nit;
        this.nombreEmpresa = nombreEmpresa;
        this.direccionEmpresa = direccionEmpresa;
        this.lineaDeAtencion = lineaDeAtencion;
        this.correoEmpresa = correoEmpresa;
        this.idVenta = idVenta;
        this.nombreCliente = nombreCliente;
        this.valor = valor;
        this.cantidadAbonado = cantidadAbonado;
        this.fechaVenta = fechaVenta;
        this.saldoTotal = saldoTotal;
        this.idPedido = idPedido;
        this.fechaEntrega = fechaEntrega;
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidadProducto = cantidadProducto;
        this.precio = precio;
    }
    
    public int getIdFactura() {
    return idFactura;
}

public void setIdFactura(int idFactura) {
    this.idFactura = idFactura;
}

public String getFechaFactura() {
    return fechaFactura;
}

public void setFechaFactura(String fechaFactura) {
    this.fechaFactura = fechaFactura;
}

public String getMedioPago() {
    return medioPago;
}

public void setMedioPago(String medioPago) {
    this.medioPago = medioPago;
}

public int getIva() {
    return iva;
}

public void setIva(int iva) {
    this.iva = iva;
}

public double getValorTotal() {
    return valorTotal;
}

public void setValorTotal(double valorTotal) {
    this.valorTotal = valorTotal;
}

public int getNit() {
    return nit;
}

public void setNit(int nit) {
    this.nit = nit;
}

public String getNombreEmpresa() {
    return nombreEmpresa;
}

public void setNombreEmpresa(String nombreEmpresa) {
    this.nombreEmpresa = nombreEmpresa;
}

public String getDireccionEmpresa() {
    return direccionEmpresa;
}

public void setDireccionEmpresa(String direccionEmpresa) {
    this.direccionEmpresa = direccionEmpresa;
}

public long getLineaDeAtencion() {
    return lineaDeAtencion;
}

public void setLineaDeAtencion(long lineaDeAtencion) {
    this.lineaDeAtencion = lineaDeAtencion;
}

public String getCorreoEmpresa() {
    return correoEmpresa;
}

public void setCorreoEmpresa(String correoEmpresa) {
    this.correoEmpresa = correoEmpresa;
}

public int getIdVenta() {
    return idVenta;
}

public void setIdVenta(int idVenta) {
    this.idVenta = idVenta;
}

public String getNombreCliente() {
    return nombreCliente;
}

public void setNombreCliente(String nombreCliente) {
    this.nombreCliente = nombreCliente;
}

public int getValor() {
    return valor;
}

public void setValor(int valor) {
    this.valor = valor;
}

public int getCantidadAbonado() {
    return cantidadAbonado;
}

public void setCantidadAbonado(int cantidadAbonado) {
    this.cantidadAbonado = cantidadAbonado;
}

public String getFechaVenta() {
    return fechaVenta;
}

public void setFechaVenta(String fechaVenta) {
    this.fechaVenta = fechaVenta;
}

public int getSaldoTotal() {
    return saldoTotal;
}

public void setSaldoTotal(int saldoTotal) {
    this.saldoTotal = saldoTotal;
}

public int getIdPedido() {
    return idPedido;
}

public void setIdPedido(int idPedido) {
    this.idPedido = idPedido;
}

public String getFechaEntrega() {
    return fechaEntrega;
}

public void setFechaEntrega(String fechaEntrega) {
    this.fechaEntrega = fechaEntrega;
}

public int getIdProducto() {
    return idProducto;
}

public void setIdProducto(int idProducto) {
    this.idProducto = idProducto;
}

public String getNombreProducto() {
    return nombreProducto;
}

public void setNombreProducto(String nombreProducto) {
    this.nombreProducto = nombreProducto;
}

public int getCantidadProducto() {
    return cantidadProducto;
}

public void setCantidadProducto(int cantidadProducto) {
    this.cantidadProducto = cantidadProducto;
}

public int getPrecio() {
    return precio;
}

public void setPrecio(int precio) {
    this.precio = precio;
}

}
