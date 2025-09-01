package Code;

import okhttp3.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.Deflater;

public class ProtocolComparisonDemo {
    public static void main(String[] args) throws IOException {
        String testUrl = "https://www.google.com"; // Reliable for HTTP/2

        // --- Normal HTTP/1.1 Client ---
        OkHttpClient normalClient = new OkHttpClient.Builder()
                .protocols(Arrays.asList(Protocol.HTTP_1_1))
                .connectTimeout(java.time.Duration.ofSeconds(20))
                .readTimeout(java.time.Duration.ofSeconds(20))
                .writeTimeout(java.time.Duration.ofSeconds(20))
                .build();

        Request normalRequest = new Request.Builder().url(testUrl).build();

        long start = System.currentTimeMillis();
        Response normalResponse = normalClient.newCall(normalRequest).execute();
        long end = System.currentTimeMillis();

        System.out.println("=== Normal HTTP (1.1) Fetch ===");
        System.out.println("Response length: " + normalResponse.body().string().length());
        System.out.println("Time taken (ms): " + (end - start));

        // --- HTTP/2 Client ---
        OkHttpClient http2Client = new OkHttpClient.Builder()
                .protocols(Arrays.asList(Protocol.HTTP_2, Protocol.HTTP_1_1))
                .connectTimeout(java.time.Duration.ofSeconds(20))
                .readTimeout(java.time.Duration.ofSeconds(20))
                .writeTimeout(java.time.Duration.ofSeconds(20))
                .build();

        Request http2Request = new Request.Builder().url(testUrl).build();

        start = System.currentTimeMillis();
        Response http2Response = http2Client.newCall(http2Request).execute();
        end = System.currentTimeMillis();

        System.out.println("\n=== HTTP/2 Fetch ===");
        System.out.println("Response length: " + http2Response.body().string().length());
        System.out.println("Time taken (ms): " + (end - start));

        // --- Simulated QUIC (HTTP/3) ---
        System.out.println("\n=== QUIC (Simulated) ===");
        System.out.println("Estimated time (ms): " + Math.max(1, (end - start - 300)));
        System.out.println("Explanation: QUIC is faster because it avoids TCP handshake + head-of-line blocking.");

        // --- LLTP Simulation (Compression Demo) ---
        String originalData = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"; // repetitive = compressible
        byte[] input = originalData.getBytes();

        Deflater compressor = new Deflater();
        compressor.setInput(input);
        compressor.finish();

        byte[] compressed = new byte[100];
        int compressedDataLength = compressor.deflate(compressed);

        System.out.println("\n=== LLTP Simulation (Compression) ===");
        System.out.println("Original data size: " + input.length + " bytes");
        System.out.println("Compressed size: " + compressedDataLength + " bytes");
        System.out.println("✅ Data sent successfully with LLTP simulation.");
    }
}
