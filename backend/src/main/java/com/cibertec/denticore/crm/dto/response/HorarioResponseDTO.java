package com.cibertec.denticore.crm.dto.response;

import lombok.Data;

@Data
public class HorarioResponseDTO {

    private Integer id;
    private String fechaHora;
    private Integer idOdontologo;
    private String nombreOdontologo;
    private String especialidad;
    private Boolean disponible;
}
