package com.jbilling.customer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CustomerSearchCriteria {
    // Basic Search - matching legacy jBilling filters exactly
    private Integer id;
    
    // Contact filters - matching legacy FilterFactory CUSTOMER filters
    private String firstName;        // contact.firstName
    private String lastName;         // contact.lastName
    private String organizationName; // contact.organizationName
    private String postalCode;       // contact.postalCode
    private String phoneNumber;      // contact.phoneNumber
    private String email;            // contact.email
    
    // User filters - matching legacy FilterFactory CUSTOMER filters
    private String userName;         // userName (login name)
    private Integer userStatus;      // userStatus
    private Integer languageId;      // language.id
    private Integer currencyId;      // currency.id
    private Integer deleted;         // deleted (0=active, 1=deleted)
    
    // Customer hierarchy filters - matching legacy FilterFactory
    private Integer parentId;        // customer.parent (IS_NOT_NULL for child filter)
    private Integer isParent;        // customer.isParent (1=true, 0=false)
    private Integer partnerId;       // customer.partner.id
    
    // Date filters - matching legacy FilterFactory
    private LocalDate createDatetimeFrom;  // createDatetime DATE_BETWEEN
    private LocalDate createDatetimeTo;
    private LocalDate nextInvoiceDateFrom; // customer.nextInvoiceDate DATE_BETWEEN
    private LocalDate nextInvoiceDateTo;
    
    // Company filter - matching legacy FilterFactory
    private String company;          // u.company.description
    
    // Advanced filters - matching legacy FilterFactory
    private String contactFields;    // contact.fields (CCF)
    private String accountTypeFields; // accountTypeFields (ATF)
    private String userCodeIdentifier; // userCodes.userCode.identifier
    private Boolean hasOrders;       // orders IS_NOT_EMPTY
    private Boolean hasInvoices;     // invoices IS_NOT_EMPTY
    private Boolean hasPayments;     // payments IS_NOT_EMPTY
    
    // Financial filters
    private BigDecimal creditLimitFrom;
    private BigDecimal creditLimitTo;
    private BigDecimal balanceFrom;
    private BigDecimal balanceTo;
}