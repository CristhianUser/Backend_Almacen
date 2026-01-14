package org.example.service;

import org.example.entity.HistorialEntity;
import org.example.entity.ProductoEntity;

import java.util.List;

public interface HistorialService {
    void registrarEvento(ProductoEntity producto, String tipo, String detalle, String usuario);
    List<HistorialEntity> historialByActivo(Long id);
}
