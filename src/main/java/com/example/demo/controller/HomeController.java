package com.example.demo.controller;

import com.example.demo.model.Course;
import com.example.demo.model.Student;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final StudentService studentService;

    @GetMapping({"/", "/home", "/courses"})
    public String home(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "") String keyword,
                       Authentication authentication,
                       Model model) {
        Page<com.example.demo.model.Course> coursePage = courseService.searchCourses(keyword, page, 5);
        model.addAttribute("coursePage", coursePage);
        model.addAttribute("keyword", keyword);

        Set<Long> enrolledCourseIds = Set.of();
        if (authentication != null && authentication.isAuthenticated() &&
                authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().startsWith("ROLE_"))) {
            try {
                Student student = studentService.findByUsername(authentication.getName());
                enrolledCourseIds = enrollmentService.getEnrolledCourseIds(student);
            } catch (Exception ignored) {
                // OAuth users may not map to a local username if provider config is incomplete.
            }
        }
        model.addAttribute("enrolledCourseIds", enrolledCourseIds);

        return "course/home";
    }

    @GetMapping("/courses/{id}")
    public String courseDetail(@PathVariable Long id,
                               Authentication authentication,
                               Model model) {
        Course course = courseService.getById(id);
        boolean enrolled = false;

        if (authentication != null && authentication.isAuthenticated()) {
            try {
                Student student = studentService.findByUsername(authentication.getName());
                enrolled = enrollmentService.getEnrolledCourseIds(student).contains(id);
            } catch (Exception ignored) {
                // OAuth users may not map to a local student account.
            }
        }

        model.addAttribute("course", course);
        model.addAttribute("isEnrolled", enrolled);
        return "course/course-detail";
    }
}
