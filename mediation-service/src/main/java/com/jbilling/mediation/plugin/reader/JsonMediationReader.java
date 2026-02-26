package com.jbilling.mediation.plugin.reader;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jbilling.mediation.plugin.IMediationReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Component("jsonReader")
@Slf4j
public class JsonMediationReader implements IMediationReader {
    
    private BufferedReader reader;
    private ObjectMapper objectMapper = new ObjectMapper();
    private String nextLine;
    private List<String> headers;
    
    @Override
    public void open(InputStream inputStream) throws Exception {
        reader = new BufferedReader(new InputStreamReader(inputStream));
        nextLine = reader.readLine();
        if (nextLine != null) {
            JsonNode node = objectMapper.readTree(nextLine);
            headers = new ArrayList<>();
            node.fieldNames().forEachRemaining(headers::add);
        }
        log.info("JSON Reader opened");
    }
    
    @Override
    public boolean hasNext() {
        return nextLine != null;
    }
    
    @Override
    public String[] next() throws Exception {
        JsonNode node = objectMapper.readTree(nextLine);
        List<String> values = new ArrayList<>();
        for (String header : headers) {
            JsonNode field = node.get(header);
            values.add(field != null ? field.asText() : "");
        }
        nextLine = reader.readLine();
        return values.toArray(new String[0]);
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
        return "JSON Reader";
    }
}
