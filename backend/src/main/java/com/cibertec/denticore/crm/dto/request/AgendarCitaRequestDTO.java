package com.cibertec.denticore.crm.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AgendarCitaRequestDTO {

    @NotNull(message = "El id del paciente es obligatorio")
    private Integer idPaciente;

    @NotNull(message = "El id del odontólogo es obligatorio")
    private Integer idOdontologo;

    @NotNull(message = "La fecha y hora son obligatorias")
    private String fechaHora;
}
