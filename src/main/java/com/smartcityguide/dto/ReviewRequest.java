package com.smartcityguide.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating cannot exceed 5")
    private Integer rating;

    @NotBlank(message = "Review comment is required")
    @Size(min = 10, max = 2000, message = "Review must be 10–2000 characters")
    private String comment;

    @NotNull
    private Long placeId;
}
