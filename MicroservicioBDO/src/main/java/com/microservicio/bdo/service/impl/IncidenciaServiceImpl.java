package com.microservicio.bdo.service.impl;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.entity.Incidencia;
import com.microservicio.bdo.entity.Usuario;
import com.microservicio.bdo.errorhandler.exceptions.MyBusinessException;
import com.microservicio.bdo.errorhandler.exceptions.NoDataFoundException;
import com.microservicio.bdo.mapper.IncidenciaMapper;
import com.microservicio.bdo.repository.IncidenciaRepository;
import com.microservicio.bdo.repository.UsuarioRepository;
import com.microservicio.bdo.service.IncidenciaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class IncidenciaServiceImpl implements IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final IncidenciaMapper incidenciaMapper;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<IncidenciaDTO> consultarIncidencias(EstadoIncidencia estado) {
        List<Incidencia> incidencias = (estado != null)
                ? incidenciaRepository.findByEstado(estado)
                : incidenciaRepository.findAll();

        return incidencias.stream()
                .map(incidenciaMapper::toDto)
                .toList();
    }

    @Override
    public IncidenciaDTO crearIncidencia(IncidenciaDTO incidenciaDTO) {
        log.info("Creando nueva incidencia: {}", incidenciaDTO.getTitulo());

        Incidencia incidencia = incidenciaMapper.toEntity(incidenciaDTO);

        //en la creacion se debe usar siempre el estado ABIERTA
        if(incidencia.getEstado()!=EstadoIncidencia.ABIERTA) {
            incidencia.setEstado(EstadoIncidencia.ABIERTA);
        }

        incidencia.setUsuarioAsignado(obtenerUsuarioAsignado(incidenciaDTO));

        Incidencia guardada = incidenciaRepository.save(incidencia);
        log.info("Incidencia creada correctamente con id={}", guardada.getId());

        return incidenciaMapper.toDto(guardada);
    }

    @Override
    public IncidenciaDTO cambiarEstado(Long id, EstadoIncidencia nuevoEstado) {
        log.info("Cambiando estado de incidencia id={} a {}", id, nuevoEstado);

        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado es obligatorio");
        }

        Incidencia incidenciaActual = incidenciaRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundException("No se encontró la incidencia con id: " + id));

        if (incidenciaActual.getEstado() == EstadoIncidencia.CERRADA) {
            //Si la incidencia está CERRADA y se quiere cambiar el estado a CERRADA nuevamente, devolvemos el DTO y no ejecutamos ningun proceso en la base de datos
            if (nuevoEstado == EstadoIncidencia.CERRADA) {
                log.info("La incidencia id={} ya se encuentra en estado CERRADA; no se realizan cambios", id);
                return incidenciaMapper.toDto(incidenciaActual);
            }
            log.warn("Intento de modificar incidencia cerrada id={}", id);
            throw new MyBusinessException("Una incidencia en estado CERRADA no puede reabrirse ni cambiar de estado");
        }

        incidenciaActual.setEstado(nuevoEstado);
        Incidencia incidenciaNueva = incidenciaRepository.save(incidenciaActual);
        log.info("Estado actualizado para incidencia id={}: {}", id, incidenciaNueva.getEstado());

        return incidenciaMapper.toDto(incidenciaNueva);
    }

    private Usuario obtenerUsuarioAsignado(IncidenciaDTO dto) {
        if (dto.getUsuarioAsignado() == null || dto.getUsuarioAsignado().getId() == null) {
            return null;
        }
        Long usuarioId = dto.getUsuarioAsignado().getId();
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NoDataFoundException("No se encontró el usuario con id: " + usuarioId));
    }
}
