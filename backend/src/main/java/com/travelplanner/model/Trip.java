package com.travelplanner.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String destination;

    private int days;

    private double budget;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String hotelJson;

    @Column(columnDefinition = "TEXT")
    private String attractionsJson;

    @Column(columnDefinition = "TEXT")
    private String itineraryJson;

    @Column(columnDefinition = "TEXT")
    private String selectedFlightJson;

    @Column(columnDefinition = "TEXT")
    private String selectedTrainJson;
}
