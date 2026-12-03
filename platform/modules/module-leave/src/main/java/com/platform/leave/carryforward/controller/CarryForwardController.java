package com.platform.leave.carryforward.controller;

import com.platform.api.response.ApiResponse;
import com.platform.leave.carryforward.service.CarryForwardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/leave/carry-forward")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class CarryForwardController {

    private final CarryForwardService service;

    @PostMapping("/run")
    public ResponseEntity<ApiResponse<Void>> run(
            @RequestParam UUID companyId,
            @RequestParam int fromYear) {
        service.runForCompany(companyId, fromYear);
        return ResponseEntity.ok(ApiResponse.success("Carry-forward completed for year " + fromYear, null));
    }
}
