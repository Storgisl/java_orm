package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.CategoryResponse;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CategoryServiceIntegrationTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createsAndRetrievesCategory() {
        String name = uniqueName();

        CategoryResponse created = categoryService.createCategory(
                name, "Integration test category");

        assertNotNull(created.id());
        assertEquals(name, created.name());

        CategoryResponse retrieved = categoryService.getCategory(created.id());

        assertEquals(created.id(), retrieved.id());
        assertEquals(name, retrieved.name());
        assertTrue(categoryRepository.existsById(created.id()));
    }

    @Test
    void returnsAllCategories() {
        CategoryResponse created = categoryService.createCategory(
                uniqueName(), "List test");

        assertTrue(categoryService.getAllCategories().stream()
                .anyMatch(category -> category.id().equals(created.id())));
    }

    @Test
    void updatesCategory() {
        CategoryResponse created = categoryService.createCategory(
                uniqueName(), "Old description");

        CategoryResponse updated = categoryService.updateCategory(
                created.id(), uniqueName(), "New description");

        assertEquals("New description", updated.description());

        assertEquals("New description",
                categoryRepository.findById(created.id())
                        .orElseThrow()
                        .getDescription());
    }

    @Test
    void rejectsDuplicateCategoryName() {
        String name = uniqueName();

        categoryService.createCategory(name, "First");

        assertThrows(IllegalStateException.class,
                () -> categoryService.createCategory(name, "Second"));
    }

    @Test
    void deletesCategory() {
        CategoryResponse created = categoryService.createCategory(
                uniqueName(), "To delete");

        categoryService.deleteCategory(created.id());

        assertFalse(categoryRepository.existsById(created.id()));
        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategory(created.id()));
    }

    @Test
    void reportsMissingCategory() {
        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategory(-999L));
    }

    private String uniqueName() {
        return "Category " + UUID.randomUUID();
    }
}
