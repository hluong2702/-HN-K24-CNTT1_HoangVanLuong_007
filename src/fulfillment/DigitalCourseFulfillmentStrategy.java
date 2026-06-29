// File: DigitalCourseFulfillmentStrategy.java
// Xử lý hoàn tất đơn hàng cho sản phẩm khoá học kỹ thuật số

package fulfillment;

/**
 * Strategy cho loại sản phẩm DIGITAL_COURSE.
 * Cấp quyền truy cập khoá học và gửi email thông tin đăng nhập.
 */
public class DigitalCourseFulfillmentStrategy implements FulfillmentStrategy {

    @Override
    public void fulfill(OrderItem item, User customer) {
        // Cấp quyền truy cập khoá học
        System.out.println("Granting access to course ID: " + item.getProductId());
        // Gửi email thông tin đăng nhập tới khách hàng
        System.out.println("Sending email with login credentials to " + customer.getEmail());
    }
}
