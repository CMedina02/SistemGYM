package com.merida.tecnm.sistem_gym.persistence.mapper;

import com.merida.tecnm.sistem_gym.domain.Membership;
import com.merida.tecnm.sistem_gym.persistence.entity.Membresia;
import java.util.List;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = MembershipItemMapper.class)
public interface MembershipMapper {
    @Mapping(source = "idMembresia", target = "membershipId")
    @Mapping(source = "idMiembro", target = "memberId")
    @Mapping(source = "fechaRegistro", target = "registeredAt")
    @Mapping(source = "activo", target = "active")
    @Mapping(source = "detalles", target = "items")
    Membership toMembership(Membresia membresia);

    List<Membership> toMemberships(List<Membresia> membresias);

    @InheritInverseConfiguration
    @Mapping(target = "miembro", ignore = true)
    Membresia toMembresia(Membership membership);

    @InheritConfiguration(name = "toMembresia")
    @Mapping(target = "idMembresia", ignore = true)
    @Mapping(target = "detalles", ignore = true)
    void updateMembresia(Membership membership, @MappingTarget Membresia membresia);
}
