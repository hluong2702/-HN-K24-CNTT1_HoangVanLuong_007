// File: SubscriptionServiceFulfillmentStrategy.java
// ✅ Loại sản phẩm MỚI được thêm vào mà KHÔNG cần sửa OrderFulfillmentService
// Đây là minh chứng cho Open/Closed Principle hoạt động đúng

package fulfillment;

/**
 * Strategy cho loại sản phẩm SUBSCRIPTION_SERVICE (mới).
 * Kích hoạt subscription và gửi thông báo cho khách hàng.
 *
 * ✅ OCP đảm bảo: Class này được tạo mới hoàn toàn,
 *    KHÔNG có dòng nào trong OrderFulfillmentService bị thay đổi.
 */
public class SubscriptionServiceFulfillmentStrategy implements FulfillmentStrategy {

    @Override
    public void fulfill(OrderItem item, User customer) {
        // Kích hoạt gói subscription cho khách hàng
        System.out.println("Activating subscription plan ID: " + item.getProductId()
                + " for customer: " + customer.getEmail());
        // Thiết lập ngày gia hạn tự động
        System.out.println("Setting up auto-renewal billing cycle...");
        // Gửi email chào mừng thành viên
        System.out.println("Sending welcome email for subscription to: " + customer.getEmail());
    }
}
