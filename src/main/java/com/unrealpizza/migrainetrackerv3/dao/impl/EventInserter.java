package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.google.gson.Gson;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class EventInserter {

    private final String ACCESS_TOKEN;
    private final String ENDPOINT;
    private static final String API_KEY = "AIzaSyC84oCZuOsj-CQQL3LJAbPOcJIKJVr3MFA";
    private static final String OAUTH_HEADER_KEY = "Authorization";
    private static final String OAUTH_HEADER_VALUE_UNCLEAN = "Bearer %s";
    private static final String ACCEPT_HEADER_KEY = "Accept";
    private static final String MIME_JSON_TYPE = "application/json";
    private static final String CONTENT_TYPE_HEADER_KEY = "Content-Type";
    private static OutputStream OUTPUT_STREAM;

    public EventInserter(String accessToken, String endpoint) {

        this.ACCESS_TOKEN = accessToken;
        this.ENDPOINT = endpoint;
    }

    public HttpURLConnection generateHttpUrlConnection() throws IOException {

        URL uri = new URL(String.format(ENDPOINT, API_KEY));
        HttpURLConnection urlConnection = (HttpURLConnection) uri.openConnection();
        urlConnection.setDoOutput(true);
        urlConnection.setRequestMethod("POST");
        urlConnection.setRequestProperty(OAUTH_HEADER_KEY, String.format(OAUTH_HEADER_VALUE_UNCLEAN, ACCESS_TOKEN));
        urlConnection.setRequestProperty(ACCEPT_HEADER_KEY, MIME_JSON_TYPE);
        urlConnection.setRequestProperty(CONTENT_TYPE_HEADER_KEY, MIME_JSON_TYPE);

        return urlConnection;
    }

    public void sendEvent(EventVo event, HttpURLConnection urlConnection) throws IOException {

        String eventString = new Gson().toJson(event);

        System.out.println(eventString);

        byte[] input = eventString.getBytes();
        OUTPUT_STREAM = urlConnection.getOutputStream();
        OUTPUT_STREAM.write(input);
        OUTPUT_STREAM.flush();
    }

    public StringBuilder retrieveResponse(HttpURLConnection urlConnection) throws IOException {

        InputStream inputStream = getInputStream(urlConnection);
        InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
        BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

        String text;
        StringBuilder jsonResponse = new StringBuilder();

        while ((text = bufferedReader.readLine()) != null) {

            jsonResponse.append(text);
        }

        OUTPUT_STREAM.close();

        return jsonResponse;
    }

    private InputStream getInputStream(HttpURLConnection urlConnection) throws IOException {

        InputStream inputStream;

        if(200 <= urlConnection.getResponseCode() && urlConnection.getResponseCode() < 300){

            inputStream = urlConnection.getInputStream();
        }else{

            inputStream = urlConnection.getErrorStream();
        }

        return inputStream;
    }
}
