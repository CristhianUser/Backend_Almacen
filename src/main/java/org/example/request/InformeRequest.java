package org.example.request;

import lombok.Data;

import java.util.Date;
import java.util.Set;

@Data
public class InformeRequest {
    private Long idUsuario;
    private Set<String> motivos;
}
