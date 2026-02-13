package com.note.platform.modules.admin;

import com.note.platform.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public ApiResponse<Void> dashboard() {
        return ApiResponse.scaffold("[scaffold] admin dashboard endpoint");
    }

    @PostMapping("/events/{eventId}/freeze")
    public ApiResponse<Void> freezeEvent(@PathVariable String eventId, @RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] freeze event endpoint");
    }

    @GetMapping("/logs")
    public ApiResponse<Void> logs() {
        return ApiResponse.scaffold("[scaffold] admin logs endpoint");
    }

    @GetMapping("/risk/iplist")
    public ApiResponse<Void> riskIpList() {
        return ApiResponse.scaffold("[scaffold] risk ip list endpoint");
    }

    @PostMapping("/risk/config")
    public ApiResponse<Void> riskConfig(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] risk config endpoint");
    }
}
