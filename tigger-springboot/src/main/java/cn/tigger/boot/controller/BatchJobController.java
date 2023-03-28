package cn.tigger.boot.controller;

import cn.tigger.boot.core.spring_batch.constant.JobConstants;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * job控制器
 *
 * @author hu
 * 2023/2/22 23:39
 **/
@Slf4j
@RestController
@RequestMapping("/job")
@AllArgsConstructor
public class BatchJobController {

    private final Map<String, Job> jobMap;
    private final JobLauncher jobLauncher;

    @GetMapping
    public ResponseEntity<String> doJob(@RequestParam("jobName") String jobName) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        Job job = jobMap.get(jobName);
        if (job == null) {
            log.warn("job 不存在, name: {}", jobName);
            return ResponseEntity.ok("ok");
        }

        JobParameters jobParameters = new JobParametersBuilder()
                .addString(JobConstants.START_ID, "2023-03-15")
                .addString(JobConstants.END_ID, "2023-03-16")
                .toJobParameters();
        jobLauncher.run(job, jobParameters);
        return ResponseEntity.ok("ok");
    }


}
