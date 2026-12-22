package com.microservicio.bdo.repository;

import com.microservicio.bdo.entity.EstadoIncidencia;
import com.microservicio.bdo.entity.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    List<Incidencia> findByEstado(EstadoIncidencia estado);
}
