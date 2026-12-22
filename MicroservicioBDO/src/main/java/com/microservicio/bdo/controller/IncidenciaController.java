package com.microservicio.bdo.controller;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.dto.response.WrapperResponse;
import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("bdo/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    @GetMapping
    public ResponseEntity<WrapperResponse<List<IncidenciaDTO>>> consultarIncidencias(@RequestParam(required = false) EstadoIncidencia estado) {
        List<IncidenciaDTO> incidencias = incidenciaService.consultarIncidencias(estado);
        return new WrapperResponse<>(incidencias, true, "Incidencias consultadas correctamente").createResponse(HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<WrapperResponse<IncidenciaDTO>> crearIncidencia(@Valid @RequestBody IncidenciaDTO incidencia){
        IncidenciaDTO incidenciaCreada = incidenciaService.crearIncidencia(incidencia);
        return new WrapperResponse<>(incidenciaCreada, true, "Incidencia creada correctamente").createResponse(HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<WrapperResponse<IncidenciaDTO>> cambiarEstado(@PathVariable Long id, @RequestBody IncidenciaDTO incidencia) {
        IncidenciaDTO incidenciaActualizada = incidenciaService.cambiarEstado(id, incidencia.getEstado());
        return new WrapperResponse<>(incidenciaActualizada, true, "Se ha actualizado el estado de la incidencia correctamente").createResponse(HttpStatus.OK);
    }
}
