package com.enroute.test.exception;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DuplicateResourceException extends Throwable {
    public DuplicateResourceException(@NotBlank(message = "Course code is required") @Size(min = 3, max = 10) String s) {
    }
}
