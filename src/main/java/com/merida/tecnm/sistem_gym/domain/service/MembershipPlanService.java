package com.merida.tecnm.sistem_gym.domain.service;

import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipPlanRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MembershipPlanService {
    private final MembershipPlanRepository repository;

    public MembershipPlanService(MembershipPlanRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MembershipPlan> getAll() {
        return repository.getAll();
    }

    @Transactional(readOnly = true)
    public MembershipPlan getPlan(Integer planId) {
        return repository.getPlan(planId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan no encontrado"));
    }

    @Transactional
    public MembershipPlan create(MembershipPlan plan) {
        plan.setPlanId(null);
        return repository.save(plan);
    }

    @Transactional
    public MembershipPlan update(Integer planId, MembershipPlan plan) {
        getPlan(planId);
        plan.setPlanId(planId);
        return repository.save(plan);
    }

    @Transactional
    public void delete(Integer planId) {
        getPlan(planId);
        repository.delete(planId);
    }
}
