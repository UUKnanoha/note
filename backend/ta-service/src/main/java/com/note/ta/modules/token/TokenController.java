package com.note.ta.modules.token;

import com.note.ta.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ta/token")
public class TokenController {

    @PostMapping("/issue")
    public ApiResponse<Void> issue(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] token issue endpoint");
    }

    @PostMapping("/revoke")
    public ApiResponse<Void> revoke(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] token revoke endpoint");
    }
}
