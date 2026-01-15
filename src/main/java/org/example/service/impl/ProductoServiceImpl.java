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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final PersonaRepository personaRepository;
    private final UploadFileService uploadFileService;
    private final HistorialService historialService;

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
        historialService.registrarEvento(producto, "CREACION",producto.getNombre()+" "+producto.getCpu()+" "+producto.getDescripcion(), usuario);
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
        PersonaEntity personaEntity = personaRepository.findByNumDoc(documento).orElseThrow();
        String usuario = personaEntity.getUsua_crea();

        ProductoEntity productoActualizar = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        // 2. Verificar existencia del usuario/persona
        PersonaEntity persona = personaRepository.findById(productoRequest.getIdUsuario())
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        productoActualizar.setNombre(productoRequest.getNombre());
        productoActualizar.setCpu(productoRequest.getCpu());
        productoActualizar.setDescripcion(productoRequest.getDescripcion());
        productoActualizar.setEdadEquipo(productoRequest.getEdad());
        if (productoRequest.getEstado() != null) {
            productoActualizar.setEstado(Estado.valueOf(productoRequest.getEstado().trim().toUpperCase()));
        }
        productoActualizar.setPersonaEntity(persona);
        if (file != null && !file.isEmpty()) {
            try {
                String nombreImagen = uploadFileService.urlString(file, productoRequest.getNombre());
                productoActualizar.setFoto(nombreImagen);
            } catch (IOException e) {
                return "Error al procesar la imagen";
            }
        }
        productoRepository.save(productoActualizar);
        historialService.registrarEvento(productoActualizar,"ACTUALIZACION","ACTUALIZANDO EL ACTIVO", usuario);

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
        return "Activo "+producto.getNombre()+" "+producto.getCpu()+" registrado con exito";
    }

    @Override
    public void actualizarEstado(Long id, String nuevoEstado) {
        Estado estado = Estado.valueOf(nuevoEstado.trim().toUpperCase());
        productoRepository.updateEstadoOnly(id, estado);
    }

    @Override
    public void eliminarActivo(Long id) {
       ProductoEntity producto = productoRepository.findById(id).orElseThrow(
                                 () -> new RuntimeException("Producto no encontrado"));
       producto.setActivo(!producto.isActivo());
       productoRepository.save(producto);
       String documento = SecurityContextHolder.getContext().getAuthentication().getName();
       PersonaEntity usuario = personaRepository.findByNumDoc(documento).orElseThrow();
       String usuarioResponsable = usuario.getUsua_crea();
        historialService.registrarEvento(producto, "ESTADO", producto.getNombre()+" "+producto.getCpu(),usuarioResponsable);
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
