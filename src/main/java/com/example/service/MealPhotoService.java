package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.model.MealPhoto;
import com.example.repository.MealPhotoRepository;

import java.io.IOException;

@Service
public class MealPhotoService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; //5 MB

    @Autowired
    private MealPhotoRepository mealPhotoRepository;

    // Method to save the photo
    public MealPhoto saveMealPhoto(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty.");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Image size cannot exceed 2MB.");
        }

        MealPhoto mealPhoto = MealPhoto.builder()
                .data(file.getBytes())
                .contentType(file.getContentType())
                .build();

        return mealPhotoRepository.save(mealPhoto);
    }

    // Method to check if the photo is invalid
    public boolean isInvalidPhoto(MealPhoto mealPhoto) {
        if (mealPhoto == null || mealPhoto.getData() == null || mealPhoto.getData().length == 0) {
            return true;
        }

        if (mealPhoto.getData().length > MAX_IMAGE_SIZE) {
            return true;
        }

        return false;
    }

    // Method to delete a photo
    public void deleteMealPhoto(MealPhoto mealPhoto) {
        if (mealPhoto != null && mealPhoto.getPhotoID() != null) {
            mealPhotoRepository.delete(mealPhoto);
        }
    }

    // Method to retrieve photo by ID
    public MealPhoto getMealPhoto(Integer photoID) {
        return mealPhotoRepository.findById(photoID)
                .orElseThrow(() -> new RuntimeException("Photo not found."));
    }
}
