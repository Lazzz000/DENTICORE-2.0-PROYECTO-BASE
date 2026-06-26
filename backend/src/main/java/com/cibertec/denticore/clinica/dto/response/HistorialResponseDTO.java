package com.cibertec.denticore.clinica.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class HistorialResponseDTO {

    private Integer idPaciente;
    private String codigoHistorial;
    private String nombres;
    private String apellidos;
    private List<AtencionDTO> atenciones;
}
