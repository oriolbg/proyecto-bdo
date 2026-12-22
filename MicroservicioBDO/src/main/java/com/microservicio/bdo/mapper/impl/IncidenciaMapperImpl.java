package com.microservicio.bdo.mapper.impl;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.entity.Incidencia;
import com.microservicio.bdo.mapper.IncidenciaMapper;
import com.microservicio.bdo.mapper.UsuarioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IncidenciaMapperImpl implements IncidenciaMapper {

    private final UsuarioMapper usuarioMapper;

    @Override
    public IncidenciaDTO toDto(Incidencia entity) {
        if ( entity == null ) {
            return null;
        }

        return IncidenciaDTO.builder()
                .id(entity.getId())
                .titulo(entity.getTitulo())
                .descripcion(entity.getDescripcion())
                .prioridad(entity.getPrioridad())
                .estado(entity.getEstado())
                .fechaCreacion(entity.getFechaCreacion())
                .usuarioAsignado(usuarioMapper.toDto(entity.getUsuarioAsignado()))
                .build();
    }

    @Override
    public Incidencia toEntity(IncidenciaDTO dto) {
        if (dto == null) {
            return null;
        }
        Incidencia incidencia = new Incidencia();
        incidencia.setId(dto.getId());
        incidencia.setTitulo(dto.getTitulo() != null ? dto.getTitulo().trim() : null);
        incidencia.setDescripcion(dto.getDescripcion());
        incidencia.setPrioridad(dto.getPrioridad());
        incidencia.setEstado(dto.getEstado() != null ? dto.getEstado() : EstadoIncidencia.ABIERTA);
        incidencia.setFechaCreacion(dto.getFechaCreacion());
        incidencia.setUsuarioAsignado(usuarioMapper.toEntity(dto.getUsuarioAsignado()));
        return incidencia;
    }
}
