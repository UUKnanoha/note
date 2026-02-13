package com.note.platform.modules.event;

import com.note.platform.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @PostMapping
    public ApiResponse<Void> create(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] create event endpoint");
    }

    @GetMapping
    public ApiResponse<Void> list() {
        return ApiResponse.scaffold("[scaffold] list events endpoint");
    }

    @GetMapping("/{eventId}")
    public ApiResponse<Void> detail(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] event detail endpoint");
    }

    @PutMapping("/{eventId}")
    public ApiResponse<Void> update(@PathVariable String eventId, @RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] update event endpoint");
    }

    @PostMapping("/{eventId}/publish")
    public ApiResponse<Void> publish(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] publish event endpoint");
    }

    @GetMapping("/{eventId}/summary")
    public ApiResponse<Void> summary(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] event summary endpoint");
    }
}
