package com.kgt.crypto.exception;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/api/test-exception")
@Tag(name = "Exception Test")
public class ExceptionController {

    private final Random random = new Random();

    @GetMapping
    @Operation(summary = "Throws a random test exception to verify global handler")
    public void throwRandomException() {
        int choice = random.nextInt(3);

        switch (choice) {
            case 0:
                throw new RuntimeException("Random failure occurred");
            case 1:
                throw new NullPointerException("Simulated NPE for testing");
            default:
                throw new IllegalStateException("Simulated illegal state for testing");
        }
    }
}
