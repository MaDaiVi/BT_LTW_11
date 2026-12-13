
package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.iotstar.dto.ProductDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.services.CategoryService;
import vn.iotstar.services.ProductService;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;


    private CustomUserDetails getCurrentUser(Authentication authentication) {
        return (CustomUserDetails) authentication.getPrincipal();
    }

    private boolean isAdmin(CustomUserDetails user) {
        return user.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }


    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        Page<ProductDTO> productPage =
                productService.findAll(keyword, page, size);

        model.addAttribute("products", productPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);

        return "products/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {

        model.addAttribute("product", new ProductDTO());

        loadCategories(model);

        return "products/create";
    }

    @PostMapping(
            value = "/create",
            consumes = "multipart/form-data"
    )
    public String create(
            @Valid @ModelAttribute("product") ProductDTO dto,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            loadCategories(model);
            return "products/create";
        }

        try {

            CustomUserDetails user = getCurrentUser(authentication);

            Long userId = user.getId();

            productService.create(dto, userId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Thêm sản phẩm thành công!"
            );

            return "redirect:/products";

        } catch (Exception e) {

            model.addAttribute(
                    "errorMessage",
                    "Không thể thêm sản phẩm: " + e.getMessage()
            );

            loadCategories(model);

            return "products/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            CustomUserDetails user = getCurrentUser(authentication);

            ProductDTO product = productService.findById(
                    id,
                    user.getId(),
                    isAdmin(user)
            );

            model.addAttribute("product", product);

            loadCategories(model);

            return "products/edit";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không tìm thấy sản phẩm hoặc bạn không có quyền truy cập."
            );

            return "redirect:/products";
        }
    }

    @PostMapping(
            value = "/edit/{id}",
            consumes = "multipart/form-data"
    )
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") ProductDTO dto,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            loadCategories(model);

            return "products/edit";
        }

        try {

            CustomUserDetails user = getCurrentUser(authentication);

            productService.update(
                    id,
                    dto,
                    user.getId(),
                    isAdmin(user)
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Cập nhật sản phẩm thành công!"
            );

            return "redirect:/products";

        } catch (Exception e) {

            model.addAttribute(
                    "errorMessage",
                    "Không thể cập nhật sản phẩm: " + e.getMessage()
            );

            loadCategories(model);

            return "products/edit";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            CustomUserDetails user = getCurrentUser(authentication);

            productService.delete(
                    id,
                    user.getId(),
                    isAdmin(user)
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Xóa sản phẩm thành công!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không thể xóa sản phẩm: " + e.getMessage()
            );
        }

        return "redirect:/products";
    }

    @PostMapping("/image/delete/{imageId}")
    public String deleteImage(
            @PathVariable Long imageId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            CustomUserDetails user = getCurrentUser(authentication);

            Long productId = productService.deleteImage(
                    imageId,
                    user.getId(),
                    isAdmin(user)
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Xóa hình ảnh thành công!"
            );

            return "redirect:/products/edit/" + productId;

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Không thể xóa hình ảnh: " + e.getMessage()
            );

            return "redirect:/products";
        }
    }


    private void loadCategories(Model model) {

        model.addAttribute(
                "categories",
                categoryService.findAll(
                        PageRequest.of(
                                0,
                                100,
                                Sort.by("name").ascending()
                        )
                ).getContent()
        );
    }
}
