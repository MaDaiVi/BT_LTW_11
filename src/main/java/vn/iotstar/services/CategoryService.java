
package vn.iotstar.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.iotstar.entity.Category;

public interface CategoryService {

    Category save(Category category);

    Category findById(Long id);

    Page<Category> findAll(Pageable pageable);

    Page<Category> search(String keyword, Pageable pageable);

    void delete(Long id);
}
