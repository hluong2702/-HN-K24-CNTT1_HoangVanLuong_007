// File: GlobalExceptionHandler.java
// Xử lý ngoại lệ tập trung bằng AOP — @RestControllerAdvice

package exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global Exception Handler — áp dụng AOP (Aspect-Oriented Programming).
 *
 * @RestControllerAdvice là sự kết hợp của:
 *   - @ControllerAdvice: tự động intercept exception từ MỌI @RestController
 *   - @ResponseBody: tự động serialize response thành JSON
 *
 * ✅ Lợi ích so với try-catch rải rác:
 *   1. DRY: logic xử lý lỗi chỉ viết một lần duy nhất
 *   2. Tách biệt concerns: Service chỉ lo nghiệp vụ, handler lo trình bày lỗi
 *   3. Nhất quán: mọi endpoint đều trả cùng format JSON lỗi
 *   4. Bảo mật: không bao giờ để lộ thông tin nội bộ qua một điểm kiểm soát
 *   5. Dễ bảo trì: muốn thay đổi format lỗi → sửa 1 chỗ duy nhất
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Bắt lỗi vi phạm ràng buộc dữ liệu (UNIQUE constraint, NOT NULL, FK...).
     *
     * Root cause: Spring Data JPA ném DataIntegrityViolationException khi
     * database trả về SQL constraint violation. Nếu không được handle,
     * Spring tự động map thành HTTP 500 Internal Server Error và trả về
     * toàn bộ stack trace — lộ cấu trúc bảng và tên constraint.
     *
     * @param ex Exception chứa thông tin constraint bị vi phạm
     * @return HTTP 409 Conflict với JSON thân thiện, KHÔNG lộ thông tin nội bộ
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

        // Parse tên constraint từ message để xác định field bị trùng
        // KHÔNG trả nguyên exception message cho client
        String constraintMessage = ex.getMostSpecificCause().getMessage();
        String field = extractViolatedField(constraintMessage);
        String userFriendlyMessage = buildUserMessage(field);

        ErrorResponse errorResponse = new ErrorResponse(
            "DUPLICATE_DATA",
            userFriendlyMessage,
            field
        );

        // HTTP 409 Conflict — đúng semantic: tài nguyên đã tồn tại
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Xác định trường bị vi phạm dựa vào tên constraint trong message.
     * Constraint name được đặt theo quy ước: uk_user_{field}
     *
     * Ví dụ message: "Duplicate entry 'test@email.com' for key 'uk_user_email'"
     */
    private String extractViolatedField(String constraintMessage) {
        if (constraintMessage == null) return "unknown";

        if (constraintMessage.contains("uk_user_email"))    return "email";
        if (constraintMessage.contains("uk_user_username")) return "username";

        // Fallback cho các constraint khác chưa xử lý cụ thể
        return "data";
    }

    /**
     * Tạo thông báo thân thiện cho người dùng theo field bị lỗi.
     */
    private String buildUserMessage(String field) {
        return switch (field) {
            case "email"    -> "Email này đã được sử dụng. Vui lòng dùng email khác.";
            case "username" -> "Tên đăng nhập này đã tồn tại. Vui lòng chọn tên khác.";
            default         -> "Dữ liệu đã tồn tại trong hệ thống. Vui lòng kiểm tra lại.";
        };
    }

    /**
     * Handler dự phòng cho mọi exception chưa được handle cụ thể.
     * Đảm bảo KHÔNG bao giờ để lộ stack trace ra ngoài.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            "INTERNAL_ERROR",
            "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.",
            null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
