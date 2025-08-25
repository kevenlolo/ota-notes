package com.ota.notes.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UpdateNoteRequest {

    @NotNull(message = "Title is required")
    @NotEmpty(message = "Title is required")
    @Size(max = 20, message = "Title must be 20 character maximum")
    private String title;

    @NotNull(message = "Content is required")
    @NotEmpty(message = "Content is required")
    private String content;
}
