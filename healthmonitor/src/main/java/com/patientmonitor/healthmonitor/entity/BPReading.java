package com.patientmonitor.healthmonitor.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "bp_readings",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"patient_id", "submission_local_date", "window_type"})
        },
        indexes = {
                @Index(name = "idx_readings_duplicate_check", columnList = "patient_id, submission_local_date, window_type")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BPReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "reading_timestamp_utc", nullable = false)
    private LocalDateTime readingTimestampUtc;

    @Column(name = "submission_local_date", nullable = false)
    private LocalDate submissionLocalDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "window_type", nullable = false)
    private WindowType windowType;

    @Column(nullable = false)
    private Integer systolic;

    @Column(nullable = false)
    private Integer diastolic;

}