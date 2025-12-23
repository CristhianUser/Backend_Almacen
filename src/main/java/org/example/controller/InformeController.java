package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.InformeEntity;
import org.example.request.InformeComplete;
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
    public String CrearInforme(@RequestBody InformeComplete informeComplete){
        return informeService.crearInforme(informeComplete);
    }

    @GetMapping("/listInformes")
    public ResponseEntity<List<InformeEntity>> listInformes(){
        return ResponseEntity.ok(informeService.listInformeEntities());
    }

}
