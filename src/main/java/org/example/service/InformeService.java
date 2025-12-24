package org.example.service;

import org.example.entity.InformeEntity;
import org.example.request.InformeRequest;

import java.util.List;

public interface InformeService {
    String crearInforme(InformeRequest informeRequest);
    String actualizarInforme(InformeRequest informeRequest);
    List<InformeEntity> listInformeEntities();
    InformeEntity buscarInforme(Long id);
    void eliminarInforme(Long id);
}
