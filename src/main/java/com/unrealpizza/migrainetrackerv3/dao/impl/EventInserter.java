package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.google.gson.Gson;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class EventInserter {
    @Value("${google.calendar.api-key}")
    private String googleCalendarApiKey;

    @Value("${google.calendar.oauth-header.key}")
    private String oauthHeaderKey;

    @Value("${google.calendar.oauth-header.value}")
    private String oauthHeaderValueUnclean;

    @Value("${google.calendar.accept-header.key}")
    private String acceptHeaderKey;

    @Value("${google.calendar.mime-json-type}")
    private String mimeJsonType;

    @Value("${google.calendar.content-type-header.key}")
    private String contentTypeHeaderKey;

    public HttpURLConnection generateHttpUrlConnection(String endpoint, String accessToken) throws IOException {
        URL uri = new URL(String.format(endpoint, googleCalendarApiKey));
        HttpURLConnection urlConnection = (HttpURLConnection) uri.openConnection();
        urlConnection.setDoOutput(true);
        urlConnection.setRequestMethod("POST");
        urlConnection.setRequestProperty(oauthHeaderKey, String.format(oauthHeaderValueUnclean, accessToken));
        urlConnection.setRequestProperty(acceptHeaderKey, mimeJsonType);
        urlConnection.setRequestProperty(contentTypeHeaderKey, mimeJsonType);

        return urlConnection;
    }

    public void sendEvent(EventVo event, HttpURLConnection urlConnection) throws IOException {
        String eventString = new Gson().toJson(event);

        try (OutputStream outputStream = urlConnection.getOutputStream()) {
            byte[] input = eventString.getBytes();
            outputStream.write(input);
            outputStream.flush();
        }
    }

    public StringBuilder retrieveResponse(HttpURLConnection urlConnection) throws IOException {
        try (InputStream inputStream = getInputStream(urlConnection);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder jsonResponse = new StringBuilder();
            String text;

            while ((text = bufferedReader.readLine()) != null) {
                jsonResponse.append(text);
            }

            return jsonResponse;
        }
    }

    private InputStream getInputStream(HttpURLConnection urlConnection) throws IOException {
        if (200 <= urlConnection.getResponseCode() && urlConnection.getResponseCode() < 300) {
            return urlConnection.getInputStream();
        } else {
            return urlConnection.getErrorStream();
        }
    }
}
