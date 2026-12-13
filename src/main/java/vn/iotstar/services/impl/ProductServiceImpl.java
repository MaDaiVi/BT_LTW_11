
package vn.iotstar.services.impl;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.ProductImage;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductImageRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.services.CloudinaryService;
import vn.iotstar.services.ProductService;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductImageRepository imageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;

    // Kiểm tra quyền sở hữu sản phẩm
    private void checkProductOwnership(
            Product product,
            Long userId,
            boolean isAdmin) {

        if (isAdmin) {
            return;
        }

        if (product.getUser() == null
                || !product.getUser().getId().equals(userId)) {

            throw new AccessDeniedException(
                    "Bạn không có quyền thao tác với sản phẩm này."
            );
        }
    }

    // Lấy sản phẩm theo ID
    @Override
    @Transactional(readOnly = true)
    public ProductDTO findById(
            Long id,
            Long userId,
            boolean isAdmin) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy sản phẩm")
                );

        checkProductOwnership(product, userId, isAdmin);

        return productMapper.toDTO(product);
    }

    // Tìm kiếm và phân trang sản phẩm
    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(
            String keyword,
            int page,
            int size) {

        page = Math.max(page, 0);
        size = size <= 0 ? 5 : Math.min(size, 100);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        Page<Product> products;

        if (keyword == null || keyword.isBlank()) {
            products = productRepository.findAll(pageable);
        } else {
            products = productRepository.findByNameContainingIgnoreCase(
                    keyword.trim(),
                    pageable
            );
        }

        return products.map(productMapper::toDTO);
    }

    // Thêm sản phẩm
    @Override
    public ProductDTO create(ProductDTO dto, Long userId) {

        try {
            Product product = productMapper.toEntity(dto);

            Category category = categoryRepository.findById(
                    dto.getCategoryId()
            ).orElseThrow(() ->
                    new RuntimeException("Không tìm thấy danh mục.")
            );

            User user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy User.")
                    );

            product.setCategory(category);
            product.setUser(user);

            product.setEnabled(
                    dto.getEnabled() == null || dto.getEnabled()
            );

            product.setCreatedAt(LocalDateTime.now());

            Product saved = productRepository.save(product);

            saveImages(saved, dto.getImageFiles());

            Product result = productRepository.save(saved);

            return productMapper.toDTO(result);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Không thể upload hình ảnh lên Cloudinary.", e
            );
        }
    }

    // Cập nhật sản phẩm
    @Override
    public ProductDTO update(
            Long id,
            ProductDTO dto,
            Long userId,
            boolean isAdmin) {

        try {
            Product product = productRepository.findById(id)
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy sản phẩm")
                    );

            checkProductOwnership(product, userId, isAdmin);

            Category category = categoryRepository.findById(
                    dto.getCategoryId()
            ).orElseThrow(() ->
                    new RuntimeException("Không tìm thấy danh mục.")
            );

            productMapper.updateEntity(dto, product);

            product.setCategory(category);

            saveImages(product, dto.getImageFiles());

            Product updated = productRepository.save(product);

            return productMapper.toDTO(updated);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Không thể upload hình ảnh lên Cloudinary.", e
            );
        }
    }

    // Upload một hình ảnh lên Cloudinary
    @Override
    public String saveImage(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            return null;
        }

        Map<String, Object> result =
                cloudinaryService.uploadImage(file);

        return (String) result.get("url");
    }

    // Upload nhiều hình ảnh cho sản phẩm
    @Override
    public void saveImages(
            Product product,
            List<MultipartFile> files) throws IOException {

        if (files == null || files.isEmpty()) {
            return;
        }

        int currentOrder = product.getImages().size();

        for (MultipartFile file : files) {

            if (file == null || file.isEmpty()) {
                continue;
            }

            Map<String, Object> result =
                    cloudinaryService.uploadImage(file);

            String imageUrl = (String) result.get("url");
            String publicId = (String) result.get("publicId");

            boolean isPrimary = product.getImages().isEmpty();

            ProductImage image = ProductImage.builder()
                    .product(product)
                    .imageUrl(imageUrl)
                    .publicId(publicId)
                    .primary(isPrimary)
                    .displayOrder(currentOrder++)
                    .createdAt(LocalDateTime.now())
                    .build();

            product.getImages().add(image);
        }
    }

    // Xóa sản phẩm và toàn bộ hình ảnh
    @Override
    public void delete(
            Long id,
            Long userId,
            boolean isAdmin) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy sản phẩm")
                );

        checkProductOwnership(product, userId, isAdmin);

        if (product.getImages() != null) {

            for (ProductImage image : product.getImages()) {

                if (image.getPublicId() != null
                        && !image.getPublicId().isBlank()) {

                    cloudinaryService.deleteImage(
                            image.getPublicId()
                    );
                }
            }
        }

        productRepository.delete(product);
    }

    // Xóa một hình ảnh của sản phẩm
    @Override
    public Long deleteImage(
            Long imageId,
            Long userId,
            boolean isAdmin) {

        ProductImage image = imageRepository.findById(imageId)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy hình ảnh")
                );

        Product product = image.getProduct();

        checkProductOwnership(product, userId, isAdmin);

        Long productId = product.getId();

        boolean wasPrimary =
                Boolean.TRUE.equals(image.getPrimary());

        // Xóa ảnh trên Cloudinary nếu ảnh có Public ID
        if (image.getPublicId() != null
                && !image.getPublicId().isBlank()) {

            cloudinaryService.deleteImage(image.getPublicId());
        }

        product.getImages().remove(image);
        imageRepository.delete(image);

        // Chọn ảnh đầu tiên làm ảnh đại diện mới
        if (wasPrimary && !product.getImages().isEmpty()) {

            ProductImage newPrimary = product.getImages().get(0);

            newPrimary.setPrimary(true);
            newPrimary.setDisplayOrder(0);
        }

        return productId;
    }

    // Xóa ảnh bằng Public ID
    @Override
    public void deleteFile(String publicId) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        cloudinaryService.deleteImage(publicId);
    }
}
