package com.jobtracker.controller;

import com.jobtracker.entity.Application;
import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.Job;
import com.jobtracker.entity.User;
import com.jobtracker.service.AdminService;
import com.jobtracker.service.UserService;
import jakarta.validation.Valid;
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
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;
    private final UserService userService;

    public AdminController(AdminService adminService, UserService userService) {
        this.adminService = adminService;
        this.userService = userService;
    }

    @ModelAttribute("applicationStatuses")
    public List<ApplicationStatus> applicationStatuses() {
        return Arrays.asList(ApplicationStatus.values());
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, Long> stats = adminService.dashboardStats();
        model.addAllAttributes(stats);
        return "admin-dashboard";
    }

    @GetMapping("/jobs")
    public String jobs(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<Job> resultPage = adminService.pagedJobs(pageable);

        model.addAttribute("jobs", resultPage.getContent());
        model.addAttribute("currentPage", resultPage.getNumber());
        model.addAttribute("totalPages", resultPage.getTotalPages());
        model.addAttribute("pageSize", size);
        model.addAttribute("jobForm", new Job());
        return "admin-jobs";
    }

    @PostMapping("/jobs")
    public String createJob(@Valid @ModelAttribute("jobForm") Job jobForm,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (bindingResult.hasErrors()) {
            return jobs(0, 10, model);
        }

        User admin = userService.getActiveUserByEmail(userDetails.getUsername());
        adminService.createJob(jobForm, admin);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting created");
        return "redirect:/admin/jobs";
    }

    @PostMapping("/jobs/{id}/update")
    public String updateJob(@PathVariable Long id,
            @Valid @ModelAttribute("job") Job job,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid job data");
            return "redirect:/admin/jobs";
        }

        User admin = userService.getActiveUserByEmail(userDetails.getUsername());
        adminService.updateJob(id, job, admin);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting updated");
        return "redirect:/admin/jobs";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.deleteJob(id);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting deleted");
        return "redirect:/admin/jobs";
    }

    @GetMapping("/applications")
    public String applications(@RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<Application> resultPage = adminService.pagedApplications(pageable);
        model.addAttribute("applications", resultPage.getContent());
        model.addAttribute("currentPage", resultPage.getNumber());
        model.addAttribute("totalPages", resultPage.getTotalPages());
        model.addAttribute("pageSize", size);
        return "admin-applications";
    }

    @PostMapping("/applications/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id,
            @ModelAttribute("status") ApplicationStatus status,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.updateApplicationStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Application status updated");
        } catch (IllegalArgumentException ex) {
            logger.warn("Admin status update failed for applicationId={} to status={}: {}", id, status, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/applications";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", adminService.allUsers());
        return "admin-users";
    }

    @PostMapping("/users/{id}/deactivate")
    public String deactivateUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.deactivateUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "User deactivated");
        return "redirect:/admin/users";
    }
}
