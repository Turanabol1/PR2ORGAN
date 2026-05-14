# 🏥 Система обліку донорів органів

Десктопний Java-додаток для обліку донорів органів у медичних установах.  
Розроблений у рамках навчальної практики (III курс).

---

## 📋 Опис

Система дозволяє медичному персоналу вести облік донорів органів, відстежувати стан донорства, фільтрувати та шукати донорів за різними критеріями.

### Основні функції
- 🔐 Аутентифікація та авторизація (ролі: Admin, Doctor, Operator)
- 👥 Повний CRUD для донорів
- 🔍 Пошук і фільтрація (за ім'ям, групою крові, статусом)
- 📊 Статистика по донорам
- 🏥 Прив'язка донорів до медичних закладів
- 🫀 Облік переданих органів

---

## 🛠 Технології

| Категорія | Технологія |
|-----------|------------|
| Мова | Java 17 |
| UI Framework | JavaFX 21 |
| База даних | SQLite 3 (JDBC) |
| Збірка | Maven |
| Тестування | JUnit 5, Mockito |
| Логування | SLF4J + Logback |
| Архітектура | 3-tier (Data / Business / Presentation) |
| UI Патерн | MVVM |

---

## 🏗 Архітектура

```
organ-donor-system/
├── src/main/java/com/organdonor/
│   ├── data/
│   │   ├── connection/     # DatabaseConnectionPool (Singleton)
│   │   ├── entity/         # Сутності (Donor, User, OrganType, ...)
│   │   ├── mapper/         # Data Mapper
│   │   └── repository/     # Repository pattern (JDBC)
│   ├── business/
│   │   ├── dto/            # Data Transfer Objects (Builder)
│   │   ├── service/        # Сервіси (Facade, DI)
│   │   └── validation/     # Валідатори
│   ├── presentation/
│   │   ├── view/           # JavaFX Views
│   │   └── viewmodel/      # MVVM ViewModels (data binding)
│   ├── config/
│   │   └── ServiceLocator  # IoC-контейнер (Singleton)
│   └── MainApp.java        # Точка входу
└── src/main/resources/
    ├── db/
    │   ├── schema.sql       # DDL-скрипт
    │   └── seed_data.sql    # DML-скрипт з тестовими даними
    └── css/styles.css       # Стилі JavaFX
```

---

## 📐 Патерни проєктування

| Патерн | Де застосовано |
|--------|----------------|
| Singleton | `DatabaseConnectionPool`, `ServiceLocator` |
| Repository | `DonorRepository`, `UserRepository`, ... |
| Data Mapper | `DonorMapper` |
| DTO + Builder | `DonorDto.Builder` |
| Facade | `DonorService` (агрегує репозиторій + валідацію) |
| MVVM | `DonorViewModel` ↔ `MainView` (JavaFX bindings) |
| DI | Конструктор-ін'єкція у сервісах |
| IoC | `ServiceLocator` |
| Connection Pool | `DatabaseConnectionPool` |
| Lazy Init | Поля `institutionName`, `organTypeName` у сутностях |

---

## 🗄 База даних

**5 таблиць:**
- `roles` — ролі користувачів
- `users` — облікові записи (аутентифікація)
- `medical_institutions` — медичні заклади
- `donors` — донори органів
- `organ_types` — типи органів
- `donor_organs` — донорство (N:M між donors та organ_types)

**Зв'язки:**
- `users` → `roles` (1:N)
- `donors` → `medical_institutions` (1:N)
- `donor_organs` → `donors` (N:M через проміжну таблицю)
- `donor_organs` → `organ_types` (N:M)

---

## 🚀 Збірка та запуск

### Вимоги
- Java 17+
- Maven 3.8+

### Запуск
```bash
# Клонувати репозиторій
git clone <repo-url>
cd organ-donor-system

# Компіляція та запуск
mvn javafx:run

# Запуск тестів
mvn test

# Збірка JAR
mvn package
```

### Тестові облікові записи
| Логін | Пароль | Роль |
|-------|--------|------|
| admin | admin123 | Адміністратор |
| doctor | doc123 | Лікар |
| op1 | op123 | Оператор |

---

## 🧪 Тестування

- **Юніт-тести:** `DonorRepositoryTest`, `DonorValidatorTest`, `AuthServiceTest`
- **Інтеграційні тести:** `DonorServiceIntegrationTest`
- **Тестова БД:** SQLite in-memory (`:memory:`)
- **Мокування:** Mockito (для `UserRepository` в `AuthServiceTest`)

```bash
mvn test
```

---

## 👨‍💻 Автор

Навчальна практика — III курс  
Тема: **Система обліку донорів органів**
