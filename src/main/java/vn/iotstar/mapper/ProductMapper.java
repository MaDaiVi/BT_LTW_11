
package vn.iotstar.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final ProductImageMapper imageMapper;

    public ProductDTO toDTO(Product entity) {

        if (entity == null) {
            return null;
        }

        return ProductDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .price(entity.getPrice())
                .quantity(entity.getQuantity())
                .description(entity.getDescription())
                .enabled(entity.isEnabled())

                .categoryId(
                        entity.getCategory() != null
                                ? entity.getCategory().getId()
                                : null
                )

                .categoryName(
                        entity.getCategory() != null
                                ? entity.getCategory().getName()
                                : null
                )

                .images(
                        entity.getImages() != null
                                ? entity.getImages().stream()
                                        .map(imageMapper::toDTO)
                                        .collect(Collectors.toList())
                                : List.of()
                )
                .userId(
                        entity.getUser() != null
                                ? entity.getUser().getId()
                                : null
                )
                .build();
    }

    public Product toEntity(ProductDTO dto) {

        if (dto == null) {
            return null;
        }

        return Product.builder()
                .id(dto.getId())
                .name(dto.getName())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .description(dto.getDescription())
                .enabled(dto.getEnabled() != null
                        ? dto.getEnabled() : true)
                .build();
    }

    public void updateEntity(ProductDTO dto, Product entity) {

        if (dto.getEnabled() != null) {
            entity.setEnabled(dto.getEnabled());
        }

        entity.setName(dto.getName());
        entity.setPrice(dto.getPrice());
        entity.setQuantity(dto.getQuantity());
        entity.setDescription(dto.getDescription());
    }
}
