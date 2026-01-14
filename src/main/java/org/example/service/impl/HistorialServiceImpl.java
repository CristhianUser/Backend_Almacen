package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.entity.HistorialEntity;
import org.example.entity.ProductoEntity;
import org.example.repository.HistorialRepository;
import org.example.service.HistorialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistorialServiceImpl implements HistorialService{

    private final HistorialRepository historialRepository;

    @Transactional
    @Override
    public void registrarEvento(ProductoEntity producto, String tipo, String detalle, String usuario) {
        HistorialEntity historial = new HistorialEntity();
        historial.setProductoEntity(producto);
        historial.setTipoEvento(tipo);
        historial.setDetalle(detalle);
        historial.setUsuarioResponsable(usuario);
        historial.setFecha(new Date(System.currentTimeMillis()));
        historialRepository.save(historial);
    }

    @Override
    public List<HistorialEntity> historialByActivo(Long id) {
        return historialRepository.findByProductoEntityId(id);
    }


}
