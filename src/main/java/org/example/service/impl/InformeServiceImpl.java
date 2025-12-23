package org.example.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.entity.InformeEntity;
import org.example.entity.ObservacionEntity;
import org.example.entity.PersonaEntity;
import org.example.repository.InformeRepository;
import org.example.repository.ObservacionRepository;
import org.example.repository.PersonaRepository;
import org.example.request.InformeComplete;
import org.example.request.InformeRequest;
import org.example.service.InformeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InformeServiceImpl implements InformeService {

    private final PersonaRepository personaRepository;
    private final InformeRepository informeRepository;
    private final ObservacionRepository observacionRepository;

    @Override
    @Transactional
    public String crearInforme(InformeComplete informeComplete) {
        InformeEntity nuevoInforme = getEntity(informeComplete.getInformeRequest());
        InformeEntity informePersistido = informeRepository.save(nuevoInforme);
        ObservacionEntity nuevaObservacion = getEntityObservacion(informeComplete);
        nuevaObservacion.setInformeEntity(informePersistido);
        observacionRepository.save(nuevaObservacion);
        return "Informe y Observación creados con éxito con ID: " + informePersistido.getId();
    }

    @Override
    public String actualizarInforme(InformeComplete informeComplete) {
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

    public InformeEntity getEntity(InformeRequest informeRequest){
        InformeEntity crearInforme = new InformeEntity();
        Optional<PersonaEntity> personaEntity = personaRepository.findById(informeRequest.getIdUsuario());

        if (personaEntity.isEmpty()){
            throw new EntityNotFoundException("No existe el usuario con el ID: "+informeRequest.getIdUsuario());
        }

        crearInforme.setPersonaEntity(personaEntity.get());
        crearInforme.setFecha(new Date(System.currentTimeMillis()));
        crearInforme.setMotivos(informeRequest.getMotivos());
        return crearInforme;
    }

    public ObservacionEntity getEntityObservacion(InformeComplete informeComplete){
        ObservacionEntity crearObservacion = new ObservacionEntity();
        crearObservacion.setDescripcion(informeComplete.getDescripcion());
        crearObservacion.setRecomendaciones(informeComplete.getRecomendaciones());
        return crearObservacion;
    }
}
