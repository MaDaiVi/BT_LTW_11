
package vn.iotstar.services;

import vn.iotstar.dto.UserDTO;
import org.springframework.data.domain.Page;

public interface UserService {

    UserDTO findById(Long id);

    Page<UserDTO> findAll(String keyword, int page, int size);

    void create(UserDTO dto);

    void update(Long id, UserDTO dto);

    void delete(Long id);

    long countUsers();
    
    long countProducts(Long userId);
}
