# Error Handling & Mediation Record Lines - Like Legacy jBilling

## Overview
This implementation adds detailed error tracking and mediation record lines to match legacy jBilling functionality.

## Features Added

### 1. Detailed Error Tracking

**MediationRecord** - Enhanced with error fields:
- `error_code` - Standardized error code (e.g., ERR_INVALID_DATA)
- `error_message` - Detailed error description
- `status_id` - Record status (1=Processed, 2=Error, 3=Duplicate, 4=Skipped)

**MediationErrorRecord** - Separate error tracking table:
- Links to mediation_record and mediation_process
- Stores error code, message, timestamp
- Preserves raw record data for debugging
- Enables error analysis and reporting

### 2. Mediation Record Lines

**MediationRecordLine** - Tracks processing results:
- Links to mediation_record
- Links to order_line (future integration)
- Stores event description
- Tracks amount and quantity
- Enables billing integration

### 3. Error Codes

Standardized error codes like legacy jBilling:
- `ERR_FILE_FORMAT` - Invalid file format
- `ERR_INVALID_HEADER` - Header validation failed
- `ERR_PARSE_FAILED` - Parsing error
- `ERR_MISSING_FIELD` - Required field missing
- `ERR_CUSTOMER_NOT_FOUND` - Customer lookup failed
- `ERR_INVALID_DATA` - Data validation failed
- `ERR_RATING_FAILED` - Rating calculation error
- `ERR_ORDER_CREATION` - Order creation failed
- `ERR_DUPLICATE_RECORD` - Duplicate CDR detected
- `ERR_DATABASE` - Database error
- `ERR_UNKNOWN` - Unexpected error

### 4. Processing Result

**MediationProcessingResult** - Return value from processors:
- `success` - Boolean flag
- `errorCode` - Error code if failed
- `errorMessage` - Error description
- `recordLineId` - Created record line ID
- `amount` - Calculated amount

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│              MediationService.processCDRFile()              │
│                                                             │
│  FOR EACH CDR:                                              │
│    ├─> Create MediationRecord                              │
│    │                                                        │
│    ├─> processor.process(record, data, config)             │
│    │   └─> Returns MediationProcessingResult               │
│    │                                                        │
│    ├─> IF SUCCESS:                                         │
│    │   ├─> record.statusId = STATUS_PROCESSED              │
│    │   └─> MediationRecordLine created (by processor)      │
│    │                                                        │
│    └─> IF ERROR:                                           │
│        ├─> record.statusId = STATUS_ERROR                  │
│        ├─> record.errorCode = result.errorCode             │
│        ├─> record.errorMessage = result.errorMessage       │
│        └─> Create MediationErrorRecord                     │
│            ├─> errorCode, errorMessage                     │
│            ├─> errorTimestamp                              │
│            └─> recordData (raw CSV)                        │
└─────────────────────────────────────────────────────────────┘
```

## Database Schema

### mediation_record (Enhanced)
```sql
id                    SERIAL PRIMARY KEY
id_key                VARCHAR(255)
start_datetime        TIMESTAMP
mediation_process_id  INTEGER
status_id             INTEGER          -- 1=Processed, 2=Error, 3=Duplicate, 4=Skipped
error_code            VARCHAR(50)      -- NEW
error_message         VARCHAR(500)     -- NEW
optlock               INTEGER
```

### mediation_record_line (NEW)
```sql
id                    SERIAL PRIMARY KEY
mediation_record_id   INTEGER NOT NULL
order_line_id         INTEGER          -- Link to billing system
event_description     VARCHAR(500)
amount                DECIMAL(19,4)
quantity              DECIMAL(19,4)
optlock               INTEGER
```

### mediation_error_record (NEW)
```sql
id                    SERIAL PRIMARY KEY
mediation_record_id   INTEGER
mediation_process_id  INTEGER NOT NULL
error_code            VARCHAR(50) NOT NULL
error_message         VARCHAR(1000)
error_timestamp       TIMESTAMP NOT NULL
record_data           VARCHAR(2000)    -- Raw CSV data
optlock               INTEGER
```

## Usage Examples

### Example 1: Successful Processing
```java
@Component("telecomProcessor")
public class TelecomMediationProcessor implements IMediationProcessor {
    
    public MediationProcessingResult process(MediationRecord record, 
                                            String[] data, 
                                            MediationConfiguration config) {
        try {
            // Parse and validate
            int duration = Integer.parseInt(data[2]);
            BigDecimal amount = calculateCharge(duration);
            
            // Create record line
            MediationRecordLine line = new MediationRecordLine();
            line.setMediationRecordId(record.getId());
            line.setAmount(amount);
            line.setQuantity(BigDecimal.valueOf(duration));
            recordLineRepository.save(line);
            
            // Return success
            return MediationProcessingResult.success(line.getId(), amount);
            
        } catch (NumberFormatException e) {
            return MediationProcessingResult.error(
                MediationErrorCode.ERR_INVALID_DATA,
                "Invalid duration: " + e.getMessage()
            );
        }
    }
}
```

Result:
- `mediation_record.status_id = 1` (Processed)
- `mediation_record_line` created with amount
- No error record

### Example 2: Error Handling
```java
public MediationProcessingResult process(...) {
    if (data.length < 5) {
        return MediationProcessingResult.error(
            MediationErrorCode.ERR_MISSING_FIELD,
            "Expected 5 fields, got " + data.length
        );
    }
    // ... processing
}
```

Result:
- `mediation_record.status_id = 2` (Error)
- `mediation_record.error_code = "ERR_MISSING_FIELD"`
- `mediation_record.error_message = "Expected 5 fields, got 3"`
- `mediation_error_record` created with full details

## Comparison with Legacy jBilling

| Feature | Legacy jBilling | Current Implementation |
|---------|----------------|------------------------|
| **Error Codes** | Standardized codes | ✅ Same codes |
| **Error Storage** | mediation_record + error table | ✅ Same structure |
| **Record Lines** | mediation_record_line | ✅ Implemented |
| **Status Tracking** | status_id (1,2,3,4) | ✅ Same values |
| **Error Details** | Stored in separate table | ✅ MediationErrorRecord |
| **Raw Data Preservation** | Yes | ✅ recordData field |
| **Billing Integration** | order_line_id link | ✅ Field exists |

## Error Reporting

### Get Errors for Process
```java
List<MediationErrorRecord> errors = 
    errorRecordRepository.findByMediationProcessId(processId);

for (MediationErrorRecord error : errors) {
    System.out.println("Error: " + error.getErrorCode());
    System.out.println("Message: " + error.getErrorMessage());
    System.out.println("Data: " + error.getRecordData());
}
```

### Get Error Statistics
```sql
SELECT 
    error_code,
    COUNT(*) as error_count,
    MIN(error_timestamp) as first_occurrence,
    MAX(error_timestamp) as last_occurrence
FROM mediation_error_record
WHERE mediation_process_id = ?
GROUP BY error_code
ORDER BY error_count DESC;
```

### Get Failed Records
```sql
SELECT 
    mr.id,
    mr.id_key,
    mr.error_code,
    mr.error_message,
    mer.record_data
FROM mediation_record mr
LEFT JOIN mediation_error_record mer ON mer.mediation_record_id = mr.id
WHERE mr.mediation_process_id = ?
  AND mr.status_id = 2
ORDER BY mr.id;
```

## Benefits

✅ **Like-to-Like with Legacy**: Same error handling as jBilling
✅ **Detailed Tracking**: Every error captured with context
✅ **Debugging**: Raw data preserved for analysis
✅ **Reporting**: Error statistics and trends
✅ **Billing Integration**: Record lines ready for order creation
✅ **Audit Trail**: Complete processing history

## Testing

```java
@Test
public void testErrorHandling() {
    // Invalid data
    String[] data = {"123", "invalid", "not-a-number", "2024-01-01", "dest"};
    
    MediationRecord record = new MediationRecord();
    record.setId(1);
    
    MediationProcessingResult result = processor.process(record, data, config);
    
    assertFalse(result.isSuccess());
    assertEquals(MediationErrorCode.ERR_INVALID_DATA, result.getErrorCode());
    assertNotNull(result.getErrorMessage());
}

@Test
public void testSuccessfulProcessing() {
    String[] data = {"123", "555-1234", "300", "2024-01-01 10:00:00", "555-5678"};
    
    MediationRecord record = new MediationRecord();
    record.setId(1);
    
    MediationProcessingResult result = processor.process(record, data, config);
    
    assertTrue(result.isSuccess());
    assertNotNull(result.getRecordLineId());
    assertNotNull(result.getAmount());
}
```

## Migration from Legacy

1. **Database**: Run V3__add_error_handling.sql
2. **Code**: Processors return MediationProcessingResult
3. **Testing**: Verify error codes match legacy
4. **Reporting**: Update error reports to use new tables

## Future Enhancements

- Error notification (email/SMS on threshold)
- Automatic retry for transient errors
- Error pattern detection
- Machine learning for error prediction
- Error resolution workflow
