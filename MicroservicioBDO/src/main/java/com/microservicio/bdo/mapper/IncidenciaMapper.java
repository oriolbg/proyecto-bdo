package com.microservicio.bdo.mapper;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.entity.Incidencia;

public interface IncidenciaMapper {

    IncidenciaDTO toDto(Incidencia entity);

    Incidencia toEntity(IncidenciaDTO dto);
}
