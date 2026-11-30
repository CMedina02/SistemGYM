package com.merida.tecnm.sistem_gym.persistence;

import com.merida.tecnm.sistem_gym.domain.Membership;
import com.merida.tecnm.sistem_gym.domain.MembershipItem;
import com.merida.tecnm.sistem_gym.persistence.crud.MembresiaCrudRepository;
import com.merida.tecnm.sistem_gym.persistence.entity.DetalleMembresia;
import com.merida.tecnm.sistem_gym.persistence.entity.Membresia;
import com.merida.tecnm.sistem_gym.persistence.mapper.MembershipItemMapper;
import com.merida.tecnm.sistem_gym.persistence.mapper.MembershipMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

// Checks association wiring and managed-child updates; actual Cascade needs PostgreSQL integration.
class MembresiaRepositoryTest {
    @Test
    void createLinksDetailToMasterBeforeSavingMaster() {
        var crud = mock(MembresiaCrudRepository.class);
        var mapper = mock(MembershipMapper.class);
        var itemMapper = mock(MembershipItemMapper.class);
        var domain = new Membership();
        var entity = new Membresia();
        var detail = new DetalleMembresia();
        entity.getDetalles().add(detail);
        when(mapper.toMembresia(domain)).thenReturn(entity);
        when(crud.save(entity)).thenAnswer(invocation -> {
            assertSame(entity, detail.getMembresia());
            return entity;
        });
        when(mapper.toMembership(entity)).thenReturn(domain);

        var repository = new MembresiaRepository(crud, mapper, itemMapper);
        assertSame(domain, repository.save(domain));
        verify(crud).save(entity);
    }

    @Test
    void updateKeepsManagedCollectionAndExistingDetail() {
        var crud = mock(MembresiaCrudRepository.class);
        var mapper = mock(MembershipMapper.class);
        var itemMapper = mock(MembershipItemMapper.class);
        var domain = new Membership();
        var item = new MembershipItem();
        domain.setMembershipId(7);
        domain.setItems(List.of(item));
        var entity = new Membresia();
        var detail = new DetalleMembresia();
        detail.setIdDetalle(11);
        detail.setMembresia(entity);
        entity.getDetalles().add(detail);
        var managedCollection = entity.getDetalles();
        when(crud.findById(7)).thenReturn(Optional.of(entity));
        when(crud.save(entity)).thenReturn(entity);
        when(mapper.toMembership(entity)).thenReturn(domain);

        new MembresiaRepository(crud, mapper, itemMapper).save(domain);

        assertSame(managedCollection, entity.getDetalles());
        assertEquals(1, entity.getDetalles().size());
        assertSame(detail, entity.getDetalles().get(0));
        verify(itemMapper).updateDetalle(item, detail);
        verify(crud).save(entity);
    }
}
