package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.NoteRequest;
import com.example.demo.service.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for user-scoped Note. No authentication is performed.
 * Every response is an {@link ApiResponse}: HTTP 200 on success, HTTP 500 when
 * the service call throws. Bean-validation failures happen before the method
 * body runs and are handled by GlobalExceptionHandler.
 */
@Slf4j
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/Note")
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<ApiResponse> create(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @Valid @RequestBody NoteRequest request) {
        String endPoint = "users/" + userId + "/Note/create";
        try {
            Object result = noteService.create(userId, request);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("200")
                    .content(result)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("Request failed: {}", endPoint, e);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("500")
                    .errorContent(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> get(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @PathVariable Long id) {
        String endPoint = "users/" + userId + "/Note/" + id;
        try {
            Object result = noteService.get(userId, id);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("200")
                    .content(result)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("Request failed: {}", endPoint, e);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("500")
                    .errorContent(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse> list(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        String endPoint = "users/" + userId + "/list";
        try {
            Object result = noteService.list(userId, q, PageRequest.of(page, size));
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("200")
                    .content(result)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("Request failed: {}", endPoint, e);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("500")
                    .errorContent(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> listAll(
            @PathVariable @NotBlank @Size(max = 64) String userId) {
        String endPoint = "users/" + userId + "/all";
        try {
            Object result = noteService.listAll(userId);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("200")
                    .content(result)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("Request failed: {}", endPoint, e);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("500")
                    .errorContent(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request) {
        String endPoint = "users/" + userId + "/" + id;
        try {
            Object result = noteService.update(userId, id, request);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("200")
                    .content(result)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("Request failed: {}", endPoint, e);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("500")
                    .errorContent(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @PathVariable Long id) {
        String endPoint = "users/" + userId + "/" + id;
        try {
            noteService.delete(userId, id);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("200")
                    .content(null)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("Request failed: {}", endPoint, e);
            ApiResponse body = ApiResponse.builder()
                    .endPoint(endPoint)
                    .code("500")
                    .errorContent(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }
    }
}
