package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.repository.MedicineStockRepository;
import com.unrealpizza.migrainetrackerv3.repository.UserMedicineRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserMedicineServiceTest {

    private final MedicineRepository medicineRepository = mock(MedicineRepository.class);
    private final UserMedicineRepository userMedicineRepository = mock(UserMedicineRepository.class);
    private final MedicineStockRepository medicineStockRepository = mock(MedicineStockRepository.class);
    private final UserMedicineService userMedicineService = new UserMedicineService(
            medicineRepository,
            userMedicineRepository,
            medicineStockRepository
    );

    @Test
    void deleteMedicineRemovesTheUsersStockAndTheCatalogWhenNothingElseReferencesIt() {
        when(medicineRepository.getMedicineIdByAbbreviation("suma")).thenReturn("4");

        userMedicineService.deleteMedicine("Suma", 7);

        var order = inOrder(medicineStockRepository, userMedicineRepository, medicineRepository);
        order.verify(medicineStockRepository).deleteByUserAndMedicine(7, "4");
        order.verify(userMedicineRepository).deleteUserMedicine("4", 7);
        order.verify(medicineRepository).deleteMedicine("4");
    }

    @Test
    void deleteMedicineKeepsTheCatalogWhileAnotherUserStillUsesIt() {
        when(medicineRepository.getMedicineIdByAbbreviation("suma")).thenReturn("4");
        when(userMedicineRepository.existsMedicineIdInUserMedicines("4")).thenReturn(true);

        userMedicineService.deleteMedicine("suma", 7);

        verify(medicineStockRepository).deleteByUserAndMedicine(7, "4");
        verify(userMedicineRepository).deleteUserMedicine("4", 7);
        verify(medicineRepository, never()).deleteMedicine("4");
    }

    @Test
    void deleteMedicineKeepsTheCatalogWhileAnotherUsersStockRemains() {
        when(medicineRepository.getMedicineIdByAbbreviation("suma")).thenReturn("4");
        when(medicineStockRepository.existsByMedicineId("4")).thenReturn(true);

        userMedicineService.deleteMedicine("suma", 7);

        verify(medicineStockRepository).deleteByUserAndMedicine(7, "4");
        verify(medicineRepository, never()).deleteMedicine("4");
    }

    @Test
    void deleteMedicineDoesNothingForAnUnknownAbbreviation() {
        when(medicineRepository.getMedicineIdByAbbreviation("suma")).thenReturn(null);

        userMedicineService.deleteMedicine("suma", 7);

        verify(medicineStockRepository, never()).deleteByUserAndMedicine(7, "4");
        verify(userMedicineRepository, never()).deleteUserMedicine("4", 7);
        verify(medicineRepository, never()).deleteMedicine("4");
    }
}
