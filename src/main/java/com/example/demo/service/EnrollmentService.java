package com.example.demo.service;

import com.example.demo.model.Course;
import com.example.demo.model.Enrollment;
import com.example.demo.model.Student;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public boolean enroll(Student student, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Học phần không tồn tại"));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            return false;
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .enrollDate(LocalDate.now())
                .build();

        enrollmentRepository.save(enrollment);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByStudent(Student student) {
        return enrollmentRepository.findByStudent(student);
    }

    @Transactional(readOnly = true)
    public Set<Long> getEnrolledCourseIds(Student student) {
        return enrollmentRepository.findByStudent(student)
                .stream()
                .map(enrollment -> enrollment.getCourse().getId())
                .collect(Collectors.toSet());
    }
}
