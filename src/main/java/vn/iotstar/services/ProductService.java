
package vn.iotstar.services;

import java.io.IOException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;

public interface ProductService {

    Page<ProductDTO> findAll(
            String keyword,
            int page,
            int size
    );

    ProductDTO findById(
            Long id,
            Long userId,
            boolean isAdmin
    );

    ProductDTO create(
            ProductDTO dto,
            Long userId
    );

    ProductDTO update(
            Long id,
            ProductDTO dto,
            Long userId,
            boolean isAdmin
    );

    void delete(
            Long id,
            Long userId,
            boolean isAdmin
    );

    String saveImage(
            MultipartFile file
    ) throws IOException;

    void saveImages(
            Product product,
            List<MultipartFile> files
    ) throws IOException;

    Long deleteImage(
            Long imageId,
            Long userId,
            boolean isAdmin
    );

    void deleteFile(String fileName);
}
