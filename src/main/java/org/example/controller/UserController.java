package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.request.InformeRequest;
import org.example.request.ProductoRequest;
import org.example.response.InformeResponse;
import org.example.response.ProductoResponse;
import org.example.service.InformeService;
import org.example.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequestMapping("/api/user/v1")
@RestController
@RequiredArgsConstructor
public class UserController {

    private final ProductoService productoService;
    private final InformeService informeService;

    @GetMapping("/saludo")
    public ResponseEntity<String> saludo(){
        return ResponseEntity.ok("Hola usuario");
    }

    @PostMapping("/crear-activo")
    public ResponseEntity<String> crearActivoByUsuario(@RequestPart("fotoFile")MultipartFile file,
                                                       @RequestPart("producto")ProductoRequest productoRequest) throws IOException {
        return ResponseEntity.ok(productoService.crearProductoByUsuario(productoRequest,file));
    }

    @GetMapping("/mis-activos")
    public ResponseEntity<List<ProductoResponse>> listadeActivosByUsuario(){
        return ResponseEntity.ok(productoService.listProductosResponsefindByIdUsuario());
    }

    @PostMapping("/crear-informe")
    public ResponseEntity<String> crearInformeByUsuario(@RequestBody InformeRequest informeRequest){
        return ResponseEntity.ok(informeService.crearInforme(informeRequest));
    }

    @GetMapping("/mis-informes")
    public ResponseEntity<List<InformeResponse>> listadeInformesByUsuario(){
        return ResponseEntity.ok(informeService.listaByUsuarioInformeResponses());
    }

    @PostMapping("/registrar-mi-activo")
    public ResponseEntity<String> crearActivos(){
        return ResponseEntity.ok("Activo creado con exito");
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            // Extraemos el valor del JSON: { "estado": "CRITICO" }
            String nuevoEstadoStr = body.get("estado");

            if (nuevoEstadoStr == null) {
                return ResponseEntity.badRequest().body("El campo 'estado' es requerido.");
            }
            productoService.actualizarEstado(id, nuevoEstadoStr);
            return ResponseEntity.ok(Map.of("message", "Estado actualizado con éxito"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Estado no válido: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/archivarActivo/{id}")
    public ResponseEntity<Void> archivarActivo(@PathVariable Long id){
        productoService.eliminarActivo(id);
        return ResponseEntity.ok().build();
    }

}
