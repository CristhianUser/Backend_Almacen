package org.example.service;

import org.example.entity.InformeEntity;
import org.example.request.InformeRequest;
import org.example.response.InformeResponse;

import java.util.List;

public interface InformeService {
    String crearInforme(InformeRequest informeRequest);
    String actualizarInforme(InformeRequest informeRequest);
    List<InformeResponse> listaByUsuarioInformeResponses();
    List<InformeEntity> listInformeEntities();
    InformeEntity buscarInforme(Long id);
    void eliminarInforme(Long id);
}
