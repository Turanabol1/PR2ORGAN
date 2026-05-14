package com.organdonor.data;

import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.Donor;
import com.organdonor.data.entity.Donor.BloodType;
import com.organdonor.data.entity.Donor.Gender;
import com.organdonor.data.entity.Donor.Status;
import com.organdonor.data.repository.DonorRepositoryImpl;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DonorRepositoryTest {

    private static DatabaseConnectionPool pool;
    private static DonorRepositoryImpl    repo;

    @BeforeAll
    static void setUp() {
        
        pool = DatabaseConnectionPool.getInstance(":memory:");
        repo = new DonorRepositoryImpl(pool);
    }

    @AfterAll
    static void tearDown() {
        DatabaseConnectionPool.resetInstance();
    }

    private Donor createTestDonor(String firstName, String lastName) {
        Donor d = new Donor();
        d.setFirstName(firstName);
        d.setLastName(lastName);
        d.setBirthDate(LocalDate.of(1990, 5, 15));
        d.setGender(Gender.MALE);
        d.setBloodType(BloodType.A_PLUS);
        d.setPhone("+380501234567");
        d.setEmail("donor_" + firstName.hashCode() + "_" + lastName.hashCode() + "@test.ua");
        d.setStatus(Status.ACTIVE);
        return d;
    }

    @Test
    @Order(1)
    @DisplayName("Збереження нового донора")
    void testInsertDonor() {
        Donor donor = createTestDonor("Тест", "Тестовий");
        Donor saved = repo.save(donor);

        assertNotNull(saved.getId(), "ID повинен бути присвоєний після збереження");
        assertTrue(saved.getId() > 0, "ID повинен бути позитивним числом");
        assertEquals("Тест", saved.getFirstName());
        assertEquals("Тестовий", saved.getLastName());
    }

    @Test
    @Order(2)
    @DisplayName("Пошук донора за ID")
    void testFindById() {
        Donor donor = repo.save(createTestDonor("Іван", "Іваненко"));
        Optional<Donor> found = repo.findById(donor.getId());

        assertTrue(found.isPresent(), "Донор повинен бути знайдений за ID");
        assertEquals("Іван", found.get().getFirstName());
        assertEquals(BloodType.A_PLUS, found.get().getBloodType());
    }

    @Test
    @Order(3)
    @DisplayName("Пошук неіснуючого донора")
    void testFindByIdNotFound() {
        Optional<Donor> found = repo.findById(99999);
        assertFalse(found.isPresent(), "Пошук неіснуючого ID повинен повернути порожній Optional");
    }

    @Test
    @Order(4)
    @DisplayName("Отримання всіх донорів")
    void testFindAll() {
        List<Donor> all = repo.findAll();
        assertNotNull(all, "Список не повинен бути null");
        assertFalse(all.isEmpty(), "Список повинен містити хоча б один запис");
    }

    @Test
    @Order(5)
    @DisplayName("Оновлення існуючого донора")
    void testUpdateDonor() {
        Donor donor = repo.save(createTestDonor("Петро", "Петренко"));
        donor.setPhone("+380671111111");
        donor.setStatus(Status.INACTIVE);

        Donor updated = repo.save(donor);
        Optional<Donor> fromDb = repo.findById(updated.getId());

        assertTrue(fromDb.isPresent());
        assertEquals("+380671111111", fromDb.get().getPhone());
        assertEquals(Status.INACTIVE, fromDb.get().getStatus());
    }

    @Test
    @Order(6)
    @DisplayName("Видалення донора")
    void testDeleteById() {
        Donor donor = repo.save(createTestDonor("ToDelete", "Donor"));
        Integer id = donor.getId();

        boolean deleted = repo.deleteById(id);
        assertTrue(deleted, "Видалення повинно повернути true");

        Optional<Donor> found = repo.findById(id);
        assertFalse(found.isPresent(), "Донор не повинен існувати після видалення");
    }

    @Test
    @Order(7)
    @DisplayName("Перевірка існування донора")
    void testExistsById() {
        Donor donor = repo.save(createTestDonor("Exists", "Test"));
        assertTrue(repo.existsById(donor.getId()));
        assertFalse(repo.existsById(99998));
    }

    @Test
    @Order(8)
    @DisplayName("Фільтрація за групою крові")
    void testFindByBloodType() {
        Donor d = createTestDonor("BloodTest", "Donor");
        d.setBloodType(BloodType.O_MINUS);
        repo.save(d);

        List<Donor> result = repo.findByBloodType(BloodType.O_MINUS);
        assertFalse(result.isEmpty(), "Повинен знайти донорів з групою O-");
        result.forEach(donor ->
                assertEquals(BloodType.O_MINUS, donor.getBloodType(), "Всі донори повинні мати групу O-"));
    }

    @Test
    @Order(9)
    @DisplayName("Фільтрація за статусом")
    void testFindByStatus() {
        Donor d = createTestDonor("StatusTest", "Donor");
        d.setStatus(Status.DECEASED);
        repo.save(d);

        List<Donor> deceased = repo.findByStatus(Status.DECEASED);
        assertFalse(deceased.isEmpty());
        deceased.forEach(donor ->
                assertEquals(Status.DECEASED, donor.getStatus()));
    }

    @Test
    @Order(10)
    @DisplayName("Пошук за текстом")
    void testSearch() {
        Donor d = createTestDonor("Уніквалетест", "Пошук");
        repo.save(d);

        List<Donor> result = repo.search("Уніквалетест");
        assertFalse(result.isEmpty(), "Пошук повинен знайти донора");
        assertEquals("Уніквалетест", result.get(0).getFirstName());
    }

    @Test
    @Order(11)
    @DisplayName("Кількість донорів за статусом")
    void testCountByStatus() {
        int count = repo.countByStatus(Status.ACTIVE);
        assertTrue(count >= 0, "Кількість не може бути від'ємною");
    }

    @Test
    @Order(12)
    @DisplayName("Пошук за прізвищем (часткове співпадіння)")
    void testFindByLastName() {
        Donor d = createTestDonor("Microtest", "Ковальський");
        repo.save(d);

        List<Donor> result = repo.findByLastName("Коваль");
        assertFalse(result.isEmpty(), "Часткове співпадіння прізвища повинно спрацювати");
    }
}
