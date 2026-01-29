package org.example.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.entity.Estado;
import org.example.entity.PersonaEntity;
import org.example.entity.ProductoEntity;
import org.example.repository.PersonaRepository;
import org.example.repository.ProductoRepository;
import org.example.request.ProductoRequest;
import org.example.response.ProductoResponse;
import org.example.service.HistorialService;
import org.example.service.ProductoService;
import org.example.service.UploadFileService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final PersonaRepository personaRepository;
    private final UploadFileService uploadFileService;
    private final HistorialService historialService;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public ProductoEntity crearProducto(ProductoRequest productoRequest, MultipartFile file) throws IOException {
        Optional<PersonaEntity> personaRelacionada = personaRepository.findById(productoRequest.getIdUsuario());
        if (personaRelacionada.isEmpty()){
            throw new EntityNotFoundException("No existe usuario con el ID: "+productoRequest.getIdUsuario());
        }
        String foto = uploadFileService.urlString(file, productoRequest.getNombre());
        ProductoEntity producto = getEntity(productoRequest);
        producto.setPersonaEntity(personaRelacionada.get());
        producto.setFoto(foto);
        producto = productoRepository.save(producto);
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        PersonaEntity personaLog = personaRepository.findByNumDoc(documento).orElseThrow();
        String usuario = personaLog.getUsua_crea();
        StringBuilder crear = new StringBuilder();
        crear.append(String.format("Se le creo un nuevo activo al usuario %s con los siguientes detalle %s %s %s", personaRelacionada.get().getUsua_crea(), producto.getNombre(), producto.getCpu(), producto.getDescripcion()));
        historialService.registrarEvento(producto, "CREACION", crear.toString(), usuario);
        return producto;
    }

    @Override
    public ProductoResponse findById(Long id) {
        ProductoEntity producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return getResponse(producto);
    }

    @Override
    public String actualizarProducto(Long id, ProductoRequest productoRequest, MultipartFile file) {
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        PersonaEntity adminLog = personaRepository.findByNumDoc(documento).orElseThrow();

        ProductoEntity p = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        // 1. Capturar los cambios antes de setear los nuevos valores
        StringBuilder cambios = new StringBuilder("Se actualizó: ");
        boolean huboCambios = false;

        if (!p.getNombre().equals(productoRequest.getNombre())) {
            cambios.append(String.format("Se actualizo el tipo de Activo", p.getNombre(), productoRequest.getNombre()));
            huboCambios = true;
        }
        if (!p.getCpu().equals(productoRequest.getCpu())) {
            cambios.append(String.format("Se actualizo la caracteristica del equipo: %s a %s", p.getCpu(), productoRequest.getCpu()));
            huboCambios = true;
        }

        // Comparar usuario asignado
        if (!p.getPersonaEntity().getId().equals(productoRequest.getIdUsuario())) {
            PersonaEntity nuevoUsuario = personaRepository.findById(productoRequest.getIdUsuario())
                    .orElseThrow(() -> new EntityNotFoundException("Nuevo usuario no encontrado"));
            cambios.append(String.format("Se actualizo la asignacion a un nuevo usuario: %s  %s ", p.getPersonaEntity().getNombres(), nuevoUsuario.getNombres()));
            p.setPersonaEntity(nuevoUsuario);
            huboCambios = true;
        }

        // 2. Aplicar actualizaciones
        p.setNombre(productoRequest.getNombre());
        p.setCpu(productoRequest.getCpu());
        p.setDescripcion(productoRequest.getDescripcion());
        p.setEdadEquipo(productoRequest.getEdad());

        if (productoRequest.getEstado() != null) {
            Estado nuevoEstado = Estado.valueOf(productoRequest.getEstado().trim().toUpperCase());
            if (p.getEstado() != nuevoEstado) {
                cambios.append(String.format("Se actualizo el estado del Equipo: %s -> %s ", p.getEstado(), nuevoEstado));
                p.setEstado(nuevoEstado);
                huboCambios = true;
            }
        }
        productoRepository.save(p);
        if (huboCambios) {
            historialService.registrarEvento(p, "ACTUALIZACION", cambios.toString(), adminLog.getUsua_crea());
        }
        return "Producto actualizado exitosamente";
    }

    @Override
    public List<ProductoResponse> lisProductoResponses() {
        return productoRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::getResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductoResponse> listProductoResponsesFilter(String filtro) {
        List<ProductoEntity> entities;

        if (filtro == null || filtro.isBlank()){
            entities = productoRepository.findAllByOrderByIdAsc();
        }else{
            entities = productoRepository.findByPersonaEntityNombresContainingIgnoreCaseOrPersonaEntityApellidoPaternoContainingIgnoreCaseOrOrPersonaEntityApellidoMaternoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByIdAsc(filtro,filtro,filtro,filtro);
        }
        return entities.stream()
                .map(this::getResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductoResponse> listProductosResponsefindByIdUsuario() {
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        PersonaEntity personaEntity = personaRepository.findByNumDoc(documento).orElseThrow(() -> new RuntimeException("USUARIO NO AUTENTICADO"));
        List<ProductoEntity> entities = productoRepository.findByPersonaEntityIdOrderByIdAsc(personaEntity.getId());

        return entities.stream().map(this::getResponse).collect(Collectors.toList());
    }

    @Override
    public String crearProductoByUsuario(ProductoRequest productoRequest, MultipartFile file) throws IOException {
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        PersonaEntity personaEntity = personaRepository.findByNumDoc(documento).orElseThrow(()-> new EntityNotFoundException("No te encuentras logueado para realizar este proceso"));
        List<ProductoEntity> activosEntities = productoRepository.findByPersonaEntityIdOrderByIdAsc(personaEntity.getId());

        ProductoEntity producto = new ProductoEntity();
        producto.setPersonaEntity(personaEntity);
        producto.setEstado(Estado.valueOf(productoRequest.getEstado()));
        producto.setNombre(productoRequest.getNombre());
        producto.setCpu(productoRequest.getCpu());
        producto.setEdadEquipo(productoRequest.getEdad());
        producto.setDescripcion(productoRequest.getDescripcion());
        producto.setFechaRegistro(new Date(System.currentTimeMillis()));
        String foto = uploadFileService.urlString(file,productoRequest.getNombre());
        producto.setFoto(foto);
        productoRepository.save(producto);
        historialService.registrarEvento(producto,"CREACION", producto.getNombre() +" "+producto.getCpu()+" "+producto.getDescripcion(), personaEntity.getUsua_crea());
        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "NUEVO_ACTIVO");
        payload.put("equipo", producto.getNombre()+" "+producto.getCpu());
        payload.put("usuario", producto.getPersonaEntity().getUsua_crea());
        messagingTemplate.convertAndSend("/topic/admin-message", payload);
        return "Activo "+producto.getNombre()+" "+producto.getCpu()+" registrado con exito";
    }

    @Override
    public void actualizarEstado(Long id, String nuevoEstado) {
        Estado estado = Estado.valueOf(nuevoEstado.trim().toUpperCase());
        ProductoEntity producto = productoRepository.findById(id).orElseThrow();
        productoRepository.updateEstadoOnly(id, estado);

        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "CAMBIO_ESTADO");
        payload.put("idActivo", +id);
        payload.put("usuario", producto.getPersonaEntity().getUsua_crea());
        payload.put("activo", producto.getNombre());
        payload.put("estadoActivo", estado);
        messagingTemplate.convertAndSend("/topic/admin-message", payload);
    }

    @Override
    public void eliminarActivo(Long id) {
        ProductoEntity producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        // Cambiar estado lógico
        boolean estadoAnterior = producto.isActivo();
        producto.setActivo(!estadoAnterior);
        productoRepository.save(producto);

        // Obtener quien realiza la acción
        String documento = SecurityContextHolder.getContext().getAuthentication().getName();
        PersonaEntity adminLog = personaRepository.findByNumDoc(documento).orElseThrow();

        // Detalle descriptivol
        String accion = producto.isActivo() ? "Restaurado" : "Archivado";
        String usuarioVinculado = producto.getPersonaEntity().getUsua_crea();
        String detalle = String.format("El activo %s %s asociado a %s fue %s",
                producto.getNombre(), producto.getCpu(), usuarioVinculado ,accion);
        historialService.registrarEvento(producto, "ESTADO_LOGICO", detalle, adminLog.getUsua_crea());
    }

    public ProductoEntity getEntity(ProductoRequest productoRequest) {
        ProductoEntity producto = new ProductoEntity();
        producto.setNombre(productoRequest.getNombre());
        producto.setCpu(productoRequest.getCpu());
        producto.setEstado(Estado.valueOf(productoRequest.getEstado().toUpperCase()));
        producto.setDescripcion(productoRequest.getDescripcion());
        producto.setEdadEquipo(productoRequest.getEdad());
        producto.setFechaRegistro(new Date(System.currentTimeMillis()));
        return producto;
    }

    public ProductoResponse getResponse(ProductoEntity producto){
        ProductoResponse productoResponse = new ProductoResponse();
        String usuario = producto.getPersonaEntity().getUsua_crea().trim().toUpperCase();
        String area = producto.getPersonaEntity().getArea();
        String sede = producto.getPersonaEntity().getSede();
        productoResponse.setEstado(producto.getEstado().name());
        productoResponse.setId(producto.getId());
        productoResponse.setUsuario(usuario);
        productoResponse.setArea(area);
        productoResponse.setSede(sede);
        productoResponse.setNombre(producto.getNombre());
        productoResponse.setCpu(producto.getCpu());
        productoResponse.setDescripcion(producto.getDescripcion());
        productoResponse.setEdad(producto.getEdadEquipo());
        productoResponse.setFechaRegistro(producto.getFechaRegistro());
        productoResponse.setFoto(producto.getFoto());
        productoResponse.setActivo(producto.isActivo());
        return productoResponse;
    }
}
