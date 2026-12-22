package com.microservicio.bdo.mapper;

import com.microservicio.bdo.dto.UsuarioDTO;
import com.microservicio.bdo.entity.Usuario;

public interface UsuarioMapper {

    UsuarioDTO toDto(Usuario entity);

    Usuario toEntity(UsuarioDTO dto);
}
