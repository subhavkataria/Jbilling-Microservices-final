package com.jbilling.customer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer")
@Data
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "user_id")
    private Integer userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    @Column(name = "partner_id")
    private Integer partnerId;
    
    @Column(name = "referral_fee_paid")
    private Integer referralFeePaid;
    
    @Column(name = "invoice_delivery_method_id", nullable = false)
    private Integer invoiceDeliveryMethodId = 1;
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "auto_payment_type")
    private Integer autoPaymentType;
    
    @Column(name = "due_date_unit_id")
    private Integer dueDateUnitId;
    
    @Column(name = "due_date_value")
    private Integer dueDateValue;
    
    @Column(name = "df_fm")
    private Integer dfFm;
    
    @Column(name = "parent_id")
    private Integer parentId;
    
    @Column(name = "is_parent")
    private Integer isParent;
    
    @Column(name = "exclude_aging", nullable = false)
    private Integer excludeAging = 0;
    
    @Column(name = "invoice_child")
    private Integer invoiceChild;
    
    @Column(name = "current_order_id")
    private Integer currentOrderId;
    
    @Column(name = "optlock", nullable = false)
    private Integer optlock = 0;
    
    @Column(name = "balance_type", nullable = false)
    private Integer balanceType = 1;
    
    @Column(name = "dynamic_balance", precision = 22, scale = 10)
    private BigDecimal dynamicBalance;
    
    @Column(name = "credit_limit", precision = 22, scale = 10)
    private BigDecimal creditLimit;
    
    @Column(name = "auto_recharge", precision = 22, scale = 10)
    private BigDecimal autoRecharge;
    
    @Column(name = "use_parent_pricing", nullable = false)
    private Boolean useParentPricing = false;
    
    @Transient
    private String username;
    
    @Transient
    private String referenceNo;
    
    @Transient
    private LocalDate nextInvoiceDate;
    
    @Transient
    private LocalDateTime createdDate;
}
