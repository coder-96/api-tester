package apitesterapp.apitester.service;

import apitesterapp.apitester.common.enums.ResponseCodePool;
import apitesterapp.apitester.common.exceptions.ApiTesterException;
import apitesterapp.apitester.dto.request.ParameterDictionaryRequest;
import apitesterapp.apitester.dto.response.ParameterDictionaryResponse;
import apitesterapp.apitester.entity.ParameterDictionary;
import apitesterapp.apitester.entity.User;
import apitesterapp.apitester.repository.ParameterDictionaryRepository;
import apitesterapp.apitester.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParameterDictionaryService {

    private final ParameterDictionaryRepository parameterRepository;
    private final UserRepository userRepository;

    @Transactional
    public ParameterDictionaryResponse create(ParameterDictionaryRequest request) {
        ParameterDictionary parameter = new ParameterDictionary();
        applyRequest(parameter, request);
        return toResponse(parameterRepository.save(parameter));
    }

    @Transactional(readOnly = true)
    public List<ParameterDictionaryResponse> getByUser(Long userId) {
        return parameterRepository.findAllByUserIdOrderByNameAsc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ParameterDictionaryResponse update(Long id, ParameterDictionaryRequest request) {
        ParameterDictionary parameter = findParameter(id);
        applyRequest(parameter, request);
        return toResponse(parameterRepository.save(parameter));
    }

    @Transactional
    public void delete(Long id) {
        if (!parameterRepository.existsById(id)) {
            throw new ApiTesterException(ResponseCodePool.PARAMETER_NOT_FOUND);
        }
        parameterRepository.deleteById(id);
    }

    private void applyRequest(ParameterDictionary parameter, ParameterDictionaryRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.USER_NOT_FOUND));
        parameter.setUser(user);
        parameter.setName(request.getName());
    }

    private ParameterDictionary findParameter(Long id) {
        return parameterRepository.findById(id)
                .orElseThrow(() -> new ApiTesterException(ResponseCodePool.PARAMETER_NOT_FOUND));
    }

    private ParameterDictionaryResponse toResponse(ParameterDictionary parameter) {
        return ParameterDictionaryResponse.builder()
                .id(parameter.getId())
                .userId(parameter.getUser() == null ? null : parameter.getUser().getId())
                .name(parameter.getName())
                .createdAt(parameter.getCreatedAt())
                .updatedAt(parameter.getUpdatedAt())
                .build();
    }
}
