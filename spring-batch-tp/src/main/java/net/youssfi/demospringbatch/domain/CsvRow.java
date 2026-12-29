package net.youssfi.demospringbatch.domain;

import lombok.Builder;
import net.youssfi.demospringbatch.enums.TransactionStatus;
import net.youssfi.demospringbatch.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record CsvRow(
        String id,
        String accountId,
        LocalDate date,
        BigDecimal amount,
        String currency,
        TransactionType type,
        TransactionStatus status
) {
    public static final String HEADER = "id,accountId,date,amount,currency,type,status";
}
