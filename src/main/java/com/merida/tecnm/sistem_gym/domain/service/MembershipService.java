package com.merida.tecnm.sistem_gym.domain.service;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.domain.Membership;
import com.merida.tecnm.sistem_gym.domain.MembershipItem;
import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.domain.repository.MemberRepository;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipPlanRepository;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipRepository;
import com.merida.tecnm.sistem_gym.domain.dto.MembershipRequest;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MembershipService {
    private final MembershipRepository repository;
    private final MemberRepository members;
    private final MembershipPlanRepository plans;

    public MembershipService(MembershipRepository repository, MemberRepository members,
                             MembershipPlanRepository plans) {
        this.repository = repository;
        this.members = members;
        this.plans = plans;
    }

    @Transactional(readOnly = true)
    public List<Membership> getAll() {
        return repository.getAll();
    }

    @Transactional(readOnly = true)
    public Membership getMembership(Integer membershipId) {
        return repository.getMembership(membershipId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Membresía no encontrada"));
    }

    @Transactional
    public Membership create(MembershipRequest request) {
        return repository.save(prepare(request, null));
    }

    @Transactional
    public Membership update(Integer membershipId, MembershipRequest request) {
        return repository.save(prepare(request, getMembership(membershipId)));
    }

    @Transactional
    public void delete(Integer membershipId) {
        getMembership(membershipId);
        repository.delete(membershipId);
    }

    private Membership prepare(MembershipRequest request, Membership existing) {
        Member member = members.getMember(request.getMemberId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));
        var requestedItem = request.getItems().get(0);
        MembershipPlan plan = plans.getPlan(requestedItem.getPlanId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan no encontrado"));
        if (!Boolean.TRUE.equals(member.getActive()) || !Boolean.TRUE.equals(plan.getActive())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El miembro y el plan deben estar activos");
        }

        MembershipItem previous = existing == null ? null : existing.getItems().get(0);
        boolean samePlan = previous != null && previous.getPlanId().equals(plan.getPlanId());
        boolean samePeriod = samePlan && previous.getStartDate().equals(requestedItem.getStartDate());
        MembershipItem item = new MembershipItem();
        item.setItemId(previous == null ? null : previous.getItemId());
        item.setPlanId(plan.getPlanId());
        item.setStartDate(requestedItem.getStartDate());
        item.setAppliedPrice(samePlan ? previous.getAppliedPrice() : plan.getPrice());
        item.setEndDate(samePeriod ? previous.getEndDate()
                : calculateEndDate(requestedItem.getStartDate(), plan.getDurationMonths()));

        Membership membership = new Membership();
        membership.setMembershipId(existing == null ? null : existing.getMembershipId());
        membership.setMemberId(member.getMemberId());
        membership.setRegisteredAt(existing == null ? LocalDateTime.now() : existing.getRegisteredAt());
        membership.setActive(request.getActive());
        membership.setItems(List.of(item));
        return membership;
    }

    private LocalDate calculateEndDate(LocalDate startDate, Integer months) {
        try {
            return startDate.plusMonths(months);
        } catch (DateTimeException | ArithmeticException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de vencimiento está fuera de rango");
        }
    }
}
