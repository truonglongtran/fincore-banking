package com.fincore.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferRequest {

    @NotBlank(message = "Tai khoan nguon khong duoc de trong")
    @Pattern(regexp = "^[0-9]{6,20}$", message = "So tai khoan nguon phai gom 6-20 chu so")
    private String fromAccount;

    @NotBlank(message = "Tai khoan dich khong duoc de trong")
    @Pattern(regexp = "^[0-9]{6,20}$", message = "So tai khoan dich phai gom 6-20 chu so")
    private String toAccount;

    @NotNull(message = "So tien chuyen khong duoc de trong")
    @DecimalMin(value = "10000.00", message = "So tien chuyen toi thieu la 10,000 VND")
    @DecimalMax(value = "500000000.00", message = "So tien chuyen toi da 500,000,000 VND/lan")
    private BigDecimal amount;

    @Size(max = 255, message = "Noi dung chuyen khoan toi da 255 ky tu")
    private String description;
}