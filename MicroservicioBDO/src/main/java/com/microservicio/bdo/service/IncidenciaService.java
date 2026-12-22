package com.microservicio.bdo.service;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.entity.EstadoIncidencia;

import java.util.List;

public interface IncidenciaService {

    IncidenciaDTO crearIncidencia(IncidenciaDTO incidenciaDTO);

    List<IncidenciaDTO> consultarIncidencias(EstadoIncidencia estado);

    IncidenciaDTO cambiarEstado(Long id, EstadoIncidencia nuevoEstado);
}
