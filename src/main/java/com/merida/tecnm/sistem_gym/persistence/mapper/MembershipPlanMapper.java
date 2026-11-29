package com.merida.tecnm.sistem_gym.persistence.mapper;

import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.persistence.entity.Plan;
import java.util.List;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MembershipPlanMapper {
    @Mapping(source = "idPlan", target = "planId")
    @Mapping(source = "nombre", target = "name")
    @Mapping(source = "duracionMeses", target = "durationMonths")
    @Mapping(source = "precio", target = "price")
    @Mapping(source = "activo", target = "active")
    MembershipPlan toMembershipPlan(Plan plan);

    List<MembershipPlan> toMembershipPlans(List<Plan> planes);

    @InheritInverseConfiguration
    Plan toPlan(MembershipPlan plan);
}
