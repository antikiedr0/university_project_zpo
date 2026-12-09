# university_project_zpo

Aplikacja do zarządzania biblioteką: katalog książek, czytelnicy, wypożyczenia, zwroty i rezerwacje.
Projekt zaliczeniowy z Zaawansowanego Programowania Obiektowego (ZPO).

Autor: Maciej Kiedrowski (nr albumu 124408)

Dokumentacja:
- [Specyfikacja projektu](docs/specyfikacja_projektu.pdf)
- [Projekt bazy danych](docs/projekt_bazy_danych.pdf)
- [Schemat SQL](docs/schema.sql)

## Technologie

- Backend: Java 21, Spring Boot 4, Spring Data JPA, Flyway, PostgreSQL 17
- Testy: JUnit 5, Mockito, MockMvc, Testcontainers
- Dokumentacja API: Swagger UI (springdoc-openapi)
- Frontend: React + TypeScript (w przygotowaniu)

## Uruchomienie

Wymagania: JDK 21 i Docker. Mavena nie trzeba instalować, bo projekt ma Maven Wrapper (`mvnw`).

1. Uruchom bazę danych (PostgreSQL na porcie 5433):

   ```bash
   docker compose up -d
   ```

2. Uruchom backend:

   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

   Przy starcie Flyway sam tworzy tabele. Aplikacja działa pod adresem http://localhost:8080.

3. Dokumentacja API: http://localhost:8080/swagger-ui.html

Testy (integracyjne uruchamiają własny PostgreSQL w Dockerze):

```bash
cd backend
./mvnw test
```

## Struktura backendu

```
backend/src/main/java/pl/zpo/library/
  controller/   kontrolery REST
  service/      logika przypadków użycia, transakcje
  repository/   Spring Data JPA, wyszukiwanie (Specification)
  model/        encje JPA; model/state/ to stany egzemplarza (wzorzec State)
  dto/          żądania i odpowiedzi API (rekordy)
  mapper/       zamiana encji na DTO
  exception/    wyjątki i globalna obsługa błędów
```

## Endpointy (etap 1: katalog)

| Metoda | Ścieżka | Opis |
|---|---|---|
| GET | `/api/categories` | Lista kategorii |
| POST | `/api/categories` | Dodanie kategorii |
| GET | `/api/items` | Katalog: `query` (tytuł, autor, ISBN), `categoryId`, `type`, `availableOnly`, `page`, `size`, `sort` |
| GET | `/api/items/{id}` | Szczegóły pozycji z liczbą dostępnych egzemplarzy |
| POST | `/api/items` | Dodanie książki (`"type": "BOOK"`) lub czasopisma (`"type": "MAGAZINE"`) |
| PUT | `/api/items/{id}` | Edycja pozycji |
| DELETE | `/api/items/{id}` | Usunięcie pozycji (nie, gdy egzemplarz jest wypożyczony lub zarezerwowany) |
| GET | `/api/items/{id}/copies` | Egzemplarze pozycji |
| POST | `/api/items/{id}/copies` | Dodanie egzemplarza |
| GET | `/api/copies/{id}` | Szczegóły egzemplarza |
| PATCH | `/api/copies/{id}/withdraw` | Wycofanie egzemplarza z obiegu |

Przykład dodania książki:

```bash
curl -X POST http://localhost:8080/api/items -H 'Content-Type: application/json' -d '{
  "type": "BOOK", "title": "Dobry omen", "publicationYear": 1990, "categoryId": 1,
  "isbn": "978-83-7578-063-5", "publisher": "Prószyński", "pageCount": 400,
  "authors": [{"firstName": "Terry", "lastName": "Pratchett"}, {"firstName": "Neil", "lastName": "Gaiman"}]
}'
```

Logowanie i role (JWT) dojdą w kolejnym etapie. Na razie endpointy są otwarte.

## TODO

Kolejność według harmonogramu ze specyfikacji (rozdział 11). Numery FR i BR odnoszą się do specyfikacji.

**Etap 1: fundamenty**
- [x] Szkielet Spring Boot, Maven Wrapper, Docker Compose z PostgreSQL
- [x] Migracje Flyway (V1–V7) dla całego schematu bazy
- [x] Globalna obsługa błędów w jednolitym formacie
- [x] Swagger UI
- [ ] GitHub Actions: build i testy przy każdym pushu
- [ ] Dane przykładowe dla profilu `dev` (V100__demo_data.sql)

**Etap 2: katalog**
- [x] Kategorie: lista i dodawanie
- [x] Pozycje: dodawanie, edycja, usuwanie, szczegóły (FR-07, FR-08)
- [x] Wyszukiwanie po tytule, autorze, ISBN, kategorii, typie i dostępności (FR-05, FR-06)
- [x] Egzemplarze: dodawanie i wycofywanie z obiegu (FR-09, BR-11)
- [ ] Edycja i usuwanie kategorii
- [ ] Lista autorów i wyszukiwanie po autorze jako osobny endpoint

**Etap 3: użytkownicy i bezpieczeństwo**
- [ ] Encje `User` (abstrakcyjna), `Reader`, `Librarian`, `Administrator` (SINGLE_TABLE)
- [ ] Rejestracja czytelnika i logowanie z JWT (FR-01, FR-02)
- [ ] Hasła w BCrypt, zabezpieczenie endpointów rolami
- [ ] Profil użytkownika (FR-03)
- [ ] Panel administratora: role i blokowanie kont (FR-04)

**Etap 4: wypożyczenia i kary**
- [ ] Encja `Loan` z metodami `extend()`, `close()`, `isOverdue()`
- [ ] Wypożyczenie i zwrot (FR-10, FR-11), limit 5 wypożyczeń (BR-01)
- [ ] Okres wypożyczenia zależny od typu pozycji (BR-02)
- [ ] Przedłużenie (FR-12, BR-03)
- [ ] Moje wypożyczenia i historia (FR-13), lista przeterminowanych (FR-14)
- [ ] Kary: wzorzec Strategy `FinePolicy` (BR-04), blokada przy długach (BR-05)
- [ ] Podgląd i opłacanie kar (FR-23, FR-24)

**Etap 5: rezerwacje i powiadomienia**
- [ ] Encja `Reservation` ze statusami i kolejką FIFO (BR-06 do BR-10)
- [ ] Rezerwacja dostępnej i niedostępnej pozycji (FR-15, FR-16)
- [ ] Moje rezerwacje z miejscem w kolejce, anulowanie (FR-17, FR-18)
- [ ] Wydanie rezerwacji jako wypożyczenie (FR-21, FR-22)
- [ ] Wzorzec Observer: `CopyReturnedEvent` i przydział egzemplarza z kolejki
- [ ] Powiadomienia w aplikacji (FR-19)
- [ ] Zadanie cykliczne wygaszające nieodebrane rezerwacje (FR-20)

**Etap 6: frontend (React + TypeScript)**
- [ ] Szkielet Vite, routing, klient API z tokenem JWT
- [ ] Katalog z wyszukiwarką i szczegóły pozycji
- [ ] Logowanie i rejestracja
- [ ] Moje konto: wypożyczenia, rezerwacje, kary, powiadomienia
- [ ] Panel bibliotekarza i panel administratora

**Etap 7: oddanie projektu**
- [ ] Statystyki (FR-25)
- [ ] Pokrycie testami co najmniej 70% serwisów i modelu, test każdej reguły BR
- [ ] Aktualny diagram klas w dokumentacji
- [ ] Prezentacja

## Zastosowane techniki OOP (na tym etapie)

- Dziedziczenie i polimorfizm: abstrakcyjna `LibraryItem` → `Book` (30 dni) i `Magazine` (14 dni), metoda `getLoanPeriod()`
- Wzorzec State: `CopyState` i stany `AvailableState`, `LoanedState`, `ReservedState`, `WithdrawnState`
- Wzorzec Factory: `LibraryItemFactory`
- Wzorzec Builder: `Book.builder()`
- Wzorzec Specification: `ItemSpecifications` (wyszukiwanie w katalogu)
- Obiekt wartości: `Isbn` (sprawdza cyfrę kontrolną)
- Sealed interface z pattern matching: `ItemRequest` → `BookRequest`, `MagazineRequest`
- Typy generyczne: `PageResponse<T>`, `Mapper<E, D>`
- Hierarchia wyjątków: `LibraryException` i jej podklasy
