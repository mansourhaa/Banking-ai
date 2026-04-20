package org.example.banking.dao;

import org.example.banking.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
    User           save(User user);
    List<User>     findAll();
    void           deleteById(Long id);
    boolean        existsByEmail(String email);
}