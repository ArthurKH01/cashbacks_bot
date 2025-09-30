package com.example.my_cashbacks_bot.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "cashbacks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Cashback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "category", nullable = false)
    String category;

    @Column(name = "percentage", nullable = false)
    Integer percentage;

    @Column(name = "created_at", nullable = false)
    LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "card_card_id")
    Card card;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
