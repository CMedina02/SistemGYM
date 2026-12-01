package com.merida.tecnm.sistem_gym.persistence.mapper;

import com.merida.tecnm.sistem_gym.domain.UserAccount;
import com.merida.tecnm.sistem_gym.persistence.entity.Usuario;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(source = "idUsuario", target = "userId")
    @Mapping(source = "rol", target = "role")
    @Mapping(source = "activo", target = "active")
    UserAccount toUserAccount(Usuario usuario);

    @InheritInverseConfiguration
    Usuario toUsuario(UserAccount user);
}
