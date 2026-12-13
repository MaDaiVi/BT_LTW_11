
package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Category findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Page<Category> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    @Query("""
            SELECT CASE WHEN COUNT(p) > 0
            THEN true ELSE false END
            FROM Product p
            WHERE p.category.id = :categoryId
            """)
    boolean hasProducts(@Param("categoryId") Long categoryId);
}
