#punjenje baze 
USE mydb;
SET FOREIGN_KEY_CHECKS = 0; #iskljucim provjeru 

#agencija
INSERT INTO Agencija (idAgencija, Naziv, Adresa, Telefon) VALUES
(1, 'T4F Entertainment BH', 'Zmaja od Bosne 4, Sarajevo', '033-210-100'),
(2, 'Live Nation BH',       'Titova 15, Mostar',          '036-315-200');

#administrator
INSERT INTO Administrator (idAdministrator, Ime, Prezime, Lozinka, Telefon) VALUES
(1, 'Marko', 'Markovic', 'admin123',   '061-100-200'),
(2, 'Ana',   'Anic',     'lozinka456', '062-200-300');

#administrator ima agencija
INSERT INTO Administrator_ima_Agencija (Administrator_idAdministrator, Agencija_idAgencija) VALUES
(1, 1),
(2, 2);

#lokacija
INSERT INTO Lokacija (idLokacija, NazivSale, Adresa, Kapacitet) VALUES
(1, 'Zetra - Olimpijska dvorana', 'Alipasina 1, Sarajevo',  8000),
(2, 'Dom Mladih Mostar',          'Rodoc bb, Mostar',       2000),
(3, 'Borac Arena',                'Dvorisna 2, Banja Luka', 5000);

#sektor
INSERT INTO Sektor (idSektor, Naziv, Kapacitet, Lokacija_idLokacija) VALUES
# Zetra
(1,  'VIP',       500,  1),
(2,  'Parter',    3000, 1),
(3,  'Tribina A', 2500, 1),
(4,  'Tribina B', 2000, 1),
#Dom Mladih
(5,  'VIP',       200,  2),
(6,  'Parter',    1000, 2),
(7,  'Galerija',  800,  2),
# Borac Arena
(8,  'VIP',       300,  3),
(9,  'Parter',    2000, 3),
(10, 'Tribina',   2700, 3);

#izvodjac
INSERT INTO Izvodjac (idIzvodjac, Naziv) VALUES
(1, 'Dubioza Kolektiv'),
(2, 'Bajaga i Instruktori'),
(3, 'Hladno Pivo'),
(4, 'Laibach'),
(5, 'Crvena Jabuka'),
(6, 'Bijelo Dugme Tribute Band'),
(7, 'Zabranjeno Pusenje'),
(8, 'Plavi Orkestar');

#kupac
INSERT INTO Kupac (idKupac, Ime, Prezime, Email, Telefon) VALUES
(1, 'Petar', 'Petrovic', 'petar.p@email.com', '061-100-001'),
(2, 'Ana',   'Anic',     'ana.anic@email.com', '061-100-002'),
(3, 'Mirza', 'Mujic',    'mirza.m@email.com',  '061-100-003'),
(4, 'Sara',  'Savic',    'sara.s@email.com',   '061-100-004'),
(5, 'Ivan',  'Ivanic',   'ivan.i@email.com',   '061-100-005'),
(6, 'Amra',  'Hadzic',   'amra.h@email.com',   '061-100-006');

#radnik
INSERT INTO Radnik (idRadnika, Ime, Prezime, Pozicija, Telefon, Agencija_idAgencija) VALUES
(1, 'Nikola', 'Nikolic',   'Prodavac karata',  '062-200-001', 1),
(2, 'Jelena', 'Jelenic',   'Menadzer prodaje', '062-200-002', 1),
(3, 'Haris',  'Hasanovic', 'Prodavac karata',  '062-200-003', 2),
(4, 'Maja',   'Majic',     'Administrator',    '062-200-004', 1);

#ambasador
INSERT INTO Ambasador (idAmbasador, Ime, Prezime, Senior, Telefon, Agencija_idAgencija) VALUES
(1, 'Kenan', 'Kuric', 1, '063-300-001', 1),
(2, 'Lejla', 'Lizde', 0, '063-300-002', 1),
(3, 'Bojan', 'Bojic', 1, '063-300-003', 2),
(4, 'Nina',  'Ninic', 0, '063-300-004', 2);

#koncert
INSERT INTO Koncert (idKoncerta, Naziv, Datum, Vrijeme, Lokacija_idLokacija) VALUES
(1, 'Dubioza Kolektiv - Zetra 2024', '2024-09-15 00:00:00', '20:00:00', 1),
(2, 'Bajaga & Friends - Mostar',      '2024-10-05 00:00:00', '20:00:00', 2),
(3, 'Rock Night BH',                  '2024-11-10 00:00:00', '19:00:00', 3),
(4, 'Crvena Jabuka - 40 godina',      '2024-12-01 00:00:00', '19:30:00', 1);

#koncert ima sektor
INSERT INTO Koncert_ima_Sektor (Koncert_idKoncerta, Sektor_idSektor, CijenaKarte) VALUES
-- Dubioza
(1, 1, 120.00), (1, 2, 60.00), (1, 3, 40.00), (1, 4, 35.00),
-- Bajaga
(2, 5, 100.00), (2, 6, 55.00), (2, 7, 45.00),
-- Rock Night
(3, 8, 90.00),  (3, 9, 50.00), (3, 10, 30.00),
-- Crvena Jabuka
(4, 1, 150.00), (4, 2, 80.00), (4, 3, 55.00), (4, 4, 45.00);

#koncert izfodjac
INSERT INTO Koncert_Izvodjac (Koncert_idKoncerta, Izvodjac_idIzvodjac) VALUES
(1, 1), -- Dubioza Kolektiv
(1, 7), -- Zabranjeno Pusenje (support)
(2, 2), -- Bajaga
(2, 8), -- Plavi Orkestar (support)
(3, 3), -- Hladno Pivo
(3, 4), -- Laibach
(3, 6), -- Bijelo Dugme Tribute
(4, 5); -- Crvena Jabuka

#kupovina
INSERT INTO Kupovina (idKupovina, DatumKupovine, UkupanIznos, NacinPlacanja, Radnik_idRadnika) VALUES
(1, '2024-08-05 11:00:00', 240.00, 'kartica',  1),  -- 2x VIP Dubioza
(2, '2024-08-06 15:30:00', 180.00, 'gotovina', 2),  -- 3x Parter Dubioza
(3, '2024-08-07 12:00:00', 310.00, 'kartica',  3),  -- 2x VIP + 2x Parter Bajaga
(4, '2024-08-08 10:00:00', 200.00, 'kartica',  1);  -- Rock Night + Crvena Jabuka karte

#rezervacija
INSERT INTO Rezervacija
  (idRezervacija, VrijemeRezervacije, RokIsteka, StatusRezervacije,
   Kupac_idKupac, Ambasador_idAmbasador, ZaradjenaProvizija)
VALUES
(1, '2024-08-01 10:30:00', '2024-08-02 10:30:00', 'potvrdjena', 1, 1, 3.00),
(2, '2024-08-02 14:00:00', '2024-08-03 14:00:00', 'potvrdjena', 2, 2, 2.75),
(3, '2024-08-05 09:15:00', '2024-08-06 09:15:00', 'potvrdjena', 3, 1, 4.50),
(4, '2024-08-10 16:45:00', '2024-08-11 16:45:00', 'istekla',    4, 3, 0.00);

#karta
INSERT INTO Karta
  (idKarte, Sjediste, IdKarteAgencija, StatusKarte,
   Kupovina_idKupovina, Rezervacija_idRezervacija,
   Koncert_ima_Sektor_Koncert_idKoncerta, Koncert_ima_Sektor_Sektor_idSektor)
VALUES
-- Dubioza VIP (sektor 1, k 500) - prodato - Kupovina 1, Rez 1
(1,  'A-01',  'T4F-001-2024', 'prodata',    1, 1, 1, 1),
(2,  'A-02',  'T4F-002-2024', 'prodata',    1, 1, 1, 1),
-- Dubioza Parter (sektor 2, k 3000) - prodato - Kupovina 2, Rez 2
(3,  'P-101', 'T4F-003-2024', 'prodata',    2, 2, 1, 2),
(4,  'P-102', 'T4F-004-2024', 'prodata',    2, 2, 1, 2),
(5,  'P-103', 'T4F-005-2024', 'prodata',    2, 2, 1, 2),
-- Bajaga VIP (sektor 5, k 200) - rezervisano - Kupovina 3, Rez 3
(6,  'B-01',  'T4F-006-2024', 'rezervisana', 3, 3, 2, 5),
(7,  'B-02',  'T4F-007-2024', 'rezervisana', 3, 3, 2, 5),
-- Bajaga Parter (sektor 6, k 1000) - prodato - Kupovina 3, Rez 3
(8,  NULL,    'T4F-008-2024', 'prodata',   3, 3, 2, 6),
(9,  NULL,    'T4F-009-2024', 'prodata',   3, 3, 2, 6),
-- Rock Night Parter (sektor 9, k 2000) - prodato - Kupovina 4, Rez 4
(10, NULL,    'T4F-010-2024', 'prodata',   4, 4, 3, 9),
(11, NULL,    'T4F-011-2024', 'prodata',   4, 4, 3, 9),
-- Crvena Jabuka Parter (sektor 2, k 3000) - prodato - Kupovina 4, Rez 4
(12, NULL,    'T4F-012-2024', 'prodata',   4, 4, 4, 2),
(13, NULL,    'T4F-013-2024', 'prodata',   4, 4, 4, 2),
-- Crvena Jabuka VIP (sektor 1, k 500) - prodato - Kupovina 4, Rez 4
(14, 'V-01',  'T4F-014-2024', 'prodata',    4, 4, 4, 1);

SET FOREIGN_KEY_CHECKS = 1; #ukljucim  provjeru 

#provjera koliko je ubacenih
SELECT 'Agencije:'     AS Tabela, COUNT(*) AS Broj FROM Agencija         UNION ALL
SELECT 'Lokacije:',               COUNT(*)         FROM Lokacija         UNION ALL
SELECT 'Sektori:',                COUNT(*)         FROM Sektor           UNION ALL
SELECT 'Izvodjaci:',              COUNT(*)         FROM Izvodjac         UNION ALL
SELECT 'Kupci:',                  COUNT(*)         FROM Kupac            UNION ALL
SELECT 'Radnici:',                COUNT(*)         FROM Radnik           UNION ALL
SELECT 'Ambasadori:',             COUNT(*)         FROM Ambasador        UNION ALL
SELECT 'Koncerti:',               COUNT(*)         FROM Koncert          UNION ALL
SELECT 'Konc.Sektori:',          COUNT(*)         FROM Koncert_ima_Sektor UNION ALL
SELECT 'Rezervacije:',            COUNT(*)         FROM Rezervacija      UNION ALL
SELECT 'Kupovine:',               COUNT(*)         FROM Kupovina         UNION ALL
SELECT 'Karte:',                  COUNT(*)         FROM Karta;
