package com.merida.tecnm.sistem_gym.domain.repository;

import com.merida.tecnm.sistem_gym.domain.UserAccount;
import java.util.Optional;

public interface UserRepository {
    Optional<UserAccount> findByUsername(String username);
    UserAccount save(UserAccount user);
}
