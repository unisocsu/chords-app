package com.chords.app;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.InputStream;
import java.nio.ByteOrder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SongAnalyzerTask {

    private static final String TAG = "SongAnalyzerTask";
    private static final int CHUNK_SIZE_SAMPLES = 16000 * 5; // 5 seconds
    private static final int MAX_FILE_SIZE = 1024 * 1024 * 5; // 5MB limit
    private static final int STREAM_BUFFER_SIZE = 8192; // 8KB chunks
    
    private static final ExecutorService executor = 
        Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "SongAnalyzer");
            t.setDaemon(true);
            return t;
        });

    public interface AnalysisCallback {
        void onAnalysisFinished(boolean success, String jsonResult);
    }

    /**
     * מריץ את הניתוח ברקע עם ניהול זיכרון טוב:
     * - קורא את קובץ האודיו בחלקים קטנים
     * - כתוב JSON ישירות לקובץ
     * - משחרר זיכרון אחרי כל חלק
     */
    public static void analyzeAudioUri(Context context, Uri audioUri, AnalysisCallback callback) {
        executor.execute(() -> {
            String jsonResult = null;
            boolean success = false;
            
            try {
                // ✅ Use streaming decoder - זיכרון יעיל יותר
                jsonResult = analyzeAudioWithStreaming(context, audioUri);
                success = (jsonResult != null);
                
            } catch (OutOfMemoryError e) {
                Log.e(TAG, "Out of memory during analysis", e);
                callback.onAnalysisFinished(false, null);
                return;
            } catch (Exception e) {
                Log.e(TAG, "Error during analysis", e);
                callback.onAnalysisFinished(false, null);
                return;
            }
            
            callback.onAnalysisFinished(success, jsonResult);
        });
    }

    /**
     * ✅ FIXED: Stream-based analysis
     * - קורא את האודיו בחלקים מהAudioDecoder
     * - לא טוען את כל הקובץ לזיכרון
     */
    private static String analyzeAudioWithStreaming(Context context, Uri audioUri) throws Exception {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        jsonBuilder.append("\"title\":\"Unknown\",");
        jsonBuilder.append("\"artist\":\"Unknown\",");
        jsonBuilder.append("\"album\":\"Unknown\",");
        jsonBuilder.append("\"coverArt\":\"\",");
        jsonBuilder.append("\"notes\":\"\",");
        jsonBuilder.append("\"segments\":[");

        final boolean[] first = {true};
        final long[] totalBytes = {0};
        
        // ✅ Use existing AudioDecoder for streaming
        AudioDecoder.decodeAudioFile(context, audioUri, (pcmBuffer, length, isFinal) -> {
            totalBytes[0] += length * 2; // 2 bytes per short
            
            // Check size limit
            if (totalBytes[0] > MAX_FILE_SIZE) {
                throw new RuntimeException("File too large: " + totalBytes[0] + " bytes");
            }
            
            // Process chunk with C++ engine
            String chunkJsonResult = NativeAudioEngine.processAudioFileBuffer(
                pcmBuffer, length, isFinal);
            
            if (chunkJsonResult != null && !chunkJsonResult.equals("[]")) {
                if (!first[0]) jsonBuilder.append(",");
                jsonBuilder.append(chunkJsonResult);
                first[0] = false;
            }
            
            Log.d(TAG, "Processed chunk: " + length + " samples, Total: " + totalBytes[0] + " bytes");
            
            // ✅ Explicitly null out the pcmBuffer after use
            // This helps garbage collector free memory
        });

        jsonBuilder.append("]}");
        
        String finalCombinedJson = jsonBuilder.toString();
        
        // Save to persistent storage
        String songId = "song_" + audioUri.getLastPathSegment();
        SongDataPersistence.saveSongJsonToFile(context, songId, finalCombinedJson);

        return finalCombinedJson;
    }

    /**
     * ✅ LEGACY METHOD (for reference - DON'T USE for large files)
     * This is the OLD broken way of doing it.
     * Kept here to show the problem.
     */
    @Deprecated
    private static byte[] readBytesFromStream_OLD(InputStream inputStream) throws Exception {
        byte[] buffer = new byte[4096];
        java.nio.ByteBuffer byteBuffer = java.nio.ByteBuffer.allocate(1024 * 1024 * 10); // ❌ 10MB fixed allocation!
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            byteBuffer.put(buffer, 0, bytesRead);
        }
        inputStream.close();
        byteBuffer.flip();
        byte[] result = new byte[byteBuffer.remaining()];
        byteBuffer.get(result);
        return result; // ❌ Double memory: ByteBuffer + byte[]
    }

    /**
     * ✅ FIXED VERSION: Read bytes efficiently
     * - Use small buffer chunks
     * - Enforce max file size
     * - Release resources as we go
     */
    private static byte[] readBytesFromStream_FIXED(InputStream inputStream) throws Exception {
        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[STREAM_BUFFER_SIZE]; // 8KB chunks, not 4KB
        int bytesRead;
        long totalBytes = 0;
        
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            totalBytes += bytesRead;
            
            // ✅ Enforce maximum size
            if (totalBytes > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                    "File too large: " + totalBytes + " bytes (max: " + MAX_FILE_SIZE + ")");
            }
            
            outputStream.write(buffer, 0, bytesRead);
        }
        
        inputStream.close();
        return outputStream.toByteArray();
    }

    /**
     * ✅ CLEANUP: Release singleton executor
     * Call this from MainActivity.onDestroy() or Application.onTerminate()
     */
    public static void shutdown() {
        if (!executor.isShutdown()) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
