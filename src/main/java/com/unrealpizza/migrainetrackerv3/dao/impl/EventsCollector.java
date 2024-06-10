package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.google.gson.*;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class EventsCollector {

    private static final String API_KEY = "AIzaSyC84oCZuOsj-CQQL3LJAbPOcJIKJVr3MFA";
    private static final String ENDPOINT_PARAMETER_MAX_RESULTS = "maxResults";
    private static final String GOOGLE_CALENDAR_HEADER_KEY = "Authorization";
    private static final String GOOGLE_CALENDAR_HEADER_VALUE_UNCLEAN = "Bearer %s";

    private final String accessToken;
    private final String endpoint;
    private final String maxResults;

    public EventsCollector(String accessToken, String endpoint, String maxResults) {

        this.accessToken = accessToken;
        this.endpoint = endpoint;
        this.maxResults = maxResults;
    }

    public HttpURLConnection generateHttpUrlConnection() throws IOException, URISyntaxException {

        String uriString = String.format(endpoint, API_KEY);
        String parsedUrl = addUrlParameter(uriString, ENDPOINT_PARAMETER_MAX_RESULTS, maxResults);
        URI uri = new URI(parsedUrl);
        HttpURLConnection urlConnection = (HttpURLConnection) uri.toURL().openConnection();
        urlConnection.setRequestMethod("GET");
        urlConnection.setRequestProperty(GOOGLE_CALENDAR_HEADER_KEY, String.format(GOOGLE_CALENDAR_HEADER_VALUE_UNCLEAN, accessToken));

        return urlConnection;
    }

    public List<EventVo> extractEvents(HttpURLConnection urlConnection) {

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()))) {

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {

                response.append(line);
            }

            return parseEvents(response.toString());
        }catch(IOException e) {

            System.out.format("[ERROR] %s", e);

            return null;
        }
    }

    private String addUrlParameter(String url, String key, String value) {

        return String.format("%s&%s=%s", url, key, value);
    }

    private static List<EventVo> parseEvents(String events) {

        JsonObject eventsObject = JsonParser.parseString(events).getAsJsonObject();
        JsonArray eventItems = eventsObject.getAsJsonArray("items");
        List<EventVo> eventVos = new ArrayList<>();
        Gson gson = new Gson();

        for (JsonElement eventElement : eventItems) {

            EventVo event = gson.fromJson(eventElement, EventVo.class);
            eventVos.add(event);
        }

        return eventVos;
    }
}
