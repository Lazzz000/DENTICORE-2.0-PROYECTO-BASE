package com.cibertec.denticore.clinica.dto.response;

import lombok.Data;

@Data
public class AtencionDTO {

    private Integer id;
    private String fechaAtencion;
    private String motivoConsulta;
    private String notasClinicas;
    private OdontogramaDTO odontograma;
}
