package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.google.gson.*;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventsCollector {
    @Value("${google.calendar.api-key}")
    private String googleCalendarApiKey;

    @Value("${google.calendar.max-results.key}")
    private String maxResultsKey;

    @Value("${google.calendar.oauth-header.key}")
    private String oauthHeaderKey;

    @Value("${google.calendar.oauth-header.value}")
    private String oauthHeaderValueUnclean;

    public HttpURLConnection generateHttpUrlConnection(String endpoint, String maxResults, String accessToken) throws IOException, URISyntaxException {
        String uriString = String.format(endpoint, googleCalendarApiKey);
        String parsedUrl = addUrlParameter(uriString, maxResultsKey, maxResults);
        URI uri = new URI(parsedUrl);
        HttpURLConnection urlConnection = (HttpURLConnection) uri.toURL().openConnection();
        urlConnection.setRequestMethod("GET");
        urlConnection.setRequestProperty(oauthHeaderKey, String.format(oauthHeaderValueUnclean, accessToken));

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
        return url.contains("?")
                ? String.format("%s&%s=%s", url, key, value)
                : String.format("%s?%s=%s", url, key, value);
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
