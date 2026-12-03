package com.platform.hr.orgchart.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

public class OrgChartDto {

    @Data
    public static class Node {
        private UUID id;
        private String employeeCode;
        private String name;
        private String email;
        private String photoUrl;
        private String designation;
        private String department;
        private UUID managerId;
        private List<Node> children;
    }

    @Data
    public static class FlatNode {
        private UUID id;
        private String employeeCode;
        private String name;
        private String email;
        private String photoUrl;
        private String designation;
        private String department;
        private UUID managerId;
        private String managerName;
    }
}
