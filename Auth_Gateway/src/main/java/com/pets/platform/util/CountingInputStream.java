package com.pets.platform.util;

import java.io.FilterInputStream;

import org.apache.tomcat.util.http.fileupload.ProgressListener;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class CountingInputStream extends FilterInputStream {
	
    private long bytes;
    private final ProgressListener listener;
    
    @FunctionalInterface
    public interface ProgressListener {
        void onProgress(long bytesRead);
    }

    public CountingInputStream(InputStream in, ProgressListener listener) {
        super(in);
        this.listener = listener;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int n = super.read(b, off, len);
        if (n > 0) {
            bytes += n;
            if (listener != null) listener.onProgress(bytes);
        }
        return n;
    }

    @Override
    public int read() throws IOException {
        int n = super.read();
        if (n != -1) {
            bytes++;
            if (listener != null) listener.onProgress(bytes);
        }
        return n;
    }
    

}
