package net.youssfi.demospringbatch.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.youssfi.demospringbatch.enums.TransactionStatus;
import net.youssfi.demospringbatch.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountTransaction {
    @Id
    private String id;
    private LocalDate date;
    private BigDecimal amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private TransactionType type;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    @ManyToOne
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private BankAccount account;

    public AccountTransaction(CsvRow row, BankAccount account) {
        this.id = row.id();
        this.date = row.date();
        this.amount = row.amount();
        this.currency = row.currency();
        this.type = row.type();
        this.status = row.status();
        this.account = account;
    }
}
