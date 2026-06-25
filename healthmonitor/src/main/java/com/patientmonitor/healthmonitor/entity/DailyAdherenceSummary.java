package com.patientmonitor.healthmonitor.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(
        name = "daily_adherence_summary",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"patient_id", "summary_date"})
        },
        indexes = {
                @Index(name = "idx_patient_summary_date", columnList = "patient_id, summary_date DESC")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DailyAdherenceSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "summary_date", nullable = false)
    private LocalDate summaryDate;

    @Column(name = "morning_submitted", nullable = false)
    private Boolean morningSubmitted = false;

    @Column(name = "evening_submitted", nullable = false)
    private Boolean eveningSubmitted = false;

    @Column(name = "is_fully_adherent", nullable = false)
    private Boolean isFullyAdherent = false;
}