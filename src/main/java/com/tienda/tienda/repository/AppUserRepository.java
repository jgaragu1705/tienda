
package com.tienda.tienda.repository;

import com.tienda.tienda.model.AppUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @Override
    @EntityGraph(attributePaths = "roles")
    List<AppUser> findAll();

    @Override
    @EntityGraph(attributePaths = "roles")
    Optional<AppUser> findById(Long id);

    Optional<AppUser> findByUsername(String username);

    @EntityGraph(attributePaths = "roles")
    Optional<AppUser> findWithRolesByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);
}
