package ru.storgi.ormlearningplatform.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.dto.api.CategoryResponse;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponse createCategory(String name, String description) {
        ensureNameAvailable(name, null);

        Category category = new Category(name, description);
        return toResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(Long id) {
        return toResponse(requireCategory(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse updateCategory(
            Long id, String name, String description) {

        Category category = requireCategory(id);
        ensureNameAvailable(name, id);

        category.setName(name);
        category.setDescription(description);

        return toResponse(categoryRepository.save(category));
    }

    public void deleteCategory(Long id) {
        categoryRepository.delete(requireCategory(id));
    }

    private Category requireCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категория с ID " + id + " не найдена"));
    }

    private void ensureNameAvailable(String name, Long currentId) {
        categoryRepository.findByName(name).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new IllegalStateException(
                        "Категория с названием " + name + " уже существует");
            }
        });
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
