package com.example.demo.controller;

import com.example.demo.dto.CourseForm;
import com.example.demo.model.Category;
import com.example.demo.model.Course;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/courses")
@RequiredArgsConstructor
public class AdminCourseController {

    private final CourseService courseService;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "") String keyword,
                       Model model) {
        Page<Course> coursePage = courseService.searchCourses(keyword, page, 10);
        model.addAttribute("coursePage", coursePage);
        model.addAttribute("keyword", keyword);
        return "admin/course-list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new CourseForm());
        model.addAttribute("categories", getCategories());
        model.addAttribute("mode", "create");
        return "admin/course-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CourseForm form,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", getCategories());
            model.addAttribute("mode", "create");
            return "admin/course-form";
        }

        courseService.createCourse(form);
        return "redirect:/admin/courses?created";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Course course = courseService.getById(id);

        CourseForm form = new CourseForm();
        form.setName(course.getName());
        form.setImage(course.getImage());
        form.setCredits(course.getCredits());
        form.setLecturer(course.getLecturer());
        form.setCategoryId(course.getCategory().getId());

        model.addAttribute("courseId", id);
        model.addAttribute("form", form);
        model.addAttribute("categories", getCategories());
        model.addAttribute("mode", "edit");
        return "admin/course-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") CourseForm form,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("courseId", id);
            model.addAttribute("categories", getCategories());
            model.addAttribute("mode", "edit");
            return "admin/course-form";
        }

        courseService.updateCourse(id, form);
        return "redirect:/admin/courses?updated";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/admin/courses?deleted";
    }

    private List<Category> getCategories() {
        return categoryRepository.findAll();
    }
}
