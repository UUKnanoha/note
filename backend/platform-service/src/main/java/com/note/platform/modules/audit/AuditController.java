package com.note.platform.modules.audit;

import com.note.platform.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @GetMapping("/health")
    public ApiResponse<Void> health() {
        return ApiResponse.scaffold("[scaffold] audit module health endpoint");
    }
}
