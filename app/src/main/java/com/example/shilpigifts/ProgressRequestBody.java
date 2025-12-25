package com.example.shilpigifts;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okio.BufferedSink;

public class ProgressRequestBody extends RequestBody {

    public interface UploadCallback {
        void onProgressUpdate(int percentage);
    }

    private File file;
    private UploadCallback callback;
    private static final int DEFAULT_BUFFER_SIZE = 2048;

    public ProgressRequestBody(File file, UploadCallback callback) {
        this.file = file;
        this.callback = callback;
    }

    @Override
    public MediaType contentType() {
        return MediaType.parse("image/*");
    }

    @Override
    public long contentLength() {
        return file.length();
    }

    @Override
    public void writeTo(BufferedSink sink) throws IOException {
        long fileLength = file.length();
        byte[] buffer = new byte[DEFAULT_BUFFER_SIZE];
        FileInputStream in = new FileInputStream(file);
        long uploaded = 0;

        try {
            int read;
            while ((read = in.read(buffer)) != -1) {
                uploaded += read;
                sink.write(buffer, 0, read);

                int progress = (int) (100 * uploaded / fileLength);
                callback.onProgressUpdate(progress);
            }
        } finally {
            in.close();
        }
    }
}
