package com.merida.tecnm.sistem_gym.persistence.mapper;

import com.merida.tecnm.sistem_gym.domain.MembershipItem;
import com.merida.tecnm.sistem_gym.persistence.entity.DetalleMembresia;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MembershipItemMapper {
    @Mapping(source = "idDetalle", target = "itemId")
    @Mapping(source = "idPlan", target = "planId")
    @Mapping(source = "fechaInicio", target = "startDate")
    @Mapping(source = "fechaVencimiento", target = "endDate")
    @Mapping(source = "precioAplicado", target = "appliedPrice")
    MembershipItem toMembershipItem(DetalleMembresia detalle);

    @InheritInverseConfiguration
    @Mapping(target = "membresia", ignore = true)
    @Mapping(target = "plan", ignore = true)
    DetalleMembresia toDetalle(MembershipItem item);

    @InheritConfiguration(name = "toDetalle")
    @Mapping(target = "idDetalle", ignore = true)
    void updateDetalle(MembershipItem item, @MappingTarget DetalleMembresia detalle);
}
