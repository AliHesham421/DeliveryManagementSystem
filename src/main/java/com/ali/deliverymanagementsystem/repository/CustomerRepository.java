package com.ali.deliverymanagementsystem.repository;

import com.ali.deliverymanagementsystem.dto.*;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int loginCustomer(String username, String password) {
        String sql = "SELECT dbo.CustomerLoginValidation(?, ?)";
        return jdbcTemplate.queryForObject(sql, Integer.class, username, password);
    }

    public Integer getCustomerIdByUsername(String username) {
        return jdbcTemplate.queryForObject("SELECT dbo.h_GetUserId(?)", Integer.class, username);
    }

    public CustomerAccountDTO getCustomerAccount(Integer customerId) {
        String sql = """
            SELECT u.user_id AS customer_id, u.first_name, u.middle_name, u.last_name,
                   u.username, u.email, u.dob,
                   (SELECT TOP 1 phone FROM User_Phone WHERE user_id = u.user_id ORDER BY phone) AS phone
            FROM Users u INNER JOIN Customer c ON c.customer_id = u.user_id
            WHERE u.user_id = ?
            """;
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            CustomerAccountDTO account = new CustomerAccountDTO();
            account.setCustomerId(rs.getInt("customer_id"));
            account.setFirstName(rs.getString("first_name"));
            account.setMiddleName(rs.getString("middle_name"));
            account.setLastName(rs.getString("last_name"));
            account.setUsername(rs.getString("username"));
            account.setEmail(rs.getString("email"));
            account.setPhone(rs.getString("phone"));
            Date dob = rs.getDate("dob");
            account.setDob(dob == null ? null : dob.toLocalDate());
            return account;
        }, customerId);
    }

    public int updateCustomerProfile(Integer customerId, UpdateCustomerProfileDTO request) {
        String emailCheck = "SELECT COUNT(*) FROM Users WHERE email = ? AND user_id <> ?";
        Integer duplicateEmail = jdbcTemplate.queryForObject(emailCheck, Integer.class, request.getEmail(), customerId);
        if (duplicateEmail != null && duplicateEmail > 0) return -2;

        int updated = jdbcTemplate.update(
                "UPDATE Users SET first_name = ?, middle_name = ?, last_name = ?, email = ?, dob = ? WHERE user_id = ? AND EXISTS (SELECT 1 FROM Customer WHERE customer_id = ?)",
                request.getFirstName().trim(),
                request.getMiddleName() == null || request.getMiddleName().isBlank() ? null : request.getMiddleName().trim(),
                request.getLastName().trim(), request.getEmail().trim(),
                request.getDob() == null ? null : Date.valueOf(request.getDob()), customerId, customerId);
        if (updated == 0) return -1;

        jdbcTemplate.update("DELETE FROM User_Phone WHERE user_id = ?", customerId);
        jdbcTemplate.update("INSERT INTO User_Phone(user_id, phone) VALUES (?, ?)", customerId, request.getPhone().trim());
        return 0;
    }

    public List<ZoneDTO> getZones() {
        return jdbcTemplate.query("SELECT zone_id, zone_name, delivery_fee FROM dbo.h_ZoneList ORDER BY zone_name", (rs, rowNum) -> {
            ZoneDTO zone = new ZoneDTO();
            zone.setZoneId(rs.getInt("zone_id"));
            zone.setZoneName(rs.getString("zone_name"));
            zone.setDeliveryFee(rs.getBigDecimal("delivery_fee"));
            return zone;
        });
    }

    public List<CatalogProductDTO> getCatalogProducts() {
        String sql = """
            SELECT p.product_id, p.name AS product_name, p.description, p.category,
                   p.price, p.discount_amount, p.price - p.discount_amount AS final_price,
                   b.business_id, b.name AS business_name, b.zone_id, z.zone_name
            FROM Product p
            INNER JOIN Business b ON b.business_id = p.business_id
            INNER JOIN Zone z ON z.zone_id = b.zone_id
            WHERE p.is_available = 1 AND b.status = 'Active'
            ORDER BY b.name, p.name
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CatalogProductDTO product = new CatalogProductDTO();
            product.setProductId(rs.getInt("product_id"));
            product.setProductName(rs.getString("product_name"));
            product.setDescription(rs.getString("description"));
            product.setCategory(rs.getString("category"));
            product.setPrice(rs.getBigDecimal("price"));
            product.setDiscountAmount(rs.getBigDecimal("discount_amount"));
            product.setFinalPrice(rs.getBigDecimal("final_price"));
            product.setBusinessId(rs.getInt("business_id"));
            product.setBusinessName(rs.getString("business_name"));
            product.setZoneId(rs.getInt("zone_id"));
            product.setZoneName(rs.getString("zone_name"));
            return product;
        });
    }

    public int deleteCard(Integer customerId, Integer cardId) {
        Integer owned = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Card WHERE card_id = ? AND customer_id = ?", Integer.class, cardId, customerId);
        if (owned == null || owned == 0) return -1;
        Integer used = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Payment WHERE card_id = ?", Integer.class, cardId);
        if (used != null && used > 0) return -2;
        return jdbcTemplate.update("DELETE FROM Card WHERE card_id = ? AND customer_id = ?", cardId, customerId) == 1 ? 0 : -1;
    }

    public int updateCartQuantity(Integer customerId, Integer cartId, Integer productId, Integer quantity) {
        String sql = """
            UPDATE ci SET quantity = ?
            FROM CartItem ci
            INNER JOIN Cart c ON c.cart_id = ci.cart_id
            INNER JOIN Address a ON a.address_id = c.address_id
            INNER JOIN Product p ON p.product_id = ci.product_id
            INNER JOIN Business b ON b.business_id = p.business_id
            WHERE c.cart_id = ? AND c.customer_id = ? AND ci.product_id = ?
              AND c.status = 'Active' AND a.is_active = 1
              AND p.is_available = 1 AND b.status = 'Active'
              AND a.zone_id = b.zone_id AND ? BETWEEN 1 AND 10
            """;
        return jdbcTemplate.update(sql, quantity, cartId, customerId, productId, quantity) == 1 ? 0 : -1;
    }

    public int changePassword(Integer customerId, ChangePasswordDTO request) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Change_Password(?, ?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, customerId);
                statement.setString(3, request.getOldPassword());
                statement.setString(4, request.getNewPassword());
                statement.setString(5, request.getNewPasswordRepeat());
                statement.registerOutParameter(6, Types.BIT);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }

    public CustomerProfileDTO getCustomerProfile(Integer customerId) {

        String sql = """
            SELECT *
            FROM dbo.h_CustomerProfile(?)
            """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            CustomerProfileDTO profile = new CustomerProfileDTO();

            profile.setCustomerId(rs.getInt("customer_id"));
            profile.setCustomerName(rs.getString("customer_name"));
            profile.setAccountStatus(rs.getString("account_status"));
            profile.setWalletBalance(rs.getBigDecimal("wallet_balance"));
            profile.setActiveAddressId(rs.getInt("active_address_id"));
            profile.setActiveAddress(rs.getString("active_address"));
            profile.setActiveZoneId(rs.getInt("active_zone_id"));
            profile.setActiveZone(rs.getString("active_zone"));

            return profile;

        }, customerId);
    }

    public List<CustomerAddressDTO> getCustomerAddresses(Integer customerId) {

        String sql = "SELECT * FROM dbo.h_MyAddresses(?)";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            CustomerAddressDTO address = new CustomerAddressDTO();

            address.setAddressId(rs.getInt("address_id"));
            address.setDescription(rs.getString("description"));
            address.setZoneId(rs.getInt("zone_id"));
            address.setZoneName(rs.getString("zone_name"));
            address.setIsActive(rs.getBoolean("is_active"));

            return address;

        }, customerId);
    }

    public int addCustomerAddress(Integer customerId, String description, Integer zoneId) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Add_Customer_Address(?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, customerId);
                statement.setString(3, description);
                statement.setInt(4, zoneId);
                statement.execute();
                return statement.getInt(1);}});
    }

    public int changeActiveAddress(Integer customerId, Integer addressId) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {

            try (CallableStatement statement = connection.prepareCall(
                    "{? = call Change_Active_Address(?, ?)}")) {

                statement.registerOutParameter(1, Types.INTEGER);

                statement.setInt(2, customerId);
                statement.setInt(3, addressId);

                statement.execute();

                return statement.getInt(1);
            }
        });
    }

    public int updateDeleteAddress(Integer customerId, Integer addressId, String description, Integer zoneId, String action) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Update_Delete_Customer_Address(?, ?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, customerId);
                statement.setInt(3, addressId);
                statement.setString(4, description);
                if (zoneId == null) {
                    statement.setNull(5, Types.INTEGER);
                } else {
                    statement.setInt(5, zoneId);
                }
                statement.setString(6, action);
                statement.execute();
                return statement.getInt(1);}});
    }

    public int addCard(Integer customerId, AddCardDTO request) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Add_Card(?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, customerId);
                statement.setString(3, request.getCardNo());
                statement.setString(4, request.getCardHolderName());
                statement.setDate(5, Date.valueOf(request.getExpirationDate()));
                statement.execute();
                return statement.getInt(1);}});
    }

    public List<CustomerCardDTO> getCustomerCards(Integer customerId) {

        String sql = "SELECT * FROM dbo.h_MyCards(?)";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CustomerCardDTO card = new CustomerCardDTO();
            card.setCardId(rs.getInt("card_id"));
            card.setCardHolderName(rs.getString("card_holder_name"));
            card.setLastFourDigits(rs.getString("last_four_digits"));
            card.setExpirationDate(
                    rs.getDate("expiration_date").toLocalDate());
            return card;

        }, customerId);
    }

    public int createCart(Integer customerId) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Create_Cart(?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, customerId);
                statement.execute();
                return statement.getInt(1);}});
    }

    public Integer getActiveCart(Integer customerId) {
        String sql = "SELECT dbo.h_MyActiveCart(?)";
        return jdbcTemplate.queryForObject(sql, Integer.class, customerId);
    }

    public int addToCart(Integer cartId, AddToCartDTO request) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Add_To_Cart(?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, cartId);
                statement.setInt(3, request.getProductId());
                statement.setInt(4, request.getQuantity());
                statement.setString(5, request.getNotes());
                statement.execute();
                return statement.getInt(1);}});
    }

    public int removeFromCart(Integer cartId, Integer productId) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Remove_From_Cart(?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, cartId);
                statement.setInt(3, productId);
                statement.execute();
                return statement.getInt(1);}});
    }

    public List<CartItemDTO> getCartItems(Integer cartId) {

        String sql = "SELECT * FROM dbo.h_CartItems(?)";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CartItemDTO item = new CartItemDTO();
            item.setProductId(rs.getInt("product_id"));
            item.setProductName(rs.getString("product_name"));
            item.setBusinessId(rs.getInt("business_id"));
            item.setBusinessName(rs.getString("business_name"));
            item.setQuantity(rs.getInt("quantity"));
            item.setNotes(rs.getString("notes"));
            item.setUnitPrice(rs.getBigDecimal("unit_price"));
            item.setLineTotal(rs.getBigDecimal("line_total"));
            item.setIsAvailable(rs.getBoolean("is_available"));
            return item;

        }, cartId);
    }

    public List<CustomerVoucherDTO> getCustomerVouchers(Integer customerId) {

        String sql = "SELECT * FROM dbo.h_MyVouchers(?)";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CustomerVoucherDTO voucher = new CustomerVoucherDTO();
            voucher.setVoucherId(rs.getInt("voucher_id"));
            voucher.setPromoCode(rs.getString("promo_code"));
            voucher.setIsPercentage(rs.getBoolean("is_percentage"));
            voucher.setAmount(rs.getBigDecimal("amount"));
            voucher.setExpiryDate(rs.getDate("expiry_date").toLocalDate());
            return voucher;

        }, customerId);
    }

    public BigDecimal calculateVoucherDiscount(
            Integer customerId, Integer voucherId, BigDecimal orderSubtotal) {
        String sql = """
            SELECT CASE WHEN EXISTS (
                SELECT 1 FROM Voucher
                WHERE voucher_id = ? AND customer_id = ? AND status = 'Unused'
                  AND expiry_date >= CAST(GETDATE() AS DATE)
            ) THEN dbo.Calculate_Voucher_Discount(?, ?) ELSE CAST(-1 AS DECIMAL(10,2)) END
            """;
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, voucherId, customerId, voucherId, orderSubtotal);
    }

    public CheckoutQuote getCheckoutQuote(int cartId, Integer voucherId) {
        String sql = "SELECT * FROM dbo.h_CheckoutQuote(?, ?) ORDER BY business_name, business_id";
        return jdbcTemplate.query(sql, rs -> {
            if (!rs.next()) return null;
            BigDecimal subtotal = rs.getBigDecimal("subtotal");
            BigDecimal fees = rs.getBigDecimal("total_fees");
            BigDecimal discount = rs.getBigDecimal("voucher_discount");
            BigDecimal total = rs.getBigDecimal("total");
            var businesses = new ArrayList<CheckoutQuote.BusinessCharge>();
            do {
                businesses.add(new CheckoutQuote.BusinessCharge(rs.getInt("business_id"),
                        rs.getString("business_name"), rs.getBigDecimal("business_subtotal"),
                        rs.getBigDecimal("delivery_fee")));
            } while (rs.next());
            return new CheckoutQuote(businesses, subtotal, fees, discount, total);
        }, cartId, new SqlParameterValue(Types.INTEGER, voucherId));
    }

    public int checkoutCart(Integer cartId, CheckoutDTO request) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {

            try (CallableStatement statement = connection.prepareCall("{? = call Checkout_Cart(?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, cartId);
                if (request.getVoucherId() == null) {
                    statement.setNull(3, Types.INTEGER);
                } else {
                    statement.setInt(3, request.getVoucherId());
                }
                statement.setString(4, request.getPaymentMethod());
                if (request.getCardId() == null) {
                    statement.setNull(5, Types.INTEGER);
                } else {
                    statement.setInt(5, request.getCardId());
                }
                statement.execute();
                return statement.getInt(1);}});
    }

    public int registerCustomer(String firstName, String middleName, String lastName, String username, String password, String email, String phone,Date dob) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Customer_Register(?, ?, ?, ?, ?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setString(2, firstName);
                statement.setString(3, middleName);
                statement.setString(4, lastName);
                statement.setString(5, username);
                statement.setString(6, password);
                statement.setString(7, email);
                statement.setString(8, phone);
                statement.setDate(9, dob);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }
}
