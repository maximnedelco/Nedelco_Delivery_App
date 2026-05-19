# 🛵 Nedelco_Delivery_App

Aplicație JavaFX pentru gestionarea livrărilor de mâncare.
**Varianta 21 — Livrare de mâncare (Comenzi, Clienți, Curieri)**

---

## 📁 Structura Proiectului

```
Nedelco_Delivery_App/
│
├── pom.xml                                  ← Configurare Maven
├── database_schema.sql                      ← Schema MySQL + date test
│
└── src/main/java/
    ├── module-info.java
    └── com/nedelco/delivery/
        │
        ├── MainApp.java                     ← Punct de intrare (JavaFX Application)
        │
        ├── db/
        │   └── DatabaseManager.java         ← Singleton conexiune MySQL
        │
        ├── model/                           ← Modele (MOȘTENIRE + POLIMORFISM)
        │   ├── Entitate.java                ← Interfață
        │   ├── BaseModel.java               ← Clasă abstractă de bază
        │   ├── Persoana.java                ← Clasă abstractă (extinde BaseModel)
        │   ├── Client.java                  ← Extinde Persoana
        │   ├── Curier.java                  ← Extinde Persoana
        │   ├── Categorie.java               ← Extinde BaseModel
        │   ├── Produs.java                  ← Extinde BaseModel
        │   ├── Comanda.java                 ← Extinde BaseModel
        │   ├── DetaliiComanda.java
        │   ├── StatusComanda.java           ← Enum
        │   └── TipVehicul.java              ← Enum
        │
        ├── dao/                             ← Acces la date (INTERFEȚE GENERICE)
        │   ├── GenericDao.java              ← Interfață generică <T, ID>
        │   ├── ClientDao.java
        │   ├── CurierDao.java
        │   ├── ProdusDao.java               ← Include și CategorieDao intern
        │   └── ComandaDao.java              ← Include rapoarte SQL
        │
        ├── service/
        │   └── ExportService.java           ← Export CSV și TXT
        │
        └── ui/                              ← Interfață grafică JavaFX
            ├── MainWindow.java              ← Fereastra principală cu sidebar
            ├── BasePanel.java               ← Clasă abstractă pentru panouri
            ├── DashboardPanel.java          ← Statistici + comenzi recente
            ├── ClientiPanel.java            ← CRUD Clienți
            ├── CurieriPanel.java            ← CRUD Curieri
            ├── ProdusePanel.java            ← CRUD Produse
            ├── ComenziPanel.java            ← CRUD Comenzi + detalii
            └── RapoartePanel.java           ← 3 Rapoarte + export TXT
```

---

## 🗄️ Baza de Date MySQL — 5 Tabele

| # | Tabel | Descriere |
|---|-------|-----------|
| 1 | `categorii` | Categorii de produse (Burgeri, Pizza...) |
| 2 | `produse` | Meniu (produse cu preț și categorie) |
| 3 | `clienti` | Clienți înregistrați |
| 4 | `curieri` | Curierii disponibili |
| 5 | `comenzi` | Comenzile plasate + `detalii_comenzi` (sub-tabel) |

---

## ⚙️ Configurare și Rulare

### Pasul 1 — Creați baza de date

```sql
-- Rulați în MySQL Workbench sau terminal:
source database_schema.sql;
```

### Pasul 2 — Configurați conexiunea

Deschideți `src/main/java/com/nedelco/delivery/db/DatabaseManager.java`
și modificați:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/nedelco_delivery_db?...";
private static final String USERNAME = "root";
private static final String PASSWORD = "parola_dvs";   // ← MODIFICAȚI
```

### Pasul 3 — Compilare și rulare cu Maven

```bash
# Clonați / deschideți proiectul în IntelliJ IDEA sau Eclipse
# sau rulați din terminal:

mvn clean compile
mvn javafx:run
```

### Rulare fără Maven (IntelliJ IDEA)

1. Deschideți proiectul în IntelliJ IDEA
2. Adăugați `mysql-connector-java-8.0.33.jar` și `javafx-controls-17.jar` în Libraries
3. Setați Main Class: `com.nedelco.delivery.MainApp`
4. Adăugați VM Options:
   ```
   --module-path /path/to/javafx-sdk/lib
   --add-modules javafx.controls,javafx.fxml
   ```
5. Run!

---

## ✅ Funcționalități

| Modul | Funcții |
|-------|---------|
| **Dashboard** | Statistici totale, comenzi recente cu badge-uri status |
| **Produse** | CRUD complet, filtrare după categorie, căutare, export CSV |
| **Comenzi** | CRUD complet, adăugare produse, vizualizare detalii, filtrare status |
| **Clienți** | CRUD complet, căutare, validare email, export CSV |
| **Curieri** | CRUD complet, badge status (Disponibil/În livrare/Inactiv), export CSV |
| **Rapoarte** | 3 rapoarte SQL agregate, export TXT formatat |

---

## 🏗️ Concepte OOP Demonstrate

| Concept | Unde |
|---------|------|
| **Moștenire** | `BaseModel` → `Persoana` → `Client` / `Curier` |
| **Clasă abstractă** | `BaseModel`, `Persoana`, `BasePanel` |
| **Interfață** | `Entitate`, `GenericDao<T, ID>` |
| **Polimorfism** | `isValid()`, `toDisplayString()`, `build()` – suprascrise în fiecare subclasă |
| **Enum** | `StatusComanda`, `TipVehicul` |
| **Singleton** | `DatabaseManager` |
| **Generic** | `GenericDao<T, ID>` |
| **DAO Pattern** | `ClientDao`, `CurierDao`, `ProdusDao`, `ComandaDao` |

---

## 📋 Cerințe Sistem

- Java 17+
- JavaFX 17+
- MySQL 8.0+
- Maven 3.8+ (opțional, dacă deschideți în IntelliJ funcționează direct)

---

*Proiect realizat de Nedelco — Practica de instruire 2024*
