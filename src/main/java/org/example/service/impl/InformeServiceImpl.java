package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.entity.EstadoInforme;
import org.example.entity.InformeEntity;
import org.example.entity.PersonaEntity;
import org.example.entity.ProductoEntity;
import org.example.repository.InformeRepository;
import org.example.repository.PersonaRepository;
import org.example.repository.ProductoRepository;
import org.example.request.InformeRequest;
import org.example.service.InformeService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InformeServiceImpl implements InformeService {

    private final PersonaRepository personaRepository;
    private final InformeRepository informeRepository;
    private final ProductoRepository productoRepository;

    @Override
    @Transactional
    public String crearInforme(InformeRequest informeRequest) {
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        InformeEntity informe = new InformeEntity();
        PersonaEntity personaEntity = personaRepository.findByNumDoc(documento)
                .orElseThrow(() -> new RuntimeException("Usuario no autenticado"));
        ProductoEntity productoEntity = productoRepository.findById(informeRequest.getIdActivo())
                .orElseThrow(() -> new RuntimeException("Activo no vinculado con este usuario"));

        informe.setPersonaEntity(personaEntity);
        informe.setProductoEntity(productoEntity);
        informe.setEstadoInforme(EstadoInforme.valueOf(informeRequest.getEstado().toUpperCase().trim()));
        informe.setDescripcion(informeRequest.getDescripcion());
        informe.setFecha(new Date(System.currentTimeMillis()));
        informeRepository.save(informe);
        return "Informe y Observación creados con éxito con ID: " + informe.getId();
    }

    @Override
    public String actualizarInforme(InformeRequest informeRequest) {
        return "";
    }

    @Override
    public List<InformeEntity> listInformeEntities() {
        return informeRepository.findAll();
    }

    @Override
    public InformeEntity buscarInforme(Long id) {
        return null;
    }

    @Override
    public void eliminarInforme(Long id) {

    }

}
