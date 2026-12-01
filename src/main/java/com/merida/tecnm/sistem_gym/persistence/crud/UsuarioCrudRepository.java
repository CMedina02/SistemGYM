package com.merida.tecnm.sistem_gym.persistence.crud;

import com.merida.tecnm.sistem_gym.persistence.entity.Usuario;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface UsuarioCrudRepository extends CrudRepository<Usuario, Integer> {
    Optional<Usuario> findByUsername(String username);
}
