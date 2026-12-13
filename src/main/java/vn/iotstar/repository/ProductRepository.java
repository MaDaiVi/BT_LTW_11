
package vn.iotstar.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.Product;

import org.springframework.data.jpa.repository.EntityGraph;
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	@EntityGraph(attributePaths = {"images"})
	List<Product> findByEnabledTrueOrderByCreatedAtDesc();

	@EntityGraph(attributePaths = {"images"})
	List<Product> findByEnabledTrueAndCategory_IdOrderByCreatedAtDesc(Long categoryId);

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByEnabledTrue();

    Page<Product> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    Page<Product> findByCategory_Id(
            Long categoryId,
            Pageable pageable
    );

    Page<Product> findByEnabledTrueAndCategory_Id(
            Long categoryId,
            Pageable pageable
    );
    long countByUser_Id(Long userId);
}
