package net.youssfi.demospringbatch.config;

import net.youssfi.demospringbatch.enums.TransactionStatus;
import net.youssfi.demospringbatch.enums.TransactionType;
import net.youssfi.demospringbatch.repository.AccountRepository;
import net.youssfi.demospringbatch.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class WorkflowConfig {

    private static final Logger log = LoggerFactory.getLogger(WorkflowConfig.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public WorkflowConfig(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Bean
    public Step startLogStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return taskletStep("startLogStep", jobRepository, transactionManager, () ->
                log.info("****** DEBUT DU TRAITEMENT PAR LOT ******"));
    }

    @Bean
    public Step endLogStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return taskletStep("endLogStep", jobRepository, transactionManager, () -> {
            accountRepository.findAll().forEach(account ->
                    log.info("Compte {} solde={}", account.getId(), account.getBalance()));
            log.info("****** FIN DU TRAITEMENT PAR LOT ******");
        });
    }

    @Bean
    public Step debitStatsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return taskletStep("debitStatsStep", jobRepository, transactionManager, () ->
                log.info("Statistiques DEBIT : {} transactions",
                        transactionRepository.countByType(TransactionType.DEBIT)));
    }

    @Bean
    public Step creditStatsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return taskletStep("creditStatsStep", jobRepository, transactionManager, () ->
                log.info("Statistiques CREDIT : {} transactions",
                        transactionRepository.countByType(TransactionType.CREDIT)));
    }

    @Bean
    public Step canceledStatsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return taskletStep("canceledStatsStep", jobRepository, transactionManager, () ->
                log.info("Transactions CANCELED : {}",
                        transactionRepository.countByStatus(TransactionStatus.CANCELED)));
    }

    @Bean
    public Step step1(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step1", jobRepository, transactionManager);
    }

    @Bean
    public Step step2(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step2", jobRepository, transactionManager);
    }

    @Bean
    public Step step3(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step3", jobRepository, transactionManager);
    }

    @Bean
    public Step step4(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step4", jobRepository, transactionManager);
    }

    @Bean
    public Step step5(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step5", jobRepository, transactionManager);
    }

    @Bean
    public Step step6(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step6", jobRepository, transactionManager);
    }

    @Bean
    public Step step7(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return demoStep("step7", jobRepository, transactionManager);
    }

    @Bean
    public Job sequentialJob(JobRepository jobRepository,
                             Step step1, Step step2, Step step3, Step step4, Step step5) {
        return new JobBuilder("sequentialJob", jobRepository)
                .start(step1)
                .next(step2)
                .next(step3)
                .next(step4)
                .next(step5)
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(3);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("batch-thread-");
        executor.initialize();
        return executor;
    }

    @Bean
    public Flow flow1(Step step1) {
        return new FlowBuilder<Flow>("flow1").start(step1).build();
    }

    @Bean
    public Flow flow2(Step step2) {
        return new FlowBuilder<Flow>("flow2").start(step2).build();
    }

    @Bean
    public Flow flow3(Step step3) {
        return new FlowBuilder<Flow>("flow3").start(step3).build();
    }

    @Bean
    public Flow parallelFlow(Flow flow1, Flow flow2, Flow flow3, TaskExecutor taskExecutor) {
        return new FlowBuilder<Flow>("parallelFlow")
                .split(taskExecutor)
                .add(flow1, flow2, flow3)
                .build();
    }

    @Bean
    public Job parallelJob(JobRepository jobRepository, Flow parallelFlow) {
        return new JobBuilder("parallelJob", jobRepository)
                .start(parallelFlow)
                .end()
                .build();
    }

    /**
     * Job métier : logs de début → import CSV (chunk) → stats débit/crédit/annulation en parallèle → logs de fin.
     */
    @Bean
    public Job complexJob(JobRepository jobRepository,
                          Step startLogStep,
                          Step transactionLoaderStep,
                          Step debitStatsStep,
                          Step creditStatsStep,
                          Step canceledStatsStep,
                          Step endLogStep,
                          TaskExecutor taskExecutor) {
        Flow debitFlow = new FlowBuilder<Flow>("debitFlow").start(debitStatsStep).build();
        Flow creditFlow = new FlowBuilder<Flow>("creditFlow").start(creditStatsStep).build();
        Flow canceledFlow = new FlowBuilder<Flow>("canceledFlow").start(canceledStatsStep).build();
        Flow statsFlow = new FlowBuilder<Flow>("statsFlow")
                .split(taskExecutor)
                .add(debitFlow, creditFlow, canceledFlow)
                .build();

        return new JobBuilder("bankJob", jobRepository)
                .flow(startLogStep)
                .next(transactionLoaderStep)
                .next(statsFlow)
                .next(endLogStep)
                .end()
                .build();
    }

    private Step demoStep(String name, JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return taskletStep(name, jobRepository, transactionManager, () -> {
            log.info("****** {} Start *****", name.toUpperCase());
            log.info("..................");
            log.info("****** {} End *****", name.toUpperCase());
        });
    }

    private Step taskletStep(String name,
                             JobRepository jobRepository,
                             PlatformTransactionManager transactionManager,
                             Runnable action) {
        return new StepBuilder(name, jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    action.run();
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
