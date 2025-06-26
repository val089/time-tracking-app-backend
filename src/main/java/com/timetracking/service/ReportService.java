package com.timetracking.service;

import com.timetracking.dto.ReportRequestDTO;
import com.timetracking.dto.ReportResponseDTO;
import com.timetracking.entity.User;
import com.timetracking.entity.WorkHours;
import com.timetracking.exception.BusinessRuleViolationException;
import com.timetracking.repository.UserRepository;
import com.timetracking.repository.WorkHoursRepository;
import com.timetracking.security.SecurityUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReportService {

    @Autowired
    private WorkHoursRepository workHoursRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    /**
     * Generates report for currently logged in user
     */
    public ReportResponseDTO generateCurrentUserReport(ReportRequestDTO request) {
        log.info("Generating current user report for date range: {} to {}", request.getStartDate(), request.getEndDate());
        
        validateDateRange(request.getStartDate(), request.getEndDate());
        
        // Get current user from security context
        User currentUser = getCurrentUser();

        // Get work hours data for current user
        List<WorkHours> workHours = workHoursRepository.findByUserAndWorkDateBetween(
            currentUser, request.getStartDate(), request.getEndDate());

        // Generate CSV content
        String csvContent = generateUserCsvContent(workHours, currentUser, request.getStartDate(), request.getEndDate());
        
        // Create filename
        String fileName = String.format("user_report_%s_%s_to_%s.csv", 
            currentUser.getUsername(),
            request.getStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            request.getEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        byte[] content = csvContent.getBytes(StandardCharsets.UTF_8);
        
        log.info("Generated current user report: {} ({} bytes)", fileName, content.length);
        
        return new ReportResponseDTO(fileName, "text/csv", content);
    }

    /**
     * Generates report for specific user (admin only)
     */
    public ReportResponseDTO generateUserReport(ReportRequestDTO request) {
        log.info("Generating user report for userId: {}, date range: {} to {}", 
                request.getUserId(), request.getStartDate(), request.getEndDate());
        
        validateDateRange(request.getStartDate(), request.getEndDate());
        
        // Only admins can use this method
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessRuleViolationException("Only admins can generate reports for specific users");
        }
        
        // userId must be provided for this method
        if (request.getUserId() == null) {
            throw new BusinessRuleViolationException("User ID must be provided for admin user reports");
        }
        
        // Get target user
        User targetUser = userService.getUserById(request.getUserId());

        // Get work hours data
        List<WorkHours> workHours = workHoursRepository.findByUserAndWorkDateBetween(
            targetUser, request.getStartDate(), request.getEndDate());

        // Generate CSV content
        String csvContent = generateUserCsvContent(workHours, targetUser, request.getStartDate(), request.getEndDate());
        
        // Create filename
        String fileName = String.format("user_report_%s_%s_to_%s.csv", 
            targetUser.getUsername(),
            request.getStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            request.getEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        byte[] content = csvContent.getBytes(StandardCharsets.UTF_8);
        
        log.info("Generated user report: {} ({} bytes)", fileName, content.length);
        
        return new ReportResponseDTO(fileName, "text/csv", content);
    }

    public ReportResponseDTO generateAllUsersMonthlyReport(ReportRequestDTO request) {
        log.info("Generating all users monthly report for date range: {} to {}", request.getStartDate(), request.getEndDate());
        
        // Only admins can generate this report
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessRuleViolationException("Only admins can generate reports for all users");
        }
        
        validateDateRange(request.getStartDate(), request.getEndDate());

        // Get all work hours data in the date range
        List<WorkHours> allWorkHours = workHoursRepository.findByWorkDateBetween(
            request.getStartDate(), request.getEndDate());

        // Generate CSV content
        String csvContent = generateAllUsersMonthlyyCsvContent(allWorkHours, request.getStartDate(), request.getEndDate());
        
        // Create filename
        String fileName = String.format("all_users_monthly_report_%s_to_%s.csv",
            request.getStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            request.getEndDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        byte[] content = csvContent.getBytes(StandardCharsets.UTF_8);
        
        log.info("Generated all users monthly report: {} ({} bytes)", fileName, content.length);
        
        return new ReportResponseDTO(fileName, "text/csv", content);
    }

    private String generateUserCsvContent(List<WorkHours> workHours, User user, LocalDate startDate, LocalDate endDate) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("Date,Hours\n");
        
        // Group by date and sum hours
        Map<LocalDate, BigDecimal> dailyHours = workHours.stream()
            .collect(Collectors.groupingBy(
                WorkHours::getWorkDate,
                Collectors.reducing(BigDecimal.ZERO, WorkHours::getHoursWorked, BigDecimal::add)
            ));

        // Sort by date and add rows
        BigDecimal totalHours = BigDecimal.ZERO;
        List<LocalDate> sortedDates = dailyHours.keySet().stream()
            .sorted()
            .collect(Collectors.toList());

        for (LocalDate date : sortedDates) {
            BigDecimal hours = dailyHours.get(date);
            totalHours = totalHours.add(hours);
            csv.append(String.format("%s,%.2f\n", 
                date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), hours.doubleValue()));
        }

        // Total row
        csv.append(String.format("Total,%.2f\n", totalHours.doubleValue()));
        
        return csv.toString();
    }

    private String generateAllUsersMonthlyyCsvContent(List<WorkHours> workHours, LocalDate startDate, LocalDate endDate) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("Month,Hours\n");
        
        // Group by month and sum hours
        Map<YearMonth, BigDecimal> monthlyHours = workHours.stream()
            .collect(Collectors.groupingBy(
                wh -> YearMonth.from(wh.getWorkDate()),
                Collectors.reducing(BigDecimal.ZERO, WorkHours::getHoursWorked, BigDecimal::add)
            ));

        // Sort by month and add rows
        BigDecimal totalHours = BigDecimal.ZERO;
        List<YearMonth> sortedMonths = monthlyHours.keySet().stream()
            .sorted()
            .collect(Collectors.toList());

        for (YearMonth month : sortedMonths) {
            BigDecimal hours = monthlyHours.get(month);
            totalHours = totalHours.add(hours);
            csv.append(String.format("%s,%.2f\n", 
                month.format(DateTimeFormatter.ofPattern("yyyy-MM")), hours.doubleValue()));
        }

        // Total row
        csv.append(String.format("Total,%.2f\n", totalHours.doubleValue()));
        
        return csv.toString();
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessRuleViolationException("Start date cannot be after end date");
        }
        
        if (startDate.isAfter(LocalDate.now())) {
            throw new BusinessRuleViolationException("Start date cannot be in the future");
        }
    }

    private User getCurrentUser() {
        User currentUser = SecurityUtils.getCurrentUser(userRepository);
        if (currentUser == null) {
            throw new BusinessRuleViolationException("User not authenticated");
        }
        return currentUser;
    }
}
