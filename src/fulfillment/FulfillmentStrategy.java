// File: FulfillmentStrategy.java
// Interface trung tâm của Strategy Pattern
// Mỗi loại sản phẩm sẽ có một class implement interface này

package fulfillment;

/**
 * Strategy interface cho việc xử lý hoàn tất đơn hàng.
 * Tuân thủ Open/Closed Principle: mở để mở rộng, đóng để sửa đổi.
 * Khi thêm loại sản phẩm mới, chỉ cần tạo class mới implement interface này,
 * KHÔNG cần chạm vào OrderFulfillmentService.
 */
public interface FulfillmentStrategy {

    /**
     * Thực hiện nghiệp vụ hoàn tất cho một item trong đơn hàng.
     *
     * @param item     Item cần xử lý
     * @param customer Khách hàng đặt đơn
     */
    void fulfill(OrderItem item, User customer);
}
