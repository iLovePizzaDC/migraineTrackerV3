package com.unrealpizza.migrainetrackerv3.dao.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class EventRemover {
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

    public HttpURLConnection generateHttpUrlConnection(String endpoint, String eventId, String accessToken) throws IOException {
        URL uri = new URL(String.format(endpoint, googleCalendarApiKey) + "/" + eventId);
        HttpURLConnection urlConnection = (HttpURLConnection) uri.openConnection();
        urlConnection.setDoOutput(false);
        urlConnection.setRequestMethod("DELETE");
        urlConnection.setRequestProperty(oauthHeaderKey, String.format(oauthHeaderValueUnclean, accessToken));
        urlConnection.setRequestProperty(acceptHeaderKey, mimeJsonType);

        return urlConnection;
    }

    public String retrieveResponse(HttpURLConnection urlConnection) throws IOException {
        try (InputStream inputStream = getInputStream(urlConnection);
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder jsonResponse = new StringBuilder();
            String text;

            while ((text = bufferedReader.readLine()) != null) {
                jsonResponse.append(text);
            }

            return jsonResponse.toString();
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
