package com.ecommerce.data_generator;

import java.math.BigDecimal;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.MemoryUsage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.datafaker.Faker;

public class DataGenerator {

    private static final int BATCH_SIZE = 100_000;
    private static final int DEMO_ROW_COUNT = 50_000;
    private static final int DEMO_BATCH_SIZE = 10_000;
    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ─────────────────────────────────────────────────────────────────────
    // USERS  — email, phone, full_name, created_at
    // ─────────────────────────────────────────────────────────────────────
    public static List<Integer> insertUsers(Connection conn, int count) throws SQLException {
        // FIX: "name" → "full_name", khớp đúng thứ tự cột schema
        String sql = "INSERT INTO users(email, phone, full_name, created_at) VALUES(?,?,?,?)";
        List<Integer> userIds = new ArrayList<>(count);
        long runId = System.currentTimeMillis();
        int phoneSeed = (int) (runId % 90_000_000);

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 1; i <= count; i++) {
                ps.setString(1, "user_" + runId + "_" + i + "@gmail.com");
                ps.setString(2, String.format("09%08d", (phoneSeed + i) % 100_000_000));
                ps.setString(3, "User_" + runId + "_" + i);
                ps.setString(4, randomDateTime());  // random thay vì hardcode 2023-01-01
                ps.addBatch();

                if (i % BATCH_SIZE == 0) executeBatch(conn, ps, userIds);
            }
            executeBatch(conn, ps, userIds);
        }

        System.out.println("Users done: " + userIds.size());
        return userIds;
    }

    public static void insertUsersSingle(Connection conn, int count) throws SQLException {
        String sql = "INSERT INTO users(email, phone, full_name, created_at) VALUES(?,?,?,?)";
        long runId = System.currentTimeMillis();
        int phoneSeed = (int) (runId % 90_000_000);
        long start = System.currentTimeMillis();

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= count; i++) {
                ps.setString(1, "single_user_" + runId + "_" + i + "@gmail.com");
                ps.setString(2, String.format("09%08d", (phoneSeed + i) % 100_000_000));
                ps.setString(3, "Single_User_" + runId + "_" + i);
                ps.setString(4, randomDateTime());
                ps.executeUpdate();

                if (i % DEMO_BATCH_SIZE == 0) {
                    conn.commit();
                    printProgress("Single insert users", i, 10_000);
                }
            }

            if (count % DEMO_BATCH_SIZE != 0) {
                conn.commit();
            }
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }

        System.out.printf("Single insert users done: %d rows in %d ms%n",
                count, System.currentTimeMillis() - start);
    }

    public static void insertUsersBatchDemo(Connection conn, int count) throws SQLException {
        String sql = "INSERT INTO users(email, phone, full_name, created_at) VALUES(?,?,?,?)";
        long runId = System.currentTimeMillis();
        int phoneSeed = (int) (runId % 90_000_000);
        long start = System.currentTimeMillis();

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= count; i++) {
                ps.setString(1, "batch_user_" + runId + "_" + i + "@gmail.com");
                ps.setString(2, String.format("09%08d", (phoneSeed + i) % 100_000_000));
                ps.setString(3, "Batch_User_" + runId + "_" + i);
                ps.setString(4, randomDateTime());
                ps.addBatch();

                if (i % DEMO_BATCH_SIZE == 0) {
                    ps.executeBatch();
                    conn.commit();
                    printProgress("Batch insert users", i, 10_000);
                }
            }

            if (count % DEMO_BATCH_SIZE != 0) {
                ps.executeBatch();
                conn.commit();
            }
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }

        System.out.printf("Batch insert users done: %d rows in %d ms%n",
                count, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────────────
    // CATEGORIES — parent_id, category_name, level, is_active
    // 3-tầng: 10 + 50 + 450 = 510 rows ≈ 500
    // ─────────────────────────────────────────────────────────────────────
    public static List<Integer> insertCategories(Connection conn) throws SQLException {
        String sql = "INSERT INTO categories(parent_id, category_name, level, is_active) VALUES(?,?,?,?)";
        List<Integer> allIds = new ArrayList<>();

        // Tầng 1 — 10 root
        String[] roots = {
            "Electronics", "Clothing", "Food & Beverage", "Books", "Sports",
            "Beauty", "Toys", "Furniture", "Automotive", "Health"
        };

        // Tầng 2 — 5 con mỗi root → 50 tổng
        String[][] subs = {
            {"Phones", "Laptops", "Tablets", "Cameras", "Audio"},
            {"Men", "Women", "Kids", "Shoes", "Accessories"},
            {"Fresh Food", "Drinks", "Snacks", "Dairy", "Bakery"},
            {"Fiction", "Non-Fiction", "Education", "Comics", "Magazines"},
            {"Outdoor", "Gym", "Team Sports", "Water Sports", "Cycling"},
            {"Skincare", "Makeup", "Perfume", "Hair Care", "Nail Care"},
            {"Action Figures", "Board Games", "Dolls", "Educational", "Outdoor Toys"},
            {"Living Room", "Bedroom", "Kitchen", "Office", "Garden"},
            {"Car Parts", "Car Accessories", "Car Tools", "Car Electronics", "Car Care"},
            {"Vitamins", "Medical Devices", "Personal Care", "Fitness", "Wellness"}
        };

        // Tầng 3 — 9 suffix mỗi tầng-2 → 450 tổng
        String[] suffixes = {
            "- Basic", "- Standard", "- Premium",
            "- Budget", "- Pro", "- Lite",
            "- New", "- Used", "- Refurbished"
        };

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Tầng 1
            for (String name : roots) {
                ps.setNull(1, Types.INTEGER);   // parent_id = NULL
                ps.setString(2, name);
                ps.setByte(3, (byte) 1);
                ps.setBoolean(4, true);
                ps.addBatch();
            }
            List<Integer> level1Ids = executeBatchGetIds(conn, ps);
            allIds.addAll(level1Ids);

            // Tầng 2
            List<Integer> level2Ids   = new ArrayList<>();
            List<String>  level2Names = new ArrayList<>();
            for (int i = 0; i < level1Ids.size(); i++) {
                for (String sub : subs[i]) {
                    ps.setInt(1, level1Ids.get(i));
                    ps.setString(2, sub);
                    ps.setByte(3, (byte) 2);
                    ps.setBoolean(4, true);
                    ps.addBatch();
                    level2Names.add(sub);   // giữ tên để build tầng 3
                }
            }
            level2Ids.addAll(executeBatchGetIds(conn, ps));
            allIds.addAll(level2Ids);

            // Tầng 3
            for (int i = 0; i < level2Ids.size(); i++) {
                for (String suffix : suffixes) {
                    ps.setInt(1, level2Ids.get(i));
                    ps.setString(2, level2Names.get(i) + suffix);
                    ps.setByte(3, (byte) 3);
                    ps.setBoolean(4, true);
                    ps.addBatch();
                }
            }
            allIds.addAll(executeBatchGetIds(conn, ps));
        }

        System.out.println("Categories done: " + allIds.size()); // 510
        return allIds;
    }

    // ─────────────────────────────────────────────────────────────────────
    // PRODUCTS — category_id, product_name, original_price, quantity, created_at, is_active
    // ─────────────────────────────────────────────────────────────────────
    public static List<Integer> insertProducts(Connection conn, int count, List<Integer> categoryIds)
            throws SQLException {
        Faker faker = new Faker();
        // FIX: đổi tên cột + thêm category_id (FK), is_active; bỏ category (text)
        String sql = "INSERT INTO products(category_id, product_name, original_price, quantity, created_at, is_active) "
                   + "VALUES(?,?,?,?,?,?)";
        List<Integer> productIds = new ArrayList<>(count);

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 1; i <= count; i++) {
                ps.setInt(1, randomFrom(categoryIds));
                ps.setString(2, faker.commerce().productName());
                ps.setBigDecimal(3, randomPrice());     // DECIMAL(12,2)
                ps.setInt(4, RANDOM.nextInt(1_000));
                ps.setString(5, randomDateTime());
                ps.setBoolean(6, RANDOM.nextInt(10) != 0); // 90% active
                ps.addBatch();

                if (i % BATCH_SIZE == 0) executeBatch(conn, ps, productIds);
            }
            executeBatch(conn, ps, productIds);
        }

        System.out.println("Products done: " + productIds.size());
        return productIds;
    }

    // ─────────────────────────────────────────────────────────────────────
    // ORDERS — user_id, status, created_at
    // ─────────────────────────────────────────────────────────────────────
    public static List<Integer> insertOrders(Connection conn, int count, List<Integer> userIds)
            throws SQLException {
        if (userIds.isEmpty()) throw new IllegalArgumentException("No users.");

        // FIX 1: bỏ order_date, total_amount — không có trong schema
        // FIX 2: giá trị ENUM phải lowercase, đúng với định nghĩa
        String[] statuses = {"pending", "confirmed", "shipping", "delivered", "cancelled"};
        String sql = "INSERT INTO orders(user_id, status, created_at) VALUES(?,?,?)";
        List<Integer> orderIds = new ArrayList<>(count);
        long start = System.currentTimeMillis();

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 1; i <= count; i++) {
                ps.setInt(1, randomFrom(userIds));
                ps.setString(2, statuses[RANDOM.nextInt(statuses.length)]);
                ps.setString(3, randomDateTime());
                ps.addBatch();

                if (i % BATCH_SIZE == 0) {
                    executeBatch(conn, ps, orderIds);
                    printProgress("Orders", i, 500_000);
                }
            }
            executeBatch(conn, ps, orderIds);
        }

        System.out.printf("Orders done: %d in %d ms%n",
                orderIds.size(), System.currentTimeMillis() - start);
        return orderIds;
    }

    // ─────────────────────────────────────────────────────────────────────
    // ORDER_ITEMS — order_id, product_id, quantity, unit_price, created_at
    // ─────────────────────────────────────────────────────────────────────
    public static void insertOrderItems(Connection conn, int count,
                                        List<Integer> orderIds, List<Integer> productIds)
            throws SQLException {
        if (orderIds.isEmpty() || productIds.isEmpty()) {
            throw new IllegalArgumentException("No orders or products.");
        }

        // FIX: thêm created_at — cột NOT NULL không có DEFAULT, bắt buộc phải insert
        String sql = "INSERT INTO order_items(order_id, product_id, quantity, unit_price, created_at) "
                   + "VALUES(?,?,?,?,?)";
        long start = System.currentTimeMillis();

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= count; i++) {
                ps.setInt(1, randomFrom(orderIds));
                ps.setInt(2, randomFrom(productIds));
                ps.setInt(3, RANDOM.nextInt(10) + 1);
                ps.setBigDecimal(4, randomPrice());
                ps.setString(5, randomDateTime());  // NOT NULL — phải có
                ps.addBatch();

                if (i % BATCH_SIZE == 0) {
                    ps.executeBatch();
                    conn.commit();
                    printProgress("Order items", i, 1_000_000);
                }
            }
            ps.executeBatch();
            conn.commit();
        }

        System.out.printf("Order items done: %d in %d ms%n",
                count, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) throws SQLException {
        resetPeakMemoryUsage();

        if (args.length == 1 && "single-users-50000".equalsIgnoreCase(args[0])) {
            try (Connection conn = DBConnection.getConnection()) {
                insertUsersSingle(conn, DEMO_ROW_COUNT);
            }
            printPeakMemoryUsage();
            System.out.println("=== DONE ===");
            return;
        }

        if (args.length == 1 && "batch-users-50000".equalsIgnoreCase(args[0])) {
            try (Connection conn = DBConnection.getConnection()) {
                insertUsersBatchDemo(conn, DEMO_ROW_COUNT);
            }
            printPeakMemoryUsage();
            System.out.println("=== DONE ===");
            return;
        }

        RunConfig config = RunConfig.fromArgs(args);

        try (Connection conn = DBConnection.getConnection()) {
            List<Integer> userIds     = insertUsers(conn, config.users());
            List<Integer> categoryIds = insertCategories(conn);                          // THÊM MỚI
            List<Integer> productIds  = insertProducts(conn, config.products(), categoryIds); // truyền categoryIds
            List<Integer> orderIds    = insertOrders(conn, config.orders(), userIds);
            insertOrderItems(conn, config.orderItems(), orderIds, productIds);
        }

        printPeakMemoryUsage();
        System.out.println("=== DONE ===");
    }

    // ─────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────
    private static void executeBatch(Connection conn, PreparedStatement ps, List<Integer> ids)
            throws SQLException {
        ps.executeBatch();
        try (ResultSet rs = ps.getGeneratedKeys()) {
            while (rs.next()) ids.add(rs.getInt(1));
        }
        conn.commit();
    }

    /** Variant dùng cho insertCategories — trả về list thay vì append vào có sẵn */
    private static List<Integer> executeBatchGetIds(Connection conn, PreparedStatement ps)
            throws SQLException {
        List<Integer> ids = new ArrayList<>();
        ps.executeBatch();
        try (ResultSet rs = ps.getGeneratedKeys()) {
            while (rs.next()) ids.add(rs.getInt(1));
        }
        conn.commit();
        return ids;
    }

    private static int randomFrom(List<Integer> ids) {
        return ids.get(RANDOM.nextInt(ids.size()));
    }

    private static void printProgress(String label, int current, int interval) {
        if (current % interval == 0) System.out.println(label + ": " + current + " rows...");
    }

    private static void resetPeakMemoryUsage() {
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            try {
                pool.resetPeakUsage();
            } catch (UnsupportedOperationException ignored) {
                // Some JVM memory pools do not support peak reset.
            }
        }
    }

    private static void printPeakMemoryUsage() {
        long peakHeapBytes = 0L;
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            if (pool.getType() != MemoryType.HEAP) {
                continue;
            }

            MemoryUsage peakUsage = pool.getPeakUsage();
            if (peakUsage != null && peakUsage.getUsed() > 0) {
                peakHeapBytes += peakUsage.getUsed();
            }
        }

        System.out.printf("Peak heap memory: %.2f MB%n", peakHeapBytes / (1024.0 * 1024.0));
    }

    /** Random datetime trong khoảng 2023–2024 */
    private static String randomDateTime() {
        return LocalDateTime.of(
            2023 + RANDOM.nextInt(2),
            RANDOM.nextInt(12) + 1,
            RANDOM.nextInt(28) + 1,
            RANDOM.nextInt(24),
            RANDOM.nextInt(60),
            RANDOM.nextInt(60)
        ).format(FMT);
    }

    /** Giá: 10,000 – 50,010,000 VND, làm tròn đến nghìn đồng */
    private static BigDecimal randomPrice() {
        long price = (10 + RANDOM.nextInt(50_000)) * 1_000L;
        return BigDecimal.valueOf(price);
    }

    // ─────────────────────────────────────────────────────────────────────
    // CONFIG
    // ─────────────────────────────────────────────────────────────────────
    private record RunConfig(int users, int products, int orders, int orderItems) {

        private static RunConfig fromArgs(String[] args) {
            if (args.length == 1 && "smoke".equalsIgnoreCase(args[0])) {
                return new RunConfig(10, 20, 50, 100);
            }
            if (args.length == 4) {
                return new RunConfig(
                    parseCount(args[0], "users"),
                    parseCount(args[1], "products"),
                    parseCount(args[2], "orders"),
                    parseCount(args[3], "orderItems")
                );
            }
            if (args.length != 0) {
                throw new IllegalArgumentException(
                    "Usage: DataGenerator smoke | single-users-50000 | batch-users-50000 | "
                    + "<users> <products> <orders> <orderItems>"
                );
            }
            // FIX: default đúng với target schema
            return new RunConfig(500_000, 200_000, 5_000_000, 12_000_000);
        }

        private static int parseCount(String value, String name) {
            int count = Integer.parseInt(value);
            if (count < 0) throw new IllegalArgumentException(name + " must be >= 0");
            return count;
        }
    }
}
