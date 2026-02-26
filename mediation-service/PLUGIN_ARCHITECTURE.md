# Pluggable Architecture - Like Legacy jBilling

## Overview
This implementation provides a pluggable architecture similar to legacy jBilling, allowing custom readers and processors to be added without modifying core code.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│              MediationService                               │
│                                                             │
│  processCDRFile(configId, file)                            │
│         │                                                   │
│         ├─> Load MediationConfiguration                    │
│         │   (readerPlugin, processorPlugin)                │
│         │                                                   │
│         ├─> MediationPluginRegistry.getReader()            │
│         │   └─> Returns IMediationReader instance          │
│         │                                                   │
│         ├─> MediationPluginRegistry.getProcessor()         │
│         │   └─> Returns IMediationProcessor instance       │
│         │                                                   │
│         ├─> reader.open(inputStream)                       │
│         ├─> processor.initialize(config)                   │
│         │                                                   │
│         └─> WHILE reader.hasNext():                        │
│             ├─> data = reader.next()                       │
│             ├─> Create MediationRecord                     │
│             └─> processor.process(record, data, config)    │
└─────────────────────────────────────────────────────────────┘
```

## Plugin Interfaces

### IMediationReader
```java
public interface IMediationReader {
    void open(InputStream inputStream) throws Exception;
    boolean hasNext();
    String[] next() throws Exception;
    List<String> getHeaders();
    void close() throws Exception;
    String getName();
}
```

### IMediationProcessor
```java
public interface IMediationProcessor {
    void initialize(MediationConfiguration config) throws Exception;
    boolean process(MediationRecord record, String[] data, 
                   MediationConfiguration config) throws Exception;
    String getName();
}
```

## Built-in Plugins

### Readers

**1. CsvMediationReader** (`csvReader`)
- Reads CSV files using OpenCSV
- Extracts headers from first line
- Returns each row as String array

**2. JsonMediationReader** (`jsonReader`)
- Reads JSON Lines format (one JSON object per line)
- Extracts field names from first object
- Returns values as String array

### Processors

**1. DefaultMediationProcessor** (`defaultProcessor`)
- Stores raw CDR records only
- No additional processing
- Use for simple storage

**2. TelecomMediationProcessor** (`telecomProcessor`)
- Parses telecom CDR format
- Expected fields: id, phone_number, duration, call_date, destination
- Validates data format
- Future: Apply rating, create orders

## Configuration

### Database Schema
```sql
ALTER TABLE mediation_cfg 
ADD COLUMN reader_plugin VARCHAR(50) DEFAULT 'csvReader',
ADD COLUMN processor_plugin VARCHAR(50) DEFAULT 'defaultProcessor';
```

### Example Configuration
```java
MediationConfiguration config = new MediationConfiguration();
config.setName("Telecom CDR Processing");
config.setReaderPlugin("csvReader");
config.setProcessorPlugin("telecomProcessor");
```

## Creating Custom Plugins

### Custom Reader Example
```java
@Component("xmlReader")
@Slf4j
public class XmlMediationReader implements IMediationReader {
    
    private XMLStreamReader xmlReader;
    private List<String> headers;
    
    @Override
    public void open(InputStream inputStream) throws Exception {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        xmlReader = factory.createXMLStreamReader(inputStream);
        // Parse XML structure
    }
    
    @Override
    public boolean hasNext() {
        // Check for next XML element
    }
    
    @Override
    public String[] next() throws Exception {
        // Parse XML element to String array
    }
    
    @Override
    public String getName() {
        return "XML Reader";
    }
}
```

### Custom Processor Example
```java
@Component("customRatingProcessor")
@Slf4j
public class CustomRatingProcessor implements IMediationProcessor {
    
    @Autowired
    private RatingService ratingService;
    
    @Autowired
    private OrderService orderService;
    
    @Override
    public void initialize(MediationConfiguration config) throws Exception {
        // Load rating tables, customer data, etc.
    }
    
    @Override
    public boolean process(MediationRecord record, String[] data, 
                          MediationConfiguration config) throws Exception {
        // Parse CDR
        String customerId = data[1];
        int duration = Integer.parseInt(data[2]);
        
        // Apply rating
        BigDecimal amount = ratingService.calculateCharge(customerId, duration);
        
        // Create order
        orderService.createOrder(customerId, amount, record.getId());
        
        return true;
    }
    
    @Override
    public String getName() {
        return "Custom Rating Processor";
    }
}
```

## Usage Examples

### Example 1: CSV with Default Processing
```java
MediationConfiguration config = new MediationConfiguration();
config.setReaderPlugin("csvReader");
config.setProcessorPlugin("defaultProcessor");
configRepository.save(config);

// Upload CSV file - will use CSV reader and default processor
POST /api/mediation/process/1
```

### Example 2: JSON with Telecom Processing
```java
MediationConfiguration config = new MediationConfiguration();
config.setReaderPlugin("jsonReader");
config.setProcessorPlugin("telecomProcessor");
configRepository.save(config);

// Upload JSON Lines file - will use JSON reader and telecom processor
POST /api/mediation/process/2
```

### Example 3: Custom Plugins
```java
MediationConfiguration config = new MediationConfiguration();
config.setReaderPlugin("xmlReader");
config.setProcessorPlugin("customRatingProcessor");
configRepository.save(config);

// Upload XML file - will use custom reader and processor
POST /api/mediation/process/3
```

## Comparison with Legacy jBilling

| Feature | Legacy jBilling | Current Implementation |
|---------|----------------|------------------------|
| **Plugin Interface** | IMediationReader, IMediationProcessor | Same interfaces |
| **Plugin Discovery** | Grails plugin system | Spring @Component |
| **Configuration** | pluggable_task_id | readerPlugin, processorPlugin |
| **Built-in Readers** | CSV, Separator, Fixed-width | CSV, JSON |
| **Built-in Processors** | Rules-based, Custom | Default, Telecom |
| **Registration** | Plugin descriptor | Spring ApplicationContext |
| **Hot Reload** | Yes (Grails) | No (requires restart) |

## Benefits

✅ **Extensible**: Add new readers/processors without modifying core code
✅ **Flexible**: Mix and match readers with processors
✅ **Testable**: Each plugin can be tested independently
✅ **Spring-native**: Uses Spring dependency injection
✅ **Type-safe**: Compile-time checking
✅ **Legacy-compatible**: Same concepts as jBilling

## Future Enhancements

1. **Dynamic Plugin Loading**: Load plugins from external JARs
2. **Plugin Marketplace**: Share plugins across installations
3. **Hot Reload**: Update plugins without restart
4. **Plugin Versioning**: Support multiple versions
5. **Plugin Configuration UI**: Configure plugins via web interface
6. **Plugin Metrics**: Track performance per plugin
7. **Plugin Validation**: Validate data before processing
8. **Plugin Chaining**: Chain multiple processors

## Migration from Legacy

To migrate from legacy jBilling:

1. **Identify Custom Plugins**: List all custom readers/processors
2. **Implement Interfaces**: Create Spring @Component classes
3. **Update Configuration**: Set readerPlugin and processorPlugin fields
4. **Test**: Verify processing with sample files
5. **Deploy**: Package plugins with application

## Testing

```java
@Test
public void testCsvReaderWithTelecomProcessor() {
    // Arrange
    MediationConfiguration config = new MediationConfiguration();
    config.setReaderPlugin("csvReader");
    config.setProcessorPlugin("telecomProcessor");
    
    IMediationReader reader = pluginRegistry.getReader("csvReader");
    IMediationProcessor processor = pluginRegistry.getProcessor("telecomProcessor");
    
    // Act
    reader.open(testFileInputStream);
    processor.initialize(config);
    
    while (reader.hasNext()) {
        String[] data = reader.next();
        boolean success = processor.process(record, data, config);
        assertTrue(success);
    }
    
    // Assert
    verify(recordRepository, times(expectedCount)).save(any());
}
```
