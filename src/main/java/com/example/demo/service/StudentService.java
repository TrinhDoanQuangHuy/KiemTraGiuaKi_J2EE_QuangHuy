package com.example.demo.service;

import com.example.demo.dto.StudentRegistrationForm;
import com.example.demo.model.Role;
import com.example.demo.model.RoleName;
import com.example.demo.model.Student;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Student registerStudent(StudentRegistrationForm form) {
        if (studentRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }
        if (studentRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }

        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseThrow(() -> new IllegalStateException("Thiếu role STUDENT trong database"));

        Student student = Student.builder()
                .username(form.getUsername().trim())
                .password(passwordEncoder.encode(form.getPassword()))
                .email(form.getEmail().trim().toLowerCase(Locale.ROOT))
                .roles(Set.of(studentRole))
                .build();

        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public Student findByUsername(String username) {
        return studentRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
    }

    @Transactional
    public Student createStudentIfNotExistsByEmail(String email, String suggestedUsername) {
        return studentRepository.findByEmail(email)
                .orElseGet(() -> createOAuthStudent(email, suggestedUsername));
    }

    private Student createOAuthStudent(String email, String suggestedUsername) {
        Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                .orElseThrow(() -> new IllegalStateException("Thiếu role STUDENT trong database"));

        String username = normalizeUsername(suggestedUsername);
        int suffix = 1;
        while (studentRepository.existsByUsername(username)) {
            username = normalizeUsername(suggestedUsername) + suffix;
            suffix++;
        }

        Student student = Student.builder()
                .username(username)
                .password(passwordEncoder.encode("oauth2-login"))
                .email(email.toLowerCase(Locale.ROOT))
                .roles(Set.of(studentRole))
                .build();

        return studentRepository.save(student);
    }

    private String normalizeUsername(String username) {
        String value = (username == null || username.isBlank()) ? "google_user" : username;
        return value.trim().replaceAll("\\s+", "_").toLowerCase(Locale.ROOT);
    }
}
