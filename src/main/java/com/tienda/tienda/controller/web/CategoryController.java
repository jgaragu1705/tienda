package com.tienda.tienda.controller.web;

import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.model.Category;
import com.tienda.tienda.service.CategoryService;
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
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories/list";
    }

    @GetMapping("/categories/nuevo")
    public String newForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @GetMapping("/categories/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return "categories/form";
    }

    @PostMapping("/categories/guardar")
    public String save(
            @Valid @ModelAttribute("category") Category category,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "categories/form";
        }

        try {
            categoryService.save(category);
        } catch (DuplicateResourceException e) {
            bindingResult.rejectValue(
                    e.getField(),
                    "duplicate",
                    e.getMessage()
            );
            return "categories/form";
        }

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La categoría se ha guardado correctamente."
        );

        return "redirect:/categories";
    }

    @PostMapping("/categories/eliminar/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La categoría se ha eliminado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/categories";
    }
}
