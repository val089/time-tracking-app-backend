package com.timetracking.controller;

import com.timetracking.dto.ReportRequestDTO;
import com.timetracking.dto.ReportResponseDTO;
import com.timetracking.service.ReportService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@Slf4j
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/user")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateCurrentUserReport(@Valid @RequestBody ReportRequestDTO request) {
        log.info("Generating report for current user, date range: {} to {}", 
                request.getStartDate(), request.getEndDate());
        
        ReportResponseDTO report = reportService.generateCurrentUserReport(request);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(report.getContentType()));
        headers.setContentDispositionFormData("attachment", report.getFileName());
        headers.setContentLength(report.getSize());
        
        return new ResponseEntity<>(report.getContent(), headers, HttpStatus.OK);
    }

    @PostMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateUserReportByAdmin(
            @PathVariable Integer userId,
            @Valid @RequestBody ReportRequestDTO request) {
        log.info("Admin generating user report for user ID: {}, date range: {} to {}", 
                userId, request.getStartDate(), request.getEndDate());
        
        // Set userId from path parameter
        request.setUserId(userId);
        
        ReportResponseDTO report = reportService.generateUserReport(request);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(report.getContentType()));
        headers.setContentDispositionFormData("attachment", report.getFileName());
        headers.setContentLength(report.getSize());
        
        return new ResponseEntity<>(report.getContent(), headers, HttpStatus.OK);
    }

    @PostMapping("/all-users-monthly")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateAllUsersMonthlyReport(@Valid @RequestBody ReportRequestDTO request) {
        log.info("Admin generating all users monthly report for date range: {} to {}", 
                request.getStartDate(), request.getEndDate());
        
        ReportResponseDTO report = reportService.generateAllUsersMonthlyReport(request);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(report.getContentType()));
        headers.setContentDispositionFormData("attachment", report.getFileName());
        headers.setContentLength(report.getSize());
        
        return new ResponseEntity<>(report.getContent(), headers, HttpStatus.OK);
    }
}
