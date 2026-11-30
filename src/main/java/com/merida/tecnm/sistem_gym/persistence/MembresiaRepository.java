package com.merida.tecnm.sistem_gym.persistence;

import com.merida.tecnm.sistem_gym.domain.Membership;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipRepository;
import com.merida.tecnm.sistem_gym.persistence.crud.MembresiaCrudRepository;
import com.merida.tecnm.sistem_gym.persistence.entity.DetalleMembresia;
import com.merida.tecnm.sistem_gym.persistence.entity.Membresia;
import com.merida.tecnm.sistem_gym.persistence.mapper.MembershipItemMapper;
import com.merida.tecnm.sistem_gym.persistence.mapper.MembershipMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class MembresiaRepository implements MembershipRepository {
    private final MembresiaCrudRepository crud;
    private final MembershipMapper mapper;
    private final MembershipItemMapper itemMapper;

    public MembresiaRepository(MembresiaCrudRepository crud, MembershipMapper mapper,
                              MembershipItemMapper itemMapper) {
        this.crud = crud;
        this.mapper = mapper;
        this.itemMapper = itemMapper;
    }

    @Override
    public List<Membership> getAll() {
        return mapper.toMemberships((List<Membresia>) crud.findAll());
    }

    @Override
    public Optional<Membership> getMembership(Integer membershipId) {
        return crud.findById(membershipId).map(mapper::toMembership);
    }

    @Override
    public Membership save(Membership membership) {
        Membresia entity;
        if (membership.getMembershipId() == null) {
            entity = mapper.toMembresia(membership);
            entity.getDetalles().forEach(detail -> detail.setMembresia(entity));
        } else {
            entity = crud.findById(membership.getMembershipId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Membresía no encontrada"));
            mapper.updateMembresia(membership, entity);
            // Update the managed child in place: replacing it can violate its unique foreign key.
            if (entity.getDetalles().isEmpty()) {
                DetalleMembresia detail = itemMapper.toDetalle(membership.getItems().get(0));
                detail.setMembresia(entity);
                entity.getDetalles().add(detail);
            } else {
                itemMapper.updateDetalle(membership.getItems().get(0), entity.getDetalles().get(0));
            }
        }
        // Only the master is saved. JPA persists its child through Cascade.
        return mapper.toMembership(crud.save(entity));
    }

    @Override
    public void delete(Integer membershipId) {
        crud.deleteById(membershipId);
    }
}
