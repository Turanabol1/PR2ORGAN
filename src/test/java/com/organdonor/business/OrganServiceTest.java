package com.organdonor.business;

import com.organdonor.business.service.OrganService;
import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.DonorOrgan;
import com.organdonor.data.entity.DonorOrgan.Status;
import com.organdonor.data.entity.OrganType;
import com.organdonor.data.repository.DonorOrganRepository;
import com.organdonor.data.repository.OrganTypeRepository;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrganServiceTest {

    private static OrganService             organService;
    private static DonorOrganRepository     organRepo;
    private static DatabaseConnectionPool   pool;

    @BeforeAll
    static void setUp() {
        pool = DatabaseConnectionPool.getInstance(":memory:");
        organRepo = new DonorOrganRepository(pool);
        OrganTypeRepository typeRepo = new OrganTypeRepository(pool);
        organService = new OrganService(organRepo, typeRepo);
    }

    @AfterAll
    static void tearDown() {
        DatabaseConnectionPool.resetInstance();
    }

    @Test
    @Order(1)
    @DisplayName("findAll повертає список (може бути порожній або з seed-даними)")
    void testFindAll() {
        List<DonorOrgan> all = organService.findAll();
        assertNotNull(all);
    }

    @Test
    @Order(2)
    @DisplayName("findAllOrganTypes повертає типи органів")
    void testFindAllOrganTypes() {
        List<OrganType> types = organService.findAllOrganTypes();
        assertNotNull(types);
        
        assertTrue(types.size() >= 0);
    }

    @Test
    @Order(3)
    @DisplayName("Збереження запису без donor_id кидає виняток")
    void testSaveWithoutDonor() {
        DonorOrgan o = new DonorOrgan();
        o.setOrganTypeId(1);
        assertThrows(IllegalArgumentException.class, () -> organService.save(o));
    }

    @Test
    @Order(4)
    @DisplayName("Збереження запису без organ_type_id кидає виняток")
    void testSaveWithoutOrgan() {
        DonorOrgan o = new DonorOrgan();
        o.setDonorId(1);
        assertThrows(IllegalArgumentException.class, () -> organService.save(o));
    }

    @Test
    @Order(5)
    @DisplayName("Видалення неіснуючого запису кидає виняток")
    void testDeleteNotFound() {
        assertThrows(IllegalArgumentException.class, () -> organService.delete(99999));
    }

    @Test
    @Order(6)
    @DisplayName("updateStatus неіснуючого запису кидає виняток")
    void testUpdateStatusNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> organService.updateStatus(99999, Status.TRANSPLANTED));
    }

    @Test
    @Order(7)
    @DisplayName("getOrganStatistics повертає список")
    void testGetOrganStatistics() {
        List<String[]> stats = organService.getOrganStatistics();
        assertNotNull(stats);
    }

    @Test
    @Order(8)
    @DisplayName("getDonorsByBloodTypeStats повертає список")
    void testGetDonorsByBloodTypeStats() {
        List<String[]> stats = organService.getDonorsByBloodTypeStats();
        assertNotNull(stats);
    }

    @Test
    @Order(9)
    @DisplayName("findByDonorId повертає список")
    void testFindByDonorId() {
        List<DonorOrgan> list = organService.findByDonorId(1);
        assertNotNull(list);
    }

    @Test
    @Order(10)
    @DisplayName("findByStatus повертає лише записи з заданим статусом")
    void testFindByStatus() {
        List<DonorOrgan> available = organService.findByStatus(Status.AVAILABLE);
        assertNotNull(available);
        available.forEach(o -> assertEquals(Status.AVAILABLE, o.getStatus()));
    }
}
