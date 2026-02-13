package com.note.ta.modules.credential;

import com.note.ta.common.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ta/credential")
public class CredentialController {

    @PostMapping("/apply")
    public ApiResponse<Void> apply(@RequestBody(required = false) Map<String, Object> payload) {
        return ApiResponse.scaffold("[scaffold] credential apply endpoint");
    }
}
