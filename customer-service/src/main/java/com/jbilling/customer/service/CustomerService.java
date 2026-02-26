package com.jbilling.customer.service;

import com.jbilling.customer.dto.ContactDTO;
import com.jbilling.customer.dto.CustomerDTO;
import com.jbilling.customer.dto.CustomerSearchCriteria;
import com.jbilling.customer.entity.Contact;
import com.jbilling.customer.entity.Customer;
import com.jbilling.customer.entity.User;
import com.jbilling.customer.repository.ContactRepository;
import com.jbilling.customer.repository.CustomerRepository;
import com.jbilling.customer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final ContactRepository contactRepository;
    
    @Transactional
    public CustomerDTO createCustomer(CustomerDTO dto) {
        User user = new User();
        user.setUserName(dto.getUsername());
        user.setCreateDatetime(LocalDateTime.now());
        user.setDeleted(0);
        user.setEntityId(1); // Default entity
        user.setLanguageId(1); // Default language
        user.setStatusId(1); // Active status
        user.setCurrencyId(1); // Default currency
        user = userRepository.save(user);
        
        Customer customer = new Customer();
        customer.setUserId(user.getId());
        customer.setPartnerId(dto.getPartnerId());
        customer.setNotes(dto.getNotes());
        customer.setParentId(dto.getParentId());
        customer.setIsParent(dto.getIsParent() != null && dto.getIsParent() ? 1 : 0);
        customer.setDynamicBalance(dto.getDynamicBalance());
        customer.setCreditLimit(dto.getCreditLimit());
        customer.setAutoRecharge(dto.getAutoRecharge());
        customer.setUseParentPricing(dto.getUseParentPricing() != null ? dto.getUseParentPricing() : false);
        customer.setInvoiceDeliveryMethodId(1); // Default delivery method
        customer.setBalanceType(1); // Default balance type
        customer.setExcludeAging(0);
        customer.setOptlock(0);
        customer = customerRepository.save(customer);
        
        if (dto.getContact() != null) {
            Contact contact = mapToContactEntity(dto.getContact(), user.getId());
            contactRepository.save(contact);
        }
        
        return mapToDTO(customer, user);
    }
    
    @Transactional(readOnly = true)
    public CustomerDTO getCustomer(Integer id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        User user = userRepository.findById(customer.getUserId())
            .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDTO(customer, user);
    }
    
    @Transactional
    public CustomerDTO updateCustomer(Integer id, CustomerDTO dto) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        customer.setNotes(dto.getNotes());
        customer.setDynamicBalance(dto.getDynamicBalance());
        customer.setCreditLimit(dto.getCreditLimit());
        customer.setAutoRecharge(dto.getAutoRecharge());
        customer = customerRepository.save(customer);
        
        User user = userRepository.findById(customer.getUserId()).orElseThrow();
        return mapToDTO(customer, user);
    }
    
    @Transactional
    public void deleteCustomer(Integer id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        User user = userRepository.findById(customer.getUserId()).orElseThrow();
        user.setDeleted(1);
        userRepository.save(user);
    }
    
    @Transactional(readOnly = true)
    public Page<CustomerDTO> getAllCustomers(Pageable pageable) {
        // Use searchCustomers with null criteria instead of findAll to avoid AOP issues
        return searchCustomers(null, pageable);
    }
    
    @Transactional(readOnly = true)
    public Page<CustomerDTO> searchCustomers(CustomerSearchCriteria criteria, Pageable pageable) {
        Page<Customer> customers = customerRepository.findByCriteria(criteria, pageable);
        List<CustomerDTO> dtos = customers.getContent().stream()
            .map(c -> {
                try {
                    User u = userRepository.findById(c.getUserId()).orElse(null);
                    if (u == null) {
                        log.warn("User not found for customer ID: {}, userId: {}", c.getId(), c.getUserId());
                        return null;
                    }
                    return mapToDTO(c, u);
                } catch (Exception e) {
                    log.error("Error mapping customer ID: {}", c.getId(), e);
                    return null;
                }
            })
            .filter(dto -> dto != null)
            .collect(Collectors.toList());
        
        return new PageImpl<>(dtos, pageable, customers.getTotalElements());
    }
    
    @Transactional(readOnly = true)
    public List<CustomerDTO> getSubAccounts(Integer parentId) {
        return customerRepository.findByParentId(parentId).stream()
            .map(c -> {
                User u = userRepository.findById(c.getUserId()).orElseThrow();
                return mapToDTO(c, u);
            })
            .collect(Collectors.toList());
    }
    
    private CustomerDTO mapToDTO(Customer customer, User user) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setUserId(customer.getUserId());
        dto.setUsername(user.getUserName());
        dto.setCompany("Prancing Pony"); // TODO: Get from entity
        dto.setStatusId(user.getStatusId());
        dto.setStatus(getStatusName(user.getStatusId()));
        dto.setLocked(user.getFailedAttempts() >= 3);
        dto.setCreatedDate(user.getCreateDatetime());
        dto.setLinkedUserCode(""); // TODO: Implement
        dto.setPartnerId(customer.getPartnerId());
        dto.setReferenceNo(customer.getReferenceNo());
        dto.setNotes(customer.getNotes());
        dto.setParentId(customer.getParentId());
        dto.setIsParent(customer.getIsParent() != null && customer.getIsParent() == 1);
        dto.setDynamicBalance(customer.getDynamicBalance());
        dto.setCreditLimit(customer.getCreditLimit());
        dto.setAutoRecharge(customer.getAutoRecharge());
        dto.setNextInvoiceDate(customer.getNextInvoiceDate());
        dto.setLastOrderDate(null); // TODO: Query from order service
        dto.setLastInvoicedDate(null); // TODO: Query from billing service
        dto.setLastPaymentDate(null); // TODO: Query from payment service
        dto.setBillingCycle("1 Monthly"); // TODO: Get from customer config
        dto.setDueDate(null); // TODO: Calculate
        dto.setLatestInvoice(""); // TODO: Get from billing service
        dto.setTotalOwed(customer.getDynamicBalance());
        dto.setLifetimeRevenue(BigDecimal.ZERO); // TODO: Calculate
        dto.setUseParentPricing(customer.getUseParentPricing());
        
        contactRepository.findByUserId(user.getId()).ifPresent(contact -> {
            dto.setContact(mapToContactDTO(contact));
        });
        
        return dto;
    }
    
    private String getStatusName(Integer statusId) {
        if (statusId == null) return "Unknown";
        return switch (statusId) {
            case 1 -> "Active";
            case 2 -> "Overdue";
            case 3 -> "Overdue 2";
            case 4 -> "Overdue 3";
            case 5 -> "Suspended";
            case 6 -> "Suspended 2";
            case 7 -> "Suspended 3";
            case 8 -> "Deleted";
            default -> "Unknown";
        };
    }
    
    private Contact mapToContactEntity(ContactDTO dto, Integer userId) {
        Contact contact = new Contact();
        contact.setUserId(userId);
        contact.setFirstName(dto.getFirstName());
        contact.setLastName(dto.getLastName());
        contact.setOrganizationName(dto.getOrganizationName());
        contact.setAddress1(dto.getAddress1());
        contact.setAddress2(dto.getAddress2());
        contact.setCity(dto.getCity());
        contact.setStateProvince(dto.getStateProvince());
        contact.setPostalCode(dto.getPostalCode());
        contact.setCountryCode(dto.getCountryCode());
        contact.setEmail(dto.getEmail());
        contact.setPhoneNumber(dto.getPhoneNumber());
        contact.setCreateDatetime(LocalDateTime.now());
        contact.setDeleted(0);
        contact.setOptlock(0);
        return contact;
    }
    
    private ContactDTO mapToContactDTO(Contact contact) {
        ContactDTO dto = new ContactDTO();
        dto.setId(contact.getId());
        dto.setFirstName(contact.getFirstName());
        dto.setLastName(contact.getLastName());
        dto.setOrganizationName(contact.getOrganizationName());
        dto.setAddress1(contact.getAddress1());
        dto.setAddress2(contact.getAddress2());
        dto.setCity(contact.getCity());
        dto.setStateProvince(contact.getStateProvince());
        dto.setPostalCode(contact.getPostalCode());
        dto.setCountryCode(contact.getCountryCode());
        dto.setEmail(contact.getEmail());
        dto.setPhoneNumber(contact.getPhoneNumber());
        return dto;
    }

    public String generateCustomersCSV(CustomerSearchCriteria criteria) {
        List<Customer> customers;
        if (criteria != null && hasAnyCriteria(criteria)) {
            customers = customerRepository.findByCriteria(criteria, Pageable.unpaged()).getContent();
        } else {
            customers = customerRepository.findAll();
        }

        StringBuilder csv = new StringBuilder();
        // CSV Header matching legacy jBilling
        csv.append("User ID,Login Name,Organization,First Name,Last Name,Email,Phone,Status,Balance,Credit Limit,Is Parent,Parent ID\n");

        for (Customer customer : customers) {
            User user = userRepository.findById(customer.getUserId()).orElse(null);
            if (user == null) continue;

            Contact contact = contactRepository.findByUserId(user.getId()).orElse(null);

            csv.append(escapeCSV(String.valueOf(customer.getUserId()))).append(",");
            csv.append(escapeCSV(user.getUserName())).append(",");
            csv.append(escapeCSV(contact != null ? contact.getOrganizationName() : "")).append(",");
            csv.append(escapeCSV(contact != null ? contact.getFirstName() : "")).append(",");
            csv.append(escapeCSV(contact != null ? contact.getLastName() : "")).append(",");
            csv.append(escapeCSV(contact != null ? contact.getEmail() : "")).append(",");
            csv.append(escapeCSV(contact != null ? contact.getPhoneNumber() : "")).append(",");
            csv.append(user.getDeleted() == 0 ? "Active" : "Deleted").append(",");
            csv.append(customer.getDynamicBalance() != null ? customer.getDynamicBalance() : "0").append(",");
            csv.append(customer.getCreditLimit() != null ? customer.getCreditLimit() : "0").append(",");
            csv.append(customer.getIsParent() != null && customer.getIsParent() == 1 ? "Yes" : "No").append(",");
            csv.append(customer.getParentId() != null ? customer.getParentId() : "").append("\n");
        }

        return csv.toString();
    }

    private boolean hasAnyCriteria(CustomerSearchCriteria criteria) {
        return criteria.getId() != null || criteria.getUserName() != null ||
               criteria.getParentId() != null || criteria.getPartnerId() != null ||
               criteria.getIsParent() != null;
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
