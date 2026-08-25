package com.fabhr.compliancechecker.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true)
    private String employeeId;

    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;

    @Column(name = "department", nullable = false)
    private String department;

    @Column(name = "designation", nullable = false)
    private String designation;

    @Column(name = "branch_location", nullable = false)
    private String branchLocation;

    @Column(name = "reporting_manager")
    private String reportingManager;

    @Column(name = "employee_category")
    private String employeeCategory;

    @Column(name = "employment_type")
    private String employmentType;

    @Column(name = "employee_status")
    private String employeeStatus;

    @Column(name = "pan_number", nullable = false, unique = true)
    private String panNumber;

    @Column(name = "pf_number", nullable = false)
    private String pfNumber;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
