// File: PhysicalFragileFulfillmentStrategy.java
// Xử lý hoàn tất đơn hàng cho sản phẩm vật lý dễ vỡ

package fulfillment;

/**
 * Strategy cho loại sản phẩm PHYSICAL_FRAGILE.
 * Đóng gói đặc biệt, đặt courier chuyên biệt và mua bảo hiểm vận chuyển.
 */
public class PhysicalFragileFulfillmentStrategy implements FulfillmentStrategy {

    @Override
    public void fulfill(OrderItem item, User customer) {
        // Áp dụng đóng gói xốp bong bóng đặc biệt
        System.out.println("Applying special bubble wrap packaging...");
        // Đặt courier chuyên vận chuyển hàng dễ vỡ
        System.out.println("Booking specialized fragile courier for item: " + item.getProductId());
        // Thêm bảo hiểm vận chuyển
        System.out.println("Adding extra shipping insurance...");
    }
}
