package com.example.demo.service;

import com.example.demo.dto.CourseForm;
import com.example.demo.model.Category;
import com.example.demo.model.Course;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Page<Course> searchCourses(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        if (keyword == null || keyword.isBlank()) {
            return courseRepository.findAll(pageable);
        }
        return courseRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Course getById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy học phần"));
    }

    @Transactional
    public Course createCourse(CourseForm form) {
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại"));

        Course course = Course.builder()
                .name(form.getName().trim())
                .image(form.getImage())
                .credits(form.getCredits())
                .lecturer(form.getLecturer().trim())
                .category(category)
                .build();

        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, CourseForm form) {
        Course course = getById(id);
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Danh mục không tồn tại"));

        course.setName(form.getName().trim());
        course.setImage(form.getImage());
        course.setCredits(form.getCredits());
        course.setLecturer(form.getLecturer().trim());
        course.setCategory(category);

        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
}
