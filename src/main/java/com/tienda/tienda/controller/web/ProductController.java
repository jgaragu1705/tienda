package com.tienda.tienda.controller.web;

import com.tienda.tienda.dto.ProductForm;
import com.tienda.tienda.exception.OperationNotAllowedException;
import com.tienda.tienda.model.Product;
import com.tienda.tienda.model.Tag;
import com.tienda.tienda.service.BrandService;
import com.tienda.tienda.service.CategoryService;
import com.tienda.tienda.service.ProductService;
import com.tienda.tienda.service.TagService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final TagService tagService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             BrandService brandService,
                             TagService tagService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.tagService = tagService;
    }

    @GetMapping("/products")
    public String list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String q,
            Model model) {

        if (q != null && q.isBlank()) {
            q = null;
        }

        model.addAttribute(
                "products",
                productService.searchProducts(categoryId, null, q)
        );
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("q", q);

        return "products/list";
    }

    @GetMapping("/products/nuevo")
    public String newForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        addFormData(model);

        return "products/form";
    }

    @GetMapping("/products/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);

        model.addAttribute("productForm", toProductForm(product));
        addFormData(model);

        return "products/form";
    }

    @PostMapping("/products/guardar")
    public String save(
            @Valid @ModelAttribute("productForm") ProductForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            addFormData(model);
            return "products/form";
        }

        productService.save(form);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "El producto se ha guardado correctamente."
        );

        return "redirect:/products";
    }

    @PostMapping("/products/eliminar/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            productService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El producto se ha eliminado correctamente."
            );

        } catch (OperationNotAllowedException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/products";
    }

    private ProductForm toProductForm(Product product) {
        ProductForm form = new ProductForm();

        form.setId(product.getId());
        form.setName(product.getName());
        form.setDescription(product.getDescription());
        form.setPrice(product.getPrice());
        form.setStock(product.getStock());
        form.setCategoryId(product.getCategory().getId());
        form.setBrandId(product.getBrand().getId());

        for (Tag tag : product.getTags()) {
            form.getTagIds().add(tag.getId());
        }

        return form;
    }

    private void addFormData(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("tags", tagService.findAll());
    }
}
