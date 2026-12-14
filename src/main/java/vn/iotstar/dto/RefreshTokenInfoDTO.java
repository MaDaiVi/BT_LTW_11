package vn.iotstar.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefreshTokenInfoDTO {

    private Long id;
    private LocalDateTime createdAt;
    private LocalDateTime expiryDate;
}