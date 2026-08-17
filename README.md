# Agencija za prodaju karata

Desktop aplikacija (Java + JavaFX) za upravljanje agencijom koja prodaje karte za koncerte — lokacije, sektori, koncerti, rezervacije, kupovine i prodaja karata preko MySQL baze podataka. Rađeno kao projekat iz predmeta Baze podataka.

## Tehnologije

- Java 17
- JavaFX 21 (FXML + kontroleri)
- MySQL (JDBC preko `mysql-connector-j`)
- Maven

## Struktura projekta

```
agencijaKarata/
├── konacni.mwb                        # MySQL Workbench model baze
├── projekatAgencijaPraviDDL.sql       # DDL - kreiranje šeme i tabela
├── proceduretriggeripogledi.sql       # Trigeri, procedure i pogledi (views)
├── punjenjeBaze.sql                   # Test/inicijalni podaci
├── slikamodela.png                    # ER dijagram modela
├── SpecifikacijaProjektaMatejaSolak.pdf
└── src/main/
    ├── java/org/example/
    │   ├── Main.java / Launcher.java  # Ulazne tačke aplikacije
    │   ├── db/DatabaseConnection.java # Konekcija na bazu
    │   ├── servis/                    # Poslovna logika (servisi)
    │   └── ui/                        # JavaFX kontroleri
    └── resources/
        ├── css/style.css
        ├── fxml/                      # FXML ekrani
        └── db.properties.example      # Šablon za konfiguraciju baze
```

## Model podataka

Baza sadrži tabele: `Agencija`, `Ambasador`, `Radnik`, `Administrator`, `Kupac`, `Lokacija`, `Sektor`, `Koncert`, `Koncert_ima_Sektor`, `Izvodjac`, `Koncert_Izvodjac`, `Rezervacija`, `Kupovina` i `Karta`.

Poslovna logika je delimično implementovana i u samoj bazi:

- **Trigeri** — npr. sprečavanje prodaje karata preko kapaciteta sektora, provera da zbir kapaciteta sektora ne pređe kapacitet lokacije.
- **Procedure** — npr. `slobodna_mjesta_po_sektoru`, `kreiraj_rezervaciju`, `pretvori_u_kupovinu`.
- **Pogledi (views)** — npr. `v_aktivne_rezervacije`, `v_prihod_po_koncertu`, `v_provizije_ambasadora`.

## Podešavanje baze

1. Pokreni MySQL server lokalno.
2. Izvrši SQL skripte u ovom redosledu:
   1. `projekatAgencijaPraviDDL.sql` — kreira šemu `mydb` i sve tabele
   2. `proceduretriggeripogledi.sql` — dodaje trigere, procedure i poglede
   3. `punjenjeBaze.sql` — ubacuje test podatke (opciono)

## Podešavanje konekcije

Konekcija na bazu se čita iz `src/main/resources/db.properties`, koji **nije** deo git repozitorijuma (sadrži lozinku). Pre pokretanja:

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Zatim izmeni `db.properties` sa svojim podacima:

```properties
db.url=jdbc:mysql://localhost:3306/mydb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=tvoja_lozinka
```

## Pokretanje aplikacije

```bash
mvn clean javafx:run
```

ili build pa pokretanje jar-a:

```bash
mvn clean package
java -jar target/agencijaKarata-1.0-SNAPSHOT.jar
```

## Autor

Mateja Šolak
