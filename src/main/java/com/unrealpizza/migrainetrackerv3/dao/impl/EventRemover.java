package com.unrealpizza.migrainetrackerv3.dao.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class EventRemover {

    private static final String API_KEY = "AIzaSyD2kb-qITQ1nSAJh4jE6c4weFsgnML8jZI";
    private static final String OAUTH_HEADER_KEY = "Authorization";
    private static final String OAUTH_HEADER_VALUE_UNCLEAN = "Bearer %s";
    private static final String ACCEPT_HEADER_KEY = "Accept";
    private static final String MIME_JSON_TYPE = "application/json";

    private final String accessToken;
    private final String endpoint;

    public EventRemover(String accessToken, String endpoint) {

        this.accessToken = accessToken;
        this.endpoint = endpoint;
    }

    public HttpURLConnection generateHttpUrlConnection(String eventId) throws IOException {

        URL uri = new URL(String.format(endpoint, API_KEY) + "/" + eventId);
        HttpURLConnection urlConnection = (HttpURLConnection) uri.openConnection();
        urlConnection.setDoOutput(false);
        urlConnection.setRequestMethod("DELETE");
        urlConnection.setRequestProperty(OAUTH_HEADER_KEY, String.format(OAUTH_HEADER_VALUE_UNCLEAN, accessToken));
        urlConnection.setRequestProperty(ACCEPT_HEADER_KEY, MIME_JSON_TYPE);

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
