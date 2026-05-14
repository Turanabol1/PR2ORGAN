package com.organdonor.data.connection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnectionPool {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionPool.class);
    private static final int POOL_SIZE = 5;

    private static volatile DatabaseConnectionPool instance;

    private final String dbUrl;
    private final List<Connection> pool = new ArrayList<>();
    private final List<Connection> usedConnections = new ArrayList<>();

    private DatabaseConnectionPool(String dbPath) {
        this.dbUrl = "jdbc:sqlite:" + dbPath;
        initializePool();
        initializeDatabase();
    }

    public static DatabaseConnectionPool getInstance(String dbPath) {
        if (instance == null) {
            synchronized (DatabaseConnectionPool.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionPool(dbPath);
                }
            }
        }
        return instance;
    }

    private void initializePool() {
        try {
            for (int i = 0; i < POOL_SIZE; i++) {
                pool.add(createConnection());
            }
            logger.info("Connection pool initialized");
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize connection pool", e);
        }
    }

    private Connection createConnection() throws SQLException {
        Connection c = DriverManager.getConnection(dbUrl);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            s.execute("PRAGMA journal_mode = WAL");
        }
        return c;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (pool.isEmpty()) {
            pool.add(createConnection());
        }
        Connection c = pool.remove(pool.size() - 1);
        usedConnections.add(c);
        logger.debug("Connection acquired. Pool: {}, Used: {}", pool.size(), usedConnections.size());
        return c;
    }

    public synchronized void releaseConnection(Connection c) {
        if (c != null) {
            usedConnections.remove(c);
            pool.add(c);
            logger.debug("Connection released. Pool: {}, Used: {}", pool.size(), usedConnections.size());
        }
    }

    

    private void initializeDatabase() {
        Connection conn = null;
        try {
            conn = getConnection();
            createSchema(conn);
            insertSeedData(conn);
            logger.info("Database initialized successfully");
        } catch (SQLException e) {
            logger.error("Database initialization error", e);
        } finally {
            releaseConnection(conn);
        }
    }

    private void createSchema(Connection conn) throws SQLException {
        String[] ddl = {
            
            "CREATE TABLE IF NOT EXISTS roles (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name TEXT NOT NULL UNIQUE," +
            "  description TEXT" +
            ")",

            
            "CREATE TABLE IF NOT EXISTS users (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  username TEXT NOT NULL UNIQUE," +
            "  password_hash TEXT NOT NULL," +
            "  email TEXT NOT NULL UNIQUE," +
            "  role_id INTEGER NOT NULL," +
            "  created_at TEXT NOT NULL DEFAULT (datetime('now'))," +
            "  is_active INTEGER NOT NULL DEFAULT 1," +
            "  FOREIGN KEY (role_id) REFERENCES roles(id)" +
            ")",

            
            "CREATE TABLE IF NOT EXISTS medical_institutions (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name TEXT NOT NULL UNIQUE," +
            "  city TEXT NOT NULL," +
            "  address TEXT NOT NULL," +
            "  phone TEXT," +
            "  email TEXT," +
            "  is_active INTEGER NOT NULL DEFAULT 1" +
            ")",

            
            "CREATE TABLE IF NOT EXISTS organ_types (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name TEXT NOT NULL UNIQUE," +
            "  description TEXT," +
            "  is_paired INTEGER NOT NULL DEFAULT 0" +
            ")",

            
            "CREATE TABLE IF NOT EXISTS donors (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  first_name TEXT NOT NULL," +
            "  last_name TEXT NOT NULL," +
            "  birth_date TEXT NOT NULL," +
            "  gender TEXT NOT NULL CHECK (gender IN ('MALE','FEMALE'))," +
            "  blood_type TEXT NOT NULL CHECK (blood_type IN ('A+','A-','B+','B-','AB+','AB-','O+','O-'))," +
            "  phone TEXT," +
            "  email TEXT," +
            "  address TEXT," +
            "  institution_id INTEGER," +
            "  status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','DECEASED','INACTIVE'))," +
            "  registration_date TEXT NOT NULL DEFAULT (datetime('now'))," +
            "  notes TEXT," +
            "  FOREIGN KEY (institution_id) REFERENCES medical_institutions(id)" +
            ")",

            
            "CREATE TABLE IF NOT EXISTS donor_organs (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  donor_id INTEGER NOT NULL," +
            "  organ_type_id INTEGER NOT NULL," +
            "  donation_date TEXT NOT NULL DEFAULT (datetime('now'))," +
            "  status TEXT NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE','TRANSPLANTED','EXPIRED','REJECTED'))," +
            "  notes TEXT," +
            "  FOREIGN KEY (donor_id) REFERENCES donors(id)," +
            "  FOREIGN KEY (organ_type_id) REFERENCES organ_types(id)," +
            "  UNIQUE (donor_id, organ_type_id)" +
            ")",

            
            "CREATE INDEX IF NOT EXISTS idx_donors_blood_type ON donors(blood_type)",
            "CREATE INDEX IF NOT EXISTS idx_donors_status ON donors(status)",
            "CREATE INDEX IF NOT EXISTS idx_donors_last_name ON donors(last_name)"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String sql : ddl) {
                stmt.execute(sql);
            }
        }
        logger.info("Schema created");
    }

    private void insertSeedData(Connection conn) throws SQLException {
        
        exec(conn, "INSERT OR IGNORE INTO roles (name, description) VALUES ('ADMIN', 'Адміністратор')");
        exec(conn, "INSERT OR IGNORE INTO roles (name, description) VALUES ('DOCTOR', 'Лікар')");
        exec(conn, "INSERT OR IGNORE INTO roles (name, description) VALUES ('OPERATOR', 'Оператор')");

        
        
        exec(conn, "INSERT OR IGNORE INTO users (username, password_hash, email, role_id) VALUES " +
             "('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin@organdonor.ua', 1)");
        
        exec(conn, "INSERT OR IGNORE INTO users (username, password_hash, email, role_id) VALUES " +
             "('doctor', 'c3362e4da49c24d379b72152ae6c99f1fa035f52829dceed715a7bf8bb464b98', 'doctor@organdonor.ua', 2)");
        
        exec(conn, "INSERT OR IGNORE INTO users (username, password_hash, email, role_id) VALUES " +
             "('op1', '6a3ef924cb19135103c1e5697a04a926209911a8cd45734773fac25454e691a0', 'op1@organdonor.ua', 3)");

        
        exec(conn, "INSERT OR IGNORE INTO medical_institutions (name, city, address, phone) VALUES " +
             "('Інститут хірургії ім. Шалімова', 'Київ', 'вул. Героїв Севастополя, 30', '+380442552272')");
        exec(conn, "INSERT OR IGNORE INTO medical_institutions (name, city, address, phone) VALUES " +
             "('Обласна клінічна лікарня', 'Харків', 'пр. Правди, 13', '+380572328941')");
        exec(conn, "INSERT OR IGNORE INTO medical_institutions (name, city, address, phone) VALUES " +
             "('Міська клінічна лікарня №1', 'Одеса', 'пров. Валіховський, 2', '+380487210001')");
        exec(conn, "INSERT OR IGNORE INTO medical_institutions (name, city, address, phone) VALUES " +
             "('Обласна клінічна лікарня', 'Львів', 'вул. Некрасова, 7', '+380322761111')");
        exec(conn, "INSERT OR IGNORE INTO medical_institutions (name, city, address, phone) VALUES " +
             "('Міська клінічна лікарня №4', 'Дніпро', 'вул. Робоча, 28', '+380562345678')");

        
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Нирка', 'Парний орган', 1)");
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Печінка', 'Непарний орган', 0)");
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Серце', 'Непарний орган', 0)");
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Легеня', 'Парний орган', 1)");
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Підшлункова залоза', 'Орган травлення', 0)");
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Рогівка', 'Оболонка ока', 1)");
        exec(conn, "INSERT OR IGNORE INTO organ_types (name, description, is_paired) VALUES ('Кістковий мозок', 'Кровотворна тканина', 0)");

        
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Олексій', 'Коваленко', '1985-03-12', 'MALE', 'A+', '+380501234567', 'kovalenko@gmail.com', 'Київ, вул. Хрещатик, 10', 1, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Марія', 'Бондаренко', '1990-07-25', 'FEMALE', 'O+', '+380671234568', 'bondarenko@ukr.net', 'Харків, пр. Науки, 5', 2, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Іван', 'Мельник', '1978-11-03', 'MALE', 'B-', '+380931234569', 'melnyk@gmail.com', 'Одеса, вул. Дерибасівська, 7', 3, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Оксана', 'Шевченко', '1995-02-18', 'FEMALE', 'AB+', '+380501234570', 'shevchenko@ukr.net', 'Львів, вул. Франка, 14', 4, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Петро', 'Гончаренко', '1982-09-30', 'MALE', 'A-', '+380671234571', 'goncharenko@i.ua', 'Дніпро, вул. Робоча, 3', 5, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Наталія', 'Ткаченко', '1970-06-14', 'FEMALE', 'O-', '+380931234572', 'tkachenko@gmail.com', 'Київ, вул. Саксаганського, 22', 1, 'DECEASED')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Сергій', 'Пономаренко', '1988-04-05', 'MALE', 'B+', '+380501234573', 'pono@ukr.net', 'Харків, вул. Сумська, 33', 2, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Людмила', 'Кравченко', '1993-12-22', 'FEMALE', 'A+', '+380671234574', 'kravchenko@i.ua', 'Одеса, пр. Шевченка, 8', 3, 'INACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Василь', 'Савченко', '1975-08-17', 'MALE', 'AB-', '+380931234575', 'savchenko@gmail.com', 'Львів, вул. Городоцька, 55', 4, 'ACTIVE')");
        exec(conn, "INSERT OR IGNORE INTO donors (first_name, last_name, birth_date, gender, blood_type, phone, email, address, institution_id, status) VALUES " +
             "('Тетяна', 'Мороз', '1998-01-09', 'FEMALE', 'O+', '+380501234576', 'moroz@ukr.net', 'Дніпро, вул. Гагаріна, 11', 5, 'ACTIVE')");

        
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (1, 1, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (1, 6, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (2, 1, 'TRANSPLANTED')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (2, 2, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (3, 3, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (4, 7, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (5, 1, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (7, 6, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (9, 4, 'AVAILABLE')");
        exec(conn, "INSERT OR IGNORE INTO donor_organs (donor_id, organ_type_id, status) VALUES (10, 3, 'AVAILABLE')");

        logger.info("Seed data inserted");
    }

    private void exec(Connection conn, String sql) {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            String msg = e.getMessage();
            if (msg != null && (msg.contains("UNIQUE") || msg.contains("already exists"))) {
                
            } else {
                logger.warn("exec error: {} | SQL: {}", msg, sql.substring(0, Math.min(60, sql.length())));
            }
        }
    }

    public synchronized void closeAll() {
        pool.forEach(c -> closeQuietly(c));
        usedConnections.forEach(c -> closeQuietly(c));
        pool.clear();
        usedConnections.clear();
        logger.info("All connections closed");
    }

    public static synchronized void resetInstance() {
        if (instance != null) {
            instance.closeAll();
            instance = null;
        }
    }

    private void closeQuietly(Connection c) {
        try {
            if (c != null && !c.isClosed()) c.close();
        } catch (SQLException e) {
            logger.warn("Error closing connection", e);
        }
    }
}
