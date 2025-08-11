package com.example.cms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "task")
public class Task {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "name")
  private String name;

  @Column(name = "project_id")
  private Long projectId;

  @Column(name = "employee_id")
  private Long employeeId;

  @Column(name = "start_date")
  private LocalDate startDate;

  @Column(name = "due_date")
  private LocalDate dueDate;

  @Column(name = "status")
  private String status;

  @Column(name = "description")
  private String description;

  @Column(name = "priority")
  private String priority;

  @Column(name = "required_skills")
  // @Convert(converter = JsonConverter.SkillConverter.class)
  private String requiredSkill;

  @Column(name = "estimate_hours")
  private Integer estimateHours;

  @Column(name = "update_time")
  private LocalDateTime updateTime;
}
