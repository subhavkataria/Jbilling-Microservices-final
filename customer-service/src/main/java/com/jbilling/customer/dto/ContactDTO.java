package com.jbilling.customer.dto;

import lombok.Data;

@Data
public class ContactDTO {
    private Integer id;
    private String firstName;
    private String lastName;
    private String organizationName;
    private String address1;
    private String address2;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String countryCode;
    private String email;
    private String phoneNumber;
}
