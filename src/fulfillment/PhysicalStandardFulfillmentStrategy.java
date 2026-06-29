// File: PhysicalStandardFulfillmentStrategy.java
// Xử lý hoàn tất đơn hàng cho sản phẩm vật lý tiêu chuẩn

package fulfillment;

/**
 * Strategy cho loại sản phẩm PHYSICAL_STANDARD.
 * Tạo nhãn vận chuyển và trừ kho hàng.
 */
public class PhysicalStandardFulfillmentStrategy implements FulfillmentStrategy {

    @Override
    public void fulfill(OrderItem item, User customer) {
        // Tạo nhãn vận chuyển tiêu chuẩn
        System.out.println("Generating shipping label for standard delivery...");
        // Trừ tồn kho tại kho hàng
        System.out.println("Deducting inventory in warehouse for item: " + item.getProductId());
    }
}
