package com.example.cms.entity;

import com.example.cms.util.JsonConverter;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "employee")
public class Employee {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "name")
  private String name;

  @Column(name = "mail")
  private String mail;

  @Column(name = "avatar")
  private String avatar;

  @Column(name = "strength")
  @Convert(converter = JsonConverter.StrengthConverter.class)
  private List<Strength> strength;
}
