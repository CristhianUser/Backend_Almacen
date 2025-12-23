package org.example.service;

import org.example.entity.InformeEntity;
import org.example.request.InformeComplete;

import java.util.List;

public interface InformeService {
    String crearInforme(InformeComplete informeComplete);
    String actualizarInforme(InformeComplete informeComplete);
    List<InformeEntity> listInformeEntities();
    InformeEntity buscarInforme(Long id);
    void eliminarInforme(Long id);
}
