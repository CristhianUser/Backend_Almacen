package org.example.response;

import lombok.Data;

import java.util.Date;

@Data
public class InformeResponse {
    private String estado;
    private String producto;
    private String motivo;
    private Date fecha;
    private String descripcion;
    private Date fechaSolucion;
    private String solucion;
}
