package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductoResponse {
    private String estado;
    private Long id;
    private String usuario;
    private String area;
    private String sede;
    private String nombre;
    private String cpu;
    private String descripcion;
    private Integer edad;
    private Date fechaRegistro;
    private String foto;
    private boolean activo;
}
