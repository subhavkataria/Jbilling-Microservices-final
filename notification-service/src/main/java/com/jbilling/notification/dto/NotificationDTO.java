package com.jbilling.notification.dto;

import lombok.Data;
import java.util.Map;

@Data
public class NotificationDTO {
    private Integer typeId;
    private String typeName;
    private Integer entityId;
    private Integer languageId;
    private String recipient;
    private String subject;
    private String body;
    private Map<String, Object> parameters;
    private String mediumType; // EMAIL, SMS
}
