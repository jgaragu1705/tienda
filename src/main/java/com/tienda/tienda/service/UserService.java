
package com.tienda.tienda.service;

import com.tienda.tienda.dto.UserRegistrationForm;
import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.exception.ResourceNotFoundException;
import com.tienda.tienda.model.AppUser;
import com.tienda.tienda.model.Role;
import com.tienda.tienda.repository.AppUserRepository;
import com.tienda.tienda.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UserService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser register(UserRegistrationForm form) {
        if (appUserRepository.existsByUsernameIgnoreCase(form.username())) {
            throw new DuplicateResourceException(
                    "username",
                    "El nombre de usuario ya está registrado"
            );
        }

        if (appUserRepository.existsByEmailIgnoreCase(form.email())) {
            throw new DuplicateResourceException(
                    "email",
                    "El correo electrónico ya está registrado"
            );
        }

        Role clienteRole = roleRepository.findByName("CLIENTE")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se ha encontrado el rol CLIENTE"
                ));

        AppUser user = new AppUser();
        user.setUsername(form.username());
        user.setEmail(form.email());
        user.setPassword(passwordEncoder.encode(form.password()));
        user.setRoles(new HashSet<>(Set.of(clienteRole)));

        return appUserRepository.save(user);
    }

    public List<AppUser> findAll() {
        return appUserRepository.findAll();
    }

    public AppUser findById(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado con ID: " + id
                ));
    }

    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }

    public AppUser findByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado: " + username
                ));
    }

    public AppUser changeRoles(Long userId,
                               List<Long> roleIds,
                               String authenticatedUsername) {
        AppUser user = findById(userId);

        if (roleIds == null || roleIds.isEmpty()) {
            throw new OperationNotAllowedException(
                    "Un usuario debe tener al menos un rol"
            );
        }

        List<Role> roles = roleRepository.findAllById(roleIds);

        if (roles.size() != new HashSet<>(roleIds).size()) {
            throw new ResourceNotFoundException(
                    "Uno o varios roles no existen"
            );
        }

        boolean isSameUser = user.getUsername().equals(authenticatedUsername);
        boolean hasAdminRole = hasRole(user.getRoles(), "ADMIN");
        boolean keepsAdminRole = hasRole(roles, "ADMIN");

        if (isSameUser && hasAdminRole && !keepsAdminRole) {
            throw new OperationNotAllowedException(
                    "No puedes quitarte a ti mismo el rol ADMIN"
            );
        }

        user.setRoles(new HashSet<>(roles));

        return appUserRepository.save(user);
    }

    public AppUser setEnabled(Long userId,
                              boolean enabled,
                              String authenticatedUsername) {
        AppUser user = findById(userId);

        if (!enabled && user.getUsername().equals(authenticatedUsername)) {
            throw new OperationNotAllowedException(
                    "No puedes desactivar tu propia cuenta"
            );
        }

        user.setEnabled(enabled);

        return appUserRepository.save(user);
    }

    public boolean hasRole(AppUser user, String roleName) {
        return hasRole(user.getRoles(), roleName);
    }

    private boolean hasRole(Collection<Role> roles, String roleName) {
        for (Role role : roles) {
            if (role.getName().equals(roleName)) {
                return true;
            }
        }

        return false;
    }
}
