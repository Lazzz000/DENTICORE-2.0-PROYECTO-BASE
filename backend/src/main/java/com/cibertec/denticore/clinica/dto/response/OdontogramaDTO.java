package com.cibertec.denticore.clinica.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class OdontogramaDTO {

    private Integer id;
    private String tipo;
    private List<DetalleOdontogramaDTO> detalles;
}
