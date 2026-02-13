package com.note.platform.modules.trace;

import com.note.platform.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trace")
public class TraceController {

    @PostMapping("/request")
    public ApiResponse<Void> create(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] trace request endpoint");
    }

    @GetMapping("/request/{requestId}")
    public ApiResponse<Void> detail(@PathVariable String requestId) {
        return ApiResponse.scaffold("[scaffold] trace request detail endpoint");
    }
}
