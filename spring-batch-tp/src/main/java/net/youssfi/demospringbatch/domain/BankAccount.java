package net.youssfi.demospringbatch.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.youssfi.demospringbatch.enums.AccountType;
import net.youssfi.demospringbatch.enums.TransactionStatus;
import net.youssfi.demospringbatch.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount {
    @Id
    private String id;
    private BigDecimal balance;
    private Instant createdAt;
    private String customerId;
    @Enumerated(EnumType.STRING)
    private AccountType type;
    private String currency;

    public void apply(AccountTransaction tx) {
        if (tx.getStatus() == TransactionStatus.EXECUTED) {
            balance = tx.getType() == TransactionType.CREDIT
                    ? balance.add(tx.getAmount())
                    : balance.subtract(tx.getAmount());
        }
    }
}
