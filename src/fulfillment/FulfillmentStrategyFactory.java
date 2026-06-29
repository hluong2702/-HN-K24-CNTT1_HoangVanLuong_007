// File: FulfillmentStrategyFactory.java
// Factory ánh xạ loại sản phẩm (String) → Strategy tương ứng
// Khi thêm loại sản phẩm mới: chỉ cần đăng ký thêm tại đây + tạo class mới

package fulfillment;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory cung cấp FulfillmentStrategy phù hợp dựa trên productType.
 *
 * Nguyên tắc:
 * - OrderFulfillmentService chỉ hỏi factory "cho tôi strategy của loại X"
 * - Factory hoàn toàn chịu trách nhiệm biết loại nào dùng strategy nào
 * - Thêm loại mới: tạo class mới + đăng ký 1 dòng trong registerStrategies()
 */
public class FulfillmentStrategyFactory {

    // Registry: productType → strategy instance
    private final Map<String, FulfillmentStrategy> strategyRegistry = new HashMap<>();

    public FulfillmentStrategyFactory() {
        registerStrategies();
    }

    /**
     * Đăng ký tất cả strategy đã biết.
     * Khi thêm loại sản phẩm mới, chỉ cần thêm 1 dòng tại đây.
     */
    private void registerStrategies() {
        strategyRegistry.put("DIGITAL_COURSE",      new DigitalCourseFulfillmentStrategy());
        strategyRegistry.put("PHYSICAL_STANDARD",   new PhysicalStandardFulfillmentStrategy());
        strategyRegistry.put("PHYSICAL_FRAGILE",    new PhysicalFragileFulfillmentStrategy());
        // ✅ Thêm loại mới: chỉ cần 1 dòng dưới đây, OrderFulfillmentService không đổi
        strategyRegistry.put("SUBSCRIPTION_SERVICE", new SubscriptionServiceFulfillmentStrategy());
    }

    /**
     * Lấy strategy cho loại sản phẩm.
     *
     * @param productType Loại sản phẩm (VD: "DIGITAL_COURSE")
     * @return FulfillmentStrategy tương ứng
     * @throws UnsupportedProductTypeException nếu loại chưa được hỗ trợ
     */
    public FulfillmentStrategy getStrategy(String productType) {
        FulfillmentStrategy strategy = strategyRegistry.get(productType);
        if (strategy == null) {
            throw new UnsupportedProductTypeException(
                "Product type not supported for fulfillment: " + productType
            );
        }
        return strategy;
    }
}
