package com.example.labka.controller;

import com.example.labka.dto.StudentDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/main")
public class MainController {
    private final ObjectMapper objectMapper;

    public MainController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public ResponseEntity<String> helloWorld() {
        return ResponseEntity.ok("Hello World");
    }

    @GetMapping("/specific")
    public ResponseEntity<StudentDto> getSpecificStudent() {
        StudentDto student = StudentDto.builder()
                .id(1L)
                .fullname("Kamila Tanyrbergenova")
                .age(30)
                .build();
        return ResponseEntity.ok(student);
    }

    @PostMapping("/special")
    public ResponseEntity<Map<String, String>> special(@RequestParam String name) {
        return ResponseEntity.ok(Map.of("message", "Hello, " + name));
    }

    @GetMapping(value = "/specific/manual", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getSpecificStudentManual() throws JsonProcessingException {
        StudentDto student = StudentDto.builder()
                .id(2L)
                .fullname("Manual Json")
                .age(21)
                .build();
        String json = objectMapper.writeValueAsString(student);
        return ResponseEntity.ok(json);
    }
}
