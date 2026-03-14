package com.jobtracker.service;

import com.jobtracker.entity.Application;
import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.Job;
import com.jobtracker.entity.User;
import com.jobtracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final UserService userService;

    public AdminService(UserRepository userRepository,
            JobService jobService,
            ApplicationService applicationService,
            UserService userService) {
        this.userRepository = userRepository;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> dashboardStats() {
        Map<String, Long> appStats = applicationService.globalStats();
        return Map.of(
                "totalUsers", userRepository.count(),
                "totalAdmins", userRepository.countByRole("ROLE_ADMIN"),
                "totalApplications", appStats.getOrDefault("totalApplications", 0L),
                "interviewCount", appStats.getOrDefault("interviewCount", 0L),
                "offerCount", appStats.getOrDefault("offerCount", 0L),
                "rejectedCount", appStats.getOrDefault("rejectedCount", 0L));
    }

    @Transactional(readOnly = true)
    public Page<Job> pagedJobs(Pageable pageable) {
        return jobService.listJobs(pageable);
    }

    @Transactional
    public Job createJob(Job job, User admin) {
        return jobService.createJob(job, admin);
    }

    @Transactional
    public Job updateJob(Long id, Job updated, User admin) {
        return jobService.updateJob(id, updated, admin);
    }

    @Transactional
    public void deleteJob(Long id) {
        jobService.deleteJob(id);
    }

    @Transactional(readOnly = true)
    public Page<Application> pagedApplications(Pageable pageable) {
        return applicationService.allApplications(pageable);
    }

    @Transactional
    public Application updateApplicationStatus(Long id, ApplicationStatus status) {
        return applicationService.updateStatusByAdmin(id, status);
    }

    @Transactional(readOnly = true)
    public List<User> allUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional
    public void deactivateUser(Long userId) {
        userService.deactivateUser(userId);
    }
}
