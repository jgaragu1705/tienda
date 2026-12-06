
package com.tienda.tienda.controller.web;

import com.tienda.tienda.dto.UserRegistrationForm;
import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registerForm(Model model) {
        model.addAttribute("form", new UserRegistrationForm("", "", ""));
        return "registro";
    }

    @PostMapping("/registro")
    public String register(
            @Valid @ModelAttribute("form") UserRegistrationForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "registro";
        }

        try {
            userService.register(form);
        } catch (DuplicateResourceException e) {
            bindingResult.rejectValue(
                    e.getField(),
                    "duplicate",
                    e.getMessage()
            );
            return "register";
        }

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Tu cuenta se ha creado correctamente. Ya puedes iniciar sesión."
        );

        return "redirect:/login";
    }

    @GetMapping("/acceso-denegado")
    public String accessDenied() {
        return "error/403";
    }
}
