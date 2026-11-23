package com.ali.deliverymanagementsystem.repository;

import com.ali.deliverymanagementsystem.dto.*;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.Types;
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
            Integer voucherId,
            BigDecimal orderSubtotal) {

        String sql = "SELECT dbo.Calculate_Voucher_Discount(?, ?)";

        return jdbcTemplate.queryForObject(sql, BigDecimal.class, voucherId, orderSubtotal);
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