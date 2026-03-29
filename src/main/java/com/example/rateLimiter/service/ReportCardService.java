package com.example.rateLimiter.service;

import com.example.rateLimiter.modal.ReportCard;
import com.example.rateLimiter.repository.ReportCardRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReportCardService {
    @Autowired
    private ReportCardRepo reportCardRepo;

    public ReportCard createReportCard(String name, List<Integer> nums){
        ReportCard reportCard = new ReportCard();
        reportCard.setName(name);
        reportCard.setMarks(nums);
        return reportCardRepo.save(reportCard);
    }

    @Cacheable(value = "reportCards", key = "#reportId")
    public Optional<ReportCard> findById(Long reportId) {
        System.out.println("Fetching Details");
        return reportCardRepo.findById(reportId);
    }
}
