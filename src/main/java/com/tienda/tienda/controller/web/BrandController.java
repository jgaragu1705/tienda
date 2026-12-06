package com.tienda.tienda.controller.web;

import com.tienda.tienda.exception.DuplicateResourceException;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.model.Brand;
import com.tienda.tienda.service.BrandService;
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
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping("/brands")
    public String list(Model model) {
        model.addAttribute("brands", brandService.findAll());
        return "brands/list";
    }

    @GetMapping("/brands/nuevo")
    public String newForm(Model model) {
        model.addAttribute("brand", new Brand());
        return "brands/form";
    }

    @GetMapping("/brands/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("brand", brandService.findById(id));
        return "brands/form";
    }

    @PostMapping("/brands/guardar")
    public String save(
            @Valid @ModelAttribute("brand") Brand brand,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "brands/form";
        }

        try {
            brandService.save(brand);
        } catch (DuplicateResourceException e) {
            bindingResult.rejectValue(
                    e.getField(),
                    "duplicate",
                    e.getMessage()
            );
            return "brands/form";
        }

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La marca se ha guardado correctamente."
        );

        return "redirect:/brands";
    }

    @PostMapping("/brands/eliminar/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            brandService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La marca se ha eliminado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/brands";
    }
}