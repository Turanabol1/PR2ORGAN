# 🚀 Інструкція з запуску в IntelliJ IDEA

## ❌ Проблема: "Process finished with exit code 1"

Це стандартна помилка JavaFX 17+ у IntelliJ.  
**Причина:** IntelliJ запускає `MainApp` напряму — а JVM вимагає JavaFX як **модуль** (`--module-path`), якого немає в classpath.

---

## ✅ Спосіб 1 — Правильний Run/Debug Configuration (рекомендовано)

### Крок 1: Відкрити Edit Configurations
`Run` → `Edit Configurations...` (або Alt+Shift+F10 → Edit)

### Крок 2: Змінити Main Class
У полі **Main class** вказати:
```
com.organdonor.Launcher
```
> ⚠️ НЕ `com.organdonor.MainApp` — саме **Launcher**!

### Крок 3: Додати VM Options
У полі **VM options** вставити:
```
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
```

### Крок 4: Натиснути OK → Run ▶️

---

## ✅ Спосіб 2 — Maven Goal (найпростіший)

У панелі **Maven** (правий бік IntelliJ):
```
organ-donor-system → Plugins → javafx → javafx:run
```
Або у терміналі:
```bash
mvn javafx:run
```

---

## ✅ Спосіб 3 — Через термінал IntelliJ

```bash
# У терміналі IntelliJ (Alt+F12):
mvn clean compile javafx:run
```

---

## 🔍 Якщо все одно exit code 1

Перевірте:
1. **Project SDK** = Java 17+ (`File → Project Structure → Project → SDK`)
2. **Maven** знайшов залежності (`mvn dependency:resolve`)
3. Спробуйте `File → Invalidate Caches → Restart`

---

## 🗝️ Тестові облікові записи

| Логін  | Пароль   | Роль          |
|--------|----------|---------------|
| admin  | admin123 | Адміністратор |
| doctor | doc123   | Лікар         |
| op1    | op123    | Оператор      |

---

## 📁 Структура проєкту

```
src/main/java/com/organdonor/
├── Launcher.java              ← ЗАПУСКАТИ ЗВІДСИ (Main class)
├── MainApp.java               ← JavaFX Application (extends Application)
├── data/                      ← Шар даних (JDBC, Entity, Repository)
├── business/                  ← Бізнес-логіка (Service, DTO, Validation)
├── presentation/              ← UI (View, ViewModel — MVVM)
└── config/                    ← ServiceLocator (IoC)
```
