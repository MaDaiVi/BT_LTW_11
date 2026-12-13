
package vn.iotstar.services.impl;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.services.AuthService;
import vn.iotstar.services.OtpService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    @Override
    @Transactional
    public void register(RegisterDTO dto) {

        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException(
                "Username đã tồn tại"
            );
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                "Email đã tồn tại"
            );
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException(
                "Mật khẩu xác nhận không khớp"
            );
        }

        Role role = roleRepository.findByNameIgnoreCase("USER")
                .orElseThrow(() -> new IllegalStateException(
                    "Không tìm thấy Role USER trong database"
                ));

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFullName(dto.getFullName().trim());
        user.setEnabled(false);
        user.setRole(role);

        userRepository.save(user);

        otpService.sendRegisterOtp(email);
    }

    @Override
    @Transactional
    public boolean verifyRegister(String email, String otp) {

        boolean valid = otpService.verifyRegisterOtp(email, otp);

        if (!valid) {
            return false;
        }

        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Không tìm thấy tài khoản"
                ));

        user.setEnabled(true);

        userRepository.save(user);

        return true;
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {

        String normalizedEmail = email.trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Email không tồn tại"
                ));

        if (!user.isEnabled()) {
            throw new IllegalArgumentException(
                "Tài khoản chưa được xác thực"
            );
        }

        otpService.sendResetPasswordOtp(normalizedEmail);
    }

    @Override
    @Transactional
    public boolean verifyResetOtp(String email, String otp) {

        return otpService.verifyResetPasswordOtp(
            email.trim().toLowerCase(),
            otp
        );
    }

    @Override
    @Transactional
    public void resetPassword(String email, String password) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() -> new IllegalArgumentException(
            "Email không tồn tại"
        ));

        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);
    }
}
