package com.tienda.tienda.service;

import com.tienda.tienda.model.AppUser;
import com.tienda.tienda.model.Role;
import com.tienda.tienda.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public CustomUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        AppUser appUser = appUserRepository.findWithRolesByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No se ha encontrado el usuario: " + username
                ));

        String[] roles = new String[appUser.getRoles().size()];

        int i = 0;
        for (Role role : appUser.getRoles()) {
            roles[i] = role.getName();
            i++;
        }

        return User.builder()
                .username(appUser.getUsername())
                .password(appUser.getPassword())
                .roles(roles)
                .disabled(!appUser.isEnabled())
                .build();
    }
}
