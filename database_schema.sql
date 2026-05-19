-- ============================================
-- Nedelco_Delivery_App - MySQL Database Schema
-- 5 Tabele relationate
-- ============================================

CREATE DATABASE IF NOT EXISTS nedelco_delivery_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE nedelco_delivery_db;

-- ============================================
-- Tabel 1: CATEGORII
-- ============================================
CREATE TABLE IF NOT EXISTS categorii (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nume        VARCHAR(100) NOT NULL,
    descriere   VARCHAR(255),
    icon        VARCHAR(50) DEFAULT '🍽️',
    creat_la    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Tabel 2: PRODUSE
-- ============================================
CREATE TABLE IF NOT EXISTS produse (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nume            VARCHAR(150) NOT NULL,
    descriere       VARCHAR(500),
    pret            DECIMAL(10, 2) NOT NULL CHECK (pret >= 0),
    categorie_id    INT NOT NULL,
    disponibil      BOOLEAN DEFAULT TRUE,
    creat_la        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (categorie_id) REFERENCES categorii(id) ON DELETE RESTRICT
);

-- ============================================
-- Tabel 3: CLIENTI
-- ============================================
CREATE TABLE IF NOT EXISTS clienti (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nume        VARCHAR(100) NOT NULL,
    prenume     VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    telefon     VARCHAR(20),
    adresa      VARCHAR(300),
    creat_la    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Tabel 4: CURIERI
-- ============================================
CREATE TABLE IF NOT EXISTS curieri (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nume        VARCHAR(100) NOT NULL,
    prenume     VARCHAR(100) NOT NULL,
    telefon     VARCHAR(20) NOT NULL,
    email       VARCHAR(150) UNIQUE,
    vehicul     ENUM('BICICLETA', 'SCUTER', 'AUTO', 'PE_JOS') DEFAULT 'SCUTER',
    status      ENUM('DISPONIBIL', 'IN_LIVRARE', 'INACTIV') DEFAULT 'DISPONIBIL',
    creat_la    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Tabel 5: COMENZI + DETALII_COMENZI
-- ============================================
CREATE TABLE IF NOT EXISTS comenzi (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    client_id       INT NOT NULL,
    curier_id       INT,
    status          ENUM('NOUA','CONFIRMATA','IN_PREPARARE','IN_LIVRARE','LIVRATA','ANULATA') DEFAULT 'NOUA',
    total           DECIMAL(10, 2) DEFAULT 0.00,
    adresa_livrare  VARCHAR(300) NOT NULL,
    observatii      VARCHAR(500),
    creat_la        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    actualizat_la   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clienti(id) ON DELETE RESTRICT,
    FOREIGN KEY (curier_id) REFERENCES curieri(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS detalii_comenzi (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    comanda_id  INT NOT NULL,
    produs_id   INT NOT NULL,
    cantitate   INT NOT NULL DEFAULT 1 CHECK (cantitate > 0),
    pret_unitar DECIMAL(10, 2) NOT NULL,
    subtotal    DECIMAL(10, 2) GENERATED ALWAYS AS (cantitate * pret_unitar) STORED,
    FOREIGN KEY (comanda_id) REFERENCES comenzi(id) ON DELETE CASCADE,
    FOREIGN KEY (produs_id)  REFERENCES produse(id) ON DELETE RESTRICT
);

-- ============================================================
-- DATE DE TEST — 50 inregistrari per tabel principal
-- ============================================================

-- ──────────────────────────────────────────
-- CATEGORII (10 categorii — baza pentru cele 50 de produse)
-- ──────────────────────────────────────────
INSERT INTO categorii (nume, descriere, icon) VALUES
('Burgeri',    'Burgeri proaspeti si savurosi',       '🍔'),
('Pizza',      'Pizza italiana autentica',             '🍕'),
('Bauturi',    'Sucuri, apa si bauturi racoritoare',   '🥤'),
('Deserturi',  'Prajituri si dulciuri',                '🍰'),
('Salate',     'Salate proaspete si sanatoase',        '🥗'),
('Paste',      'Paste italiene cu diferite sosuri',    '🍝'),
('Supe',       'Supe si ciorbe traditionale',          '🍲'),
('Sandvisuri', 'Sandvisuri si wraps',                  '🥪'),
('Gratar',     'Preparate la gratar',                  '🥩'),
('Mic Dejun',  'Preparate pentru dimineata',           '🍳');

-- ──────────────────────────────────────────
-- PRODUSE (50 produse)
-- ──────────────────────────────────────────
INSERT INTO produse (nume, descriere, pret, categorie_id, disponibil) VALUES
('Double Burger',          'Burger dublu cu branza si bacon',             45.00, 1, TRUE),
('Fish Burger',            'Burger cu peste crocant si sos tartar',       38.00, 1, TRUE),
('Cheese Burger',          'Burger cu cheddar topit',                     35.00, 1, TRUE),
('Beef Burger',            'Burger cu carne de vita 200g',                42.00, 1, TRUE),
('Chicken Burger',         'Burger cu piept de pui pane',                 37.00, 1, TRUE),
('BBQ Burger',             'Burger cu sos BBQ si ceapa caramelizata',     48.00, 1, TRUE),
('Veggie Burger',          'Burger vegetarian cu naut',                   33.00, 1, TRUE),
('Mushroom Burger',        'Burger cu ciuperci si sos de trufe',          50.00, 1, FALSE),
('Pizza Pepperoni',        'Pizza clasica cu pepperoni',                  65.00, 2, TRUE),
('Pizza Veggie',           'Pizza cu legume proaspete',                   58.00, 2, TRUE),
('Margherita',             'Pizza clasica cu mozzarella',                 55.00, 2, TRUE),
('Pizza Quattro Stagioni', 'Pizza cu 4 ingrediente sezoniere',            70.00, 2, TRUE),
('Pizza Diavola',          'Pizza picanta cu ardei iute',                 67.00, 2, TRUE),
('Pizza Funghi',           'Pizza cu ciuperci si mozzarella',             60.00, 2, TRUE),
('Pizza Hawaiana',         'Pizza cu sunca si ananas',                    62.00, 2, FALSE),
('Calzone',                'Pizza inchisa cu branza si sunca',            68.00, 2, TRUE),
('Coca-Cola',              'Bautura racoritoare 500ml',                   18.00, 3, TRUE),
('Suc Portocale',          'Suc natural de portocale 400ml',              22.00, 3, TRUE),
('Apa Minerala',           'Apa minerala 500ml',                          10.00, 3, TRUE),
('Limonada Menta',         'Limonada cu menta si ghimbir',                25.00, 3, TRUE),
('Smoothie Capsuni',       'Smoothie din capsuni proaspete',              28.00, 3, TRUE),
('Ceai Verde',             'Ceai verde cu lamaie',                        15.00, 3, TRUE),
('Cheesecake',             'Cheesecake cu fructe de padure',              35.00, 4, TRUE),
('Tiramisu',               'Tiramisu italian clasic',                     32.00, 4, TRUE),
('Brownie Ciocolata',      'Brownie cald cu inghetata',                   30.00, 4, TRUE),
('Clatite cu Dulceata',    'Clatite cu dulceata de caise',                28.00, 4, TRUE),
('Profiterol',             'Profiterol cu frisca si ciocolata',           33.00, 4, FALSE),
('Salata Caesar',          'Salata Caesar cu pui',                        40.00, 5, TRUE),
('Salata Greaca',          'Salata cu feta si masline',                   38.00, 5, TRUE),
('Salata Caprese',         'Rosii, mozzarella, busuioc',                  36.00, 5, TRUE),
('Salata Tonno',           'Salata cu ton si oua',                        42.00, 5, TRUE),
('Spaghetti Carbonara',    'Paste cu bacon, oua si parmezan',             55.00, 6, TRUE),
('Penne Arrabiata',        'Paste cu sos de rosii picant',                48.00, 6, TRUE),
('Fettuccine Alfredo',     'Paste cu sos de smantana',                    52.00, 6, TRUE),
('Lasagna',                'Lasagna clasica cu carne',                    60.00, 6, TRUE),
('Tagliatelle Funghi',     'Paste cu ciuperci si trufe',                  58.00, 6, FALSE),
('Ciorba de Pui',          'Ciorba traditionala de pui cu taitei',        30.00, 7, TRUE),
('Supa Crema Rosii',       'Supa crema din rosii coapte',                 28.00, 7, TRUE),
('Bors de Vita',           'Bors traditional moldovenesc',                32.00, 7, TRUE),
('Supa Crema Broccoli',    'Supa crema de broccoli cu smantana',          27.00, 7, TRUE),
('Club Sandwich',          'Sandwich triplu cu pui, bacon si salata',     42.00, 8, TRUE),
('Wrap Pui',               'Wrap cu pui la gratar si legume',             38.00, 8, TRUE),
('Toast Avocado',          'Toast cu avocado si ou pocheat',              35.00, 8, TRUE),
('Panini Prosciutto',      'Panini cu prosciutto si mozzarella',          40.00, 8, TRUE),
('Mici la Gratar',         'Mici traditionali moldovenesti x6',           45.00, 9, TRUE),
('Cotlet de Porc',         'Cotlet de porc la gratar cu garnitura',       65.00, 9, TRUE),
('Pui la Gratar',          'Jumatate de pui la gratar',                   55.00, 9, TRUE),
('Omleta cu Legume',       'Omleta cu ardei, rosii si branza',            28.00, 10, TRUE),
('Pancakes cu Miere',      'Pancakes americane cu miere si unt',          32.00, 10, TRUE),
('Granola cu Iaurt',       'Granola cu iaurt grecesc si fructe',          25.00, 10, TRUE);

-- ──────────────────────────────────────────
-- CLIENTI (50 clienti)
-- ──────────────────────────────────────────
INSERT INTO clienti (nume, prenume, email, telefon, adresa) VALUES
('Nedelco',    'Alexandru', 'alex.nedelco@email.com',        '+373 69 100001', 'str. Stefan cel Mare 10, Chisinau'),
('Popescu',    'Maria',     'maria.popescu@email.com',       '+373 78 100002', 'str. Puskin 5, Chisinau'),
('Ionescu',    'Andrei',    'andrei.ionescu@email.com',      '+373 60 100003', 'bd. Dacia 22, Chisinau'),
('Rusu',       'Elena',     'elena.rusu@email.com',          '+373 79 100004', 'str. Alba Iulia 3, Chisinau'),
('Ciobanu',    'Victor',    'victor.ciobanu@email.com',      '+373 68 100005', 'str. Mihai Eminescu 8, Chisinau'),
('Turcanu',    'Ana',       'ana.turcanu@email.com',         '+373 69 100006', 'str. Bucuresti 14, Chisinau'),
('Munteanu',   'Ion',       'ion.munteanu@email.com',        '+373 78 100007', 'bd. Moscova 7, Chisinau'),
('Grosu',      'Natalia',   'natalia.grosu@email.com',       '+373 60 100008', 'str. Columna 33, Chisinau'),
('Postolachi', 'Dumitru',   'dumitru.postolachi@email.com',  '+373 69 100009', 'str. Hancesti 2, Chisinau'),
('Botnaru',    'Cristina',  'cristina.botnaru@email.com',    '+373 79 100010', 'str. Trandafirilor 18, Chisinau'),
('Arama',      'Pavel',     'pavel.arama@email.com',         '+373 68 100011', 'bd. Renasterii 9, Chisinau'),
('Belous',     'Irina',     'irina.belous@email.com',        '+373 69 100012', 'str. Calea Orheiului 45, Chisinau'),
('Chirita',    'Sergiu',    'sergiu.chirita@email.com',      '+373 78 100013', 'str. Florilor 6, Chisinau'),
('Darii',      'Liliana',   'liliana.darii@email.com',       '+373 60 100014', 'str. Albisoara 12, Chisinau'),
('Enachi',     'Mihai',     'mihai.enachi@email.com',        '+373 69 100015', 'str. Vasile Alecsandri 3, Chisinau'),
('Furtuna',    'Oxana',     'oxana.furtuna@email.com',       '+373 79 100016', 'str. Ion Creanga 20, Chisinau'),
('Gusan',      'Radu',      'radu.gusan@email.com',          '+373 68 100017', 'bd. Decebal 11, Chisinau'),
('Hancu',      'Tatiana',   'tatiana.hancu@email.com',       '+373 69 100018', 'str. Bujorilor 4, Chisinau'),
('Iacob',      'Valentin',  'valentin.iacob@email.com',      '+373 78 100019', 'str. Cuza Voda 17, Chisinau'),
('Jitari',     'Alina',     'alina.jitari@email.com',        '+373 60 100020', 'str. Mircea cel Batran 8, Chisinau'),
('Leca',       'Gheorghe',  'gheorghe.leca@email.com',       '+373 69 100021', 'str. Sucevei 29, Chisinau'),
('Lupu',       'Valentina', 'valentina.lupu@email.com',      '+373 79 100022', 'str. Plopilor 5, Chisinau'),
('Macari',     'Adrian',    'adrian.macari@email.com',       '+373 68 100023', 'bd. Cantemir 16, Chisinau'),
('Negru',      'Daniela',   'daniela.negru@email.com',       '+373 69 100024', 'str. Zelinski 7, Chisinau'),
('Olaru',      'Petru',     'petru.olaru@email.com',         '+373 78 100025', 'str. Livezi 23, Chisinau'),
('Popa',       'Svetlana',  'svetlana.popa@email.com',       '+373 60 100026', 'str. Studentilor 1, Chisinau'),
('Radu',       'Nicolae',   'nicolae.radu@email.com',        '+373 69 100027', 'bd. Independentei 30, Chisinau'),
('Savca',      'Mariana',   'mariana.savca@email.com',       '+373 79 100028', 'str. Grenoble 44, Chisinau'),
('Stratan',    'Vitalie',   'vitalie.stratan@email.com',     '+373 68 100029', 'str. Miorita 13, Chisinau'),
('Toma',       'Galina',    'galina.toma@email.com',         '+373 69 100030', 'str. Vasile Lupu 9, Chisinau'),
('Ungureanu',  'Aureliu',   'aureliu.ungureanu@email.com',   '+373 78 100031', 'str. Titulescu 27, Chisinau'),
('Vartic',     'Veronica',  'veronica.vartic@email.com',     '+373 60 100032', 'str. Petricani 38, Chisinau'),
('Zaporojan',  'Constantin','constantin.zap@email.com',      '+373 69 100033', 'bd. Traian 6, Chisinau'),
('Balan',      'Larisa',    'larisa.balan@email.com',        '+373 79 100034', 'str. Voluntarilor 15, Chisinau'),
('Cebotari',   'Dorin',     'dorin.cebotari@email.com',      '+373 68 100035', 'str. Ion Voda 21, Chisinau'),
('Dabija',     'Nadejda',   'nadejda.dabija@email.com',      '+373 69 100036', 'str. Calea Iesilor 10, Chisinau'),
('Esanu',      'Leonid',    'leonid.esanu@email.com',        '+373 78 100037', 'str. M. Costin 4, Chisinau'),
('Filip',      'Rodica',    'rodica.filip@email.com',        '+373 60 100038', 'str. Diminetii 32, Chisinau'),
('Gavrilita',  'Tudor',     'tudor.gavrilita@email.com',     '+373 69 100039', 'str. Uzinelor 19, Chisinau'),
('Hadarca',    'Olga',      'olga.hadarca@email.com',        '+373 79 100040', 'str. Sarmizegetusa 7, Chisinau'),
('Ionita',     'Florentin', 'florentin.ionita@email.com',    '+373 68 100041', 'str. Drumul Viilor 25, Chisinau'),
('Lazar',      'Tatiana',   'tatiana.lazar@email.com',       '+373 69 100042', 'str. Burebista 11, Chisinau'),
('Mahu',       'Vasile',    'vasile.mahu@email.com',         '+373 78 100043', 'bd. Moscova 55, Chisinau'),
('Nour',       'Diana',     'diana.nour@email.com',          '+373 60 100044', 'str. Bulgara 3, Chisinau'),
('Oprea',      'Gheorghe',  'gheorghe.oprea@email.com',      '+373 69 100045', 'str. Arboroasa 8, Chisinau'),
('Paladi',     'Irina',     'irina.paladi@email.com',        '+373 79 100046', 'str. Calea Basarabiei 42, Chisinau'),
('Romanciuc',  'Sergiu',    'sergiu.romanciuc@email.com',    '+373 68 100047', 'str. Pietrarilor 16, Chisinau'),
('Soltan',     'Natalia',   'natalia.soltan@email.com',      '+373 69 100048', 'str. Gh. Asachi 9, Chisinau'),
('Tabuncic',   'Andrei',    'andrei.tabuncic@email.com',     '+373 78 100049', 'str. Sprancenoaia 5, Chisinau'),
('Ursu',       'Lilia',     'lilia.ursu@email.com',          '+373 60 100050', 'str. Viilor 28, Chisinau');

-- ──────────────────────────────────────────
-- CURIERI (50 curieri)
-- ──────────────────────────────────────────
INSERT INTO curieri (nume, prenume, telefon, email, vehicul, status) VALUES
('Vrabie',      'Ion',        '+373 69 200001', 'ion.vrabie@delivery.com',        'SCUTER',    'DISPONIBIL'),
('Moraru',      'Vasile',     '+373 69 200002', 'vasile.moraru@delivery.com',     'BICICLETA', 'DISPONIBIL'),
('Lupan',       'Dorin',      '+373 69 200003', 'dorin.lupan@delivery.com',       'AUTO',      'IN_LIVRARE'),
('Grama',       'Sergiu',     '+373 69 200004', 'sergiu.grama@delivery.com',      'SCUTER',    'DISPONIBIL'),
('Botnaru',     'Mihai',      '+373 69 200005', 'mihai.botnaru@delivery.com',     'PE_JOS',    'INACTIV'),
('Cebanu',      'Alexandru',  '+373 69 200006', 'alex.cebanu@delivery.com',       'SCUTER',    'DISPONIBIL'),
('Dragan',      'Victor',     '+373 69 200007', 'victor.dragan@delivery.com',     'AUTO',      'DISPONIBIL'),
('Esanu2',      'Petru',      '+373 69 200008', 'petru.esanu2@delivery.com',      'BICICLETA', 'IN_LIVRARE'),
('Frecauteanu', 'Gheorghe',   '+373 69 200009', 'gh.frecauteanu@delivery.com',    'SCUTER',    'DISPONIBIL'),
('Gilca',       'Nicolae',    '+373 69 200010', 'nic.gilca@delivery.com',         'AUTO',      'INACTIV'),
('Hotineanu',   'Ruslan',     '+373 69 200011', 'ruslan.hotineanu@delivery.com',  'SCUTER',    'DISPONIBIL'),
('Istrati',     'Denis',      '+373 69 200012', 'denis.istrati@delivery.com',     'BICICLETA', 'DISPONIBIL'),
('Josan',       'Marius',     '+373 69 200013', 'marius.josan@delivery.com',      'SCUTER',    'IN_LIVRARE'),
('Kiriac',      'Dumitru',    '+373 69 200014', 'dumitru.kiriac@delivery.com',    'AUTO',      'DISPONIBIL'),
('Lozovan',     'Vlad',       '+373 69 200015', 'vlad.lozovan@delivery.com',      'SCUTER',    'DISPONIBIL'),
('Micu',        'Andrei',     '+373 69 200016', 'andrei.micu@delivery.com',       'PE_JOS',    'DISPONIBIL'),
('Nastas',      'Cristian',   '+373 69 200017', 'cristian.nastas@delivery.com',   'BICICLETA', 'IN_LIVRARE'),
('Oleinic',     'Maxim',      '+373 69 200018', 'maxim.oleinic@delivery.com',     'SCUTER',    'DISPONIBIL'),
('Plesca',      'Florin',     '+373 69 200019', 'florin.plesca@delivery.com',     'AUTO',      'INACTIV'),
('Rotaru',      'Bogdan',     '+373 69 200020', 'bogdan.rotaru@delivery.com',     'SCUTER',    'DISPONIBIL'),
('Scripnic',    'Eugen',      '+373 69 200021', 'eugen.scripnic@delivery.com',    'BICICLETA', 'DISPONIBIL'),
('Tataru',      'Ionut',      '+373 69 200022', 'ionut.tataru@delivery.com',      'SCUTER',    'IN_LIVRARE'),
('Untila',      'Calin',      '+373 69 200023', 'calin.untila@delivery.com',      'AUTO',      'DISPONIBIL'),
('Vrabiescu',   'Danut',      '+373 69 200024', 'danut.vrabiescu@delivery.com',   'SCUTER',    'DISPONIBIL'),
('Zaharia',     'Radu',       '+373 69 200025', 'radu.zaharia@delivery.com',      'PE_JOS',    'INACTIV'),
('Antoci',      'Valerian',   '+373 69 200026', 'valerian.antoci@delivery.com',   'SCUTER',    'DISPONIBIL'),
('Balan2',      'Sorin',      '+373 69 200027', 'sorin.balan2@delivery.com',      'BICICLETA', 'DISPONIBIL'),
('Caldare',     'Octavian',   '+373 69 200028', 'oct.caldare@delivery.com',       'SCUTER',    'IN_LIVRARE'),
('Danga',       'Liviu',      '+373 69 200029', 'liviu.danga@delivery.com',       'AUTO',      'DISPONIBIL'),
('Florea',      'Claudiu',    '+373 69 200030', 'claudiu.florea@delivery.com',    'SCUTER',    'DISPONIBIL'),
('Ganju',       'Marcel',     '+373 69 200031', 'marcel.ganju@delivery.com',      'BICICLETA', 'DISPONIBIL'),
('Harea',       'Ionel',      '+373 69 200032', 'ionel.harea@delivery.com',       'SCUTER',    'IN_LIVRARE'),
('Ivanov',      'Serghei',    '+373 69 200033', 'serghei.ivanov@delivery.com',    'AUTO',      'INACTIV'),
('Jitaru',      'Nicusor',    '+373 69 200034', 'nicusor.jitaru@delivery.com',    'SCUTER',    'DISPONIBIL'),
('Lungu',       'Catalin',    '+373 69 200035', 'catalin.lungu@delivery.com',     'PE_JOS',    'DISPONIBIL'),
('Malai',       'Aurel',      '+373 69 200036', 'aurel.malai@delivery.com',       'BICICLETA', 'DISPONIBIL'),
('Nedelea',     'Flaviu',     '+373 69 200037', 'flaviu.nedelea@delivery.com',    'SCUTER',    'IN_LIVRARE'),
('Onofrei',     'Relu',       '+373 69 200038', 'relu.onofrei@delivery.com',      'AUTO',      'DISPONIBIL'),
('Pirvu',       'Stelian',    '+373 69 200039', 'stelian.pirvu@delivery.com',     'SCUTER',    'DISPONIBIL'),
('Ripan',       'Daniel',     '+373 69 200040', 'daniel.ripan@delivery.com',      'BICICLETA', 'INACTIV'),
('Stoica',      'Laurentiu',  '+373 69 200041', 'laurentiu.stoica@delivery.com',  'SCUTER',    'DISPONIBIL'),
('Timofei',     'Silviu',     '+373 69 200042', 'silviu.timofei@delivery.com',    'AUTO',      'DISPONIBIL'),
('Ungur',       'Tiberiu',    '+373 69 200043', 'tiberiu.ungur@delivery.com',     'SCUTER',    'IN_LIVRARE'),
('Vasilescu',   'Razvan',     '+373 69 200044', 'razvan.vasilescu@delivery.com',  'PE_JOS',    'DISPONIBIL'),
('Weiss',       'Adrian',     '+373 69 200045', 'adrian.weiss@delivery.com',      'SCUTER',    'DISPONIBIL'),
('Xenofon',     'Mihnea',     '+373 69 200046', 'mihnea.xenofon@delivery.com',    'BICICLETA', 'DISPONIBIL'),
('Ypsilanti',   'George',     '+373 69 200047', 'george.ypsilanti@delivery.com',  'AUTO',      'INACTIV'),
('Zinca',       'Florian',    '+373 69 200048', 'florian.zinca@delivery.com',     'SCUTER',    'DISPONIBIL'),
('Achim',       'Bogdan',     '+373 69 200049', 'bogdan.achim@delivery.com',      'BICICLETA', 'DISPONIBIL'),
('Barbulescu',  'Cosmin',     '+373 69 200050', 'cosmin.barbulescu@delivery.com', 'SCUTER',    'DISPONIBIL');

-- ──────────────────────────────────────────
-- COMENZI (50 comenzi)
-- ──────────────────────────────────────────
INSERT INTO comenzi (client_id, curier_id, status, adresa_livrare, total) VALUES
(1,  1,    'LIVRATA',      'str. Stefan cel Mare 10, Chisinau',   108.00),
(2,  2,    'IN_LIVRARE',   'str. Puskin 5, Chisinau',              83.00),
(3,  NULL, 'NOUA',         'bd. Dacia 22, Chisinau',               65.00),
(4,  3,    'CONFIRMATA',   'str. Alba Iulia 3, Chisinau',          97.00),
(5,  4,    'IN_PREPARARE', 'str. Mihai Eminescu 8, Chisinau',      95.00),
(6,  5,    'LIVRATA',      'str. Bucuresti 14, Chisinau',         120.00),
(7,  6,    'LIVRATA',      'bd. Moscova 7, Chisinau',              75.00),
(8,  7,    'IN_LIVRARE',   'str. Columna 33, Chisinau',            88.00),
(9,  8,    'CONFIRMATA',   'str. Hancesti 2, Chisinau',            52.00),
(10, 9,    'NOUA',         'str. Trandafirilor 18, Chisinau',      67.00),
(11, 10,   'LIVRATA',      'bd. Renasterii 9, Chisinau',          145.00),
(12, 11,   'ANULATA',      'str. Calea Orheiului 45, Chisinau',    40.00),
(13, 12,   'LIVRATA',      'str. Florilor 6, Chisinau',            78.00),
(14, 13,   'IN_PREPARARE', 'str. Albisoara 12, Chisinau',         112.00),
(15, 14,   'LIVRATA',      'str. Vasile Alecsandri 3, Chisinau',   90.00),
(16, 15,   'IN_LIVRARE',   'str. Ion Creanga 20, Chisinau',        63.00),
(17, 16,   'NOUA',         'bd. Decebal 11, Chisinau',             55.00),
(18, 17,   'CONFIRMATA',   'str. Bujorilor 4, Chisinau',           98.00),
(19, 18,   'LIVRATA',      'str. Cuza Voda 17, Chisinau',         130.00),
(20, 19,   'ANULATA',      'str. Mircea cel Batran 8, Chisinau',   45.00),
(21, 20,   'LIVRATA',      'str. Sucevei 29, Chisinau',            87.00),
(22, 21,   'IN_LIVRARE',   'str. Plopilor 5, Chisinau',            72.00),
(23, 22,   'NOUA',         'bd. Cantemir 16, Chisinau',            60.00),
(24, 23,   'LIVRATA',      'str. Zelinski 7, Chisinau',           155.00),
(25, 24,   'CONFIRMATA',   'str. Livezi 23, Chisinau',             82.00),
(26, 25,   'IN_PREPARARE', 'str. Studentilor 1, Chisinau',         93.00),
(27, 26,   'LIVRATA',      'bd. Independentei 30, Chisinau',      110.00),
(28, 27,   'ANULATA',      'str. Grenoble 44, Chisinau',           38.00),
(29, 28,   'LIVRATA',      'str. Miorita 13, Chisinau',            76.00),
(30, 29,   'IN_LIVRARE',   'str. Vasile Lupu 9, Chisinau',         84.00),
(31, 30,   'NOUA',         'str. Titulescu 27, Chisinau',          49.00),
(32, 31,   'CONFIRMATA',   'str. Petricani 38, Chisinau',         103.00),
(33, 32,   'LIVRATA',      'bd. Traian 6, Chisinau',              118.00),
(34, 33,   'IN_PREPARARE', 'str. Voluntarilor 15, Chisinau',       70.00),
(35, 34,   'LIVRATA',      'str. Ion Voda 21, Chisinau',           95.00),
(36, 35,   'ANULATA',      'str. Calea Iesilor 10, Chisinau',      55.00),
(37, 36,   'LIVRATA',      'str. M. Costin 4, Chisinau',          140.00),
(38, 37,   'IN_LIVRARE',   'str. Diminetii 32, Chisinau',          66.00),
(39, 38,   'NOUA',         'str. Uzinelor 19, Chisinau',           73.00),
(40, 39,   'LIVRATA',      'str. Sarmizegetusa 7, Chisinau',      125.00),
(41, 40,   'CONFIRMATA',   'str. Drumul Viilor 25, Chisinau',      86.00),
(42, 41,   'LIVRATA',      'str. Burebista 11, Chisinau',          92.00),
(43, 42,   'IN_PREPARARE', 'bd. Moscova 55, Chisinau',            108.00),
(44, 43,   'LIVRATA',      'str. Bulgara 3, Chisinau',             57.00),
(45, 44,   'ANULATA',      'str. Arboroasa 8, Chisinau',           42.00),
(46, 45,   'LIVRATA',      'str. Calea Basarabiei 42, Chisinau',  135.00),
(47, 46,   'IN_LIVRARE',   'str. Pietrarilor 16, Chisinau',        79.00),
(48, 47,   'NOUA',         'str. Gh. Asachi 9, Chisinau',          64.00),
(49, 48,   'LIVRATA',      'str. Sprancenoaia 5, Chisinau',        88.00),
(50, 49,   'CONFIRMATA',   'str. Viilor 28, Chisinau',            101.00);

-- ──────────────────────────────────────────
-- DETALII COMENZI (1-3 produse per comanda)
-- ──────────────────────────────────────────
INSERT INTO detalii_comenzi (comanda_id, produs_id, cantitate, pret_unitar) VALUES
(1,  1,  2, 45.00), (1,  17, 1, 18.00),
(2,  9,  1, 65.00), (2,  18, 1, 22.00),
(3,  10, 1, 65.00),
(4,  2,  2, 38.00), (4,  23, 1, 35.00),
(5,  11, 1, 55.00), (5,  28, 1, 40.00),
(6,  10, 1, 58.00), (6,  32, 1, 55.00), (6,  21, 1, 22.00),
(7,  4,  1, 42.00), (7,  19, 1, 22.00),
(8,  9,  1, 65.00), (8,  20, 1, 25.00),
(9,  37, 1, 30.00), (9,  22, 1, 15.00),
(10, 3,  1, 35.00), (10, 19, 1, 22.00),
(11, 9,  3, 65.00), (11, 21, 1, 28.00),
(12, 17, 2, 18.00),
(13, 29, 1, 55.00), (13, 20, 1, 25.00),
(14, 16, 1, 68.00), (14, 33, 1, 48.00),
(15, 8,  1, 50.00), (15, 20, 1, 28.00),
(16, 14, 1, 60.00), (16, 22, 1, 15.00),
(17, 45, 1, 45.00), (17, 17, 1, 18.00),
(18, 34, 1, 52.00), (18, 35, 1, 48.00),
(19, 41, 2, 42.00), (19, 24, 1, 35.00), (19, 22, 1, 25.00),
(20, 17, 2, 18.00),
(21, 13, 1, 67.00), (21, 22, 1, 22.00),
(22, 30, 1, 42.00), (22, 19, 1, 22.00),
(23, 17, 2, 18.00), (23, 19, 1, 22.00),
(24, 32, 1, 48.00), (24, 46, 1, 55.00), (24, 25, 1, 32.00), (24, 22, 1, 28.00),
(25, 16, 1, 48.00), (25, 22, 1, 28.00),
(26, 39, 1, 32.00), (26, 40, 1, 28.00), (26, 21, 1, 22.00),
(27, 1,  2, 45.00), (27, 17, 1, 18.00), (27, 19, 1, 22.00),
(28, 17, 2, 18.00),
(29, 42, 1, 38.00), (29, 22, 1, 25.00),
(30, 15, 1, 58.00), (30, 22, 1, 28.00),
(31, 38, 1, 27.00), (31, 17, 1, 18.00),
(32, 43, 1, 38.00), (32, 44, 1, 40.00), (32, 22, 1, 28.00),
(33, 10, 1, 58.00), (33, 32, 1, 55.00), (33, 21, 1, 22.00),
(34, 33, 1, 48.00), (34, 22, 1, 22.00),
(35, 46, 1, 65.00), (35, 22, 1, 28.00),
(36, 17, 3, 18.00),
(37, 48, 1, 32.00), (37, 49, 1, 25.00), (37, 44, 1, 33.00), (37, 22, 1, 25.00),
(38, 29, 1, 55.00), (38, 22, 1, 15.00),
(39, 9,  1, 65.00), (39, 17, 1, 18.00),
(40, 8,  1, 50.00), (40, 46, 1, 55.00), (40, 22, 1, 28.00),
(41, 41, 2, 38.00), (41, 22, 1, 22.00),
(42, 3,  2, 35.00), (42, 25, 1, 32.00),
(43, 9,  1, 65.00), (43, 33, 1, 48.00),
(44, 16, 1, 48.00), (44, 19, 1, 22.00),
(45, 17, 2, 18.00),
(46, 1,  2, 45.00), (46, 10, 1, 58.00), (46, 22, 1, 18.00),
(47, 14, 1, 60.00), (47, 22, 1, 22.00),
(48, 17, 2, 18.00), (48, 19, 1, 22.00),
(49, 4,  2, 42.00), (49, 19, 1, 22.00),
(50, 16, 1, 68.00), (50, 21, 1, 22.00), (50, 22, 1, 15.00);
