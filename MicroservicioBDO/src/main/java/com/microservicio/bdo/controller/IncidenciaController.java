package com.microservicio.bdo.controller;

import com.microservicio.bdo.dto.IncidenciaDTO;
import com.microservicio.bdo.dto.response.ErrorResponse;
import com.microservicio.bdo.dto.response.WrapperResponse;
import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.service.IncidenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("bdo/api/incidencias")
@RequiredArgsConstructor
@Tag(name = "Incidencias", description = "Servicios para la gestión de las incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    @GetMapping
    @Operation(
            summary = "Obtener las incidencias registradas",
            description = "Devuelve una lista de las incidencias registradas en el sistema. Permite filtrar por el campo 'estado' si se le informa."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de incidencias obtenida correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "El parámetro 'estado' no tiene un valor válido (ABIERTA, EN_CURSO, CERRADA)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    }
    )
    public ResponseEntity<WrapperResponse<List<IncidenciaDTO>>> consultarIncidencias(
            @Parameter(description = "Estado opcional para filtrar la incidencia por estado (ABIERTA, EN_CURSO, CERRADA)")
            @RequestParam(required = false) EstadoIncidencia estado) {
        List<IncidenciaDTO> incidencias = incidenciaService.consultarIncidencias(estado);
        return new WrapperResponse<>(incidencias, true, "Incidencias consultadas correctamente").createResponse(HttpStatus.OK);
    }

    @Operation(
            summary = "Crear una nueva incidencia",
            description = "Inserta un nueva incidencia en la base datos. El estado inicial siempre será ABIERTA independientemente del valor informado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "La incidencia se ha creado correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación en el DTO, JSON mal formado o valor de enum inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se ha encontrado en el sistema el usuario informado por parámetros",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    }
    )
    @PostMapping
    public ResponseEntity<WrapperResponse<IncidenciaDTO>> crearIncidencia(@Valid @RequestBody IncidenciaDTO incidencia){
        IncidenciaDTO incidenciaCreada = incidenciaService.crearIncidencia(incidencia);
        return new WrapperResponse<>(incidenciaCreada, true, "Incidencia creada correctamente").createResponse(HttpStatus.CREATED);
    }

    @Operation(
            summary = "Cambiar estado de una incidencia",
            description = "Modifica el estado de la incidencia por el nuevo estado informado por parámetros.No permite reabrir ni modificar una incidencia en estado CERRADA."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Se ha actualizado la incidencia correctamente"),
            @ApiResponse(
                    responseCode = "400",
                    description = "El parámetro 'estado' tiene valor nulo o inválido, o el ID no tiene un formato numérico válido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se ha encontrado en el sistema la incidencia con el identificador informado por parámetros",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Se ha intentado reabrir una incidencia ya CERRADA (regla de negocio)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    }
    )
    @PatchMapping("/{id}/estado")
    public ResponseEntity<WrapperResponse<IncidenciaDTO>> cambiarEstado(
            @Parameter(description = "ID de la incidencia", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody IncidenciaDTO incidencia) {
        IncidenciaDTO incidenciaActualizada = incidenciaService.cambiarEstado(id, incidencia.getEstado());
        return new WrapperResponse<>(incidenciaActualizada, true, "Se ha actualizado el estado de la incidencia correctamente").createResponse(HttpStatus.OK);
    }
}
