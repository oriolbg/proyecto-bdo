package com.microservicio.bdo.mapper.impl;

import com.microservicio.bdo.dto.UsuarioDTO;
import com.microservicio.bdo.entity.Usuario;
import com.microservicio.bdo.mapper.UsuarioMapper;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapperImpl implements UsuarioMapper {

    @Override
    public UsuarioDTO toDto(Usuario entity) {
        if (entity == null) {
            return null;
        }
        return UsuarioDTO.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .build();
    }

    @Override
    public Usuario toEntity(UsuarioDTO dto) {
        if (dto == null) {
            return null;
        }
        Usuario usuario = new Usuario();
        usuario.setId(dto.getId());
        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());
        return usuario;
    }
}
