package apitesterapp.apitester.api;

import apitesterapp.apitester.api.dto.BaseResponse;
import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.dto.request.UserCreateRequest;
import apitesterapp.apitester.dto.response.UserResponse;
import apitesterapp.apitester.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "get all users")
    @GetMapping
    public ResponseEntity<BaseResponse<List<UserResponse>>> getAllUsers() {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "Users loaded"
        );

        return ResponseEntity.ok(BaseResponse.<List<UserResponse>>builder()
                .info(info)
                .data(userService.getAllUsers())
                .build());
    }

    @Operation(summary = "get user by id")
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<UserResponse>> getUserById(@PathVariable Long id) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "User loaded"
        );

        return ResponseEntity.ok(BaseResponse.<UserResponse>builder()
                .info(info)
                .data(userService.getUserById(id))
                .build());
    }

    @Operation(summary = "create a user")
    @PostMapping
    public ResponseEntity<BaseResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest request) {
        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.CREATED.getCode(),
                "message", "User created"
        );

        return ResponseEntity.status(ResponseCodePool.CREATED.getHttpStatus())
                .body(BaseResponse.<UserResponse>builder()
                        .info(info)
                        .data(userService.createUser(request))
                        .build());
    }

    @Operation(summary = "delete a user by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", "User deleted"
        );

        return ResponseEntity.ok(BaseResponse.<Void>builder()
                .info(info)
                .build());
    }

    @Operation(summary = "update user")
    @PatchMapping("/{id}/status")
    public ResponseEntity<BaseResponse<UserResponse>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        Map<String, Serializable> info = Map.of(
                "code", ResponseCodePool.SUCCESS.getCode(),
                "message", active ? "User activated" : "User deactivated"
        );

        return ResponseEntity.ok(BaseResponse.<UserResponse>builder()
                .info(info)
                .data(userService.updateUserStatus(id, active))
                .build());
    }
}
