package phattrienungdungj2ee.bai4.service;

import phattrienungdungj2ee.bai4.model.Category;
import phattrienungdungj2ee.bai4.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final List<Product> listProduct = new ArrayList<>();
    private final CategoryService categoryService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public ProductService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostConstruct
    public void initSampleProducts() {
        Category phone = categoryService.get(1);
        Category laptop = categoryService.get(2);
        if (phone == null || laptop == null) return;
        List<Product> samples = List.of(
                new Product(1, "iPhone 15 Pro", null, 29990000L, phone),
                new Product(2, "Samsung Galaxy S24", null, 24990000L, phone),
                new Product(3, "OPPO Find X6", null, 18990000L, phone),
                new Product(4, "Xiaomi 14", null, 15990000L, phone),
                new Product(5, "Vivo V29", null, 11990000L, phone),
                new Product(6, "MacBook Pro M3", null, 45990000L, laptop),
                new Product(7, "Dell XPS 15", null, 38990000L, laptop),
                new Product(8, "Asus Zenbook 14", null, 27990000L, laptop),
                new Product(9, "Lenovo ThinkPad E14", null, 21990000L, laptop),
                new Product(10, "HP Pavilion 15", null, 17990000L, laptop)
        );
        listProduct.addAll(samples);
    }

    public List<Product> getAll() {
        return listProduct;
    }

    public Product get(int id) {
        return listProduct.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public void add(Product newProduct) {
        int newId = listProduct.isEmpty() ? 1 : listProduct.stream().mapToInt(Product::getId).max().orElse(0) + 1;
        newProduct.setId(newId);
        listProduct.add(newProduct);
    }

    public void update(Product editProduct) {
        Product existing = get(editProduct.getId());
        if (existing != null) {
            if (editProduct.getName() != null) existing.setName(editProduct.getName());
            if (editProduct.getPrice() != null) existing.setPrice(editProduct.getPrice());
            if (editProduct.getImage() != null && !editProduct.getImage().isBlank()) existing.setImage(editProduct.getImage());
            if (editProduct.getCategory() != null) existing.setCategory(editProduct.getCategory());
        }
    }

    public void delete(int id) {
        listProduct.removeIf(p -> p.getId() == id);
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return listProduct;
        String k = keyword.toLowerCase().trim();
        return listProduct.stream()
                .filter(p -> (p.getName() != null && p.getName().toLowerCase().contains(k))
                        || (p.getCategory() != null && p.getCategory().getName().toLowerCase().contains(k)))
                .toList();
    }

    public void updateImage(Product newProduct, MultipartFile imageProduct) {
        if (imageProduct == null || imageProduct.isEmpty()) return;
        String contentType = imageProduct.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Tệp tải lên không phải là hình ảnh!");
        }
        try {
            Path dirImages = Paths.get(uploadDir).resolve("images");
            if (!Files.exists(dirImages)) {
                Files.createDirectories(dirImages);
            }
            String originalFilename = imageProduct.getOriginalFilename();
            String ext = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String newFileName = UUID.randomUUID() + ext;
            Path pathFileUpload = dirImages.resolve(newFileName);
            Files.copy(imageProduct.getInputStream(), pathFileUpload, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            newProduct.setImage(newFileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
