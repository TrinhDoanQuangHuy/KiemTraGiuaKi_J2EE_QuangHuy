package com.example.demo.controller;

import com.example.demo.model.Enrollment;
import com.example.demo.model.Student;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;

    @PostMapping("/enroll/{courseId}")
    public String enroll(@PathVariable Long courseId, Principal principal) {
        Student student = studentService.findByUsername(principal.getName());
        boolean enrolled = enrollmentService.enroll(student, courseId);
        if (enrolled) {
            return "redirect:/home?enrolledSuccess";
        }
        return "redirect:/home?alreadyEnrolled";
    }

    @GetMapping("/enroll/my-courses")
    public String myCourses(Model model, Principal principal) {
        Student student = studentService.findByUsername(principal.getName());
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        model.addAttribute("enrollments", enrollments);
        return "course/my-courses";
    }
}
