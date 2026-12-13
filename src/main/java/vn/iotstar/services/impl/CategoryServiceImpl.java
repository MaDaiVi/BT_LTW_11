
package vn.iotstar.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.services.CategoryService;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public Category save(Category category) {

        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Tên danh mục không được để trống.");
        }

        String name = category.getName().trim();

        Category existing = null;

        if (category.getId() != null) {
            existing = categoryRepository.findById(category.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Không tìm thấy danh mục."));
        }

        boolean duplicate;

        if (existing == null) {
            duplicate = categoryRepository.existsByNameIgnoreCase(name);
        } else {
            duplicate = categoryRepository
                    .existsByNameIgnoreCaseAndIdNot(
                            name, category.getId());
        }

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Tên danh mục đã tồn tại.");
        }

        if (existing == null) {
            existing = category;
        }

        existing.setName(name);
        existing.setDescription(category.getDescription());

        return categoryRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Không tìm thấy danh mục."));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category> search(
            String keyword, Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            return categoryRepository.findAll(pageable);
        }

        return categoryRepository.findByNameContainingIgnoreCase(
                keyword.trim(), pageable);
    }

    @Override
    public void delete(Long id) {

        Category category = findById(id);

        if (categoryRepository.hasProducts(id)) {
            throw new IllegalArgumentException(
                    "Không thể xóa danh mục đang có sản phẩm.");
        }

        categoryRepository.delete(category);
    }
}
