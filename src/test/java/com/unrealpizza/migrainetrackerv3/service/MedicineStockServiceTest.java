package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.exception.InvalidRequestException;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockQuantityDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockRequestDto;
import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.repository.MedicineStockRepository;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MedicineStockServiceTest {

    private final MedicineRepository medicineRepository = mock(MedicineRepository.class);
    private final MedicineStockRepository medicineStockRepository = mock(MedicineStockRepository.class);
    private final MedicineStockService medicineStockService = new MedicineStockService(
            medicineRepository,
            medicineStockRepository
    );

    @Test
    void createReturnsStockForAnExistingMedicine() {
        when(medicineRepository.existsById("4")).thenReturn(true);
        MedicineStockDto stored = stock("9", "4", 18, 5);
        when(medicineStockRepository.insert(7, "4", 18, 5)).thenReturn(stored);

        MedicineStockDto created = medicineStockService.create(7, request("4", 18, 5));

        assertEquals(stored, created);
    }

    @Test
    void createRejectsUnknownMedicine() {
        when(medicineRepository.existsById("4")).thenReturn(false);

        InvalidRequestException error = assertThrows(
                InvalidRequestException.class,
                () -> medicineStockService.create(7, request("4", 18, 5))
        );

        assertEquals("Medicine not found", error.getMessage());
        verify(medicineStockRepository, never()).insert(7, "4", 18, 5);
    }

    @Test
    void updateQuantityKeepsAnEmptyStock() {
        MedicineStockDto stored = stock("9", "4", 0, 5);
        when(medicineStockRepository.updateQuantity(7, "9", 0)).thenReturn(stored);
        MedicineStockQuantityDto request = new MedicineStockQuantityDto();
        request.setQuantity(0);

        MedicineStockDto updated = medicineStockService.updateQuantity(7, "9", request);

        assertEquals(0, updated.getQuantity());
        assertEquals("9", updated.getId());
    }

    @Test
    void updateQuantityRejectsANegativeAmount() {
        MedicineStockQuantityDto request = new MedicineStockQuantityDto();
        request.setQuantity(-1);

        assertThrows(InvalidRequestException.class, () -> medicineStockService.updateQuantity(7, "9", request));
        verify(medicineStockRepository, never()).updateQuantity(7, "9", -1);
    }

    @Test
    void applyTakenDifferenceSubtractsOnlyTheAddedDoses() {
        when(medicineRepository.getMedicineIdByAbbreviation("ibu")).thenReturn("1");
        when(medicineRepository.getMedicineIdByAbbreviation("suma")).thenReturn("2");
        when(medicineStockRepository.findByUserAndMedicine(7, "1")).thenReturn(stock("10", "1", 18, 5));
        when(medicineStockRepository.findByUserAndMedicine(7, "2")).thenReturn(stock("11", "2", 4, 2));

        medicineStockService.applyTakenDifference(7, Map.of("ibu", 2), Map.of("ibu", 3, "suma", 1));

        verify(medicineStockRepository).updateQuantity(7, "10", 17);
        verify(medicineStockRepository).updateQuantity(7, "11", 3);
    }

    @Test
    void applyTakenDifferenceLeavesStockWhenTheDayIsSavedAgainUnchanged() {
        medicineStockService.applyTakenDifference(7, Map.of("ibu", 2), Map.of("ibu", 2));

        verify(medicineStockRepository, never()).updateQuantity(any(), any(), anyInt());
        verify(medicineRepository, never()).getMedicineIdByAbbreviation(any());
    }

    @Test
    void applyTakenDifferenceSkipsMedicineWithoutStockAndUnknownAbbreviations() {
        when(medicineRepository.getMedicineIdByAbbreviation("ibu")).thenReturn("1");
        when(medicineRepository.getMedicineIdByAbbreviation("suma")).thenReturn(null);
        when(medicineStockRepository.findByUserAndMedicine(7, "1")).thenReturn(null);

        medicineStockService.applyTakenDifference(7, Map.of(), Map.of("ibu", 1, "suma", 1));

        verify(medicineStockRepository, never()).updateQuantity(any(), any(), anyInt());
    }

    @Test
    void applyTakenDifferenceDoesNotDropBelowZeroAndRestoresRemovedDoses() {
        when(medicineRepository.getMedicineIdByAbbreviation("ibu")).thenReturn("1");
        when(medicineStockRepository.findByUserAndMedicine(7, "1"))
                .thenReturn(stock("10", "1", 1, 5))
                .thenReturn(stock("10", "1", 0, 5));

        medicineStockService.applyTakenDifference(7, Map.of(), Map.of("ibu", 3));
        medicineStockService.applyTakenDifference(7, Map.of("ibu", 2), Map.of());

        verify(medicineStockRepository).updateQuantity(7, "10", 0);
        verify(medicineStockRepository).updateQuantity(7, "10", 2);
    }

    @Test
    void deleteRemovesTheStockAndLeavesTheMedicine() {
        when(medicineStockRepository.deleteById(7, "9")).thenReturn(true);

        assertTrue(medicineStockService.delete(7, "9"));

        verify(medicineRepository, never()).existsById(any());
        verify(medicineRepository, never()).getMedicineIdByAbbreviation(any());
    }

    @Test
    void deleteOfAnotherUsersStockIsMissing() {
        when(medicineStockRepository.deleteById(7, "9")).thenReturn(false);

        assertFalse(medicineStockService.delete(7, "9"));
    }

    @Test
    void deleteRejectsANonNumericId() {
        assertFalse(medicineStockService.delete(7, "stock-9"));

        verify(medicineStockRepository, never()).deleteById(any(), any());
    }

    @Test
    void updateQuantityOfAnotherUsersStockIsMissing() {
        when(medicineStockRepository.updateQuantity(7, "9", 3)).thenReturn(null);
        MedicineStockQuantityDto request = new MedicineStockQuantityDto();
        request.setQuantity(3);

        assertNull(medicineStockService.updateQuantity(7, "9", request));
    }

    private static MedicineStockRequestDto request(String medicineId, int quantity, int lowStockAt) {
        MedicineStockRequestDto request = new MedicineStockRequestDto();
        request.setMedicineId(medicineId);
        request.setQuantity(quantity);
        request.setLowStockAt(lowStockAt);
        return request;
    }

    private static MedicineStockDto stock(String id, String medicineId, int quantity, int lowStockAt) {
        MedicineStockDto stock = new MedicineStockDto();
        stock.setId(id);
        stock.setMedicineId(medicineId);
        stock.setQuantity(quantity);
        stock.setLowStockAt(lowStockAt);
        return stock;
    }
}
