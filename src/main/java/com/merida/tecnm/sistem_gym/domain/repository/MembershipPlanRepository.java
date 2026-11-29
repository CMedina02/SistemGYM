package com.merida.tecnm.sistem_gym.domain.repository;

import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import java.util.List;
import java.util.Optional;

public interface MembershipPlanRepository {
    List<MembershipPlan> getAll();
    Optional<MembershipPlan> getPlan(Integer planId);
    MembershipPlan save(MembershipPlan plan);
    void delete(Integer planId);
}
