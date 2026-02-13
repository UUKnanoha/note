package com.note.platform.modules.ballot;

import com.note.platform.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events/{eventId}/vote")
public class BallotController {

    @PostMapping("/prepare")
    public ApiResponse<Void> prepare(@PathVariable String eventId, @RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] vote prepare endpoint");
    }

    @PostMapping("/submit")
    public ApiResponse<Void> submit(@PathVariable String eventId, @RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] vote submit endpoint");
    }

    @GetMapping("/receipt/{receipt}")
    public ApiResponse<Void> receipt(@PathVariable String eventId, @PathVariable String receipt) {
        return ApiResponse.scaffold("[scaffold] vote receipt query endpoint");
    }
}
