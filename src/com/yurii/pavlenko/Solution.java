package com.yurii.pavlenko;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Image downloader with metadata extraction from HTTP headers.
 * Description: Retrieves Content-Type and Content-Length before saving the file.
 */
public class Solution {

    public static void main(String[] args) {
        // Target URL for the image download
        String urlSpec = "https://httpbin.org/image/png";

        // Target file name for the local disk
        String fileName = "image04.png";

        // Execute the metadata-aware download process
        downloadWithMetadata(urlSpec, fileName);
    }

    /**
     * Downloads an image and prints its metadata extracted from HTTP headers.
     * @param urlSpec  The source URL string
     * @param fileName The local destination file name
     */
    public static void downloadWithMetadata(String urlSpec, String fileName) {
        // Initialize the standard HttpClient
        HttpClient client = HttpClient.newHttpClient();

        try {
            // Validate the URI syntax
            URI uri = URI.create(urlSpec);

            // Create a standard GET request
            HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();

            // Send the request and capture the response as a byte array
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            // Check if the server responded with 200 OK
            if (response.statusCode() == 200) {
                // Extract metadata (headers) from the response
                // Content-Type: indicates the file type (e.g., image/png)
                // Content-Length: indicates the size in bytes
                String contentType = response.headers().firstValue("Content-Type").orElse("unknown");
                String contentLength = response.headers().firstValue("Content-Length").orElse("0");

                // Print the metadata in the required format
                System.out.println("Type: " + contentType + ", Size: " + contentLength + " bytes");

                // Save the binary body to the specified file path
                Path target = Path.of(fileName);
                Files.write(target, response.body());
                System.out.println("Download successful! Saved as " + target.getFileName());
            } else {
                // Handle cases where the server returns an error code (404, 500, etc.)
                System.out.println("Download failed: Response code " + response.statusCode());
            }

        } catch (IllegalArgumentException e) {
            // Handle malformed URL strings (e.g., brackets or spaces)
            System.out.println("Error: Invalid URL format.");
        } catch (IOException e) {
            // Handle network timeouts or file writing permissions
            System.out.println("I/O Error: " + e.getMessage());
        } catch (InterruptedException e) {
            // Restore interrupted state and inform the user
            Thread.currentThread().interrupt();
            System.out.println("The process was interrupted.");
        } catch (Exception e) {
            // General safety net for unexpected exceptions
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }
}