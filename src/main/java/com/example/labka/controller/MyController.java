package com.example.labka.controller;

import com.example.labka.entities.Student;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/index")
public class MyController {
    private final ObjectMapper objectMapper;

    public MyController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public String printMessage() {
        return "Hello World";
    }

    @GetMapping("/specific")
    public Student getSpecific() {
        return new Student(1, "Kamila Tanyrbergenova", 30);
    }

    @PostMapping("/specific")
    public Student getSpecificByParam(@RequestParam String name) {
        return new Student(1, name, 30);
    }

    @GetMapping(value = "/specific/manual", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getSpecificManual() {
        Student student = new Student(2, "Manual Json", 21);
        try {
            return ResponseEntity.ok(objectMapper.writeValueAsString(student));
        } catch (JsonProcessingException e) {
            return ResponseEntity.internalServerError().body("{}");
        }
    }
}
