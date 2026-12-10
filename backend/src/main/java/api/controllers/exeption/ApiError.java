package api.controllers.exeption;

import java.time.LocalDateTime;



public class ApiError {
    private String message;
    private int code;
    
    public ApiError() {
    }
    private LocalDateTime time;
    
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public int getCode() {
        return code;
    }
    public void setCode(int code) {
        this.code = code;
    }
    public LocalDateTime getTime() {
        return time;
    }
    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}
