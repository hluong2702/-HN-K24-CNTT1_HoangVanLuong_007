// File: UnsupportedProductTypeException.java
// Custom exception thay thế RuntimeException chung chung

package fulfillment;

/**
 * Exception ném ra khi productType không được đăng ký trong factory.
 * Dùng RuntimeException (unchecked) để không bắt buộc caller phải handle.
 */
public class UnsupportedProductTypeException extends RuntimeException {

    public UnsupportedProductTypeException(String message) {
        super(message);
    }
}
