package com.jbilling.customer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "contact")
@Data
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "organization_name")
    private String organizationName;
    
    @Column(name = "street_addres1")
    private String address1;
    
    @Column(name = "street_addres2")
    private String address2;
    
    @Column(name = "city")
    private String city;
    
    @Column(name = "state_province")
    private String stateProvince;
    
    @Column(name = "postal_code")
    private String postalCode;
    
    @Column(name = "country_code")
    private String countryCode;
    
    @Column(name = "last_name")
    private String lastName;
    
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "person_initial")
    private String personInitial;
    
    @Column(name = "person_title")
    private String personTitle;
    
    @Column(name = "phone_country_code")
    private Integer phoneCountryCode;
    
    @Column(name = "phone_area_code")
    private Integer phoneAreaCode;
    
    @Column(name = "phone_phone_number")
    private String phoneNumber;
    
    @Column(name = "fax_country_code")
    private Integer faxCountryCode;
    
    @Column(name = "fax_area_code")
    private Integer faxAreaCode;
    
    @Column(name = "fax_phone_number")
    private String faxPhoneNumber;
    
    @Column(name = "email")
    private String email;
    
    @Column(name = "create_datetime", nullable = false)
    private LocalDateTime createDatetime;
    
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;
    
    @Column(name = "notification_include")
    private Integer notificationInclude = 1;
    
    @Column(name = "user_id")
    private Integer userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    @Column(name = "optlock", nullable = false)
    private Integer optlock = 0;
}
