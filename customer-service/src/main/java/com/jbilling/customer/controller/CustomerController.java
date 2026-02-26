package com.jbilling.customer.controller;

import com.jbilling.customer.dto.CustomerDTO;
import com.jbilling.customer.dto.CustomerSearchCriteria;
import com.jbilling.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {
    
    private final CustomerService customerService;
    
    @PostMapping
    public ResponseEntity<CustomerDTO> createCustomer(@RequestBody CustomerDTO customerDTO) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createCustomer(customerDTO));
        } catch (Exception e) {
            log.error("Error creating customer: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomer(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(customerService.getCustomer(id));
        } catch (RuntimeException e) {
            log.error("Customer not found: {}", id, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error getting customer: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable Integer id, 
            @RequestBody CustomerDTO customerDTO) {
        try {
            return ResponseEntity.ok(customerService.updateCustomer(id, customerDTO));
        } catch (RuntimeException e) {
            log.error("Customer not found for update: {}", id, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error updating customer: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Integer id) {
        try {
            customerService.deleteCustomer(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Customer not found for deletion: {}", id, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error deleting customer: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping
    public ResponseEntity<Page<CustomerDTO>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String order) {
        try {
            Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
            return ResponseEntity.ok(customerService.getAllCustomers(pageable));
        } catch (Exception e) {
            log.error("Error getting all customers: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<CustomerDTO>> searchCustomersGet(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Integer parentId,
            @RequestParam(required = false) Integer partnerId,
            @RequestParam(required = false) String isParent,
            @RequestParam(required = false) String userStatus,
            @RequestParam(required = false) String deleted,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String organizationName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String postalCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String order) {
        try {
            CustomerSearchCriteria criteria = new CustomerSearchCriteria();
            criteria.setId(id);
            criteria.setUserName(userName);
            criteria.setParentId(parentId);
            criteria.setPartnerId(partnerId);
            criteria.setIsParent(parseInteger(isParent));
            criteria.setUserStatus(parseInteger(userStatus));
            criteria.setDeleted(parseInteger(deleted));
            criteria.setCompany(company);
            criteria.setFirstName(firstName);
            criteria.setLastName(lastName);
            criteria.setOrganizationName(organizationName);
            criteria.setEmail(email);
            criteria.setPhoneNumber(phoneNumber);
            criteria.setPostalCode(postalCode);
            
            Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
            return ResponseEntity.ok(customerService.searchCustomers(criteria, pageable));
        } catch (Exception e) {
            log.error("Error searching customers with GET: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/search")
    public ResponseEntity<Page<CustomerDTO>> searchCustomers(
            @RequestBody CustomerSearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String order) {
        try {
            Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
            return ResponseEntity.ok(customerService.searchCustomers(criteria, pageable));
        } catch (Exception e) {
            log.error("Error searching customers: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        if ("true".equalsIgnoreCase(value)) return 1;
        if ("false".equalsIgnoreCase(value)) return 0;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    @GetMapping("/{id}/subaccounts")
    public ResponseEntity<List<CustomerDTO>> getSubAccounts(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(customerService.getSubAccounts(id));
        } catch (Exception e) {
            log.error("Error getting sub accounts for customer: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/download/csv")
    public ResponseEntity<byte[]> downloadCustomersCSV(@RequestBody(required = false) CustomerSearchCriteria criteria) {
        try {
            String csv = customerService.generateCustomersCSV(criteria);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "customers.csv");
            return ResponseEntity.ok()
                .headers(headers)
                .body(csv.getBytes());
        } catch (Exception e) {
            log.error("Error generating customer CSV: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
