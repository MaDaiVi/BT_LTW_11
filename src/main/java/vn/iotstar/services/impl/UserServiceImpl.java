package vn.iotstar.services.impl;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;

import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.services.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy User với ID: " + id
                ));

        return userMapper.toDTO(user);
    }


	@Override
	@Transactional(readOnly = true)
	public Page<UserDTO> findAll(String keyword, int page, int size) {
	
	    page = Math.max(page, 0);
	    size = size <= 0 ? 10 : Math.min(size, 100);
	
	    Pageable pageable = PageRequest.of(
	            page,
	            size,
	            Sort.by(Sort.Direction.DESC, "id")
	    );
	
	    Page<User> users = userRepository.searchUsers(
	            keyword == null ? "" : keyword.trim(),
	            pageable
	    );
	
	    return users.map(user -> {
	        UserDTO dto = userMapper.toDTO(user);
	
	        dto.setProductCount(
	                productRepository.countByUser_Id(user.getId())
	        );
	
	        return dto;
	    });
	}


    @Override
    @Transactional
    public void create(UserDTO dto) {

        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException(
                    "Username đã tồn tại."
            );
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "Email đã tồn tại."
            );
        }

        Role role = roleRepository.findByNameIgnoreCase(
                dto.getRoleName()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Role không tồn tại."
        ));

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(dto.getFullName());
        user.setImages(dto.getImages());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setEnabled(dto.isEnabled());
        user.setRole(role);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void update(Long id, UserDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy User với ID: " + id
                ));

        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        userRepository.findByUsername(username)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "Username đã được sử dụng."
                        );
                    }
                });

        if (userRepository.existsByEmailIgnoreCase(email)
                && !user.getEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "Email đã được sử dụng."
            );
        }

        Role role = roleRepository.findByNameIgnoreCase(
                dto.getRoleName()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Role không tồn tại."
        ));

        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(dto.getFullName());
        user.setImages(dto.getImages());
        user.setRole(role);
        user.setEnabled(dto.isEnabled());

        userRepository.save(user);
    }


	@Override
	@Transactional
	public void delete(Long id) {
	
	    User user = userRepository.findById(id)
	            .orElseThrow(() -> new IllegalArgumentException(
	                    "Không tìm thấy User với ID: " + id
	            ));
	
	    if ("daivi7993@gmail.com".equalsIgnoreCase(user.getEmail())) {
	        throw new IllegalArgumentException(
	                "Không thể xóa tài khoản ADMIN gốc."
	        );
	    }
	
	    if (user.getProducts() != null
	            && !user.getProducts().isEmpty()) {
	        throw new IllegalArgumentException(
	                "Không thể xóa User đang sở hữu sản phẩm."
	        );
	    }
	
	    userRepository.delete(user);
	}


    @Override
    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.countUsers();
    }


    @Override
    @Transactional(readOnly = true)
    public long countProducts(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "Không tìm thấy User với ID: " + userId
            );
        }

        return productRepository.countByUser_Id(userId);
    }
}
