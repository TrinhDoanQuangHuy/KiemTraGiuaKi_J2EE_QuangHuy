package com.example.demo.config;

import com.example.demo.model.*;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.STUDENT).build()));

        if (!studentRepository.existsByUsername("admin")) {
            Student admin = Student.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@demo.com")
                    .roles(Set.of(adminRole))
                    .build();
            studentRepository.save(admin);
        }

        Category programming = findOrCreateCategory("Lập trình");
        Category data = findOrCreateCategory("Dữ liệu");
        Category business = findOrCreateCategory("Kinh doanh");

        if (courseRepository.count() == 0) {
            List<Course> courses = List.of(
                    createCourse("Java Core", 3, "Nguyễn Văn A", programming,
                            "https://images.unsplash.com/photo-1517694712202-14dd9538aa97"),
                    createCourse("Spring Boot thực chiến", 3, "Trần Thị B", programming,
                            "https://images.unsplash.com/photo-1555066931-4365d14bab8c"),
                    createCourse("Cấu trúc dữ liệu", 4, "Lê Văn C", programming,
                            "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40"),
                    createCourse("SQL nâng cao", 3, "Phạm Thị D", data,
                            "https://images.unsplash.com/photo-1461749280684-dccba630e2f6"),
                    createCourse("Data Analysis", 2, "Hoàng Văn E", data,
                            "https://images.unsplash.com/photo-1515879218367-8466d910aaa4"),
                    createCourse("Kinh tế vi mô", 2, "Vũ Thị F", business,
                            "https://images.unsplash.com/photo-1552664730-d307ca884978"),
                    createCourse("Quản trị dự án", 2, "Đặng Văn G", business,
                            "https://images.unsplash.com/photo-1504384308090-c894fdcc538d"),
                    createCourse("UI/UX cơ bản", 2, "Bùi Thị H", programming,
                            "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8")
            );
            courseRepository.saveAll(courses);
        }

        if (!studentRepository.existsByUsername("student")) {
            Student student = Student.builder()
                    .username("student")
                    .password(passwordEncoder.encode("student123"))
                    .email("student@demo.com")
                    .roles(Set.of(studentRole))
                    .build();
            studentRepository.save(student);
        }
    }

    private Category findOrCreateCategory(String name) {
        return categoryRepository.findAll().stream()
                .filter(category -> category.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> categoryRepository.save(Category.builder().name(name).build()));
    }

    private Course createCourse(String name, int credits, String lecturer, Category category, String image) {
        return Course.builder()
                .name(name)
                .credits(credits)
                .lecturer(lecturer)
                .category(category)
                .image(image)
                .build();
    }
}
