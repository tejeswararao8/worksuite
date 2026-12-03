package com.platform.hr.orgchart.controller;

import com.platform.api.ApiResponse;
import com.platform.hr.orgchart.dto.OrgChartDto;
import com.platform.hr.orgchart.service.OrgChartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hr/org-chart")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "HR - Org Chart")
public class OrgChartController {

    private final OrgChartService service;

    @GetMapping("/tree")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get full org chart as a tree")
    public ResponseEntity<ApiResponse<OrgChartDto.Node>> getTree() {
        return ResponseEntity.ok(ApiResponse.success(service.getTree()));
    }

    @GetMapping("/flat")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all employees as flat list with manager info")
    public ResponseEntity<ApiResponse<List<OrgChartDto.FlatNode>>> getFlat() {
        return ResponseEntity.ok(ApiResponse.success(service.getFlat()));
    }

    @GetMapping("/direct-reports/{managerId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get direct reports of a manager")
    public ResponseEntity<ApiResponse<List<OrgChartDto.FlatNode>>> getDirectReports(@PathVariable UUID managerId) {
        return ResponseEntity.ok(ApiResponse.success(service.getDirectReports(managerId)));
    }
}
