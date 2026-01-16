package org.example.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.entity.EstadoInforme;
import org.example.entity.InformeEntity;
import org.example.entity.PersonaEntity;
import org.example.entity.ProductoEntity;
import org.example.repository.InformeRepository;
import org.example.repository.PersonaRepository;
import org.example.repository.ProductoRepository;
import org.example.request.InformeRequest;
import org.example.response.InformeResponse;
import org.example.service.HistorialService;
import org.example.service.InformeService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InformeServiceImpl implements InformeService {

    private final PersonaRepository personaRepository;
    private final InformeRepository informeRepository;
    private final ProductoRepository productoRepository;
    private final HistorialService historialService;
    private final SimpMessagingTemplate messagingTemplate;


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
        informe.setEstadoInforme(EstadoInforme.EN_ESPERA);
        informe.setMotivo(informeRequest.getMotivo());
        informe.setDescripcion(informeRequest.getDescripcion());
        informe.setFechaInforme(new Date(System.currentTimeMillis()));
        informe.setFechaSolucion(null);
        informe.setSolucion("En espera ...");
        informeRepository.save(informe);

        String userLog = personaEntity.getUsua_crea();
        StringBuilder detalles = new StringBuilder();
        detalles.append(String.format("El activo %s %s del usuario %s en el area de %s tuvo el incidente de %s",productoEntity.getNombre(), productoEntity.getCpu(), personaEntity.getUsua_crea(),productoEntity.getPersonaEntity().getArea(), informe.getDescripcion()));
        historialService.registrarEvento(productoEntity,"INCIDENTE" ,detalles.toString(), userLog);
        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "NUEVO_INCIDENTE");
        payload.put("equipo", productoEntity.getNombre() + " " + productoEntity.getCpu());
        payload.put("usuario", personaEntity.getNombres() + " " + personaEntity.getApellidoPaterno());
        payload.put("motivo", informe.getMotivo());
        payload.put("descripcion", informe.getDescripcion());
        payload.put("area", personaEntity.getArea());
        messagingTemplate.convertAndSend("/topic/admin-message", payload);
        return "Informe creados con éxito";
    }

    @Override
    public List<InformeResponse> listaByUsuarioInformeResponses() {
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        PersonaEntity personaEntity = personaRepository.findByNumDoc(documento).orElseThrow(() -> new UsernameNotFoundException("No se encuentra logueado"));
        List<InformeEntity> informeEntities = informeRepository.findByPersonaEntityId(personaEntity.getId());
        return informeEntities.stream().map(this::getEntity).collect(Collectors.toList());
    }

    @Override
    public List<InformeEntity> listInformeEntities() {
        return informeRepository.findAllByOrderByIdAsc();
    }

    @Override
    @Transactional
    public String agregarRespuesta(Long id, String estado ,String respuesta) {
        InformeEntity informeEntity = informeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No se encontro el informe con el id solicitado"));

        EstadoInforme nuevoEstado = EstadoInforme.valueOf(estado);
        informeEntity.setSolucion(respuesta);
        informeEntity.setEstadoInforme(nuevoEstado);

        if (nuevoEstado == EstadoInforme.SOLUCIONADO){
            informeEntity.setFechaSolucion(new Date(System.currentTimeMillis()));
        }else {
            informeEntity.setFechaSolucion(null);

        }
        informeRepository.save(informeEntity);
        return "Informe actualizado con exito";
    }

    @Override
    public InformeEntity buscarInforme(Long id) {
        return null;
    }

    @Override
    public void eliminarInforme(Long id) {

    }

    private InformeResponse getEntity(InformeEntity informeEntity){
        InformeResponse informeResponse = new InformeResponse();
        informeResponse.setEstado(informeEntity.getEstadoInforme().name());
        informeResponse.setMotivo(informeEntity.getMotivo());
        informeResponse.setDescripcion(informeEntity.getDescripcion());
        informeResponse.setProducto(informeEntity.getProductoEntity().getNombre());
        informeResponse.setFecha(informeEntity.getFechaInforme());
        informeResponse.setFechaSolucion(informeEntity.getFechaSolucion());
        informeResponse.setSolucion(informeEntity.getSolucion());
        return informeResponse;
    }

}
