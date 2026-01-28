package com.iit.trainingcenter.controller.api;

import com.iit.trainingcenter.dto.StudentRegistrationDTO;
import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.entity.User;
import com.iit.trainingcenter.service.UserService;
import com.iit.trainingcenter.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthApiController {

    private final UserService userService;
    private final com.iit.trainingcenter.service.StudentService studentService;

    private final RegistrationService registrationService;
    private final AuthenticationConfiguration authenticationConfiguration;

    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody StudentRegistrationDTO registrationDTO) {
        log.info("📝 Processing registration request for user: {}", registrationDTO.getUsername());
        try {
            Student savedStudent = registrationService.registerStudent(registrationDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
        } catch (Exception e) {
            log.error("❌ Registration failed for user {}: {}", registrationDTO.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials,
            jakarta.servlet.http.HttpServletRequest request) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        log.info("🔑 Login attempt for user: {}", username);
        try {
            AuthenticationManager authenticationManager = authenticationConfiguration.getAuthenticationManager();
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            jakarta.servlet.http.HttpSession session = request.getSession(true);
            session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

            User user = userService.getUserByUsername(username);
            log.info("✅ Login successful for user: {}", username);

            java.util.HashMap<String, Object> response = new java.util.HashMap<>();
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("firstName", user.getFirstName());
            response.put("lastName", user.getLastName());
            response.put("roles", user.getRoles());

            // If student, add student-specific fields needed by the client app
            if (user.getRoles().contains(com.iit.trainingcenter.entity.Role.STUDENT)) {
                try {
                    Student student = studentService.getStudentByUsername(username);
                    response.put("id", student.getId()); // The client expects 'id' to be the student ID
                    response.put("matricule", student.getMatricule());
                } catch (Exception e) {
                    log.error("⚠️ User has Student role but no Student record found for {}", username);
                }
            }

            return ResponseEntity.ok(response);
        } catch (org.springframework.security.core.AuthenticationException e) {
            log.warn("❌ Login failed for user {}: Invalid credentials", username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials"));
        } catch (Exception e) {
            log.error("💥 Unexpected error during login for user {}: {}", username, e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Login failed: " + e.getMessage()));
        }
    }
}
