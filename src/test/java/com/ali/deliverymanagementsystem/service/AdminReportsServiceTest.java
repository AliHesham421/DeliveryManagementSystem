package com.ali.deliverymanagementsystem.service;

import com.ali.deliverymanagementsystem.dto.CreateZoneDTO;
import com.ali.deliverymanagementsystem.dto.UpdateZoneFeeDTO;
import com.ali.deliverymanagementsystem.repository.AdminReportsRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminReportsServiceTest {

    private AdminReportsRepository repository;
    private AdminReportsService service;

    @BeforeEach
    void setUp() {

        repository = mock(AdminReportsRepository.class);
        service = new AdminReportsService(repository);
    }

    // Helper methods

    private CreateZoneDTO createZoneDTO(String name, BigDecimal fee) {

        CreateZoneDTO dto = new CreateZoneDTO();

        dto.setZoneName(name);
        dto.setDeliveryFee(fee);

        return dto;
    }

    private UpdateZoneFeeDTO updateZoneFeeDTO(BigDecimal fee) {

        UpdateZoneFeeDTO dto = new UpdateZoneFeeDTO();

        dto.setNewFee(fee);

        return dto;
    }

    // Create Zone Tests

    @Test
    void createZoneSuccessfully() {

        BigDecimal fee = new BigDecimal("30.00");

        CreateZoneDTO dto = createZoneDTO("Rehab", fee);

        when(repository.createZone("Rehab", fee, 1))
                .thenReturn(0);

        assertEquals(0, service.createZone(dto, 1));

        verify(repository).createZone("Rehab", fee, 1);
    }

    @Test
    void createZoneWithNullName() {

        CreateZoneDTO dto = createZoneDTO(
                null, new BigDecimal("30"));

        assertEquals(-1, service.createZone(dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void createZoneWithEmptyName() {

        CreateZoneDTO dto = createZoneDTO(
                "", new BigDecimal("30"));

        assertEquals(-1, service.createZone(dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void createZoneWithBlankName() {

        CreateZoneDTO dto = createZoneDTO(
                "   ", new BigDecimal("30"));

        assertEquals(-1, service.createZone(dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void createZoneWithNegativeFee() {

        CreateZoneDTO dto = createZoneDTO(
                "Rehab", new BigDecimal("-10"));

        assertEquals(-1, service.createZone(dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void createZoneWithNullFee() {

        CreateZoneDTO dto = createZoneDTO("Rehab", null);

        assertEquals(-1, service.createZone(dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void createDuplicateZone() {

        BigDecimal fee = new BigDecimal("30");

        CreateZoneDTO dto = createZoneDTO("Maadi", fee);

        when(repository.createZone("Maadi", fee, 1))
                .thenReturn(-2);

        assertEquals(-2, service.createZone(dto, 1));

        verify(repository).createZone("Maadi", fee, 1);
    }

    @Test
    void createZoneWithoutPermission() {

        BigDecimal fee = new BigDecimal("30");

        CreateZoneDTO dto = createZoneDTO("Rehab", fee);

        when(repository.createZone("Rehab", fee, 2))
                .thenReturn(-3);

        assertEquals(-3, service.createZone(dto, 2));

        verify(repository).createZone("Rehab", fee, 2);
    }

    // Update Zone Fee Tests

    @Test
    void updateZoneFeeSuccessfully() {

        BigDecimal fee = new BigDecimal("50");

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(fee);

        when(repository.updateZoneFee(1, fee, 1))
                .thenReturn(0);

        assertEquals(0, service.updateZoneFee(1, dto, 1));

        verify(repository).updateZoneFee(1, fee, 1);
    }

    @Test
    void updateZoneWithInvalidId() {

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(
                new BigDecimal("50"));

        assertEquals(-1, service.updateZoneFee(0, dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void updateZoneWithNegativeId() {

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(
                new BigDecimal("50"));

        assertEquals(-1, service.updateZoneFee(-1, dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void updateZoneWithNegativeFee() {

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(
                new BigDecimal("-50"));

        assertEquals(-1, service.updateZoneFee(1, dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void updateZoneWithNullFee() {

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(null);

        assertEquals(-1, service.updateZoneFee(1, dto, 1));

        verifyNoInteractions(repository);
    }

    @Test
    void updateNonExistingZone() {

        BigDecimal fee = new BigDecimal("50");

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(fee);

        when(repository.updateZoneFee(999, fee, 1))
                .thenReturn(-1);

        assertEquals(-1, service.updateZoneFee(999, dto, 1));

        verify(repository).updateZoneFee(999, fee, 1);
    }

    @Test
    void updateZoneWithoutPermission() {

        BigDecimal fee = new BigDecimal("50");

        UpdateZoneFeeDTO dto = updateZoneFeeDTO(fee);

        when(repository.updateZoneFee(1, fee, 2))
                .thenReturn(-3);

        assertEquals(-3, service.updateZoneFee(1, dto, 2));

        verify(repository).updateZoneFee(1, fee, 2);
    }
}