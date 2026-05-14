package com.organdonor.business;

import com.organdonor.business.dto.DonorDto;
import com.organdonor.business.service.DonorService;
import com.organdonor.business.service.DonorServiceImpl;
import com.organdonor.business.validation.ValidationException;
import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.repository.DonorRepositoryImpl;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DonorServiceIntegrationTest {

    private static DonorService service;
    private static DatabaseConnectionPool pool;

    @BeforeAll
    static void setUpAll() {
        pool = DatabaseConnectionPool.getInstance(":memory:");
        DonorRepositoryImpl repo = new DonorRepositoryImpl(pool);
        service = new DonorServiceImpl(repo);
    }

    @AfterAll
    static void tearDownAll() {
        DatabaseConnectionPool.resetInstance();
    }

    private DonorDto validDto(String fn, String ln) {
        DonorDto dto = new DonorDto();
        dto.setFirstName(fn);
        dto.setLastName(ln);
        dto.setBirthDate(LocalDate.of(1988, 3, 10));
        dto.setGender("FEMALE");
        dto.setBloodType("B+");
        dto.setPhone("+380931000000");
        dto.setEmail("donor_" + Math.abs(fn.hashCode()) + "_" + Math.abs(ln.hashCode()) + "@test.ua");
        dto.setStatus("ACTIVE");
        return dto;
    }

    @Test
    @Order(1)
    @DisplayName("Збереження та отримання донора через сервіс")
    void testSaveAndFind() {
        DonorDto saved = service.save(validDto("Ганна", "Гречко"));
        assertNotNull(saved.getId());

        Optional<DonorDto> found = service.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Ганна", found.get().getFirstName());
        assertEquals("B+", found.get().getBloodType());
    }

    @Test
    @Order(2)
    @DisplayName("findAll повертає не порожній список")
    void testFindAll() {
        service.save(validDto("Катерина", "Сірко"));
        List<DonorDto> all = service.findAll();
        assertFalse(all.isEmpty());
    }

    @Test
    @Order(3)
    @DisplayName("Пошук донора за текстом")
    void testSearch() {
        service.save(validDto("УнікПошук", "Тест"));
        List<DonorDto> result = service.search("УнікПошук");
        assertFalse(result.isEmpty());
        assertEquals("УнікПошук", result.get(0).getFirstName());
    }

    @Test
    @Order(4)
    @DisplayName("Фільтрація за групою крові")
    void testFindByBloodType() {
        DonorDto dto = validDto("AbTest", "Donor");
        dto.setBloodType("AB-");
        service.save(dto);

        List<DonorDto> result = service.findByBloodType("AB-");
        assertFalse(result.isEmpty());
        result.forEach(d -> assertEquals("AB-", d.getBloodType()));
    }

    @Test
    @Order(5)
    @DisplayName("Фільтрація за статусом")
    void testFindByStatus() {
        DonorDto dto = validDto("StatusSvc", "Test");
        dto.setStatus("INACTIVE");
        service.save(dto);

        List<DonorDto> result = service.findByStatus("INACTIVE");
        assertFalse(result.isEmpty());
        result.forEach(d -> assertEquals("INACTIVE", d.getStatus()));
    }

    @Test
    @Order(6)
    @DisplayName("Видалення донора через сервіс")
    void testDelete() {
        DonorDto saved = service.save(validDto("ToDelete", "Svc"));
        Integer id = saved.getId();

        boolean ok = service.delete(id);
        assertTrue(ok);
        assertFalse(service.findById(id).isPresent());
    }

    @Test
    @Order(7)
    @DisplayName("Видалення неіснуючого донора — IllegalArgumentException")
    void testDeleteNotFound() {
        assertThrows(IllegalArgumentException.class, () -> service.delete(99999));
    }

    @Test
    @Order(8)
    @DisplayName("Збереження з порожнім ім'ям — ValidationException")
    void testSaveInvalid() {
        DonorDto bad = validDto("", "Коваль");
        assertThrows(ValidationException.class, () -> service.save(bad));
    }

    @Test
    @Order(9)
    @DisplayName("Статистика повертає коректні значення")
    void testGetStatistics() {
        DonorService.DonorStatistics stats = service.getStatistics();
        assertNotNull(stats);
        assertTrue(stats.totalActive() >= 0);
        assertTrue(stats.totalDeceased() >= 0);
        assertTrue(stats.totalInactive() >= 0);
    }

    @Test
    @Order(10)
    @DisplayName("Оновлення існуючого донора")
    void testUpdate() {
        DonorDto saved = service.save(validDto("Оновити", "Мене"));
        saved.setPhone("+380991234567");
        saved.setStatus("DECEASED");

        DonorDto updated = service.save(saved);
        Optional<DonorDto> fromDb = service.findById(updated.getId());
        assertTrue(fromDb.isPresent());
        assertEquals("+380991234567", fromDb.get().getPhone());
        assertEquals("DECEASED", fromDb.get().getStatus());
    }
}
