package apitesterapp.apitester.service;

import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.common.exceptions.ApiTesterException;
import apitesterapp.apitester.dto.request.UserCreateRequest;
import apitesterapp.apitester.dto.response.UserResponse;
import apitesterapp.apitester.entity.User;
import apitesterapp.apitester.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.INVALID_CREDENTIALS));

        if (!user.getPassword().equals(password)) {
            throw new ApiTesterException(ResponseCodePool.INVALID_CREDENTIALS);
        }

        if (!user.isActive()) {
            throw new ApiTesterException(ResponseCodePool.USER_IS_BLOCKED);
        }

        return user;
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiTesterException(ResponseCodePool.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFullName(request.getFullName());
        user.setRole(request.getRole() == null ? User.UserRole.USER : request.getRole());
        user.setActive(true);

        User savedUser = userRepository.save(user);
        log.info("Created user {}", savedUser.getEmail());
        return UserResponse.fromEntity(savedUser);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.USER_NOT_FOUND));
        return UserResponse.fromEntity(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ApiTesterException(ResponseCodePool.USER_NOT_FOUND);
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.USER_NOT_FOUND));
        user.setActive(active);
        return UserResponse.fromEntity(userRepository.save(user));
    }
}
