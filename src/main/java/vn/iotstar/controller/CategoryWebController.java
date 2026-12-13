
package vn.iotstar.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.services.CategoryService;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryWebController {

    private final CategoryService categoryService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                5,
                Sort.by("id").descending()
        );

        Page<Category> categoryPage =
                categoryService.search(keyword, pageable);

        model.addAttribute("categories", categoryPage);
        model.addAttribute("keyword", keyword);

        return "categories/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {

        model.addAttribute("category", new Category());

        return "categories/form";
    }

    @PostMapping("/save")
    public String save(
            @ModelAttribute("category") Category category,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            boolean isNew = category.getId() == null;

            categoryService.save(category);

            redirectAttributes.addFlashAttribute(
                    "success",
                    isNew
                            ? "Thêm danh mục thành công."
                            : "Cập nhật danh mục thành công."
            );

            return "redirect:/categories";

        } catch (IllegalArgumentException e) {

            // Giữ nguyên dữ liệu người dùng đã nhập
            model.addAttribute("category", category);
            model.addAttribute("error", e.getMessage());

            return "categories/form";

        } catch (Exception e) {

            model.addAttribute("category", category);
            model.addAttribute(
                    "error",
                    "Đã xảy ra lỗi khi lưu danh mục. Vui lòng thử lại."
            );

            return "categories/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute(
                    "category", categoryService.findById(id));

            return "categories/form";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/categories";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Xóa danh mục thành công.");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/categories";
    }
}
