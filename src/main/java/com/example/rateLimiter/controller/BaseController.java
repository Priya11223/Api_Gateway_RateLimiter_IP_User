package com.example.rateLimiter.controller;

import com.example.rateLimiter.annotation.RateLimit;
import com.example.rateLimiter.modal.ReportCard;
import com.example.rateLimiter.service.ReportCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class BaseController {
    @Autowired
    private ReportCardService reportCardService;

    @GetMapping("/home")
    public ResponseEntity<?> home(){
        return ResponseEntity.ok("Handler hit");
    }

    @PostMapping("/createReport")
    public ResponseEntity<ReportCard> createReport(@RequestBody ReportCard req){
        ReportCard reportCard = reportCardService.createReportCard(req.getName(), req.getMarks());
        return new ResponseEntity<>(reportCard, HttpStatus.OK);
    }

    @RateLimit(request = 3, duration = 60)
    @GetMapping("/report/{id}")
    public ResponseEntity<ReportCard> getById(@PathVariable Long id){
        Optional<ReportCard> reportCard = reportCardService.findById(id);
        if(reportCard.isPresent()){
            return new ResponseEntity<>(reportCard.get(), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
