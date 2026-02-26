package com.jbilling.mediation.plugin.reader;

import com.jbilling.mediation.plugin.IMediationReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Example: Fixed-width file reader
 * Format: Each field has fixed width (e.g., 10 chars for ID, 15 for phone, etc.)
 */
@Component("fixedWidthReader")
@Slf4j
public class FixedWidthMediationReader implements IMediationReader {
    
    private BufferedReader reader;
    private String nextLine;
    private List<String> headers;
    private int[] fieldWidths = {10, 15, 5, 20, 10}; // Configurable field widths
    
    @Override
    public void open(InputStream inputStream) throws Exception {
        reader = new BufferedReader(new InputStreamReader(inputStream));
        headers = List.of("id", "phone_number", "duration", "call_date", "destination");
        nextLine = reader.readLine();
        log.info("Fixed-width reader opened");
    }
    
    @Override
    public boolean hasNext() {
        return nextLine != null;
    }
    
    @Override
    public String[] next() throws Exception {
        List<String> fields = new ArrayList<>();
        int position = 0;
        
        for (int width : fieldWidths) {
            if (position + width <= nextLine.length()) {
                fields.add(nextLine.substring(position, position + width).trim());
                position += width;
            } else {
                fields.add("");
            }
        }
        
        nextLine = reader.readLine();
        return fields.toArray(new String[0]);
    }
    
    @Override
    public List<String> getHeaders() {
        return headers;
    }
    
    @Override
    public void close() throws Exception {
        if (reader != null) {
            reader.close();
        }
    }
    
    @Override
    public String getName() {
        return "Fixed-Width Reader";
    }
}
