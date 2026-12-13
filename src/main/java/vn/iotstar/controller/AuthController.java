
package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.VerifyOtpDTO;
import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.ResetPasswordDTO;

import vn.iotstar.repository.UserRepository;
import vn.iotstar.services.AuthService;
import vn.iotstar.services.OtpService;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private final UserRepository userRepository;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute RegisterDTO dto,
            BindingResult result,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            authService.register(dto);

            redirect.addFlashAttribute(
                "success",
                "OTP đã được gửi đến email."
            );

            return "redirect:/verify-otp?email=" + dto.getEmail();

        } catch (IllegalArgumentException e) {
            result.reject("register.error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/verify-otp")
    public String verifyPage(
            @RequestParam(required = false) String email,
            Model model) {

        VerifyOtpDTO dto = new VerifyOtpDTO();
        dto.setEmail(email);

        model.addAttribute("verifyOtpDTO", dto);

        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verify(
            @Valid @ModelAttribute VerifyOtpDTO dto,
            BindingResult result,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            return "auth/verify-otp";
        }

        if (!authService.verifyRegister(
                dto.getEmail(),
                dto.getOtp())) {

            result.reject(
                "otp.error",
                "OTP không hợp lệ, đã hết hạn hoặc vượt quá số lần thử."
            );

            return "auth/verify-otp";
        }

        redirect.addFlashAttribute(
            "success",
            "Xác nhận tài khoản thành công. Hãy đăng nhập."
        );

        return "redirect:/login";
    }

    @PostMapping("/register/resend-otp")
    public String resend(
            @RequestParam String email,
            RedirectAttributes redirect) {

        try {
            UserRepositoryCheck(email);

            otpService.sendRegisterOtp(email.trim().toLowerCase());

            redirect.addFlashAttribute(
                "success",
                "Đã gửi lại OTP."
            );

        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/verify-otp?email=" + email;
    }

    @GetMapping("/forgot-password")
    public String forgot(Model model) {
        model.addAttribute(
            "forgotPasswordDTO",
            new ForgotPasswordDTO()
        );

        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgot(
            @Valid @ModelAttribute ForgotPasswordDTO dto,
            BindingResult result,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            return "auth/forgot-password";
        }

        try {
            authService.forgotPassword(dto.getEmail());

            redirect.addFlashAttribute("email", dto.getEmail());
            redirect.addFlashAttribute(
                "success",
                "OTP đã được gửi đến email."
            );

            return "redirect:/reset-password";

        } catch (IllegalArgumentException e) {
            result.reject("forgot.error", e.getMessage());
            return "auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String reset(Model model) {

        ResetPasswordDTO dto = new ResetPasswordDTO();

        Object email = model.asMap().get("email");

        if (email != null) {
            dto.setEmail(email.toString());
        }

        model.addAttribute("resetPasswordDTO", dto);

        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(
            @Valid @ModelAttribute ResetPasswordDTO dto,
            BindingResult result,
            RedirectAttributes redirect) {

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            result.reject(
                "password.error",
                "Mật khẩu xác nhận không khớp."
            );
        }

        if (result.hasErrors()) {
            return "auth/reset-password";
        }

        if (!authService.verifyResetOtp(
                dto.getEmail(),
                dto.getOtp())) {

            result.reject(
                "otp.error",
                "OTP không hợp lệ hoặc đã hết hạn."
            );

            return "auth/reset-password";
        }

        authService.resetPassword(
            dto.getEmail(),
            dto.getPassword()
        );

        redirect.addFlashAttribute(
            "success",
            "Đổi mật khẩu thành công."
        );

        return "redirect:/login";
    }

    private void UserRepositoryCheck(String email) {

        String normalizedEmail = email.trim().toLowerCase();

        var user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Email không tồn tại."
                ));

        if (user.isEnabled()) {
            throw new IllegalArgumentException(
                "Tài khoản đã được xác thực."
            );
        }
    }
}
