package com.platform.hr.orgchart.service;

import com.platform.hr.department.repository.DepartmentRepository;
import com.platform.hr.designation.repository.DesignationRepository;
import com.platform.hr.employee.entity.Employee;
import com.platform.hr.employee.repository.EmployeeRepository;
import com.platform.hr.orgchart.dto.OrgChartDto;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrgChartService {

    private final EmployeeRepository employeeRepository;
    private final DesignationRepository designationRepository;
    private final DepartmentRepository departmentRepository;

    public OrgChartDto.Node getTree() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        List<Employee> all = employeeRepository.findByCompanyIdAndIsActiveTrue(companyId, org.springframework.data.domain.Pageable.unpaged()).getContent();

        Map<UUID, OrgChartDto.Node> nodeMap = all.stream()
            .collect(Collectors.toMap(Employee::getId, e -> toNode(e, companyId)));

        OrgChartDto.Node root = null;
        for (Employee e : all) {
            OrgChartDto.Node node = nodeMap.get(e.getId());
            if (e.getManagerId() == null || !nodeMap.containsKey(e.getManagerId())) {
                root = node;
            } else {
                OrgChartDto.Node parent = nodeMap.get(e.getManagerId());
                if (parent.getChildren() == null) parent.setChildren(new ArrayList<>());
                parent.getChildren().add(node);
            }
        }
        return root;
    }

    public List<OrgChartDto.FlatNode> getFlat() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        List<Employee> all = employeeRepository.findByCompanyIdAndIsActiveTrue(companyId, org.springframework.data.domain.Pageable.unpaged()).getContent();
        Map<UUID, String> nameMap = all.stream().collect(Collectors.toMap(Employee::getId, e -> e.getFirstName() + " " + e.getLastName()));

        return all.stream().map(e -> {
            OrgChartDto.FlatNode fn = new OrgChartDto.FlatNode();
            fn.setId(e.getId()); fn.setEmployeeCode(e.getEmployeeCode());
            fn.setName(e.getFirstName() + " " + e.getLastName());
            fn.setEmail(e.getEmail()); fn.setPhotoUrl(e.getPhotoUrl());
            fn.setManagerId(e.getManagerId());
            if (e.getManagerId() != null) fn.setManagerName(nameMap.get(e.getManagerId()));
            if (e.getDesignationId() != null)
                designationRepository.findByIdAndCompanyIdAndIsActiveTrue(e.getDesignationId(), companyId)
                    .ifPresent(d -> fn.setDesignation(d.getTitle()));
            if (e.getDepartmentId() != null)
                departmentRepository.findByIdAndCompanyIdAndIsActiveTrue(e.getDepartmentId(), companyId)
                    .ifPresent(d -> fn.setDepartment(d.getName()));
            return fn;
        }).toList();
    }

    public List<OrgChartDto.FlatNode> getDirectReports(UUID managerId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return employeeRepository.findByManagerIdAndCompanyIdAndIsActiveTrue(managerId, companyId)
            .stream().map(e -> {
                OrgChartDto.FlatNode fn = new OrgChartDto.FlatNode();
                fn.setId(e.getId()); fn.setEmployeeCode(e.getEmployeeCode());
                fn.setName(e.getFirstName() + " " + e.getLastName());
                fn.setEmail(e.getEmail()); fn.setPhotoUrl(e.getPhotoUrl());
                fn.setManagerId(e.getManagerId());
                if (e.getDesignationId() != null)
                    designationRepository.findByIdAndCompanyIdAndIsActiveTrue(e.getDesignationId(), companyId)
                        .ifPresent(d -> fn.setDesignation(d.getTitle()));
                if (e.getDepartmentId() != null)
                    departmentRepository.findByIdAndCompanyIdAndIsActiveTrue(e.getDepartmentId(), companyId)
                        .ifPresent(d -> fn.setDepartment(d.getName()));
                return fn;
            }).toList();
    }

    private OrgChartDto.Node toNode(Employee e, UUID companyId) {
        OrgChartDto.Node node = new OrgChartDto.Node();
        node.setId(e.getId()); node.setEmployeeCode(e.getEmployeeCode());
        node.setName(e.getFirstName() + " " + e.getLastName());
        node.setEmail(e.getEmail()); node.setPhotoUrl(e.getPhotoUrl());
        node.setManagerId(e.getManagerId()); node.setChildren(new ArrayList<>());
        if (e.getDesignationId() != null)
            designationRepository.findByIdAndCompanyIdAndIsActiveTrue(e.getDesignationId(), companyId)
                .ifPresent(d -> node.setDesignation(d.getTitle()));
        if (e.getDepartmentId() != null)
            departmentRepository.findByIdAndCompanyIdAndIsActiveTrue(e.getDepartmentId(), companyId)
                .ifPresent(d -> node.setDepartment(d.getName()));
        return node;
    }
}
