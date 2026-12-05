package com.ali.deliverymanagementsystem.service;

import com.ali.deliverymanagementsystem.dto.Governance.*;
import com.ali.deliverymanagementsystem.repository.AdminGovernanceRepository;
import com.ali.deliverymanagementsystem.repository.AdminGovernanceRepository.Procedure;
import com.ali.deliverymanagementsystem.service.RoleAccessService.AdminIdentity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static com.ali.deliverymanagementsystem.repository.AdminGovernanceRepository.Procedure.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(isolation = Isolation.SERIALIZABLE)
public class AdminGovernanceService {
    private final AdminGovernanceRepository repository;

    public AdminGovernanceService(AdminGovernanceRepository repository) {
        this.repository = repository;
    }

    public List<Pending> pending(AdminIdentity admin) {
        return repository.pending(admin.adminId());
    }

    public List<Business> businesses(AdminIdentity admin, String status, String type) {
        require(Set.of("", "Active", "Suspended", "Pending", "Rejected").contains(status), "Choose a listed business status.");
        require(Set.of("", "Restaurant", "Pharmacy").contains(type), "Choose Restaurant or Pharmacy.");
        return repository.businesses(admin.adminId(), status, type);
    }

    public List<Zone> zones(AdminIdentity admin) {
        superAdmin(admin);
        return repository.zones();
    }

    public List<ZoneAdmin> admins(AdminIdentity admin) {
        superAdmin(admin);
        return repository.admins();
    }

    public List<Customer> customers(AdminIdentity admin, String purpose) {
        require("voucher".equals(purpose) || "blacklist".equals(purpose), "Choose vouchers or blacklist.");
        return repository.customers(admin.adminId(), "blacklist".equals(purpose));
    }

    public List<Voucher> vouchers() {
        return repository.vouchers();
    }

    public List<Entry> blacklist(AdminIdentity admin) {
        return repository.blacklist(admin.adminId());
    }

    public void review(AdminIdentity admin, int business, boolean approve) {
        execute(approve ? APPROVE : REJECT, business, admin.adminId());
    }

    public void suspend(AdminIdentity admin, int business, Reason form) {
        superAdmin(admin);
        execute(SUSPEND, business, admin.adminId(), reason(form.reason()));
    }

    public void reinstate(AdminIdentity admin, int business) {
        superAdmin(admin);
        execute(REINSTATE, business, admin.adminId());
    }

    public void create(AdminIdentity admin, AdminForm form) {
        superAdmin(admin);
        String first = required(form.firstName(), 30, "first name");
        String last = required(form.lastName(), 30, "last name");
        String middle = optional(form.middleName(), 30, "middle name");
        String username = required(form.username(), 30, "username");
        String password = form.password();
        require(password != null && !password.isBlank() && password.length() <= 30, "Enter a password of up to 30 characters.");
        String email = required(form.email(), 100, "email");
        require(email.matches("[^\\s@]+@[^\\s@]+"), "Enter a valid email address.");
        String phone = optional(form.phone(), 11, "phone number");
        require(phone == null || phone.matches("[0-9]{11}"), "Enter an 11-digit phone number.");
        require(form.dob() == null || !form.dob().isAfter(LocalDate.now()), "Choose a date of birth today or earlier.");
        boolean zoneAdmin = "Zone Admin".equals(form.role());
        require(zoneAdmin || "Super Admin".equals(form.role()), "Choose an admin role.");
        require(zoneAdmin ? validId(form.zoneId()) : form.zoneId() == null, "Assign a zone only when creating a Zone Admin.");
        execute(CREATE_ADMIN, first, middle, last, username, password, email, phone, form.dob(), form.role(), form.zoneId(), admin.adminId());
    }

    public void assign(AdminIdentity admin, int target, Assignment form) {
        superAdmin(admin);
        require(validId(form.zoneId()), "Choose a destination zone.");
        execute(ASSIGN, target, form.zoneId(), admin.adminId());
    }

    public void issue(AdminIdentity admin, VoucherForm form) {
        require(validId(form.customerId()), "Choose a customer.");
        String code = required(form.promoCode(), 30, "voucher code");
        require(form.percentage() != null, "Choose a discount type.");
        BigDecimal amount = form.amount();
        require(amount != null && amount.signum() > 0 && amount.stripTrailingZeros().scale() <= 2
                && amount.compareTo(new BigDecimal("99999999.99")) <= 0, "Enter a positive discount with up to two decimal places.");
        require(!form.percentage() || (amount.compareTo(BigDecimal.ONE) >= 0 && amount.compareTo(BigDecimal.valueOf(100)) <= 0),
                "Enter a percentage between 1 and 100.");
        require(form.expiryDate() != null && !form.expiryDate().isBefore(LocalDate.now()), "Choose an expiry date today or later.");
        execute(ISSUE, form.customerId(), code, form.percentage(), amount, form.expiryDate(), admin.adminId());
    }

    public void block(AdminIdentity admin, BlacklistForm form) {
        require(validId(form.customerId()), "Choose a customer.");
        execute(BLACKLIST, form.customerId(), admin.adminId(), reason(form.reason()));
    }

    public void lift(AdminIdentity admin, int customer) {
        execute(LIFT, customer, admin.adminId());
    }

    private void execute(Procedure procedure, Object... args) {
        int result = repository.call(procedure, args);
        switch (result) {
            case 0 -> {}
            case -1 -> throw new ResponseStatusException(BAD_REQUEST, switch (procedure) {
                case APPROVE, REJECT -> "This business could not be found. Refresh pending approvals and choose a listed business.";
                case SUSPEND -> "Choose an existing active business and enter a suspension reason.";
                case REINSTATE -> "This business could not be found. Refresh the suspended businesses and choose one from the list.";
                case CREATE_ADMIN -> "Check the account details. Choose an existing zone for a Zone Admin and leave it blank for a Super Admin.";
                case ASSIGN -> "Choose an existing Zone Admin and delivery zone, then save the assignment again.";
                case ISSUE -> "Choose an existing customer. Enter a positive discount and an expiry date of today or later. Percentage discounts must be 1–100%.";
                case BLACKLIST -> "Choose an existing customer and enter a reason for blacklisting them.";
                case LIFT -> "This blacklist entry could not be found. Refresh the list before trying again.";
            });
            case -2 -> throw new ResponseStatusException(CONFLICT, procedure == ISSUE
                    ? "This voucher code already exists. Choose another code." : "That username or email is taken. Enter a different one.");
            case -3 -> throw new ResponseStatusException(FORBIDDEN, switch (procedure) {
                case LIFT -> "Only the admin who set this blacklist can lift it.";
                case ISSUE -> "The customer cannot receive vouchers. Choose an eligible customer.";
                default -> "Your account cannot manage this record. Choose one within your permissions.";
            });
            case -4 -> throw new ResponseStatusException(CONFLICT, switch (procedure) {
                case APPROVE, REJECT -> "This registration is no longer pending. Refresh the approval queue.";
                case SUSPEND -> "Only active businesses can be suspended. Refresh the business list.";
                case REINSTATE -> "Only suspended businesses can be reinstated. Refresh the business list.";
                case BLACKLIST -> "This customer is already blacklisted. Refresh the blacklist.";
                case LIFT -> "This blacklist entry has already been removed. Refresh the blacklist.";
                default -> "This action is unavailable in the current state. Refresh the page before retrying.";
            });
            default -> throw new ResponseStatusException(INTERNAL_SERVER_ERROR, "The change could not be saved. Refresh and try again.");
        }
    }

    private static String reason(String value) {
        return required(value, 255, "reason");
    }

    private static String optional(String value, int max, String label) {
        return value == null || value.isBlank() ? null : required(value, max, label);
    }

    private static String required(String value, int max, String label) {
        require(value != null && !value.isBlank() && value.trim().length() <= max, "Enter a " + label + " of up to " + max + " characters.");
        return value.trim();
    }

    private static boolean validId(Integer id) {
        return id != null && id > 0;
    }

    private static void superAdmin(AdminIdentity admin) {
        if (!"Super Admin".equals(admin.role())) throw new ResponseStatusException(FORBIDDEN, "Sign in as a Super Admin for this action.");
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new ResponseStatusException(BAD_REQUEST, message);
    }
}
