package com.microservicio.bdo.service.integration;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.dto.UsuarioDTO;
import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.entity.Prioridad;
import com.microservicio.bdo.entity.Usuario;
import com.microservicio.bdo.repository.UsuarioRepository;
import com.microservicio.bdo.service.IncidenciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class IncidenciaServiceIntegrationTest {

    @Autowired
    private IncidenciaService incidenciaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void flujoCompleto_crearConsultarYCambiarEstado() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setNombre("Carlos Pérez");
        usuario.setEmail("carlos.test@bdo.com");
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        IncidenciaDTO nueva = IncidenciaDTO.builder()
                .titulo("Error de integración con H2")
                .descripcion("Validación completa de servicio, mapper y repositorio")
                .prioridad(Prioridad.MEDIA)
                .usuarioAsignado(UsuarioDTO.builder().id(usuarioGuardado.getId()).build())
                .build();

        // Act 1: crear incidencia
        IncidenciaDTO creada = incidenciaService.crearIncidencia(nueva);

        // Assert 1
        assertNotNull(creada.getId());
        assertNotNull(creada.getFechaCreacion());
        assertEquals(EstadoIncidencia.ABIERTA, creada.getEstado());
        assertEquals("Carlos Pérez", creada.getUsuarioAsignado().getNombre());

        // Act 2: consultar filtrando por ABIERTA
        List<IncidenciaDTO> abiertas = incidenciaService.consultarIncidencias(EstadoIncidencia.ABIERTA);

        // Assert 2
        assertTrue(abiertas.stream().anyMatch(i -> i.getId().equals(creada.getId())));

        // Act 3: cambiar estado a EN_CURSO
        IncidenciaDTO actualizada = incidenciaService.cambiarEstado(creada.getId(), EstadoIncidencia.EN_CURSO);

        // Assert 3
        assertEquals(EstadoIncidencia.EN_CURSO, actualizada.getEstado());
    }
}
