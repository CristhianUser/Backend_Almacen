package org.example.request;

import lombok.Data;

import java.util.Date;
import java.util.Set;

@Data
public class InformeRequest {
    private String estado;
    private Long idActivo;
    private String descripcion;
    private String recomendaciones;
}
