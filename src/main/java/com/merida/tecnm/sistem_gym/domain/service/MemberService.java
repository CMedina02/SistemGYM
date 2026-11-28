package com.merida.tecnm.sistem_gym.domain.service;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.domain.repository.MemberRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService {
    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Member> getAll() {
        return repository.getAll();
    }

    @Transactional(readOnly = true)
    public Member getMember(Integer memberId) {
        return repository.getMember(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));
    }

    @Transactional
    public Member create(Member member) {
        member.setMemberId(null);
        return repository.save(member);
    }

    @Transactional
    public Member update(Integer memberId, Member member) {
        getMember(memberId);
        member.setMemberId(memberId);
        return repository.save(member);
    }

    @Transactional
    public void delete(Integer memberId) {
        getMember(memberId);
        repository.delete(memberId);
    }
}
