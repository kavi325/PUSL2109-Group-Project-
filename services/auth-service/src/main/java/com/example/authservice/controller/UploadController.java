package com.example.authservice.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/uploads")
@CrossOrigin
public class UploadController {

    private final Path uploadFolder = Paths.get("uploads").toAbsolutePath().normalize();

    @PostMapping
    public ResponseEntity<String> uploadPhoto(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please choose a photo");
        }
        String type = file.getContentType();
        if (type == null || !type.startsWith("image/")) {
            return ResponseEntity.badRequest().body("Only image files are allowed");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest().body("Photo must be 5MB or smaller");
        }
        try {
            Files.createDirectories(uploadFolder);
            String original = Paths.get(file.getOriginalFilename()).getFileName().toString();
            String extension = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0) extension = original.substring(dot).toLowerCase();
            String fileName = UUID.randomUUID() + extension;
            Path target = uploadFolder.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return ResponseEntity.ok("http://localhost:8090/api/v1/uploads/" + fileName);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Photo upload failed");
        }
    }

    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> getPhoto(@PathVariable String fileName) {
        try {
            Path file = uploadFolder.resolve(fileName).normalize();
            if (!file.startsWith(uploadFolder) || !Files.exists(file)) {
                return ResponseEntity.notFound().build();
            }
            Resource resource = new UrlResource(file.toUri());
            String type = Files.probeContentType(file);
            return ResponseEntity.ok()
                    .contentType(type == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(type))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}