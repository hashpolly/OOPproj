package com.fleet.repository;

import com.fleet.model.UserAccount;

import java.util.Optional;

public interface UserAccountRepository {
    Optional<UserAccount> findByUsername(String username);
    UserAccount save(UserAccount account);
}
