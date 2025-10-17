package com.moodify.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.*;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Properties;

public class GeminiService {

    private static final String CONFIG_PATH = "config.properties";
    private static String GEMINI_API_KEY;

    static {
        // Load API key from config.properties
        try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(CONFIG_PATH)) {
            Properties prop = new Properties();
            if (input == null) {
                System.err.println("❌ CRITICAL: config.properties file not found in resources!");
            } else {
                prop.load(input);
                GEMINI_API_KEY = prop.getProperty("GEMINI_API_KEY");
            }

            if (GEMINI_API_KEY == null || GEMINI_API_KEY.isEmpty()) {
                System.err.println("❌ CRITICAL: Gemini API key missing or empty in config.properties!");
            }
        } catch (IOException e) {
            System.err.println("❌ CRITICAL: Error loading config.properties: " + e.getMessage());
        }
    }

    private static String getMimeType(String fileName) {
        if (fileName.toLowerCase().endsWith(".png")) {
            return "image/png";
        }
        return "image/jpeg";
    }

    public static String detectMoodFromImage(String imagePath) {
        if (GEMINI_API_KEY == null || GEMINI_API_KEY.isEmpty()) {
            return "Error: API key is not configured.";
        }

        try {
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                return "Error: File not found!";
            }

            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            String mimeType = getMimeType(imageFile.getName());

            // Using the recommended stable model and the standard v1 endpoint
            String url = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

            String prompt = """
                Analyze this image and return only the dominant emotion from the following list: Happy, Sad, Calm, Energetic, Romantic, Angry.
                Do not include any descriptive text, punctuation, or extra words, just the mood word.
            """;

            // Build JSON request body
            JsonObject inlineData = new JsonObject();
            inlineData.addProperty("mime_type", mimeType);
            inlineData.addProperty("data", base64Image);

            JsonObject imagePart = new JsonObject();
            imagePart.add("inline_data", inlineData);

            JsonObject textPart = new JsonObject();
            textPart.addProperty("text", prompt);

            JsonArray parts = new JsonArray();
            parts.add(textPart);
            parts.add(imagePart);

            JsonObject content = new JsonObject();
            content.add("parts", parts);

            JsonArray contents = new JsonArray();
            contents.add(content);

            JsonObject requestBody = new JsonObject();
            requestBody.add("contents", contents);


            // Send HTTP request
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost request = new HttpPost(url);
                request.setHeader("Content-Type", "application/json");
                request.setEntity(new StringEntity(requestBody.toString()));

                HttpResponse response = httpClient.execute(request);
                int statusCode = response.getStatusLine().getStatusCode();
                String responseString = EntityUtils.toString(response.getEntity());

                if (statusCode != 200) {
                    System.err.println("❌ API Error: HTTP Status " + statusCode + ". Response: " + responseString);
                    return "Error: API Status " + statusCode;
                }

                // Parse successful response
                JsonObject jsonResponse = JsonParser.parseString(responseString).getAsJsonObject();
                if (jsonResponse.has("candidates")) {
                    JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                    if (candidates.size() > 0) {
                        if (candidates.get(0).getAsJsonObject().has("content")) {
                            JsonObject contentObj = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
                            if (contentObj.has("parts")) {
                                String text = contentObj
                                        .getAsJsonArray("parts")
                                        .get(0)
                                        .getAsJsonObject()
                                        .get("text")
                                        .getAsString();
                                System.out.println("🎯 Gemini raw mood response: " + text.trim());

                                // Clean the response to ensure it's just the word
                                String normalizedMood = text.trim().replaceAll("[^a-zA-Z]", "");
                                return normalizedMood;
                            }
                        }
                    }
                }

                System.err.println("⚠️ Gemini parsing failure (200 OK but content missing): " + responseString);
                return "Error: Unknown response from API";

            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Exception occurred during API call: " + e.getMessage();
        }
    }
}