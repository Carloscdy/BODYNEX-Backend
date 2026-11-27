package com.bodynex.controller;

import com.bodynex.dto.request.BmiRequest;
import com.bodynex.dto.response.ApiResponse;
import com.bodynex.dto.response.BmiResponse;
import com.bodynex.service.BmiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bmi")
@RequiredArgsConstructor
public class BmiController {

    private final BmiService bmiService;

    @PostMapping
    public ResponseEntity<ApiResponse<BmiResponse>> save(
            @Valid @RequestBody BmiRequest request, Authentication authentication) {
        BmiResponse data = bmiService.save(authentication.getName(), request);
        return ResponseEntity.ok(new ApiResponse<>(true, "BMI saved", data));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BmiResponse>>> history(Authentication authentication) {
        List<BmiResponse> data = bmiService.history(authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "BMI history fetched", data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(
            @PathVariable Long id, Authentication authentication) {
        bmiService.delete(authentication.getName(), id);
        return ResponseEntity.ok(new ApiResponse<>(true, "BMI record deleted", null));
    }
}
