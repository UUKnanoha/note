package com.note.platform.modules.tally;

import com.note.platform.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events/{eventId}")
public class TallyController {

    @PostMapping("/tally")
    public ApiResponse<Void> tally(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] event tally endpoint");
    }

    @GetMapping("/result")
    public ApiResponse<Void> result(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] event result endpoint");
    }
}
