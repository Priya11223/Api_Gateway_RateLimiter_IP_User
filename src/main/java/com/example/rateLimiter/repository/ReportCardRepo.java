package com.example.rateLimiter.repository;

import com.example.rateLimiter.modal.ReportCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportCardRepo extends JpaRepository<ReportCard, Long> {
}
