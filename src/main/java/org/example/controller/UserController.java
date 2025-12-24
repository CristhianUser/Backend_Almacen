package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.response.ProductoResponse;
import org.example.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/user/v1")
@RestController
@RequiredArgsConstructor
public class UserController {

    private final ProductoService productoService;

    @GetMapping("/saludo")
    public ResponseEntity<String> saludo(){
        return ResponseEntity.ok("Hola usuario");
    }

    @GetMapping("/mis-activos")
    public ResponseEntity<List<ProductoResponse>> listadeActivosByUsuario(){
        return ResponseEntity.ok(productoService.listProductosResponsefindByIdUsuario());
    }

    @PostMapping("/registrar-mi-activo")
    public ResponseEntity<String> crearActivos(){
        return ResponseEntity.ok("Activo creado con exito");
    }
}
