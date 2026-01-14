package org.example.controller;

import feign.Response;
import lombok.RequiredArgsConstructor;
import org.example.constants.Constans;
import org.example.entity.HistorialEntity;
import org.example.entity.ProductoEntity;
import org.example.request.ProductoRequest;
import org.example.response.ProductoResponse;
import org.example.service.HistorialService;
import org.example.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RequestMapping("/api/admin/v1")
@RequiredArgsConstructor
@RestController
public class ProductController {

    private final ProductoService productoService;
    private final HistorialService historialService;

    @GetMapping("/listProductos")
    public ResponseEntity<List<ProductoResponse>> listProductos(@RequestParam(name = "search", required = false) String buscar){
        return ResponseEntity.ok(productoService.listProductoResponsesFilter(buscar));
    }

    @PostMapping("/createProducto")
    public ResponseEntity<ProductoEntity> crearProducto(@RequestPart("fotoFile")MultipartFile file,
                                                        @RequestPart("producto") ProductoRequest productoRequest) throws IOException {
        return ResponseEntity.ok(productoService.crearProducto(productoRequest,file));
    }

    @GetMapping("/historial-producto/{id}")
    public List<HistorialEntity> historialByProducto(@PathVariable Long id){
        return historialService.historialByActivo(id);
    }

    @GetMapping("/producto/{id}")
    public ResponseEntity<ProductoResponse> findByProducto(@PathVariable Long id){
        return ResponseEntity.ok(productoService.findById(id));
    }

    @PostMapping("/producto/actualizar/{id}")
    public ResponseEntity<String> actualizarProducto(@PathVariable Long id,
                                                     @RequestPart("fotoFile") MultipartFile file,
                                                     @RequestPart("producto") ProductoRequest productoRequest){
        return ResponseEntity.ok(productoService.actualizarProducto(id, productoRequest, file));
    }

    @PatchMapping("/producto/eliminar/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id){
        productoService.eliminarActivo(id);
        return ResponseEntity.ok().build();
    }

}
