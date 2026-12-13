
package vn.iotstar.controller;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) Long categoryId,
            Model model) {

        model.addAttribute(
                "categories",
                categoryRepository.findAll(
                        Sort.by("name").ascending()
                )
        );

        if (categoryId != null) {

            var category = categoryRepository.findById(categoryId);

            if (category.isPresent()) {

                model.addAttribute(
                        "products",
                        productRepository
                                .findByEnabledTrueAndCategory_IdOrderByCreatedAtDesc(
                                        categoryId
                                )
                );

                model.addAttribute("selectedCategory", category.get());

            } else {

                model.addAttribute(
                        "products",
                        productRepository.findByEnabledTrueOrderByCreatedAtDesc()
                );

                model.addAttribute(
                        "categoryError",
                        "Danh mục không tồn tại."
                );
            }

        } else {
            model.addAttribute(
                    "products",
                    productRepository.findByEnabledTrueOrderByCreatedAtDesc()
            );
        }

        model.addAttribute("selectedCategoryId", categoryId);

        return "home";
    }
}
