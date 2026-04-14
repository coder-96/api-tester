package apitesterapp.apitester.dto.request;

import apitesterapp.apitester.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequest {

    @Email
    @NotBlank
    private String email;

    @NotBlank
    @Size(min = 4, max = 255)
    private String password;

    private String fullName;

    private User.UserRole role;
}
