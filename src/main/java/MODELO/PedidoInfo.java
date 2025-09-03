/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

/**
 *
 * @author User
 */
public class PedidoInfo {
    private String cliente;
    private double valor;
    private String productos;
    private int idPedido;
    private String fechaEntrega; 

    public int getIdPedido() {
    return idPedido;
   }

   public void setIdPedido(int idPedido) {
    this.idPedido = idPedido;
   }
    
    private boolean terminado;

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getProductos() {
        return productos;
    }

    public void setProductos(String productos) {
        this.productos = productos;
    }

  
    public boolean isTerminado() {
    return terminado;
}

   public void setTerminado(boolean terminado) {
    this.terminado = terminado;
}

   public String getFechaEntrega() {
    return fechaEntrega;
   }

   public void setFechaEntrega(String fechaEntrega) {
    this.fechaEntrega = fechaEntrega;
  }


   
}
