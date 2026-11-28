package com.merida.tecnm.sistem_gym.persistence.mapper;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.persistence.entity.Miembro;
import java.util.List;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MemberMapper {
    @Mapping(source = "idMiembro", target = "memberId")
    @Mapping(source = "nombre", target = "firstName")
    @Mapping(source = "apellidos", target = "lastName")
    @Mapping(source = "correo", target = "email")
    @Mapping(source = "telefono", target = "phone")
    @Mapping(source = "activo", target = "active")
    Member toMember(Miembro miembro);

    List<Member> toMembers(List<Miembro> miembros);

    @InheritInverseConfiguration
    Miembro toMiembro(Member member);
}
