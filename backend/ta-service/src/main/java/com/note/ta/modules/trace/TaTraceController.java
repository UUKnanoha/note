package com.note.ta.modules.trace;

import com.note.ta.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ta/trace")
public class TaTraceController {

    @PostMapping("/review")
    public ApiResponse<Void> review(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] trace review endpoint");
    }

    @PostMapping("/execute")
    public ApiResponse<Void> execute(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] trace execute endpoint");
    }
}
