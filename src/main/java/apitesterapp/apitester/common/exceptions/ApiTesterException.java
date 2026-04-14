package apitesterapp.apitester.common.exceptions;

import apitesterapp.apitester.common.enums.ResponseCodePool;
import lombok.Getter;

@Getter
public class ApiTesterException extends RuntimeException {

    private final ResponseCodePool response;

    public ApiTesterException(ResponseCodePool response) {
        super(response.getMessage());
        this.response = response;
    }

    public ApiTesterException(ResponseCodePool response, String customMessage) {
        super(customMessage);
        this.response = response;
    }
}
