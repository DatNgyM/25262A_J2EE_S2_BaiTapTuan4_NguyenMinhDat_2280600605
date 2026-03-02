package phattrienungdungj2ee.bai4.controller;

import phattrienungdungj2ee.bai4.model.Category;
import phattrienungdungj2ee.bai4.model.Product;
import phattrienungdungj2ee.bai4.service.CategoryService;
import phattrienungdungj2ee.bai4.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.WebDataBinder;

import java.beans.PropertyEditorSupport;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Long.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) setValue(null);
                else {
                    try { setValue(Long.parseLong(text.trim())); }
                    catch (NumberFormatException e) { setValue(null); }
                }
            }
        });
        binder.registerCustomEditor(Integer.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) setValue(null);
                else {
                    try { setValue(Integer.parseInt(text.trim())); }
                    catch (NumberFormatException e) { setValue(null); }
                }
            }
        });
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("listproduct", keyword != null && !keyword.isBlank()
                ? productService.search(keyword)
                : productService.getAll());
        return "product/products";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        Product product = new Product();
        product.setCategory(new Category());
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("product") Product product,
                         BindingResult result,
                         @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        if (product.getCategory() != null && product.getCategory().getId() != null && product.getCategory().getId() != 0) {
            product.setCategory(categoryService.get(product.getCategory().getId()));
        }
        try {
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(product, imageProduct);
            }
        } catch (IllegalArgumentException e) {
            result.rejectValue("image", "image.invalid", e.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        productService.add(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable int id, Model model) {
        Product product = productService.get(id);
        if (product == null) return "redirect:/products";
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable int id,
                       @Valid @ModelAttribute("product") Product product,
                       BindingResult result,
                       @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        product.setId(id);
        if (product.getCategory() != null && product.getCategory().getId() != null && product.getCategory().getId() != 0) {
            product.setCategory(categoryService.get(product.getCategory().getId()));
        }
        try {
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(product, imageProduct);
            } else {
                Product existing = productService.get(id);
                if (existing != null && existing.getImage() != null) {
                    product.setImage(existing.getImage());
                }
            }
        } catch (IllegalArgumentException e) {
            result.rejectValue("image", "image.invalid", e.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        productService.update(product);
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        productService.delete(id);
        return "redirect:/products";
    }
}
