package com.cibertec.denticore.crm.dto.event;

import lombok.Data;

@Data
public class CitaCreadaEvent {

    private Integer idCita;
    private Integer idPaciente;
    private String fechaHora;
    private String nombreOdontologo;
}
