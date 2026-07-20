package com.minimarket.service;

import com.minimarket.entity.Sucursal;
import java.util.List;

public interface SucursalService {

    List<Sucursal> listarTodas();

    Sucursal buscarPorId(Long id);

    Sucursal guardar(Sucursal sucursal);

    Sucursal actualizar(Long id, Sucursal sucursal);

    void eliminar(Long id);
}
