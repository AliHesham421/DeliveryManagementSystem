package com.ali.deliverymanagementsystem.service;

import com.ali.deliverymanagementsystem.dto.ZoneDTO;
import com.ali.deliverymanagementsystem.dto.CreateZoneDTO;
import com.ali.deliverymanagementsystem.dto.UpdateZoneFeeDTO;
import com.ali.deliverymanagementsystem.repository.AdminReportsRepository;
import org.springframework.stereotype.Service;
import com.ali.deliverymanagementsystem.dto.PlatformHealthDTO;
import java.math.BigDecimal;
import java.util.List;
import com.ali.deliverymanagementsystem.dto.FinancialReconciliationDTO;
import com.ali.deliverymanagementsystem.dto.ZonePerformanceDTO;
import com.ali.deliverymanagementsystem.dto.BusinessesPerZoneDTO;
import com.ali.deliverymanagementsystem.dto.ZoneOrderReportDTO;
import com.ali.deliverymanagementsystem.dto.ZoneComparisonRow;

import java.time.LocalDate;
import com.ali.deliverymanagementsystem.dto.DailyRevenueDTO;
import com.ali.deliverymanagementsystem.dto.RiderPerformanceDTO;
import com.ali.deliverymanagementsystem.dto.TopRiderDTO;
import com.ali.deliverymanagementsystem.dto.TopSellingProductDTO;
import com.ali.deliverymanagementsystem.dto.BusinessRatingsDTO;
import com.ali.deliverymanagementsystem.dto.BusinessSalesDTO;
import com.ali.deliverymanagementsystem.dto.BusinessFeedbackDTO;

@Service
public class AdminReportsService {

    private final AdminReportsRepository repository;

    public AdminReportsService(AdminReportsRepository repository) {
        this.repository = repository;
    }
    public PlatformHealthDTO getPlatformHealth() {
        return repository.getPlatformHealth();
    }

    public List<ZoneDTO> getZones() {
        return repository.getZones();
    }

    public int createZone(CreateZoneDTO dto, int superAdminId) {

        if (dto.getZoneName() == null ||
                dto.getZoneName().isBlank() ||
                dto.getDeliveryFee() == null ||
                dto.getDeliveryFee().compareTo(BigDecimal.ZERO) < 0) {

            return -1;
        }

        return repository.createZone(
                dto.getZoneName(),
                dto.getDeliveryFee(),
                superAdminId
        );
    }

    public int updateZoneFee(int zoneId,
                             UpdateZoneFeeDTO dto,
                             int superAdminId) {

        if (zoneId <= 0 ||
                dto.getNewFee() == null ||
                dto.getNewFee().compareTo(BigDecimal.ZERO) < 0) {

            return -1;
        }

        return repository.updateZoneFee(
                zoneId,
                dto.getNewFee(),
                superAdminId
        );
    }
    public List<FinancialReconciliationDTO> getFinancialReconciliation() {

        return repository.getFinancialReconciliation();
    }
    public List<ZoneComparisonRow> getZoneComparison(LocalDate fromDate, LocalDate toDate) {
        return repository.getZoneComparison(fromDate, toDate);
    }

    public List<ZonePerformanceDTO> getZonePerformance() {

        return repository.getZonePerformance();
    }
    public List<BusinessesPerZoneDTO> getBusinessesPerZone() {

        return repository.getBusinessesPerZone();
    }
    public List<ZoneOrderReportDTO> getZoneOrderReport(
            int zoneId,
            LocalDate fromDate,
            LocalDate toDate) {

        return repository.getZoneOrderReport(
                zoneId, fromDate, toDate);
    }
    public List<DailyRevenueDTO> getDailyRevenue(LocalDate date) {

        return repository.getDailyRevenue(date);
    }
    public List<RiderPerformanceDTO> getRiderPerformance() {

        return repository.getRiderPerformance();
    }
    public List<TopRiderDTO> getTopRiders(
            LocalDate fromDate,
            LocalDate toDate) {

        return repository.getTopRiders(fromDate, toDate);
    }
    public List<TopSellingProductDTO> getTopSellingProducts() {

        return repository.getTopSellingProducts();
    }
    public List<BusinessRatingsDTO> getBusinessRatings() {

        return repository.getBusinessRatings();
    }
    public List<BusinessSalesDTO> getBusinessSales(
            int businessId,
            LocalDate fromDate,
            LocalDate toDate) {

        return repository.getBusinessSales(
                businessId, fromDate, toDate);
    }
    public BusinessFeedbackDTO getBusinessFeedback(int businessId) {

        return repository.getBusinessFeedback(businessId);
    }
    public boolean businessExists(int businessId) {

        return repository.businessExists(businessId);
    }
}
