package com.jobtracker.controller;

import com.jobtracker.entity.Application;
import com.jobtracker.entity.Job;
import com.jobtracker.entity.User;
import com.jobtracker.service.ApplicationService;
import com.jobtracker.service.JobService;
import com.jobtracker.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('USER')")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final UserService userService;

    public UserController(JobService jobService, ApplicationService applicationService, UserService userService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/user/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = currentUser(userDetails);
        Map<String, Long> stats = applicationService.userStats(user);
        model.addAllAttributes(stats);
        return "user-dashboard";
    }

    @GetMapping("/jobs")
    public String jobs(@RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<Job> resultPage = jobService.listJobs(pageable);
        model.addAttribute("jobs", resultPage.getContent());
        model.addAttribute("currentPage", resultPage.getNumber());
        model.addAttribute("totalPages", resultPage.getTotalPages());
        model.addAttribute("pageSize", size);
        return "jobs";
    }

    @PostMapping("/applications/apply/{jobId}")
    public String apply(@PathVariable Long jobId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        return applyInternal(jobId, userDetails, redirectAttributes);
    }

    @PostMapping("/apply-job")
    public String applyFromForm(@RequestParam("jobId") Long jobId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        return applyInternal(jobId, userDetails, redirectAttributes);
    }

    private String applyInternal(Long jobId,
            UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        User user = currentUser(userDetails);
        try {
            applicationService.apply(user, jobId);
            redirectAttributes.addFlashAttribute("successMessage", "Applied successfully");
        } catch (IllegalArgumentException ex) {
            logger.warn("Apply job failed for user={} jobId={}: {}", user.getEmail(), jobId, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/jobs";
        }

        return "redirect:/applications";
    }

    @GetMapping("/applications")
    public String myApplications(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = currentUser(userDetails);
        List<Application> applications = applicationService.myApplications(user);
        model.addAttribute("applications", applications);
        return "applications";
    }

    private User currentUser(UserDetails userDetails) {
        return userService.getActiveUserByEmail(userDetails.getUsername());
    }
}
