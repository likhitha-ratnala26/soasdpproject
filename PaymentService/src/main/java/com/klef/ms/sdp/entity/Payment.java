package com.klef.ms.sdp.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pId;

    @Column(nullable = false)
    private Long aId;

    @Column(nullable = false)
    private String bId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double amount;
 
    @Column(nullable = false)
    private String paymentMethod;

    @Column(nullable = false)
    private String status;

    private LocalDateTime paymentDate;
}