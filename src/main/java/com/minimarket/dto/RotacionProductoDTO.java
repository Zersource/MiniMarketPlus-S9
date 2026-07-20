package com.minimarket.dto;

public class RotacionProductoDTO {

    private Long productoId;
    private String nombreProducto;
    private Long cantidadTotalVendida;

    public RotacionProductoDTO(Long productoId, String nombreProducto, Long cantidadTotalVendida) {
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.cantidadTotalVendida = cantidadTotalVendida;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public Long getCantidadTotalVendida() {
        return cantidadTotalVendida;
    }

    public void setCantidadTotalVendida(Long cantidadTotalVendida) {
        this.cantidadTotalVendida = cantidadTotalVendida;
    }
}