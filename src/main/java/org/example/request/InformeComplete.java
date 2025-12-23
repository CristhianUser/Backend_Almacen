package org.example.request;

import lombok.Data;

@Data
public class InformeComplete {
    private InformeRequest informeRequest;
    private String descripcion;
    private String recomendaciones;
}
