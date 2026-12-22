package com.microservicio.bdo.service.impl;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.dto.UsuarioDTO;
import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.entity.Incidencia;
import com.microservicio.bdo.entity.Prioridad;
import com.microservicio.bdo.entity.Usuario;
import com.microservicio.bdo.errorhandler.exceptions.MyBusinessException;
import com.microservicio.bdo.errorhandler.exceptions.NoDataFoundException;
import com.microservicio.bdo.mapper.IncidenciaMapper;
import com.microservicio.bdo.repository.IncidenciaRepository;
import com.microservicio.bdo.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests Unitarios - IncidenciaServiceImpl")
public class IncidenciaServiceImplTest {

    @Mock
    private IncidenciaRepository incidenciaRepository;

    @Mock
    private IncidenciaMapper incidenciaMapper;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private IncidenciaServiceImpl incidenciaService;

    @Test
    @DisplayName("Generacion de Incidencia y Fuerza el estado ABIERTA")
    void crearIncidencia_debeForzarEstadoAbiertaYAsignarUsuario() {
        // Arrange
        UsuarioDTO usuarioDTO = UsuarioDTO.builder().id(1L).build();
        IncidenciaDTO entrada = IncidenciaDTO.builder()
                .titulo("Fallo en login")
                .descripcion("Error 500 al autenticar")
                .prioridad(Prioridad.ALTA)
                .estado(EstadoIncidencia.CERRADA) // Intentamos enviarla cerrada
                .usuarioAsignado(usuarioDTO)
                .build();

        Usuario usuarioEntity = new Usuario();
        usuarioEntity.setId(1L);
        usuarioEntity.setNombre("Ana");
        usuarioEntity.setEmail("ana@bdo.com");

        Incidencia incidenciaMapeada = new Incidencia();
        incidenciaMapeada.setTitulo("Fallo en login");
        incidenciaMapeada.setPrioridad(Prioridad.ALTA);
        incidenciaMapeada.setEstado(EstadoIncidencia.CERRADA);

        Incidencia incidenciaGuardada = new Incidencia();
        incidenciaGuardada.setId(10L);
        incidenciaGuardada.setTitulo("Fallo en login");
        incidenciaGuardada.setPrioridad(Prioridad.ALTA);
        incidenciaGuardada.setEstado(EstadoIncidencia.ABIERTA);
        incidenciaGuardada.setUsuarioAsignado(usuarioEntity);

        IncidenciaDTO dtoEsperado = IncidenciaDTO.builder()
                .id(10L)
                .titulo("Fallo en login")
                .prioridad(Prioridad.ALTA)
                .estado(EstadoIncidencia.ABIERTA)
                .usuarioAsignado(UsuarioDTO.builder().id(1L).nombre("Ana").email("ana@bdo.com").build())
                .build();

        when(incidenciaMapper.toEntity(entrada)).thenReturn(incidenciaMapeada);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioEntity));
        when(incidenciaRepository.save(incidenciaMapeada)).thenReturn(incidenciaGuardada);
        when(incidenciaMapper.toDto(incidenciaGuardada)).thenReturn(dtoEsperado);

        // Act
        IncidenciaDTO resultado = incidenciaService.crearIncidencia(entrada);

        // Assert
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals(EstadoIncidencia.ABIERTA, resultado.getEstado());
        assertEquals(EstadoIncidencia.ABIERTA, incidenciaMapeada.getEstado());
        assertEquals(usuarioEntity, incidenciaMapeada.getUsuarioAsignado());

        verify(usuarioRepository).findById(1L);
        verify(incidenciaRepository).save(incidenciaMapeada);
    }

    @Test
    @DisplayName("Intento de cambio de estado de incidencia CERRADA y lanzamiento de Excepcion - Regla de Negocio")
    void cambiarEstado_cuandoIncidenciaEstaCerrada_debeLanzarMyBusinessException() {
        // Arrange
        Long idIncidencia = 5L;
        Incidencia incidenciaCerrada = new Incidencia();
        incidenciaCerrada.setId(idIncidencia);
        incidenciaCerrada.setEstado(EstadoIncidencia.CERRADA);

        when(incidenciaRepository.findById(idIncidencia)).thenReturn(Optional.of(incidenciaCerrada));

        // Act
        MyBusinessException ex = assertThrows(MyBusinessException.class, () -> incidenciaService.cambiarEstado(idIncidencia, EstadoIncidencia.EN_CURSO));

        // Assert
        assertEquals("Una incidencia en estado CERRADA no puede reabrirse ni cambiar de estado", ex.getMessage());

        verify(incidenciaRepository).findById(idIncidencia);
        verify(incidenciaRepository, never()).save(any(Incidencia.class));
    }

    @Test
    @DisplayName("Error proceso de Cambio de Estado - Valor para nuevo estado es NULO")
    void cambiarEstado_cuandoNuevoEstadoEsNulo_debeLanzarIllegalArgumentException() {
        // Arrange
        Long idIncidencia = 5L;

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> incidenciaService.cambiarEstado(idIncidencia, null)
        );

        assertEquals("El nuevo estado es obligatorio", ex.getMessage());
        verifyNoInteractions(incidenciaRepository); //Verifica que no se ha ejecutado ninguna funcion del repository
    }

    @Test
    @DisplayName("Error proceso de Cambio de Estado - Incidencia no existe")
    void cambiarEstado_cuandoIncidenciaNoExiste_debeLanzarNoDataFoundException() {
        // Arrange
        Long idInexistente = 99L;
        when(incidenciaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        NoDataFoundException ex = assertThrows(NoDataFoundException.class, () -> incidenciaService.cambiarEstado(idInexistente, EstadoIncidencia.EN_CURSO)
        );

        assertEquals("No se encontró la incidencia con id: " + idInexistente, ex.getMessage());
        verify(incidenciaRepository).findById(idInexistente);
        verify(incidenciaRepository, never()).save(any(Incidencia.class));
    }

    @Test
    @DisplayName("Error proceso de Creacion de Incidencia - Usuario asignado no existe")
    void crearIncidencia_cuandoUsuarioAsignadoNoExiste_debeLanzarNoDataFoundException() {
        // Arrange
        Long usuarioIdInexistente = 99L;
        IncidenciaDTO entrada = IncidenciaDTO.builder()
                .titulo("Fallo en exportación")
                .prioridad(Prioridad.MEDIA)
                .usuarioAsignado(UsuarioDTO.builder().id(usuarioIdInexistente).build())
                .build();

        Incidencia incidenciaMapeada = new Incidencia();
        incidenciaMapeada.setTitulo("Fallo en exportación");
        incidenciaMapeada.setPrioridad(Prioridad.MEDIA);
        incidenciaMapeada.setEstado(EstadoIncidencia.ABIERTA);

        when(incidenciaMapper.toEntity(entrada)).thenReturn(incidenciaMapeada);
        when(usuarioRepository.findById(usuarioIdInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        NoDataFoundException ex = assertThrows(NoDataFoundException.class, () -> incidenciaService.crearIncidencia(entrada));

        assertEquals("No se encontró el usuario con id: " + usuarioIdInexistente, ex.getMessage());
        verify(usuarioRepository).findById(usuarioIdInexistente);
        verify(incidenciaRepository, never()).save(any(Incidencia.class));
    }

    @Test
    @DisplayName("Proceso de Cambio de Estado - Incidencia CERRADA con nuevo estado CERRADA - Servicio devuelve la incidencia sin realizar operaciones")
    void cambiarEstado_cuandoIncidenciaEstaCerradaYNuevoEstadoEsCerrada_debeDevolverDtoSinGuardar() {
        // Arrange
        Long idIncidencia = 5L;
        Incidencia incidenciaCerrada = new Incidencia();
        incidenciaCerrada.setId(idIncidencia);
        incidenciaCerrada.setEstado(EstadoIncidencia.CERRADA);

        IncidenciaDTO dtoEsperado = IncidenciaDTO.builder()
                .id(idIncidencia)
                .estado(EstadoIncidencia.CERRADA)
                .build();

        when(incidenciaRepository.findById(idIncidencia)).thenReturn(Optional.of(incidenciaCerrada));
        when(incidenciaMapper.toDto(incidenciaCerrada)).thenReturn(dtoEsperado);

        // Act
        IncidenciaDTO resultado = incidenciaService.cambiarEstado(idIncidencia, EstadoIncidencia.CERRADA);

        // Assert
        assertNotNull(resultado);
        assertEquals(idIncidencia, resultado.getId());
        assertEquals(EstadoIncidencia.CERRADA, resultado.getEstado());

        verify(incidenciaRepository).findById(idIncidencia);
        verify(incidenciaRepository, never()).save(any(Incidencia.class));
        verify(incidenciaMapper).toDto(incidenciaCerrada);
    }
}
