package com.unrealpizza.migrainetrackerv3.client;

import com.google.gson.*;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class GoogleCalendarClient {

    private final WebClient webClient;

    @Value("${google.calendar.api-key}")
    private String apiKey;

    @Value("${google.calendar.endpoint.events}")
    private String endpoint;

    @Value("${google.calendar.max-results.key}")
    private String maxResultsKey;

    public GoogleCalendarClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public EventVo insertEvent(String accessToken, EventVo event) {
        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path(endpoint)
                        .queryParam("key", apiKey)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(event)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        resp -> resp.bodyToMono(String.class)
                                .map(body -> new RuntimeException("Google Calendar insert failed: " + body)))
                .bodyToMono(EventVo.class)
                .block();
    }

    public List<EventVo> collectEvents(String maxResults, String accessToken, Instant timeMin, Instant timeMax) {

        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/calendar/v3/calendars/primary/events")
                        .queryParam("timeMin", timeMin.toString())
                        .queryParam("timeMax", timeMax.toString())
                        .queryParam("singleEvents", true)
                        .queryParam("maxResults", maxResults)
                        .queryParam("fields",
                                "items(id,summary,description,start,end)")
                        .queryParam("key", apiKey)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        resp -> resp.bodyToMono(String.class)
                                .map(body -> new RuntimeException("Google Calendar fetch failed: " + body))
                )
                .bodyToMono(String.class)
                .block();

        if (response == null || response.isBlank()) {
            return List.of();
        }

        return parseEvents(response);
    }

    public void deleteEvent(String eventId, String accessToken) {
        webClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path(endpoint + "/" + eventId)
                        .queryParam("key", apiKey)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        resp -> resp.bodyToMono(String.class)
                                .map(body -> new RuntimeException("Google Calendar delete failed: " + body)))
                .toBodilessEntity()
                .block();
    }

    private List<EventVo> parseEvents(String json) {
        JsonObject eventsObject = JsonParser.parseString(json).getAsJsonObject();
        JsonArray eventItems = eventsObject.getAsJsonArray("items");

        List<EventVo> result = new ArrayList<>();
        Gson gson = new Gson();

        for (JsonElement element : eventItems) {
            result.add(gson.fromJson(element, EventVo.class));
        }

        return result;
    }
}
