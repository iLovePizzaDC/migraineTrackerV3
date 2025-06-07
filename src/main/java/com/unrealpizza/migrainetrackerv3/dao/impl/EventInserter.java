package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.google.gson.Gson;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class EventInserter {

    private static final String API_KEY = "AIzaSyD2kb-qITQ1nSAJh4jE6c4weFsgnML8jZI";
    private static final String OAUTH_HEADER_KEY = "Authorization";
    private static final String OAUTH_HEADER_VALUE_UNCLEAN = "Bearer %s";
    private static final String ACCEPT_HEADER_KEY = "Accept";
    private static final String MIME_JSON_TYPE = "application/json";
    private static final String CONTENT_TYPE_HEADER_KEY = "Content-Type";

    private final String accessToken;
    private final String endpoint;

    public EventInserter(String accessToken, String endpoint) {

        this.accessToken = accessToken;
        this.endpoint = endpoint;
    }

    public HttpURLConnection generateHttpUrlConnection() throws IOException {

        URL uri = new URL(String.format(endpoint, API_KEY));
        HttpURLConnection urlConnection = (HttpURLConnection) uri.openConnection();
        urlConnection.setDoOutput(true);
        urlConnection.setRequestMethod("POST");
        urlConnection.setRequestProperty(OAUTH_HEADER_KEY, String.format(OAUTH_HEADER_VALUE_UNCLEAN, accessToken));
        urlConnection.setRequestProperty(ACCEPT_HEADER_KEY, MIME_JSON_TYPE);
        urlConnection.setRequestProperty(CONTENT_TYPE_HEADER_KEY, MIME_JSON_TYPE);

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
