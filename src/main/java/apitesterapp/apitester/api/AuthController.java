package apitesterapp.apitester.api;

import apitesterapp.apitester.api.dto.BaseResponse;
import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.dto.request.LoginRequest;
import apitesterapp.apitester.dto.response.UserResponse;
import apitesterapp.apitester.entity.User;
import apitesterapp.apitester.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Operation(summary = "login by username and password")
    @PostMapping("/login")
    public ResponseEntity<BaseResponse<UserResponse>> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticate(request.getEmail(), request.getPassword());

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Login successful"
        );

        return ResponseEntity.ok(BaseResponse.<UserResponse>builder()
                .info(info)
                .data(UserResponse.fromEntity(user))
                .build());
    }
}
