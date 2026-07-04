package com.example.productAnalytics.repository;

import com.example.productAnalytics.model.Heartbeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HeartbeatRepository extends JpaRepository<Heartbeat, Integer> {
}
