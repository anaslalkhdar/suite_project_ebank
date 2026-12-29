package net.youssfi.demospringbatch.controllers;

import net.youssfi.demospringbatch.domain.AccountTransaction;
import net.youssfi.demospringbatch.domain.BankAccount;
import net.youssfi.demospringbatch.repository.AccountRepository;
import net.youssfi.demospringbatch.repository.TransactionRepository;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
public class EbankController {
    private final JobOperator jobOperator;
    private final Job transactionsJob;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public EbankController(JobOperator jobOperator,
                           @Qualifier("transactionsJob") Job transactionsJob,
                           AccountRepository accountRepository,
                           TransactionRepository transactionRepository) {
        this.jobOperator = jobOperator;
        this.transactionsJob = transactionsJob;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/startJob")
    public Map<String, Object> startJob() throws Exception {
        var params = new JobParametersBuilder().addDate("date", new Date()).toJobParameters();
        JobExecution jobExecution = jobOperator.start(transactionsJob, params);
        if (!jobExecution.getStatus().equals(BatchStatus.COMPLETED)) {
            throw new RuntimeException("Job failure " + jobExecution.getExitStatus());
        }
        return Map.of("job", transactionsJob.getName(), "id", jobExecution.getId(), "status", jobExecution.getStatus());
    }

    @GetMapping("/accounts")
    public List<BankAccount> allAccounts() {
        return accountRepository.findAll();
    }

    @GetMapping("/transactions")
    public List<AccountTransaction> allTransactions() {
        return transactionRepository.findAll();
    }
}
