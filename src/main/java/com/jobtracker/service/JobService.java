package com.jobtracker.service;

import com.jobtracker.entity.Job;
import com.jobtracker.entity.User;
import com.jobtracker.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional
    public Job createJob(Job job, User admin) {
        job.setId(null);
        job.setCreatedBy(admin);
        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long id, Job updated, User admin) {
        Job existing = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        existing.setCompany(updated.getCompany());
        existing.setRoleName(updated.getRoleName());
        existing.setDescription(updated.getDescription());
        existing.setLocation(updated.getLocation());
        existing.setCreatedBy(admin);
        return jobRepository.save(existing);
    }

    @Transactional
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new IllegalArgumentException("Job not found");
        }
        jobRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    @Transactional(readOnly = true)
    public Page<Job> listJobs(Pageable pageable) {
        return jobRepository.findAllByOrderByIdDesc(pageable);
    }
}
