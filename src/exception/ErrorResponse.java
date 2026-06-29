// File: ErrorResponse.java
// DTO chuẩn hóa format JSON lỗi trả về cho client

package exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/**
 * DTO đại diện cho response lỗi chuẩn hóa.
 *
 * Format JSON trả về:
 * {
 *   "error": "DUPLICATE_DATA",
 *   "message": "Email đã được sử dụng trong hệ thống",
 *   "field": "email",
 *   "timestamp": "2026-06-29T10:30:00"
 * }
 *
 * Lưu ý: KHÔNG để lộ tên bảng, tên constraint database, hay stack trace.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private String error;       // Mã lỗi nghiệp vụ (VD: "DUPLICATE_DATA")
    private String message;     // Thông báo thân thiện cho người dùng
    private String field;       // Trường bị lỗi (VD: "email", "username") - có thể null
    private LocalDateTime timestamp;

    public ErrorResponse(String error, String message, String field) {
        this.error = error;
        this.message = message;
        this.field = field;
        this.timestamp = LocalDateTime.now();
    }

    // Getters
    public String getError()            { return error; }
    public String getMessage()          { return message; }
    public String getField()            { return field; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
