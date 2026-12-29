package net.youssfi.demospringbatch.config;

import jakarta.persistence.EntityManager;
import net.youssfi.demospringbatch.domain.AccountTransaction;
import net.youssfi.demospringbatch.domain.BankAccount;
import net.youssfi.demospringbatch.domain.CsvRow;
import net.youssfi.demospringbatch.enums.TransactionStatus;
import net.youssfi.demospringbatch.enums.TransactionType;
import net.youssfi.demospringbatch.repository.AccountRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;

@Configuration
public class BatchConfig {

    private final AccountRepository accountRepository;
    private final EntityManager entityManager;

    public BatchConfig(AccountRepository accountRepository, EntityManager entityManager) {
        this.accountRepository = accountRepository;
        this.entityManager = entityManager;
    }

    @Bean
    public FlatFileItemReader<CsvRow> transactionFlatFileItemReader() {
        return new FlatFileItemReaderBuilder<CsvRow>()
                .name("csvReader")
                .resource(new ClassPathResource("transactions.csv"))
                .linesToSkip(1)
                .skippedLinesCallback(header -> {
                    if (!CsvRow.HEADER.equals(header.trim())) {
                        throw new IllegalArgumentException("CSV Header Incorrect");
                    }
                })
                .delimited()
                .names(CsvRow.HEADER.split(","))
                .fieldSetMapper(fields -> CsvRow.builder()
                        .id(fields.readString("id").trim())
                        .accountId(fields.readString("accountId").trim())
                        .amount(fields.readBigDecimal("amount"))
                        .currency(fields.readString("currency").trim())
                        .status(TransactionStatus.valueOf(fields.readString("status").trim()))
                        .type(TransactionType.valueOf(fields.readString("type").trim()))
                        .date(LocalDate.parse(fields.readString("date").trim()))
                        .build())
                .build();
    }

    @Bean
    public ItemProcessor<CsvRow, AccountTransaction> transactionItemProcessor() {
        return row -> {
            BankAccount bankAccount = accountRepository.findById(row.accountId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            String.format("Account %s not found", row.accountId())));
            if (row.id() == null || row.id().isBlank() || row.amount() == null || row.amount().signum() < 0) {
                throw new RuntimeException("Invalidate transaction");
            }
            return new AccountTransaction(row, bankAccount);
        };
    }

    @Bean
    public ItemWriter<AccountTransaction> transactionItemWriter() {
        return chunk -> {
            for (AccountTransaction tx : chunk) {
                entityManager.persist(tx);
                tx.getAccount().apply(tx);
            }
            entityManager.flush();
        };
    }

    @Bean
    public Step transactionLoaderStep(JobRepository jobRepository,
                                      PlatformTransactionManager transactionManager,
                                      FlatFileItemReader<CsvRow> transactionFlatFileItemReader,
                                      ItemProcessor<CsvRow, AccountTransaction> transactionItemProcessor,
                                      ItemWriter<AccountTransaction> transactionItemWriter) {
        return new StepBuilder("importStep", jobRepository)
                .<CsvRow, AccountTransaction>chunk(2)
                .transactionManager(transactionManager)
                .reader(transactionFlatFileItemReader)
                .processor(transactionItemProcessor)
                .writer(transactionItemWriter)
                .build();
    }

    @Bean
    public Job transactionsJob(JobRepository jobRepository, Step transactionLoaderStep) {
        return new JobBuilder("ebankJob", jobRepository)
                .start(transactionLoaderStep)
                .build();
    }
}
