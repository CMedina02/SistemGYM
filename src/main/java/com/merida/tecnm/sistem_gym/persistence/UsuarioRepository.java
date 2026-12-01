package com.merida.tecnm.sistem_gym.persistence;

import com.merida.tecnm.sistem_gym.domain.UserAccount;
import com.merida.tecnm.sistem_gym.domain.repository.UserRepository;
import com.merida.tecnm.sistem_gym.persistence.crud.UsuarioCrudRepository;
import com.merida.tecnm.sistem_gym.persistence.mapper.UserMapper;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepository implements UserRepository {
    private final UsuarioCrudRepository crud;
    private final UserMapper mapper;

    public UsuarioRepository(UsuarioCrudRepository crud, UserMapper mapper) {
        this.crud = crud;
        this.mapper = mapper;
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return crud.findByUsername(username).map(mapper::toUserAccount);
    }

    @Override
    public UserAccount save(UserAccount user) {
        return mapper.toUserAccount(crud.save(mapper.toUsuario(user)));
    }
}
