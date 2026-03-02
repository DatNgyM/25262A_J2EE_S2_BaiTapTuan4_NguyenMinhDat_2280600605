package phattrienungdungj2ee.bai4.service;

import phattrienungdungj2ee.bai4.model.Category;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CategoryService {
    private final List<Category> categories = Arrays.asList(
            new Category(1, "Điện thoại"),
            new Category(2, "Laptop")
    );

    public List<Category> getAll() {
        return categories;
    }

    public Category get(int id) {
        return categories.stream()
                .filter(c -> c.getId() != null && c.getId() == id)
                .findFirst()
                .orElse(null);
    }
}
