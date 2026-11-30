package com.merida.tecnm.sistem_gym.domain.repository;

import com.merida.tecnm.sistem_gym.domain.Membership;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository {
    List<Membership> getAll();
    Optional<Membership> getMembership(Integer membershipId);
    Membership save(Membership membership);
    void delete(Integer membershipId);
}
