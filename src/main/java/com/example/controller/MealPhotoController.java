package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.model.MealPhoto;
import com.example.service.MealPhotoService;

@RestController
@RequestMapping("/api/meal-photo")
public class MealPhotoController {

    @Autowired
    private MealPhotoService mealPhotoService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadMealPhoto(@RequestParam("image") MultipartFile file) {
        try {
            MealPhoto savedPhoto = mealPhotoService.saveMealPhoto(file);
            return ResponseEntity.ok(savedPhoto.getPhotoID());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("{\"message\": \"Error uploading image.\"}");
        }
    }
    

    @GetMapping("/{photoID}")
    public ResponseEntity<byte[]> getMealPhoto(@PathVariable Integer photoID) {
        try {
            MealPhoto mealPhoto = mealPhotoService.getMealPhoto(photoID);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mealPhoto.getContentType())) // Use parseMediaType here
                    .body(mealPhoto.getData());
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
