package com.pets.platform.util;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.core.io.InputStreamResource;

public class MultipartInputStreamFileResource extends InputStreamResource{
	
	  private final String filename;
	    private final long size;

	    public MultipartInputStreamFileResource(InputStream inputStream, String filename, long size) {
	        super(inputStream);
	        this.filename = filename;
	        this.size = size;
	    }

	    @Override
	    public String getFilename() {
	        return this.filename;
	    }

	    @Override
	    public long contentLength() throws IOException {
	        return this.size;
	    }

}
