package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductoRequest {
    private Long idUsuario;
    private String estado;
    private String nombre;
    private String cpu;
    private String descripcion;
    private Integer edad;
    private MultipartFile foto;
}
