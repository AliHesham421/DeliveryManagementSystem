package com.ali.deliverymanagementsystem.service;

import com.ali.deliverymanagementsystem.dto.*;
import com.ali.deliverymanagementsystem.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.CONFLICT;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public int loginCustomer(CustomerLoginDTO request) {

        return customerRepository.loginCustomer(
                request.getUsername(),
                request.getPassword()
        );
    }

    public Integer getCustomerIdByUsername(String username) {
        return customerRepository.getCustomerIdByUsername(username);
    }

    public CustomerAccountDTO getCustomerAccount(Integer customerId) {
        return customerRepository.getCustomerAccount(customerId);
    }

    @Transactional
    public int updateCustomerProfile(Integer customerId, UpdateCustomerProfileDTO request) {
        return customerRepository.updateCustomerProfile(customerId, request);
    }

    public List<ZoneDTO> getZones() {
        return customerRepository.getZones();
    }

    public List<CatalogProductDTO> getCatalogProducts() {
        return customerRepository.getCatalogProducts();
    }

    public int deleteCard(Integer customerId, Integer cardId) {
        return customerRepository.deleteCard(customerId, cardId);
    }

    public int updateCartQuantity(Integer customerId, Integer cartId, Integer productId, Integer quantity) {
        return customerRepository.updateCartQuantity(customerId, cartId, productId, quantity);
    }

    @Transactional
    public int changePassword(Integer customerId, ChangePasswordDTO request) {
        return customerRepository.changePassword(customerId, request);
    }

    public CustomerProfileDTO getCustomerProfile(Integer customerId) {

        return customerRepository.getCustomerProfile(customerId);
    }

    public List<CustomerAddressDTO> getCustomerAddresses(Integer customerId) {

        return customerRepository.getCustomerAddresses(customerId);
    }

    public int addCustomerAddress(Integer customerId, AddAddressDTO request) {

        return customerRepository.addCustomerAddress(
                customerId,
                request.getDescription(),
                request.getZoneId()
        );
    }

    public int changeActiveAddress(Integer customerId, Integer addressId) {
        return customerRepository.changeActiveAddress(customerId, addressId);
    }

    public int updateDeleteAddress(
            Integer customerId,
            Integer addressId,
            UpdateDeleteAddressDTO request) {

        return customerRepository.updateDeleteAddress(
                customerId,
                addressId,
                request.getDescription(),
                request.getZoneId(),
                request.getAction()
        );
    }

    public int addCard(Integer customerId, AddCardDTO request) {

        return customerRepository.addCard(customerId, request);
    }

    public List<CustomerCardDTO> getCustomerCards(Integer customerId) {

        return customerRepository.getCustomerCards(customerId);
    }

    public int createCart(Integer customerId) {

        return customerRepository.createCart(customerId);
    }

    public Integer getActiveCart(Integer customerId) {

        return customerRepository.getActiveCart(customerId);
    }

    public int addToCart(Integer cartId, AddToCartDTO request) {

        return customerRepository.addToCart(cartId, request);
    }

    public int removeFromCart(Integer cartId, Integer productId) {

        return customerRepository.removeFromCart(cartId, productId);
    }

    public List<CartItemDTO> getCartItems(Integer cartId) {

        return customerRepository.getCartItems(cartId);
    }

    public List<CustomerVoucherDTO> getCustomerVouchers(Integer customerId) {

        return customerRepository.getCustomerVouchers(customerId);
    }

    public BigDecimal calculateVoucherDiscount(Integer customerId, CalculateVoucherDTO request) {
        return customerRepository.calculateVoucherDiscount(
                customerId, request.getVoucherId(), request.getOrderSubtotal());
    }

    public CheckoutQuote getCheckoutQuote(int cartId, Integer voucherId) {
        var quote = customerRepository.getCheckoutQuote(cartId, voucherId);
        if (quote == null) {
            throw new ResponseStatusException(CONFLICT,
                    "The cart or voucher is no longer available. Review your cart, delivery address and voucher.");
        }
        return quote;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public int checkoutCart(Integer cartId, CheckoutDTO request) {
        var quote = getCheckoutQuote(cartId, request.getVoucherId());
        if (request.getExpectedTotal() == null || quote.total().compareTo(request.getExpectedTotal()) != 0) {
            throw new ResponseStatusException(CONFLICT,
                    "The checkout total needs confirmation. Review the current amount before placing the order.");
        }
        return customerRepository.checkoutCart(cartId, request);
    }

    public int registerCustomer(CustomerRegisterDTO request) {

        return customerRepository.registerCustomer(
                request.getFirstName(),
                request.getMiddleName(),
                request.getLastName(),
                request.getUsername(),
                request.getPassword(),
                request.getEmail(),
                request.getPhone(),
                request.getDob() == null ? null : Date.valueOf(request.getDob())
        );
    }
}
