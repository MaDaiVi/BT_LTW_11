
package vn.iotstar.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImageDTO {

    private Long id;

    private String imageUrl;

    private String publicId;

    private Boolean primary;

    private Integer displayOrder;
}
