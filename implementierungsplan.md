# Implementierungsplan: Module-Funktionalität

Dieses Dokument beschreibt die notwendigen Schritte, um die fehlende Modul-Funktionalität in der Lernplattform zu implementieren.

## 1. Datenmodell anpassen

### 1.1. `Modul`-Entität erstellen
- **Task:** Eine neue JPA-Entität `Modul` erstellen.
- **Datei:** `src/main/java/com/lernplatform/model/modul/Modul.java`
- **Felder:**
    - `Long id` (Primary Key)
    - `String titel`
    - `String beschreibung`
    - `Set<Kurs> kurse` (mit `@OneToMany`-Beziehung)

### 1.2. `Kurs`-Entität anpassen
- **Task:** Die `Kurs`-Entität anpassen, um eine Beziehung zu `Modul` herzustellen.
- **Datei:** `src/main/java/com/lernplatform/model/kurs/Kurs.java`
- **Änderungen:**
    - Eine neue `@ManyToOne`-Beziehung zu `Modul` hinzufügen.
    - Sicherstellen, dass ein Kurs genau einem Modul zugeordnet ist (`nullable = false`).

## 2. Repository erstellen

### 2.1. `ModulRepository` erstellen
- **Task:** Ein neues Spring Data JPA Repository für die `Modul`-Entität erstellen.
- **Datei:** `src/main/java/com/lernplatform/repository/ModulRepository.java`
- **Inhalt:** Soll von `JpaRepository<Modul, Long>` erben.



## 4. Controller implementieren

### 4.1. `ModulController` und `ModulPageController` erstellen
- **Task:** REST- und Page-Controller für die Verwaltung von Modulen erstellen.
- **Dateien:**
    - `src/main/java/com/lernplatform/controller/modul/ModulController.java`
    - `src/main/java/com/lernplatform/controller/modul/ModulPageController.java`
- **Funktionen:**
    - Anzeigen von Formularen zum Erstellen und Bearbeiten von Modulen.
    - Verarbeiten der Formulardaten (Erstellen/Speichern).
    - Anzeigen einer Liste aller Module.
    - Anzeigen der Detailseite eines Moduls (inkl. der zugehörigen Kurse).

### 4.2. `KursController` anpassen
- **Task:** Den `KursController` anpassen, um die Zuweisung eines Moduls beim Erstellen/Bearbeiten eines Kurses zu handhaben.
- **Datei:** `src/main/java/com/lernplatform/controller/kurs/KursController.java`
- **Änderungen:**
    - Die `createKurs` und `updateKurs` Methoden müssen die `modulId` aus dem Formular entgegennehmen und dem `Kurs`-Objekt zuweisen.

## 5. Views (Thymeleaf-Templates) erstellen und anpassen

### 5.1. Neue Modul-Views erstellen
- **Task:** HTML-Templates für die Modulverwaltung erstellen.
- **Dateien:**
    - `src/main/resources/templates/create-modul.html`
    - `src/main/resources/templates/edit-modul.html`
    - `src/main/resources/templates/alle-module.html`
    - `src/main/resources/templates/modul-details.html`

### 5.2. Bestehende Kurs-Views anpassen
- **Task:** Die Formulare zum Erstellen und Bearbeiten von Kursen um ein Auswahlfeld für Module erweitern.
- **Dateien:**
    - `src/main/resources/templates/create-kurs.html`
    - `src/main/resources/templates/edit-kurs.html`
- **Änderung:** Ein Dropdown-Menü (`<select>`) hinzufügen, das alle verfügbaren Module auflistet.

### 5.3. Detail- und Übersichts-Views anpassen
- **Task:** Den Modulnamen in den Kursübersichten und Detailansichten anzeigen.
- **Dateien:**
    - `src/main/resources/templates/kurs-details.html`
    - `src/main/resources/templates/meine-kurse.html`
    - `src/main/resources/templates/alle-kurse.html`
- **Änderung:** Den Namen des zugehörigen Moduls für jeden Kurs anzeigen.
