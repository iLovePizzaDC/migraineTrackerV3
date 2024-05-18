package com.unrealpizza.migrainetrackerv3.dao.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;

public class EventsCollector {

    private static final String ENDPOINT_PARAMETER_MAX_RESULTS = "maxResults";
    private static final String GOOGLE_CALENDAR_HEADER_KEY = "Authorization";
    private static final String GOOGLE_CALENDAR_HEADER_VALUE_UNCLEAN = "Bearer %s";
    private final String ACCESS_TOKEN;
    private final String ENDPOINT;
    private final String MAX_RESULTS;

    public EventsCollector(String ACCESS_TOKEN, String ENDPOINT, String MAX_RESULTS){

        this.ACCESS_TOKEN = ACCESS_TOKEN;
        this.ENDPOINT = ENDPOINT;
        this.MAX_RESULTS = MAX_RESULTS;
    }

    public HttpURLConnection generateHttpUrlConnection() throws IOException, URISyntaxException {

        String parsedUrl = setUrlParameter(ENDPOINT, ENDPOINT_PARAMETER_MAX_RESULTS, MAX_RESULTS);
        URI uri = new URI(parsedUrl);
        HttpURLConnection urlConnection = (HttpURLConnection) uri.toURL().openConnection();
        urlConnection.setRequestMethod("GET");
        urlConnection.setRequestProperty(GOOGLE_CALENDAR_HEADER_KEY, String.format(GOOGLE_CALENDAR_HEADER_VALUE_UNCLEAN, ACCESS_TOKEN));

        return urlConnection;
    }

    public String extractEvents(HttpURLConnection urlConnection) throws IOException {

        BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
        String line;
        StringBuilder response = new StringBuilder();

        while ((line = reader.readLine()) != null) {

            response.append(line);
        }

        reader.close();

        System.out.println("Response: " + response.toString());

        return response.toString();
    }

    private String setUrlParameter(String url, String key, String value){

        return STR."\{url}?\{key}=\{value}";
    }
}
