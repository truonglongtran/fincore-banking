package com.fincore.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AccountResponse {
    private String accountNumber;
    private String ownerName;
    private String accountType;
    private BigDecimal balance;
    private boolean locked;
}