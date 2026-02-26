package com.jbilling.mediation.plugin;

import java.io.InputStream;
import java.util.List;

/**
 * Interface for mediation file readers (like legacy IMediationReader)
 */
public interface IMediationReader {
    
    void open(InputStream inputStream) throws Exception;
    
    boolean hasNext();
    
    String[] next() throws Exception;
    
    List<String> getHeaders();
    
    void close() throws Exception;
    
    String getName();
}
