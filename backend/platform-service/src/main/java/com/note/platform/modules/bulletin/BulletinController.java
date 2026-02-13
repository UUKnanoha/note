package com.note.platform.modules.bulletin;

import com.note.platform.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bb/events/{eventId}")
public class BulletinController {

    @GetMapping
    public ApiResponse<Void> list(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] bulletin list endpoint");
    }

    @GetMapping("/verify")
    public ApiResponse<Void> verify(@PathVariable String eventId) {
        return ApiResponse.scaffold("[scaffold] bulletin verify endpoint");
    }
}
