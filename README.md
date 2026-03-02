# Image Metadata Downloader (JavaBasics_Task_199_V0.1)

## 📖 Description
This project focuses on retrieving and processing HTTP response headers. It demonstrates how to use the `java.net.http.HttpClient` to extract metadata such as `Content-Type` and `Content-Length` before saving the actual binary content. This is essential for building smart downloaders that need to validate file types and sizes.

## 📋 Requirements Compliance
- **HttpClient**: Perform a GET request to `https://httpbin.org/image/png`.
- **Metadata Extraction**: Retrieve "Content-Type" and "Content-Length" from HTTP headers.
- **Formatted Output**: Display metadata as "Type: [type], Size: [size] bytes".
- **Binary Persistence**: Save the image to `image04.png`.
- **Error Handling**: Implement `try-catch` blocks for network and URI safety.
- **Goal**: Master HTTP header manipulation in Java.

## 🚀 Architectural Stack
- Java 11+ (Standard HTTP Client)

## 🏗️ Implementation Details
After receiving the `HttpResponse`, we access headers using the `headers()` method.
- `Content-Type` identifies the media format.
- `Content-Length` provides the size in bytes.
  We use `headers().firstValue()` to safely retrieve these optional values.

## 📋 Expected result
```text
Type: image/png, Size: 8090 bytes
Download successful! Saved as image04.png
```

## 💻 Code Example

Project Structure:

    ├── image04.png
    └── src src/com/yurii/pavlenko/
                            └── Solution.java

Code
```java
package com.yurii.pavlenko;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

public class Solution {

    public static void main(String[] args) {
        String urlSpec = "https://httpbin.org/image/png";
        String fileName = "image04.png";
        downloadWithMetadata(urlSpec, fileName);
    }

    public static void downloadWithMetadata(String urlSpec, String fileName) {

        HttpClient client = HttpClient.newHttpClient();

        try {
            URI uri = URI.create(urlSpec);
            HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 200) {
                String contentType = response.headers().firstValue("Content-Type").orElse("unknown");
                String contentLength = response.headers().firstValue("Content-Length").orElse("0");

                System.out.println("Type: " + contentType + ", Size: " + contentLength + " bytes");

                Path target = Path.of(fileName);
                Files.write(target, response.body());
                System.out.println("Download successful! Saved as " + target.getFileName());
            } else {
                System.out.println("Download failed: Response code " + response.statusCode());
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid URL format.");
        } catch (IOException e) {
            System.out.println("I/O Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("The process was interrupted.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }
}
```

## ⚖️ License
This project is licensed under the **MIT License**.

Copyright (c) 2026 Yurii Pavlenko

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files...

License: [MIT](LICENSE)
