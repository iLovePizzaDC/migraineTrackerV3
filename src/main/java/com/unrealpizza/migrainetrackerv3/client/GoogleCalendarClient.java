package com.unrealpizza.migrainetrackerv3.client;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class GoogleCalendarClient {

    private final WebClient webClient;
    private final JsonMapper jsonMapper;

    @Value("${google.calendar.endpoint.events}")
    private String endpoint;

    public GoogleCalendarClient(WebClient webClient, JsonMapper jsonMapper) {
        this.webClient = webClient;
        this.jsonMapper = jsonMapper;
    }

    public EventDto insertEvent(String accessToken, EventDto event) {

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path(endpoint)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(calendarPayload(event))
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp -> calendarError(resp, "insert"))
                .bodyToMono(EventDto.class)
                .block();
    }

    public List<EventDto> collectEvents(String maxResults, String accessToken, Instant timeMin, Instant timeMax) {
        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/calendar/v3/calendars/primary/events")
                        .queryParam("timeMin", timeMin.toString())
                        .queryParam("timeMax", timeMax.toString())
                        .queryParam("singleEvents", true)
                        .queryParam("maxResults", maxResults)
                        .queryParam("fields", "items(id,summary,description,start,end,eventType)")
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp -> calendarError(resp, "fetch"))
                .bodyToMono(String.class)
                .block();

        if (response == null || response.isBlank()) {
            return List.of();
        }

        return parseEvents(response);
    }

    public List<EventDto> collectRecurringEvents(
            String maxResults,
            String accessToken
    ) {
        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/calendar/v3/calendars/primary/events")
                        .queryParam("singleEvents", false)
                        .queryParam("maxResults", maxResults)
                        .queryParam("fields", "items(id,summary,description,start,end,eventType,recurrence)")
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp -> calendarError(resp, "fetch"))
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
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp -> calendarError(resp, "delete"))
                .toBodilessEntity()
                .block();
    }

    private Mono<? extends Throwable> calendarError(ClientResponse response, String action) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("")
                .map(body -> {
                    if (response.statusCode().value() == 401) {
                        return new GoogleTokenExpiredException(
                                "Google Calendar " + action + " rejected the access token");
                    }

                    return new RuntimeException("Google Calendar " + action + " failed: " + body);
                });
    }

    private JsonNode calendarPayload(EventDto event) {
        JsonNode payload = jsonMapper.valueToTree(event);
        if (!(payload instanceof ObjectNode eventNode)) {
            return payload;
        }

        JsonNode description = eventNode.get("description");
        if (description != null && !description.isNull() && !description.isString()) {
            eventNode.put("description", jsonMapper.writeValueAsString(description));
        }

        return eventNode;
    }

    private List<EventDto> parseEvents(String json) {
        try {
            JsonNode eventsNode = jsonMapper.readTree(json);
            JsonNode itemsNode = eventsNode.get("items");

            List<EventDto> result = new ArrayList<>();
            if (itemsNode != null) {
                for (JsonNode item : itemsNode) {
                    result.add(jsonMapper.treeToValue(item, EventDto.class));
                }
            }

            return result;
        } catch (Exception e) {
            throw new RuntimeException("Could not parse Google Calendar events response", e);
        }
    }
}