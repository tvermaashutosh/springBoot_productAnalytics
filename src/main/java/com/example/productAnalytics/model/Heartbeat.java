package com.example.productAnalytics.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "heartbeat")
@Check(constraints = "id = 0")
public class Heartbeat {
    @Id
    @Column(nullable = false, updatable = false)
    private Integer id;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime lastModified;
}
