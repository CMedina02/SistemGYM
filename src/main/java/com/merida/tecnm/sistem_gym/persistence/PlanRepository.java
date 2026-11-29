package com.merida.tecnm.sistem_gym.persistence;

import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipPlanRepository;
import com.merida.tecnm.sistem_gym.persistence.crud.PlanCrudRepository;
import com.merida.tecnm.sistem_gym.persistence.entity.Plan;
import com.merida.tecnm.sistem_gym.persistence.mapper.MembershipPlanMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PlanRepository implements MembershipPlanRepository {
    private final PlanCrudRepository crud;
    private final MembershipPlanMapper mapper;

    public PlanRepository(PlanCrudRepository crud, MembershipPlanMapper mapper) {
        this.crud = crud;
        this.mapper = mapper;
    }

    @Override
    public List<MembershipPlan> getAll() {
        return mapper.toMembershipPlans((List<Plan>) crud.findAll());
    }

    @Override
    public Optional<MembershipPlan> getPlan(Integer planId) {
        return crud.findById(planId).map(mapper::toMembershipPlan);
    }

    @Override
    public MembershipPlan save(MembershipPlan plan) {
        return mapper.toMembershipPlan(crud.save(mapper.toPlan(plan)));
    }

    @Override
    public void delete(Integer planId) {
        crud.deleteById(planId);
    }
}
