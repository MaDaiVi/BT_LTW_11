
package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import vn.iotstar.repository.ProductRepository;
import vn.iotstar.services.UserService;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final ProductRepository productRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute(
                "userCount",
                userService.countUsers()
        );

        model.addAttribute(
                "productCount",
                productRepository.count()
        );

        return "dashboard";
    }
}
