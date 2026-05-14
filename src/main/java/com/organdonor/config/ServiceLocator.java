package com.organdonor.config;

import com.organdonor.business.service.AuthService;
import com.organdonor.business.service.DonorService;
import com.organdonor.business.service.DonorServiceImpl;
import com.organdonor.business.service.OrganService;
import com.organdonor.business.service.ExportService;
import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServiceLocator {

    private static final Logger log = LoggerFactory.getLogger(ServiceLocator.class);
    private static final String DB_PATH = "organ_donor.db";

    private static volatile ServiceLocator instance;

    
    private final DatabaseConnectionPool       connectionPool;
    private final DonorRepository              donorRepository;
    private final UserRepository               userRepository;
    private final MedicalInstitutionRepository institutionRepository;
    private final OrganTypeRepository          organTypeRepository;
    private final DonorOrganRepository         donorOrganRepository;

    
    private final DonorService  donorService;
    private final AuthService   authService;
    private final OrganService  organService;
    private final ExportService exportService;

    private ServiceLocator() {
        log.info("Initializing ServiceLocator...");

        
        this.connectionPool        = DatabaseConnectionPool.getInstance(DB_PATH);
        this.donorRepository       = new DonorRepositoryImpl(connectionPool);
        this.userRepository        = new UserRepository(connectionPool);
        this.institutionRepository = new MedicalInstitutionRepository(connectionPool);
        this.organTypeRepository   = new OrganTypeRepository(connectionPool);
        this.donorOrganRepository  = new DonorOrganRepository(connectionPool);

        
        this.donorService  = new DonorServiceImpl(donorRepository);
        this.authService   = new AuthService(userRepository);
        this.organService  = new OrganService(donorOrganRepository, organTypeRepository);
        this.exportService = new ExportService();

        log.info("ServiceLocator initialized successfully");
    }

    
    public static ServiceLocator getInstance() {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator();
                }
            }
        }
        return instance;
    }

    

    public DonorService               getDonorService()           { return donorService; }
    public AuthService                getAuthService()            { return authService; }
    public OrganService               getOrganService()           { return organService; }
    public MedicalInstitutionRepository getInstitutionRepository() { return institutionRepository; }
    public OrganTypeRepository        getOrganTypeRepository()    { return organTypeRepository; }
    public DonorOrganRepository       getDonorOrganRepository()   { return donorOrganRepository; }
    public ExportService              getExportService()          { return exportService; }
    public DatabaseConnectionPool     getConnectionPool()         { return connectionPool; }

    
    public void shutdown() {
        connectionPool.closeAll();
        log.info("ServiceLocator shut down");
    }
}
