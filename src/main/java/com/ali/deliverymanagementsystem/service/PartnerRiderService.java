package com.ali.deliverymanagementsystem.service;

import com.ali.deliverymanagementsystem.repository.PartnerRiderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class PartnerRiderService {
    private final PartnerRiderRepository repo;

    public PartnerRiderService(PartnerRiderRepository repo) {
        this.repo = repo;
    }

    public static ResponseStatusException fail(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    private static void invalid(String message) {
        throw fail(HttpStatus.BAD_REQUEST, message);
    }

    public static String str(Map<String, Object> m, String key, int max, boolean required) {
        Object v = m.get(key);
        String s = v == null ? null : v.toString().trim();
        if (s == null || s.isEmpty()) {
            if (required) invalid("Enter " + key.replace('_', ' ') + ".");
            return null;
        }
        if (s.length() > max) invalid(key + " must be at most " + max + " characters.");
        return s;
    }

    private static String phone(Map<String, Object> m) {
        String s = str(m, "phone", 11, false);
        if (s != null && !s.matches("[0-9]{11}")) invalid("Enter an 11-digit phone number.");
        return s;
    }

    private static Integer integer(Map<String, Object> m, String k, boolean required) {
        String s = str(m, k, 12, required);
        if (s == null) return null;
        try {
            int n = Integer.parseInt(s);
            if (n > 0) return n;
        } catch (NumberFormatException ignored) {
        }
        invalid("Enter a positive whole number for " + k + ".");
        return null;
    }

    private static BigDecimal decimal(Map<String, Object> m, String k, boolean zero) {
        try {
            BigDecimal n = new BigDecimal(str(m, k, 20, true));
            if (n.scale() <= 2
                    && n.compareTo(new BigDecimal("99999999.99")) <= 0
                    && (zero ? n.signum() >= 0 : n.signum() > 0)) return n;
        } catch (NumberFormatException ignored) {
        }
        invalid("Enter a valid " + k + " with up to two decimal places.");
        return null;
    }

    private static Boolean bool(Map<String, Object> m, String k) {
        if (m.get(k) instanceof Boolean b) return b;
        invalid("Choose an availability status.");
        return false;
    }

    private static java.sql.Date date(String s) {
        try {
            return java.sql.Date.valueOf(LocalDate.parse(s));
        } catch (Exception e) {
            invalid("Enter a valid date.");
            return null;
        }
    }

    private static java.sql.Time time(Map<String, Object> m, String k) {
        try {
            return java.sql.Time.valueOf(java.time.LocalTime.parse(str(m, k, 16, true)));
        } catch (Exception e) {
            invalid("Enter valid opening and closing hours.");
            return null;
        }
    }

    private void result(int code, String action) {
        if (code == 0) return;
        String message =
                switch (code) {
                    case -1 ->
                            switch (action) {
                                case "partner-registration" ->
                                        "Check your name, username, password, email and optional"
                                            + " 11-digit phone number. Choose a date of birth today"
                                            + " or earlier.";
                                case "rider-registration" ->
                                        "Check your account, vehicle, plate and license details."
                                            + " Choose an existing delivery zone.";
                                case "business-register" ->
                                        "Choose an existing zone, valid opening and closing hours,"
                                            + " and a positive delivery time. Fill in the fields"
                                            + " for your business type.";
                                case "business-update" ->
                                        "Refresh your business profile and check that any new phone"
                                            + " number has 11 digits.";
                                case "product-save" ->
                                        "Choose an existing product to edit, enter a name and"
                                            + " category, and use a positive price. Reduce any"
                                            + " existing discount above half the new price.";
                                case "product-status" ->
                                        "This product is unavailable for editing. Refresh your"
                                            + " products and select it again.";
                                case "promotion" ->
                                        "Choose an existing product and enter a discount between"
                                            + " zero and 50% of its price.";
                                case "availability" ->
                                        "Choose Available or Unavailable and try again.";
                                case "pickup", "deliver" ->
                                        "This delivery could not be found. Refresh your active"
                                            + " deliveries.";
                                default -> "Review the details and try again.";
                            };
                    case -2 ->
                            switch (action) {
                                case "partner-registration" ->
                                        "This username or email is already registered. Use"
                                            + " different account details or sign in.";
                                case "rider-registration" ->
                                        "This username, email, plate or license number is already"
                                            + " registered. Use different details or sign in.";
                                case "business-register" ->
                                        "You already have a business that can’t be registered"
                                            + " again. Open your business profile to check its"
                                            + " status.";
                                case "business-update" ->
                                        "This phone number is already on your business profile."
                                            + " Enter a different number.";
                                default ->
                                        "A record with those details already exists. Refresh and"
                                            + " check the existing entry.";
                            };
                    case -3 ->
                            switch (action) {
                                case "business-register" ->
                                        "Sign in with a partner account before registering a"
                                            + " business.";
                                case "product-save" ->
                                        "This product belongs to a different business. Choose one"
                                            + " from My Products.";
                                case "availability" ->
                                        "Sign in with a rider account before updating your"
                                            + " availability.";
                                default ->
                                        "Your account can't perform this action. Sign in with the"
                                            + " appropriate role.";
                            };
                    case -4 ->
                            switch (action) {
                                case "product-save" ->
                                        "Your business is suspended. Product changes are available"
                                            + " after an admin reinstates it.";
                                case "product-status" ->
                                        "Your business is suspended. You can reactivate the product"
                                            + " after an admin reinstates the business.";
                                case "pickup" ->
                                        "Only Assigned deliveries can be marked Picked Up. Refresh"
                                            + " your active deliveries.";
                                case "deliver" ->
                                        "Mark the delivery Picked Up before marking it Delivered."
                                            + " Refresh your active deliveries.";
                                default ->
                                        "This action is unavailable in the current state. Refresh"
                                            + " the page before retrying.";
                            };
                    default -> "The action could not be completed. Refresh and try again.";
                };
        throw fail(HttpStatus.BAD_REQUEST, message);
    }

    public int login(String role, Map<String, Object> m) {
        String u = str(m, "username", 30, true), p = str(m, "password", 30, true);
        if (repo.number(
                        "SELECT dbo."
                                + (role.equals("partner") ? "Partner" : "Rider")
                                + "LoginValidation(?,?)",
                        u,
                        p)
                != 1)
            throw fail(
                    HttpStatus.UNAUTHORIZED, "Wrong username or password, or account is inactive.");
        return repo.number("SELECT dbo.h_GetUserId(?)", u);
    }

    public void register(String role, Map<String, Object> m) {
        String dob = str(m, "dob", 10, false), email = str(m, "email", 100, true);
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) invalid("Enter a valid email address.");
        if (dob != null && date(dob).toLocalDate().isAfter(LocalDate.now()))
            invalid("Date of birth cannot be in the future.");
        List<Object> args =
                new ArrayList<>(
                        Arrays.asList(
                                str(m, "first_name", 30, true),
                                str(m, "middle_name", 30, false),
                                str(m, "last_name", 30, true),
                                str(m, "username", 30, true),
                                str(m, "password", 30, true),
                                email,
                                phone(m),
                                dob == null ? null : date(dob)));
        if (role.equals("rider"))
            args.addAll(
                    Arrays.asList(
                            str(m, "vehicle_type", 30, true),
                            str(m, "plate_no", 15, true),
                            str(m, "license_no", 20, true),
                            integer(m, "zone_id", true)));
        result(
                repo.call(
                        role.equals("partner") ? "Partner_Register" : "Rider_Register",
                        args.toArray()),
                role + "-registration");
    }

    public Object zones() {
        return repo.rows("SELECT * FROM dbo.h_ZoneList ORDER BY zone_name");
    }

    private int business(int id) {
        List<Map<String, Object>> rows =
                repo.rows("SELECT business_id FROM dbo.h_MyBusiness(?)", id);
        if (rows.isEmpty()) throw fail(HttpStatus.BAD_REQUEST, "Register your business first.");
        return ((Number) rows.get(0).get("business_id")).intValue();
    }

    private void ownsProduct(int id, int product) {
        if (repo.number("SELECT COUNT(*) FROM dbo.h_MyProducts(?) WHERE product_id=?", id, product)
                == 0) throw fail(HttpStatus.FORBIDDEN, "This product is not yours.");
    }

    private void ownsDelivery(int id, int delivery) {
        if (repo.number(
                        "SELECT COUNT(*) FROM Delivery WHERE rider_id=? AND delivery_id=?",
                        id,
                        delivery)
                == 0) throw fail(HttpStatus.FORBIDDEN, "This delivery is not yours.");
    }

    public Object read(String role, int id, String page, String from, String to) {
        if (role.equals("partner"))
            return switch (page) {
                case "home" -> {
                    var b =
                            repo.rows(
                                    "SELECT"
                                        + " business_id,business_name,description,link_website,business_type,cuisine_type,food_category,pharmacy_type,zone_id,zone_name,CONVERT(varchar(8),opening_hour,108)"
                                        + " AS opening_hour,CONVERT(varchar(8),closing_hour,108) AS"
                                        + " closing_hour,expected_delivery_time,status,suspension_reason"
                                        + " FROM dbo.h_MyBusiness(?)",
                                    id);
                    yield Map.of(
                            "name",
                            repo.rows("SELECT first_name,last_name FROM Users WHERE user_id=?", id),
                            "business",
                            b,
                            "phones",
                            b.isEmpty()
                                    ? List.of()
                                    : repo.rows(
                                            "SELECT * FROM dbo.h_BusinessPhones(?)", business(id)));
                }
                case "products" ->
                        repo.rows("SELECT * FROM dbo.h_MyProducts(?) ORDER BY product_name", id);
                case "performance" -> {
                    var range = range(from, to);
                    int b = business(id);
                    yield Map.of(
                            "sales",
                            repo.rows(
                                    "SELECT * FROM dbo.BusinessSalesReport(?,?,?) ORDER BY"
                                        + " revenue_per_product DESC",
                                    b,
                                    range[0],
                                    range[1]),
                            "ratings",
                            repo.rows("SELECT * FROM dbo.BusinessFeedbackOverview(?)", b));
                }
                default -> throw fail(HttpStatus.NOT_FOUND, "Unknown page.");
            };
        return switch (page) {
            case "home" -> repo.rows("SELECT * FROM dbo.h_RiderProfile(?)", id);
            case "deliveries" ->
                    repo.rows("SELECT * FROM dbo.My_Active_Deliveries(?) ORDER BY assigned_at", id);
            case "performance" -> {
                var range = range(from, to);
                yield Map.of(
                        "earnings",
                        repo.rows("SELECT * FROM dbo.My_Earnings(?,?,?)", id, range[0], range[1]),
                        "ratings",
                        repo.rows("SELECT * FROM dbo.My_Rating_Summary(?)", id),
                        "history",
                        repo.rows(
                                "SELECT * FROM dbo.My_Delivery_History(?,?,?) ORDER BY assigned_at"
                                    + " DESC",
                                id,
                                range[0],
                                range[1]));
            }
            default -> throw fail(HttpStatus.NOT_FOUND, "Unknown page.");
        };
    }

    private java.sql.Date[] range(String from, String to) {
        var a = date(from);
        var b = date(to);
        if (a.after(b)) invalid("Start date must be before or equal to end date.");
        return new java.sql.Date[] {a, b};
    }

    public void action(String role, int id, String action, Map<String, Object> m) {
        int code;
        if (role.equals("partner"))
            switch (action) {
                case "business-register":
                    {
                        String type = str(m, "business_type", 20, true);
                        if (!List.of("Restaurant", "Pharmacy").contains(type))
                            invalid("Choose a business type.");
                        code =
                                repo.call(
                                        "Register_Business",
                                        id,
                                        str(m, "name", 100, true),
                                        str(m, "description", 255, false),
                                        str(m, "link_website", 255, false),
                                        integer(m, "zone_id", true),
                                        time(m, "opening_hour"),
                                        time(m, "closing_hour"),
                                        integer(m, "expected_delivery_time", true),
                                        phone(m),
                                        type,
                                        str(m, "cuisine_type", 50, type.equals("Restaurant")),
                                        str(m, "food_category", 50, type.equals("Restaurant")),
                                        str(m, "pharmacy_type", 50, type.equals("Pharmacy")));
                        break;
                    }
                case "business-update":
                    code =
                            repo.call(
                                    "Update_Business_Info",
                                    business(id),
                                    time(m, "opening_hour"),
                                    time(m, "closing_hour"),
                                    phone(m),
                                    m.get("link_website") != null
                                                    && m.get("link_website").toString().isBlank()
                                            ? ""
                                            : str(m, "link_website", 255, false));
                    break;
                case "product-save":
                    {
                        Integer p = integer(m, "product_id", false);
                        if (p != null) ownsProduct(id, p);
                        code =
                                repo.call(
                                        "Upsert_Product",
                                        business(id),
                                        p,
                                        str(m, "name", 100, true),
                                        str(m, "description", 255, false),
                                        str(m, "category", 50, true),
                                        decimal(m, "price", false),
                                        bool(m, "is_available"));
                        break;
                    }
                case "product-status":
                    {
                        int p = integer(m, "product_id", true);
                        ownsProduct(id, p);
                        code = repo.call("Toggle_Product_Status", p, bool(m, "is_available"));
                        break;
                    }
                case "promotion":
                    {
                        int p = integer(m, "product_id", true);
                        ownsProduct(id, p);
                        code =
                                repo.call(
                                        "Set_Product_Promotion",
                                        p,
                                        decimal(m, "discount_amount", true));
                        break;
                    }
                default:
                    throw fail(HttpStatus.NOT_FOUND, "Unknown action.");
            }
        else
            switch (action) {
                case "availability":
                    code = repo.call("Set_Rider_Availability", id, bool(m, "is_available"));
                    break;
                case "pickup":
                case "deliver":
                    {
                        int d = integer(m, "delivery_id", true);
                        ownsDelivery(id, d);
                        code =
                                repo.call(
                                        action.equals("pickup")
                                                ? "Mark_Picked_Up"
                                                : "Mark_Delivered",
                                        d);
                        break;
                    }
                default:
                    throw fail(HttpStatus.NOT_FOUND, "Unknown action.");
            }
        result(code, action);
    }
}
