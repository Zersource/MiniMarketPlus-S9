package com.minimarket.service.impl;

import com.minimarket.entity.Sucursal;
import com.minimarket.repository.SucursalRepository;
import com.minimarket.service.SucursalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SucursalServiceImpl implements SucursalService {

    @Autowired
    private SucursalRepository sucursalRepository;

    @Override
    public List<Sucursal> listarTodas() {
        return sucursalRepository.findAll();
    }

    @Override
    public Sucursal buscarPorId(Long id) {
        return sucursalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada con id: " + id));
    }

    @Override
    public Sucursal guardar(Sucursal sucursal) {
        return sucursalRepository.save(sucursal);
    }

    @Override
    public Sucursal actualizar(Long id, Sucursal sucursal) {
        Sucursal existente = buscarPorId(id);
        existente.setNombre(sucursal.getNombre());
        existente.setDireccion(sucursal.getDireccion());
        existente.setComuna(sucursal.getComuna());
        return sucursalRepository.save(existente);
    }

    @Override
    public void eliminar(Long id) {
        sucursalRepository.deleteById(id);
    }
}
