// File: OrderFulfillmentService.java
// ✅ Đã tái cấu trúc — KHÔNG còn if-else, tuân thủ Open/Closed Principle

package fulfillment;

/**
 * Service xử lý hoàn tất đơn hàng.
 *
 * SAU khi tái cấu trúc:
 * - Không còn chuỗi if-else kiểm tra productType
 * - Mọi logic nghiệp vụ được delegate sang FulfillmentStrategy tương ứng
 * - Thêm loại sản phẩm mới → chỉ cần tạo class mới + đăng ký vào factory
 *   KHÔNG chạm vào class này
 */
public class OrderFulfillmentService {

    private final FulfillmentStrategyFactory strategyFactory;

    // Inject factory qua constructor (dễ test, dễ mở rộng)
    public OrderFulfillmentService(FulfillmentStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    /**
     * Xử lý hoàn tất đơn hàng.
     * Signature giữ nguyên so với bản gốc.
     *
     * @param order    Đơn hàng cần xử lý
     * @param customer Khách hàng đặt đơn
     * @return FulfillmentResult kết quả xử lý
     */
    public FulfillmentResult processOrder(Order order, User customer) {
        // Kiểm tra trạng thái thanh toán
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new RuntimeException("Order is not paid yet");
        }

        // ✅ Vòng lặp cốt lõi: gọn gàng, không có if-else
        // Mỗi item tự tìm strategy phù hợp thông qua factory
        for (OrderItem item : order.getItems()) {
            FulfillmentStrategy strategy = strategyFactory.getStrategy(item.getProductType());
            strategy.fulfill(item, customer);
        }

        order.setStatus("FULFILLED");
        return new FulfillmentResult(order.getId(), "SUCCESS");
    }
}
