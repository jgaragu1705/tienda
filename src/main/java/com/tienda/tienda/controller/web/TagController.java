package com.tienda.tienda.controller.web;

import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.model.Tag;
import com.tienda.tienda.service.TagService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/tags")
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @GetMapping("/tags/nuevo")
    public String newForm(Model model) {
        model.addAttribute("tag", new Tag());
        return "tags/form";
    }

    @GetMapping("/tags/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("tag", tagService.findById(id));
        return "tags/form";
    }

    @PostMapping("/tags/guardar")
    public String save(
            @Valid @ModelAttribute("tag") Tag tag,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "tags/form";
        }

        try {
            tagService.save(tag);
        } catch (DuplicateResourceException e) {
            bindingResult.rejectValue(
                    e.getField(),
                    "duplicate",
                    e.getMessage()
            );
            return "tags/form";
        }

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La etiqueta se ha guardado correctamente."
        );

        return "redirect:/tags";
    }

    @PostMapping("/tags/eliminar/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            tagService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La etiqueta se ha eliminado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/tags";
    }
}