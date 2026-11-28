package com.merida.tecnm.sistem_gym.persistence;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.domain.repository.MemberRepository;
import com.merida.tecnm.sistem_gym.persistence.crud.MiembroCrudRepository;
import com.merida.tecnm.sistem_gym.persistence.entity.Miembro;
import com.merida.tecnm.sistem_gym.persistence.mapper.MemberMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class MiembroRepository implements MemberRepository {
    private final MiembroCrudRepository crud;
    private final MemberMapper mapper;

    public MiembroRepository(MiembroCrudRepository crud, MemberMapper mapper) {
        this.crud = crud;
        this.mapper = mapper;
    }

    @Override
    public List<Member> getAll() {
        return mapper.toMembers((List<Miembro>) crud.findAll());
    }

    @Override
    public Optional<Member> getMember(Integer memberId) {
        return crud.findById(memberId).map(mapper::toMember);
    }

    @Override
    public Member save(Member member) {
        return mapper.toMember(crud.save(mapper.toMiembro(member)));
    }

    @Override
    public void delete(Integer memberId) {
        crud.deleteById(memberId);
    }
}
