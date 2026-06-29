# Hackathon AI Application in Action — Đề 007

> **Báo cáo đầy đủ** gồm: Mục tiêu kỹ thuật · Lịch sử Prompt · Phân tích lỗi AI · Code giải pháp

---

## Cấu trúc repository

```
hackathon/
├── src/
│   ├── fulfillment/          # Phần 1: OrderFulfillmentService tái cấu trúc
│   │   ├── FulfillmentStrategy.java
│   │   ├── DigitalCourseFulfillmentStrategy.java
│   │   ├── PhysicalStandardFulfillmentStrategy.java
│   │   ├── PhysicalFragileFulfillmentStrategy.java
│   │   ├── SubscriptionServiceFulfillmentStrategy.java  ← loại mới, không sửa service
│   │   ├── FulfillmentStrategyFactory.java
│   │   ├── UnsupportedProductTypeException.java
│   │   └── OrderFulfillmentService.java
│   └── exception/            # Phần 2: Global Exception Handler AOP
│       ├── ErrorResponse.java
│       └── GlobalExceptionHandler.java
├── docs/
│   └── erd_diagram.mmd       # Phần 3: ERD Mermaid
└── README.md                 # Báo cáo này
```

---

# PHẦN 1 — Tái cấu trúc hệ thống với Strategy Pattern

## Mục tiêu kỹ thuật

Áp dụng **Strategy Pattern** kết hợp **Factory Pattern** để:
- Tách biệt hoàn toàn logic xử lý từng loại sản phẩm khỏi `OrderFulfillmentService`
- Tuân thủ **Open/Closed Principle**: mở để mở rộng (thêm class mới), đóng để sửa đổi (không chạm vào service)
- Mỗi loại sản phẩm là một class độc lập, dễ test và bảo trì riêng lẻ

## Lịch sử Prompt (Prompt Chain)

### Prompt 1 — Phân tích vấn đề

```
Role:
Bạn là Java Architect Senior với 10+ năm kinh nghiệm E-commerce.

Context:
OrderFulfillmentService có chuỗi if-else vi phạm Open/Closed Principle.
Mỗi lần thêm loại sản phẩm mới đều phải sửa trực tiếp processOrder.

Task:
Phân tích đoạn code, xác định vi phạm SOLID nào đang xảy ra và đề xuất
Design Pattern phù hợp nhất để giải quyết.

Input: [code gốc OrderFulfillmentService]

Constraints:
- Giải thích bằng tiếng Việt
- Liệt kê cụ thể từng vi phạm với dòng code tương ứng

Output Format:
1. Danh sách vi phạm SOLID
2. Design Pattern đề xuất + lý do
3. Sơ đồ kiến trúc dạng text
```

**Kết quả Prompt 1:** AI xác định vi phạm OCP và SRP, đề xuất Strategy Pattern + Factory Pattern.

---

### Prompt 2 — Sinh code tái cấu trúc

```
Role:
Bạn là Java Architect Senior với 10+ năm kinh nghiệm E-commerce.

Context:
Đã xác định cần dùng Strategy Pattern + Factory để tái cấu trúc.

Task:
Viết đầy đủ code Java:
1. Interface FulfillmentStrategy với method fulfill(OrderItem item, User customer)
2. DigitalCourseFulfillmentStrategy, PhysicalStandardFulfillmentStrategy,
   PhysicalFragileFulfillmentStrategy
3. FulfillmentStrategyFactory: map String productType → FulfillmentStrategy
4. Refactor OrderFulfillmentService dùng factory, KHÔNG còn if-else
5. Thêm SubscriptionServiceFulfillmentStrategy để chứng minh OCP

Input: [code gốc + sơ đồ kiến trúc từ Prompt 1]

Constraints:
- Java thuần, không framework ngoài
- Comment tiếng Việt
- Mỗi class trong code block riêng với comment tên file
- Giữ nguyên signature processOrder

Output Format:
Mỗi file trong code block riêng, theo thứ tự:
interface → implementations → factory → service → loại mới
```

**Kết quả Prompt 2:** AI sinh ra code nhưng còn một lỗi (xem Phân tích lỗi AI bên dưới).

---

### Prompt 3 — Sửa lỗi và hoàn thiện

```
Task:
Sửa lỗi trong FulfillmentStrategyFactory: getStrategy() đang trả về null
thay vì throw UnsupportedProductTypeException khi type không hợp lệ.
Tạo thêm class UnsupportedProductTypeException extends RuntimeException.
```

## Phân tích lỗi AI (lần sinh code đầu tiên)

**Lỗi phát hiện:** Ở lần đầu, AI sinh ra `FulfillmentStrategyFactory.getStrategy()` trả về `null` khi không tìm thấy strategy:

```java
// ❌ Code AI sinh lần đầu — lỗi tiềm ẩn (Null Pointer Exception)
public FulfillmentStrategy getStrategy(String productType) {
    return strategyRegistry.get(productType); // trả null nếu không có
}
```

**Tại sao sai:** Caller (`OrderFulfillmentService`) gọi `strategy.fulfill()` ngay sau đó mà không kiểm tra null → `NullPointerException` tại runtime, message lỗi mơ hồ, khó debug.

**Cách khắc phục:** Prompt 3 yêu cầu AI throw exception có ý nghĩa nghiệp vụ rõ ràng:

```java
// ✅ Code sau khi sửa
public FulfillmentStrategy getStrategy(String productType) {
    FulfillmentStrategy strategy = strategyRegistry.get(productType);
    if (strategy == null) {
        throw new UnsupportedProductTypeException(
            "Product type not supported for fulfillment: " + productType
        );
    }
    return strategy;
}
```

## Sơ đồ kiến trúc

```
┌─────────────────────────────────────────────────────────────┐
│                   OrderFulfillmentService                    │
│  processOrder(order, customer)                              │
│       │                                                     │
│       └──► FulfillmentStrategyFactory.getStrategy(type)     │
└──────────────────────┬──────────────────────────────────────┘
                       │ trả về
         ┌─────────────▼──────────────┐
         │    <<interface>>           │
         │   FulfillmentStrategy      │
         │  + fulfill(item, customer) │
         └──┬──────┬──────┬───────┬──┘
            │      │      │       │
     ┌──────▼─┐ ┌──▼───┐ ┌▼────┐ ┌▼──────────────────┐
     │Digital │ │Phys. │ │Phys.│ │SubscriptionService │ ← MỚI
     │Course  │ │Stand.│ │Frag.│ │(không sửa service) │
     └────────┘ └──────┘ └─────┘ └────────────────────┘
```

**Tại sao không cần sửa `processOrder` khi thêm loại mới:**
Vòng lặp trong `processOrder` chỉ gọi `factory.getStrategy(type)` rồi `strategy.fulfill()`. Nó không biết và không cần biết có bao nhiêu loại sản phẩm tồn tại. Logic phân loại hoàn toàn nằm trong `FulfillmentStrategyFactory`. Thêm loại mới = tạo class implement `FulfillmentStrategy` + đăng ký 1 dòng trong factory.

---

# PHẦN 2 — Debugging bảo mật và xử lý lỗi hệ thống

## Mục tiêu kỹ thuật

Dùng **AOP (Aspect-Oriented Programming)** thông qua `@RestControllerAdvice` để:
- Bắt `DataIntegrityViolationException` tập trung tại một điểm duy nhất
- Trả về HTTP 409 với JSON chuẩn thay vì HTTP 500 + stack trace
- Che giấu hoàn toàn thông tin cấu trúc database khỏi response

## Lịch sử Prompt (Prompt Chain)

### Prompt 1 — Phân tích root cause

```
Role:
Bạn là Spring Boot Security Engineer chuyên exception handling.

Context:
Spring Boot + MySQL: đăng ký trùng email → server trả HTTP 500 + full stack trace.
Stack trace lộ tên constraint uk_user_email và cấu trúc database.

Task:
Phân tích root cause tại sao Spring Boot trả HTTP 500 thay vì 409,
và đề xuất giải pháp sử dụng AOP.

Input: [stack trace DataIntegrityViolationException]

Output Format:
1. Root cause analysis
2. Giải pháp đề xuất với kiến trúc tổng thể
```

### Prompt 2 — Sinh code GlobalExceptionHandler

```
Task:
Viết GlobalExceptionHandler dùng @RestControllerAdvice + @ExceptionHandler.
Bắt DataIntegrityViolationException, parse constraint name để xác định field.
Trả về ErrorResponse JSON: {"error": "DUPLICATE_DATA", "message": "...", "field": "..."}

Constraints:
- Spring Boot 3.x, Java 17+
- Không lộ SQL/table name trong response
- Xử lý uk_user_email và uk_user_username
- Format JSON nhất quán cho mọi lỗi
```

### Prompt 3 — Bổ sung fallback handler và giải thích AOP

```
Task:
Thêm @ExceptionHandler(Exception.class) làm handler dự phòng.
Giải thích tại sao KHÔNG nên dùng try-catch rải rác trong service layer.
```

## Phân tích lỗi AI (lần sinh code đầu tiên)

**Lỗi phát hiện:** AI ban đầu parse constraint name bằng regex phức tạp dễ sai khi format message thay đổi giữa các phiên bản MySQL:

```java
// ❌ Code AI sinh lần đầu — dùng regex, dễ vỡ
Pattern pattern = Pattern.compile("for key '([^']+)'");
Matcher matcher = pattern.matcher(constraintMessage);
String constraintKey = matcher.find() ? matcher.group(1) : "";
```

**Tại sao sai:** MySQL 5.x và 8.x có format message khác nhau. Regex bắt tên key raw (`uk_user_email`) nhưng ở một số cấu hình driver lại trả về dạng `users.uk_user_email`. Dễ miss case, code giòn.

**Cách khắc phục:** Dùng `contains()` đơn giản, robust hơn:

```java
// ✅ Sau khi sửa — đơn giản, bền vững
if (constraintMessage.contains("uk_user_email"))    return "email";
if (constraintMessage.contains("uk_user_username")) return "username";
```

## Root Cause Analysis

**Tại sao HTTP 500 thay vì 409?**

1. `userRepository.save(newUser)` → JPA/Hibernate thực thi SQL INSERT
2. MySQL phát hiện vi phạm UNIQUE constraint → ném `SQLIntegrityConstraintViolationException`
3. Hibernate bắt và wrap thành `ConstraintViolationException`
4. Spring Data JPA bắt và wrap tiếp thành `DataIntegrityViolationException` (unchecked)
5. Không có handler nào bắt `DataIntegrityViolationException` → Spring's `DefaultHandlerExceptionResolver` không xử lý được
6. Spring Boot tự fallback về HTTP 500 + toàn bộ stack trace

**Tại sao KHÔNG dùng try-catch rải rác:**

- **Vi phạm DRY:** Logic xử lý lỗi phải copy-paste vào mọi hàm `save()` trong toàn bộ service layer
- **Vi phạm SRP:** Service class phải lo cả nghiệp vụ lẫn trình bày lỗi
- **Thiếu nhất quán:** Mỗi developer viết message lỗi khác nhau, format JSON khác nhau
- **Rủi ro bỏ sót:** Developer quên try-catch ở một service mới → lỗ hổng bảo mật còn đó
- **Khó bảo trì:** Muốn thay đổi format JSON lỗi → phải sửa hàng chục nơi

## JSON Response trước và sau khi fix

**Trước (HTTP 500 — nguy hiểm):**
```json
{
  "timestamp": "2026-06-29T10:30:00.000+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "trace": "org.springframework.dao.DataIntegrityViolationException: could not execute statement...\n\tat org.springframework.orm.jpa...\nCaused by: java.sql.SQLIntegrityConstraintViolationException: Duplicate entry 'test@email.com' for key 'uk_user_email'..."
}
```

**Sau (HTTP 409 — an toàn):**
```json
{
  "error": "DUPLICATE_DATA",
  "message": "Email này đã được sử dụng. Vui lòng dùng email khác.",
  "field": "email",
  "timestamp": "2026-06-29T10:30:00"
}
```

---

# PHẦN 3 — Phân tích và Thiết kế EduMentor Platform

## Mục tiêu kỹ thuật

Thiết kế hệ thống **Monolithic Java Web** chuẩn hóa 3NF cho nền tảng kết nối học viên – mentor IT, với đặc biệt chú trọng: junction table cho Skills/Tags và Transaction Isolation chống Double Booking.

## Lịch sử Prompt (Prompt Chain)

### Nhiệm vụ 1 — Tech Stack

**Prompt:**
```
Role:
Bạn là Solution Architect chuyên EdTech, Java Monolithic Web.

Context:
Tổ chức giáo dục cần EduMentor Platform: Monolithic Java Web, 3 role
(Student/Mentor/Admin), quản lý khóa học + kỹ năng, booking 1-on-1
chống Double Booking.

Task:
Đề xuất Tech Stack phù hợp với lý do thuyết phục cho khách hàng
non-technical. Ưu tiên sự ổn định và dễ vận hành với team nhỏ.

Constraints:
- Monolithic (không microservices)
- Giải thích tiếng Việt, ngôn ngữ dễ hiểu cho khách hàng

Output Format:
Bảng: Tầng | Công nghệ | Lý do ngắn gọn
```

**Tech Stack đề xuất:**

| Tầng | Công nghệ | Lý do |
|------|-----------|-------|
| Backend framework | Spring Boot 3.x | Tiêu chuẩn công nghiệp Java, tài liệu phong phú, cộng đồng lớn |
| Ngôn ngữ | Java 17 LTS | Phiên bản hỗ trợ dài hạn, ổn định cho production |
| Database | PostgreSQL 16 | Mạnh về transaction, hỗ trợ SELECT FOR UPDATE tốt cho chống double booking |
| ORM | Spring Data JPA + Hibernate | Giảm boilerplate SQL, tích hợp sẵn Spring Boot |
| Authentication | Spring Security + JWT | Chuẩn ngành, xử lý 3 role dễ dàng với annotation |
| Migration | Flyway | Quản lý version schema database, rollback an toàn |
| Build tool | Maven | Phổ biến, dễ CI/CD |
| Server | Embedded Tomcat (qua Spring Boot) | Không cần cài đặt server riêng, deploy jar đơn giản |
| Cache | Redis | Cache lịch rảnh mentor, giảm tải query cho tính năng hot |

**Lý do thuyết phục khách hàng:** Spring Boot + PostgreSQL là bộ đôi được hàng triệu công ty sử dụng, từ startup đến doanh nghiệp lớn. Với team 3-5 developer, kiến trúc Monolithic dễ debug, deploy và vận hành hơn Microservices. Chi phí infrastructure thấp hơn vì chỉ cần 1 server application thay vì nhiều service độc lập.

**Phản biện:** Điểm yếu duy nhất: khi hệ thống scale lớn (>10,000 concurrent users), Monolithic có thể gặp bottleneck. Tuy nhiên ở giai đoạn đầu, đây là lựa chọn tối ưu về tốc độ phát triển và chi phí.

---

### Nhiệm vụ 2 — Entity Analysis

**Prompt:**
```
Task:
Bóc tách nghiệp vụ EduMentor xác định tất cả Entities cốt lõi.
Đặc biệt: Skills/Tags PHẢI dùng junction table, KHÔNG dùng array
hay JSON column. Thiết kế chuẩn 3NF, tối ưu cho dynamic search.

Output Format:
Mỗi entity: tên, fields với kiểu dữ liệu, ghi chú quan trọng
```

**Danh sách Entities:**

| Entity | Vai trò | Ghi chú quan trọng |
|--------|---------|-------------------|
| `USER` | Tài khoản hệ thống | Chứa role enum, là base cho mọi loại người dùng |
| `MENTOR_PROFILE` | Thông tin chi tiết mentor | FK → USER, 1-1 relationship |
| `STUDENT_PROFILE` | Thông tin chi tiết học viên | FK → USER, 1-1 relationship |
| `SKILL` | Kỹ năng/công nghệ (master data) | Bảng độc lập, không phụ thuộc entity nào |
| `MENTOR_SKILL` | **Junction table** Mentor ↔ Skill | Lưu thêm level và years_experience |
| `COURSE` | Khóa học video | FK → MENTOR_PROFILE |
| `COURSE_SKILL` | **Junction table** Course ↔ Skill | Cho phép 1 khóa học tag nhiều kỹ năng |
| `AVAILABILITY_SLOT` | Khung giờ rảnh của mentor | FK → MENTOR_PROFILE, có flag `is_booked` |
| `BOOKING` | Lịch học 1-on-1 | FK → AVAILABILITY_SLOT (UNIQUE — chống double booking) |
| `BOOKING_SKILL` | **Junction table** Booking ↔ Skill | Kỹ năng học viên muốn focus trong buổi học |
| `REVIEW` | Đánh giá sau buổi học | FK → BOOKING (UNIQUE — mỗi booking chỉ 1 review) |

**Lý do dùng junction table cho Skills thay vì array:**
- Array/JSON column không thể index → tìm kiếm "mentor biết Spring Boot" sẽ phải full table scan
- Junction table cho phép `WHERE skill_id = ?` với index → O(log n)
- Có thể thêm metadata vào quan hệ (level, years_experience) — array không làm được
- Chuẩn hóa 3NF: không có repeating groups

---

### Nhiệm vụ 3 — ERD Diagram

**Prompt:**
```
Task:
Tạo mã Mermaid erDiagram cho tất cả entities đã phân tích.
Ghi rõ cardinality (||--o{, ||--o|...).
Ghi chú Transaction Isolation level cho phần booking.

Constraints:
- Cú pháp Mermaid erDiagram
- Đầy đủ PK, FK, kiểu dữ liệu
```

**Mã ERD (xem file `docs/erd_diagram.mmd`):**

```mermaid
erDiagram
    USER {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        enum role "STUDENT, MENTOR, ADMIN"
        boolean is_active
        datetime created_at
        datetime updated_at
    }

    MENTOR_PROFILE {
        bigint id PK
        bigint user_id FK UK
        text bio
        varchar title
        varchar avatar_url
        decimal hourly_rate
        varchar timezone
        boolean is_verified
    }

    SKILL {
        bigint id PK
        varchar name UK
        varchar slug UK
        varchar category
        boolean is_active
    }

    MENTOR_SKILL {
        bigint id PK
        bigint mentor_profile_id FK
        bigint skill_id FK
        enum level "BEGINNER, INTERMEDIATE, EXPERT"
        int years_experience
    }

    COURSE {
        bigint id PK
        bigint mentor_profile_id FK
        varchar title
        text description
        decimal price
        enum status "DRAFT, PUBLISHED, ARCHIVED"
    }

    COURSE_SKILL {
        bigint id PK
        bigint course_id FK
        bigint skill_id FK
    }

    AVAILABILITY_SLOT {
        bigint id PK
        bigint mentor_profile_id FK
        datetime start_time
        datetime end_time
        boolean is_booked
    }

    BOOKING {
        bigint id PK
        bigint student_profile_id FK
        bigint availability_slot_id FK UK
        bigint mentor_profile_id FK
        enum status "PENDING, CONFIRMED, CANCELLED, COMPLETED"
        datetime booked_at
        varchar meeting_link
    }

    REVIEW {
        bigint id PK
        bigint booking_id FK UK
        int rating "1-5"
        text comment
        datetime created_at
    }

    USER ||--o| MENTOR_PROFILE : "has"
    USER ||--o| STUDENT_PROFILE : "has"
    MENTOR_PROFILE ||--o{ MENTOR_SKILL : "teaches"
    SKILL ||--o{ MENTOR_SKILL : "used_in"
    MENTOR_PROFILE ||--o{ COURSE : "creates"
    COURSE ||--o{ COURSE_SKILL : "covers"
    SKILL ||--o{ COURSE_SKILL : "tagged_in"
    MENTOR_PROFILE ||--o{ AVAILABILITY_SLOT : "opens"
    AVAILABILITY_SLOT ||--o| BOOKING : "booked_as"
    BOOKING ||--o| REVIEW : "reviewed_by"
```

## Transaction Isolation cho Booking — Chống Double Booking

**Vấn đề:** Hai học viên A và B cùng lúc đặt khung giờ 10:00-11:00 của mentor X:
1. A đọc: `is_booked = false` → OK
2. B đọc: `is_booked = false` → OK (đọc cùng lúc trước khi A commit)
3. A update: `is_booked = true`, tạo BOOKING → commit
4. B update: `is_booked = true`, tạo BOOKING → commit ← **Double Booking!**

**Giải pháp — SELECT FOR UPDATE (Pessimistic Locking):**

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public Booking createBooking(Long slotId, Long studentId) {
    // Lock row này lại, transaction khác phải chờ
    AvailabilitySlot slot = slotRepository.findByIdWithLock(slotId);
    
    if (slot.isBooked()) {
        throw new SlotAlreadyBookedException("Khung giờ này đã được đặt");
    }
    
    slot.setBooked(true);
    slotRepository.save(slot);
    
    Booking booking = new Booking(slotId, studentId);
    return bookingRepository.save(booking);
}
// Khi transaction commit → lock được giải phóng
// B lúc này mới đọc được, thấy is_booked = true → throw exception
```

```java
// BookingRepository
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT s FROM AvailabilitySlot s WHERE s.id = :id")
Optional<AvailabilitySlot> findByIdWithLock(@Param("id") Long id);
```

**Isolation Level chọn:** `READ_COMMITTED` — đủ để chống dirty read, và kết hợp với `SELECT FOR UPDATE` (row-level lock) để chống double booking. Không cần `SERIALIZABLE` (tốn performance hơn và dễ deadlock hơn trong trường hợp này).

---
