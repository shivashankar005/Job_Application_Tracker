package com.jobtracker.service;

import com.jobtracker.entity.Application;
import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.Job;
import com.jobtracker.entity.User;
import com.jobtracker.repository.ApplicationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobService jobService;

    public ApplicationService(ApplicationRepository applicationRepository, JobService jobService) {
        this.applicationRepository = applicationRepository;
        this.jobService = jobService;
    }

    @Transactional
    public Application apply(User user, Long jobId) {
        Job job = jobService.getJobById(jobId);
        if (applicationRepository.existsByUserIdAndJobId(user.getId(), jobId)) {
            throw new IllegalArgumentException("You already applied for this job");
        }

        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDate.now());
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<Application> myApplications(User user) {
        return applicationRepository.findByUserIdOrderByAppliedDateDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public Page<Application> allApplications(Pageable pageable) {
        return applicationRepository.findAllByOrderByAppliedDateDesc(pageable);
    }

    @Transactional
    public Application updateStatusByAdmin(Long applicationId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        validateTransition(application.getStatus(), newStatus);
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> globalStats() {
        return Map.of(
                "totalApplications", applicationRepository.count(),
                "interviewCount", applicationRepository.countByStatus(ApplicationStatus.INTERVIEW),
                "offerCount", applicationRepository.countByStatus(ApplicationStatus.OFFER),
                "rejectedCount", applicationRepository.countByStatus(ApplicationStatus.REJECTED));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> userStats(User user) {
        List<Application> apps = myApplications(user);
        long interviews = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.INTERVIEW).count();
        long offers = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.OFFER).count();
        long rejections = apps.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();

        return Map.of(
                "totalApplications", (long) apps.size(),
                "interviewCount", interviews,
                "offerCount", offers,
                "rejectedCount", rejections);
    }

    private void validateTransition(ApplicationStatus current, ApplicationStatus target) {
        if (current == target) {
            return;
        }

        boolean allowed = switch (current) {
            case APPLIED ->
                target == ApplicationStatus.INTERVIEW;
            case INTERVIEW ->
                target == ApplicationStatus.OFFER || target == ApplicationStatus.REJECTED;
            case OFFER, REJECTED ->
                false;
        };

        if (!allowed) {
            throw new IllegalArgumentException("Invalid status transition from " + current + " to " + target);
        }
    }
}
