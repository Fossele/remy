package com.example.messaging.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void validationFailuresAreReturnedAsProblemDetails() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ValidationController())
                .setControllerAdvice(handler)
                .build();

        mockMvc.perform(post("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Request validation failed."))
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void illegalArgumentReturnsBadRequestProblemDetail() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/neighborhoods");

        var response = handler.handleIllegalArgument(new IllegalArgumentException("Invalid name"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).extracting(ProblemDetail::getDetail).isEqualTo("Invalid name");
        assertThat(response.getBody()).extracting(ProblemDetail::getInstance)
                .isEqualTo(java.net.URI.create("/api/neighborhoods"));
    }

    @RestController
    private static class ValidationController {

        @PostMapping("/test/validation")
        void validate(@Valid @RequestBody ValidationRequest request) {
        }
    }

    private record ValidationRequest(@NotBlank String name) {
    }
}
