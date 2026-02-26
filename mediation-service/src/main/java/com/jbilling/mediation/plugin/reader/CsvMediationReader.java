package com.jbilling.mediation.plugin.reader;

import com.jbilling.mediation.plugin.IMediationReader;
import com.opencsv.CSVReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;

@Component("csvReader")
@Slf4j
public class CsvMediationReader implements IMediationReader {
    
    private CSVReader csvReader;
    private String[] headers;
    private String[] nextLine;
    
    @Override
    public void open(InputStream inputStream) throws Exception {
        csvReader = new CSVReader(new InputStreamReader(inputStream));
        headers = csvReader.readNext();
        nextLine = csvReader.readNext();
        log.info("CSV Reader opened with headers: {}", Arrays.toString(headers));
    }
    
    @Override
    public boolean hasNext() {
        return nextLine != null;
    }
    
    @Override
    public String[] next() throws Exception {
        String[] current = nextLine;
        nextLine = csvReader.readNext();
        return current;
    }
    
    @Override
    public List<String> getHeaders() {
        return headers != null ? Arrays.asList(headers) : null;
    }
    
    @Override
    public void close() throws Exception {
        if (csvReader != null) {
            csvReader.close();
        }
    }
    
    @Override
    public String getName() {
        return "CSV Reader";
    }
}
