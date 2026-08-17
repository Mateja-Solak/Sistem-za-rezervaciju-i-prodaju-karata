USE `mydb`;

#######################
# TRIGGERI
################

###triger koji nece da dozvoli da se proda vise karata na nekom sektoru neko sto je maksimlana kapacitet tog sektora###
DROP TRIGGER IF EXISTS provjeri_broj_mjesta_sektora;
delimiter $$
create trigger provjeri_broj_mjesta_sektora
before insert on Karta
for each row
begin
	declare v_prodato int;
    declare v_kapacitet int;

    #uzecemo prvo kapacitet sektora za koji se ubacuje karta
    select s.Kapacitet into v_kapacitet
    from sektor s
    where s.idSektor = NEW.Koncert_ima_Sektor_Sektor_idSektor;

    ###prebrojacemo koliko je karata rezervisano ili prodato za taj sektor na tom koncertu
    select count(*) into v_prodato
    from karta kart
    where kart.Koncert_ima_Sektor_Koncert_idKoncerta=new.Koncert_ima_Sektor_Koncert_idKoncerta
    and kart.Koncert_ima_Sektor_Sektor_idSektor=new.Koncert_ima_Sektor_Sektor_idSektor
    and kart.StatusKarte IN ('rezervisana', 'prodata');

    ###ako nema vise mjesta bacicemo gresku
    if v_prodato >= v_kapacitet then
    signal sqlstate '45000'
	set message_text='Nema vise slobodnih karata za ovaj koncert';
    end if;

end $$
delimiter ;

DROP TRIGGER IF EXISTS before_sektor_insert;
delimiter $$

create trigger before_sektor_insert
before insert on sektor
for each row
begin
    declare v_kapacitet_lokacije int;
    declare v_zauzeto int;

    -- Kapacitet lokacije
    select Kapacitet into v_kapacitet_lokacije
    from Lokacija
    where idLokacija = new.Lokacija_idLokacija;

    -- Suma kapaciteta vec postojecih sektora te lokacije
    select coalesce(SUM(Kapacitet), 0) into v_zauzeto
    from Sektor
    where Lokacija_idLokacija = new.Lokacija_idLokacija;

    if (v_zauzeto + NEW.Kapacitet) > v_kapacitet_lokacije then
        signal sqlstate '45000'
            set message_text = 'Ukupan kapacitet sektora premašuje kapacitet lokacije.';
    end if;
end$$
delimiter ;

DROP TRIGGER IF EXISTS before_sektor_update;
delimiter $$
-- Isti trigger za UPDATE
create trigger before_sektor_update
before update on sektor
for each row
begin
    declare v_kapacitet_lokacije int;
    declare v_zauzeto int;

    select Kapacitet into v_kapacitet_lokacije
    from Lokacija
    where idLokacija = new.Lokacija_idLokacija;

    ###moramo iskuljuciti trenutni red(old) jer se on mijanja u ovom nasem triggeru
    select coalesce(SUM(Kapacitet), 0) into v_zauzeto
    from Sektor
    where Lokacija_idLokacija = NEW.Lokacija_idLokacija
      and idSektor != OLD.idSektor;

    if (v_zauzeto + NEW.Kapacitet) > v_kapacitet_lokacije THEN
        signal sqlstate '45000'
            set message_text = 'Ukupan kapacitet sektora premašuje kapacitet lokacije.';
    end if;
end$$
delimiter ;

#trigger provjerava da li koncert i sektor imaju istu lokaciju da mi se ne bi desilo da imam 
#neki koncert na drugoj lokaciji i da povezujem pogresan sektor
DROP TRIGGER IF EXISTS before_koncert_ima_sektor_insert;
DELIMITER $$

create trigger before_koncert_ima_sektor_insert
before insert on koncert_ima_sektor
for each row
begin
    declare v_lokacija_koncerta int;
    declare v_lokacija_sektora int;

    select Lokacija_idLokacija into v_lokacija_koncerta
    from Koncert
    where idKoncerta = new.Koncert_idKoncerta;

    select Lokacija_idLokacija into v_lokacija_sektora
    from Sektor
    where idSektor = new.Sektor_idSektor;

    if v_lokacija_koncerta != v_lokacija_sektora then
        signal SQLSTATE '45000'
            set MESSAGE_TEXT = 'Sektor ne pripada lokaciji na kojoj se održava koncert.';
    end if;
end$$

DELIMITER ;
#ubaciuje direktno vrijeme ako nije prosljedjeno
DROP TRIGGER IF EXISTS before_rezervacija_insert;
DELIMITER $$

create trigger before_rezervacija_insert
before insert on rezervacija
for each row
begin
    #ako vrijeme nije prosljedjeno
    if new.VrijemeRezervacije is null then
        set new.VrijemeRezervacije = NOW();
    end if;

#rok isteka je 24h
    set new.RokIsteka = DATE_ADD(NEW.VrijemeRezervacije, INTERVAL 24 HOUR);
end$$

DELIMITER ;

#######################
## PROCEDURE
########### 

DROP PROCEDURE IF EXISTS slobodna_mjesta_po_sektoru;
DELIMITER $$

create procedure slobodna_mjesta_po_sektoru(IN p_idKoncerta INT)
begin
    select
        s.idSektor,
        s.Naziv AS NazivSektora,
        s.Kapacitet,
        COUNT(CASE WHEN k.StatusKarte IN ('rezervisana', 'prodata') THEN 1 END) AS Prodato,
        s.Kapacitet - COUNT(CASE WHEN k.StatusKarte IN ('rezervisana', 'prodata') THEN 1 END) AS Slobodno,
        kis.CijenaKarte
    from Koncert_ima_Sektor kis
    join Sektor s on s.idSektor = kis.Sektor_idSektor
    left join Karta k on k.Koncert_ima_Sektor_Sektor_idSektor = kis.Sektor_idSektor
                      and k.Koncert_ima_Sektor_Koncert_idKoncerta = kis.Koncert_idKoncerta
    where kis.Koncert_idKoncerta = p_idKoncerta
	group by s.idSektor, s.Naziv, s.Kapacitet, kis.CijenaKarte;
end$$

DELIMITER ;

DROP PROCEDURE IF EXISTS kreiraj_rezervaciju;
DELIMITER $$

create procedure kreiraj_rezervaciju(
    in p_idKupca int,
    in p_idAmbasadora int,
    in p_idKoncerta int,
    in p_idSektora int,
    in p_brojKarata int
)
begin
    declare v_slobodno int;
    declare v_cijena decimal(5,2);
    declare v_provizija decimal(5,2);
    declare v_idRezervacije int;
    declare i int default 1;

  #provjeri slobodna mjesta
    select
        s.Kapacitet - COUNT(case when k.StatusKarte in ('rezervisana', 'prodata') then 1 end)
    into v_slobodno
    from Koncert_ima_Sektor kis
    join Sektor s on s.idSektor = kis.Sektor_idSektor
    left join Karta k on k.Koncert_ima_Sektor_Sektor_idSektor = kis.Sektor_idSektor
                      and k.Koncert_ima_Sektor_Koncert_idKoncerta = kis.Koncert_idKoncerta
    where kis.Koncert_idKoncerta = p_idKoncerta
      and kis.Sektor_idSektor = p_idSektora
    group by  s.Kapacitet;

    if v_slobodno is null or v_slobodno < p_brojKarata then
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Nema dovoljno slobodnih mjesta u odabranom sektoru.';
   end if;

    #moramo sada dohvatiti cijenu karte i izracunati proziviju koja je 5% 
    select CijenaKarte into v_cijena
    from Koncert_ima_Sektor
    where Koncert_idKoncerta = p_idKoncerta
      and Sektor_idSektor = p_idSektora;

   set v_provizija = (v_cijena * p_brojKarata) * 0.05;

    -- Kreiraj rezervaciju
    insert into Rezervacija (
        idRezervacija, VrijemeRezervacije, RokIsteka,
        StatusRezervacije, Kupac_idKupac,
        Ambasador_idAmbasador, ZaradjenaProvizija
    )
    values (
        NULL, NOW(), DATE_ADD(NOW(), INTERVAL 24 HOUR),
        'aktivna', p_idKupca, p_idAmbasadora, v_provizija
    );

    set v_idRezervacije = LAST_INSERT_ID();

    -- moram sada update kartu da je rezervisna nakon pravljenja rezervacije
    while i <= p_brojKarata do
        insert into Karta (
            idKarte, Sjediste, IdKarteAgencija, StatusKarte,
            Kupovina_idKupovina, Rezervacija_idRezervacija,
            Koncert_ima_Sektor_Koncert_idKoncerta,
            Koncert_ima_Sektor_Sektor_idSektor
        )
        values (
            null, null,
            CONCAT('AGN-', p_idKoncerta, '-', p_idSektora, '-', TIMESTAMP(), '-', i),
            'rezervisana', NULL, v_idRezervacije,
            p_idKoncerta, p_idSektora
        );
        set i = i + 1;
    end while;

    select v_idRezervacije as idRezervacije, v_provizija as ZaradjenaProvizija;
end$$

DELIMITER ;

DROP PROCEDURE IF EXISTS pretvori_u_kupovinu;
DELIMITER $$
create procedure pretvori_u_kupovinu(IN p_idRezervacije int, IN p_idRadnika int,
                                     IN p_nacinPlacanja varchar(15))
begin
    declare v_status VARCHAR(10);
    declare v_rokIsteka DATETIME;
    declare v_brojKarata INT;
    declare v_cijena DECIMAL(5,2);
    declare v_ukupno DECIMAL(5,2);
    declare v_idKupovine INT;

    -- moramo provjeriti da li rezervacija postoji i da nije otkazan
    select StatusRezervacije, RokIsteka
    into v_status, v_rokIsteka
    from Rezervacija
    where idRezervacija = p_idRezervacije;

    if v_status is null then
        signal SQLSTATE '45000'
            set MESSAGE_TEXT = 'Rezervacija ne postoji.';
    end if;

    if v_status != 'aktivna' then
        signal sqlstate '45000'
            set MESSAGE_TEXT = 'Rezervacija nije aktivna.';
    end if;

    if v_rokIsteka < NOW() then
        signal SQLSTATE '45000'
            set MESSAGE_TEXT = 'Rezervacija je istekla.';
    end if;

    #izracunati ukupan iznos i ukupan broj karata
    #moze ovde i dva odvojena upita ali mi je bilo jednostavnije napisati jedan
    select
        COUNT(*),
        SUM(kis.CijenaKarte)
    into v_brojKarata, v_ukupno
    from Karta k
    join Koncert_ima_Sektor kis
        on kis.Koncert_idKoncerta = k.Koncert_ima_Sektor_Koncert_idKoncerta
       and kis.Sektor_idSektor = k.Koncert_ima_Sektor_Sektor_idSektor
    where k.Rezervacija_idRezervacija = p_idRezervacije
      and k.StatusKarte = 'rezervisana';

	#kreiram kupovinu
    insert into Kupovina (idKupovina, DatumKupovine, UkupanIznos, NacinPlacanja, Radnik_idRadnika)
    values (NULL, NOW(), v_ukupno, p_nacinPlacanja, p_idRadnika);

    set v_idKupovine = LAST_INSERT_ID();

    #azurirtati karte
    update Karta
    set StatusKarte = 'prodata',
        Kupovina_idKupovina = v_idKupovine
    where Rezervacija_idRezervacija = p_idRezervacije
      and StatusKarte = 'rezervisana';

    -- Ažuriraj rezervaciju
    update Rezervacija
    set StatusRezervacije = 'realizovana'
    where idRezervacija = p_idRezervacije;

    select v_idKupovine as idKupovine, v_ukupno as UkupanIznos, v_brojKarata as BrojKarata;
end$$
delimiter ;

#########################
#POGLEDI
######################

# detalji svake karte sa nazivima koncerta i sektora
#create or replace ako zelim da izvrsim citavu sql 
create  view v_karte_detalji as
select
    k.idKarte,
    k.Sjediste,
    k.IdKarteAgencija,
    k.StatusKarte,
    ko.Naziv  as NazivKoncerta,
    s.Naziv  as NazivSektora,
    ks.CijenaKarte,
    k.Kupovina_idKupovina,
    k.Rezervacija_idRezervacija,
    k.Koncert_ima_Sektor_Koncert_idKoncerta,
    k.Koncert_ima_Sektor_Sektor_idSektor
from Karta k
join Koncert_ima_Sektor ks
    on k.Koncert_ima_Sektor_Koncert_idKoncerta = ks.Koncert_idKoncerta
   and k.Koncert_ima_Sektor_Sektor_idSektor    = ks.Sektor_idSektor
join Koncert ko on ks.Koncert_idKoncerta = ko.idKoncerta
JOIN Sektor  s  on ks.Sektor_idSektor    = s.idSektor;

# 2. aktivne rezervacije sa imenom kupca, ambasadora i brojem karata
create view v_aktivne_rezervacije as
select
    r.idRezervacija,
    r.VrijemeRezervacije,
    r.RokIsteka,
    r.ZaradjenaProvizija,
    CONCAT(ku.Ime, ' ', ku.Prezime) as ImeKupca,
    CONCAT(a.Ime,  ' ', a.Prezime)  as ImeAmbasadora,
    COUNT(k.idKarte)                as BrojKarata
from Rezervacija r
left join Kupac     ku on r.Kupac_idKupac             = ku.idKupac
left join Ambasador a  on r.Ambasador_idAmbasador     = a.idAmbasador
left join Karta     k  on k.Rezervacija_idRezervacija = r.idRezervacija
                       and k.StatusKarte = 'rezervisana'
where r.StatusRezervacije = 'aktivna'
group by r.idRezervacija, r.VrijemeRezervacije, r.RokIsteka,
         r.ZaradjenaProvizija, ku.Ime, ku.Prezime, a.Ime, a.Prezime;

# 3 ukupan prihod i broj prodatih karata po koncertu ovaj pogled se ne koristi trenutno ali mi je potreban za dalje razvijanje aplikacije
create view v_prihod_po_koncertu as
select
    ko.idKoncerta,
    ko.Naziv as NazivKoncerta,
    ko.Datum,
    l.NazivSale,
    COUNT(case when k.StatusKarte = 'prodata' then 1 end) as BrojProdatihKarata,
    COALESCE(SUM(case when k.StatusKarte = 'prodata' then ks.CijenaKarte end), 0)  as UkupanPrihod
from Koncert ko
join Lokacija l on ko.Lokacija_idLokacija = l.idLokacija
left join Koncert_ima_Sektor ks on ks.Koncert_idKoncerta = ko.idKoncerta
left join Karta k
    on k.Koncert_ima_Sektor_Koncert_idKoncerta = ks.Koncert_idKoncerta
   and k.Koncert_ima_Sektor_Sektor_idSektor    = ks.Sektor_idSektor
group by ko.idKoncerta, ko.Naziv, ko.Datum, l.NazivSale;

# 4 ukupna zarada prozivije po amabasadoru ovaj pogled se nigdje ne koristi ali mi je koristan za dalje razvijanje aplikacije
create view v_provizije_ambasadora as
select
    a.idAmbasador,
    CONCAT(a.Ime, ' ', a.Prezime) as ImeAmbasadora,
    a.Senior,
    ag.Naziv as NazivAgencije,
    COUNT(r.idRezervacija) as BrojRezervacija,
    COALESCE(SUM(r.ZaradjenaProvizija), 0) as UkupnaProvizija
from Ambasador a
join Agencija ag on a.Agencija_idAgencija = ag.idAgencija
left join Rezervacija r on r.Ambasador_idAmbasador = a.idAmbasador
group by a.idAmbasador, a.Ime, a.Prezime, a.Senior, ag.Naziv;
