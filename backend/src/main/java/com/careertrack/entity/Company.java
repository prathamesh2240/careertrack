package com.careertrack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "website", length = 255)
    private String website;

    @Column(name = "industry", length = 100)
    private String industry;

    @Column(name = "location", length = 150)
    private String location;

    @Column(name = "hr_contact_name", length = 120)
    private String hrContactName;

    @Column(name = "hr_contact_email", length = 150)
    private String hrContactEmail;

    @Column(name = "hr_contact_phone", length = 30)
    private String hrContactPhone;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
