package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.InformeEntity;
import org.example.request.InformeRequest;
import org.example.service.InformeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1")
@RequiredArgsConstructor
public class InformeController {
    private final InformeService informeService;

    @PostMapping("/createInforme")
    public String CrearInforme(@RequestBody InformeRequest informeRequest){
        return informeService.crearInforme(informeRequest);
    }

    @GetMapping("/listInformes")
    public ResponseEntity<List<InformeEntity>> listInformes(){
        return ResponseEntity.ok(informeService.listInformeEntities());
    }

    @PutMapping("/respuestaInforme")
    public ResponseEntity<String> respuestaInforme(@RequestParam Long id,
                                                   @RequestParam String estado,
                                                   @RequestParam String respuesta){
        return ResponseEntity.ok(informeService.agregarRespuesta(id, estado, respuesta));
    }

}
