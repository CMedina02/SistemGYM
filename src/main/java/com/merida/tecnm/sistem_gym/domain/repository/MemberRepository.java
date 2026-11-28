package com.merida.tecnm.sistem_gym.domain.repository;

import com.merida.tecnm.sistem_gym.domain.Member;
import java.util.List;
import java.util.Optional;

public interface MemberRepository {
    List<Member> getAll();
    Optional<Member> getMember(Integer memberId);
    Member save(Member member);
    void delete(Integer memberId);
}
