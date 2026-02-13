package com.note.platform.modules.risk;

import com.note.platform.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/risk")
public class RiskController {

    @GetMapping("/health")
    public ApiResponse<Void> health() {
        return ApiResponse.scaffold("[scaffold] anti-abuse module health endpoint");
    }
}
