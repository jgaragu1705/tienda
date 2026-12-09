package com.tienda.tienda.controller.web;

import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.model.AppUser;
import com.tienda.tienda.model.Role;
import com.tienda.tienda.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class UserAdminController {

    private final UserService userService;

    public UserAdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/usuarios")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/admin/usuarios/editar/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        AppUser user = userService.findById(id);
        List<Role> roles = userService.findAllRoles();

        Set<Long> selectedRoleIds = new HashSet<>();

        for (Role role : user.getRoles()) {
            selectedRoleIds.add(role.getId());
        }

        model.addAttribute("user", user);
        model.addAttribute("roles", roles);
        model.addAttribute("selectedRoleIds", selectedRoleIds);

        return "admin/users/form";
    }

    @PostMapping("/admin/usuarios/guardar")
    public String saveUserRoles(
            @RequestParam Long id,
            @RequestParam(required = false) List<Long> roleIds,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            userService.changeRoles(id, roleIds, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Los roles del usuario se han actualizado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/admin/usuarios/{id}/activar")
    public String changeEnabled(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            userService.setEnabled(id, enabled, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    enabled
                            ? "El usuario se ha activado correctamente."
                            : "El usuario se ha desactivado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }
}
