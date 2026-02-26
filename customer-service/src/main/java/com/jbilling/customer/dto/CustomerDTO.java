package com.jbilling.customer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CustomerDTO {
    private Integer id;
    private Integer userId;
    private String username;
    private String company;
    private Integer statusId;
    private String status;
    private Boolean locked;
    private LocalDateTime createdDate;
    private String linkedUserCode;
    private Integer partnerId;
    private String referenceNo;
    private String notes;
    private Integer parentId;
    private Boolean isParent;
    private BigDecimal dynamicBalance;
    private BigDecimal creditLimit;
    private BigDecimal autoRecharge;
    private LocalDate nextInvoiceDate;
    private LocalDate lastOrderDate;
    private LocalDate lastInvoicedDate;
    private LocalDate lastPaymentDate;
    private String billingCycle;
    private LocalDate dueDate;
    private String latestInvoice;
    private BigDecimal totalOwed;
    private BigDecimal lifetimeRevenue;
    private Boolean useParentPricing;
    private ContactDTO contact;
}
