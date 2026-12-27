package com.weekpay.retail.controller;

import com.weekpay.retail.exception.ApiException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/images")
@Tag(name = "Image Upload & Serving")
public class ImageController {

    private final Path uploadRoot;

    public ImageController(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadRoot);
    }

    @Operation(summary = "Upload product/bill image (returns imageUrl)")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new ApiException("Please select an image file", HttpStatus.BAD_REQUEST);
        String original = Optional.ofNullable(file.getOriginalFilename()).orElse("image.jpg");
        String ext = original.contains(".") ? original.substring(original.lastIndexOf(".")) : ".jpg";
        String filename = UUID.randomUUID() + ext.replaceAll("[^a-zA-Z0-9.]", "");
        Files.copy(file.getInputStream(), uploadRoot.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        return Map.of("imageUrl", "api/images/" + filename);
    }

    @Operation(summary = "View uploaded image")
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> view(@PathVariable String filename) throws IOException {
        Path file = uploadRoot.resolve(filename).normalize();
        if (!file.startsWith(uploadRoot) || !Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }
        String type = Files.probeContentType(file);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(type != null ? type : "image/jpeg"))
                .body(new UrlResource(file.toUri()));
    }
}