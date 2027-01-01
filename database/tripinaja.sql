-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: 127.0.0.1    Database: tripinaja_submission
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `accommodations`
--

DROP TABLE IF EXISTS `accommodations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `accommodations` (
  `accommodation_id` int(11) NOT NULL AUTO_INCREMENT,
  `province_id` int(11) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `lokasi` varchar(255) NOT NULL,
  `harga_per_malam` decimal(15,2) NOT NULL,
  `rating` decimal(2,1) NOT NULL DEFAULT 0.0,
  `status_ketersediaan` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`accommodation_id`),
  KEY `fk_accommodation_province` (`province_id`),
  CONSTRAINT `fk_accommodation_province` FOREIGN KEY (`province_id`) REFERENCES `provinces` (`province_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_accommodation_price` CHECK (`harga_per_malam` >= 0),
  CONSTRAINT `chk_accommodation_rating` CHECK (`rating` between 0 and 5),
  CONSTRAINT `chk_accommodation_status` CHECK (`status_ketersediaan` in (0,1))
) ENGINE=InnoDB AUTO_INCREMENT=192 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `accommodations`
--

LOCK TABLES `accommodations` WRITE;
/*!40000 ALTER TABLE `accommodations` DISABLE KEYS */;
INSERT INTO `accommodations` VALUES (1,1,'Bromo Tengger Homestay','Sukapura, Probolinggo',180000.00,4.5,1),(2,1,'Surabaya Budget Hotel','Surabaya',280000.00,4.3,1),(3,1,'Malang City Hotel','Malang',450000.00,4.5,1),(4,1,'Batu Mountain Hotel','Batu',850000.00,4.7,1),(5,1,'Ijen Nature Resort','Banyuwangi',1200000.00,4.8,1),(6,2,'Dieng Highland Homestay','Wonosobo',175000.00,4.5,1),(7,2,'Semarang Budget Hotel','Semarang',275000.00,4.3,1),(8,2,'Solo Heritage Hotel','Surakarta',450000.00,4.6,1),(9,2,'Magelang Premium Hotel','Magelang',850000.00,4.7,1),(10,2,'Karimunjawa Beach Resort','Jepara',1100000.00,4.8,1),(11,3,'Lembang Garden Homestay','Bandung Barat',200000.00,4.5,1),(12,3,'Bandung Budget Hotel','Bandung',300000.00,4.4,1),(13,3,'Bogor City Hotel','Bogor',500000.00,4.6,1),(14,3,'Puncak Premium Hotel','Bogor',900000.00,4.7,1),(15,3,'Pangandaran Beach Resort','Pangandaran',1150000.00,4.8,1),(16,4,'Malioboro Homestay','Yogyakarta',180000.00,4.5,1),(17,4,'Jogja Budget Hotel','Yogyakarta',280000.00,4.4,1),(18,4,'Sleman Heritage Hotel','Sleman',450000.00,4.6,1),(19,4,'Jogja Premium Hotel','Yogyakarta',850000.00,4.7,1),(20,4,'Gunungkidul Beach Resort','Gunungkidul',1000000.00,4.8,1),(21,5,'Ubud Garden Homestay','Gianyar',225000.00,4.6,1),(22,5,'Kuta Budget Hotel','Badung',350000.00,4.4,1),(23,5,'Sanur City Hotel','Denpasar',600000.00,4.6,1),(24,5,'Seminyak Premium Hotel','Badung',1250000.00,4.8,1),(25,5,'Nusa Dua Beach Resort','Badung',1850000.00,4.9,1),(26,16,'Sawarna Beach Homestay','Lebak',175000.00,4.5,1),(27,16,'Serang Budget Hotel','Serang',275000.00,4.3,1),(28,16,'Tangerang City Hotel','Tangerang',500000.00,4.5,1),(29,16,'Tangerang Premium Hotel','Tangerang Selatan',850000.00,4.7,1),(30,16,'Anyer Beach Resort','Serang',1200000.00,4.8,1),(31,17,'Jakarta Central Homestay','Jakarta Pusat',225000.00,4.3,1),(32,17,'Jakarta Budget Hotel','Jakarta Barat',350000.00,4.4,1),(33,17,'Jakarta City Hotel','Jakarta Selatan',650000.00,4.6,1),(34,17,'Jakarta Premium Hotel','Jakarta Pusat',1400000.00,4.8,1),(35,17,'Kepulauan Seribu Island Resort','Kepulauan Seribu',1750000.00,4.9,1),(36,6,'Banda Aceh Homestay','Banda Aceh',175000.00,4.4,1),(37,6,'Aceh Budget Hotel','Banda Aceh',275000.00,4.3,1),(38,6,'Takengon Highland Hotel','Aceh Tengah',450000.00,4.6,1),(39,6,'Sabang Premium Hotel','Sabang',850000.00,4.7,1),(40,6,'Iboih Beach Resort','Sabang',1200000.00,4.8,1),(41,7,'Berastagi Mountain Homestay','Karo',180000.00,4.5,1),(42,7,'Medan Budget Hotel','Medan',300000.00,4.4,1),(43,7,'Samosir Lake Hotel','Samosir',500000.00,4.6,1),(44,7,'Medan Premium Hotel','Medan',950000.00,4.7,1),(45,7,'Toba Lake Resort','Simalungun',1400000.00,4.9,1),(46,8,'Bukittinggi Homestay','Bukittinggi',175000.00,4.5,1),(47,8,'Padang Budget Hotel','Padang',275000.00,4.4,1),(48,8,'Minangkabau Heritage Hotel','Bukittinggi',450000.00,4.6,1),(49,8,'Singkarak Premium Hotel','Solok',850000.00,4.7,1),(50,8,'Mentawai Beach Resort','Kepulauan Mentawai',1500000.00,4.9,1),(51,9,'Kampar Nature Homestay','Kampar',150000.00,4.4,1),(52,9,'Pekanbaru Budget Hotel','Pekanbaru',275000.00,4.3,1),(53,9,'Siak Heritage Hotel','Siak',450000.00,4.5,1),(54,9,'Pekanbaru Premium Hotel','Pekanbaru',850000.00,4.7,1),(55,9,'Riau Nature Resort','Kampar',1100000.00,4.8,1),(56,10,'Tanjungpinang Homestay','Tanjungpinang',200000.00,4.4,1),(57,10,'Batam Budget Hotel','Batam',350000.00,4.4,1),(58,10,'Batam City Hotel','Batam',600000.00,4.6,1),(59,10,'Bintan Premium Hotel','Bintan',1200000.00,4.8,1),(60,10,'Bintan Island Resort','Bintan',1800000.00,4.9,1),(61,11,'Kerinci Highland Homestay','Kerinci',150000.00,4.5,1),(62,11,'Jambi Budget Hotel','Kota Jambi',250000.00,4.3,1),(63,11,'Muaro Jambi Heritage Hotel','Muaro Jambi',400000.00,4.5,1),(64,11,'Jambi Premium Hotel','Kota Jambi',800000.00,4.7,1),(65,11,'Kerinci Nature Resort','Kerinci',1100000.00,4.8,1),(66,12,'Pagar Alam Homestay','Pagar Alam',175000.00,4.5,1),(67,12,'Palembang Budget Hotel','Palembang',275000.00,4.4,1),(68,12,'Musi River City Hotel','Palembang',500000.00,4.6,1),(69,12,'Palembang Premium Hotel','Palembang',950000.00,4.7,1),(70,12,'Dempo Mountain Resort','Pagar Alam',1200000.00,4.8,1),(71,13,'Belitung Beach Homestay','Belitung',180000.00,4.5,1),(72,13,'Pangkalpinang Budget Hotel','Pangkalpinang',275000.00,4.4,1),(73,13,'Tanjung Pandan City Hotel','Belitung',500000.00,4.6,1),(74,13,'Bangka Premium Hotel','Bangka',850000.00,4.7,1),(75,13,'Belitung Island Resort','Belitung',1400000.00,4.9,1),(76,14,'Bengkulu Beach Homestay','Kota Bengkulu',150000.00,4.4,1),(77,14,'Bengkulu Budget Hotel','Kota Bengkulu',250000.00,4.3,1),(78,14,'Curup Highland Hotel','Rejang Lebong',400000.00,4.5,1),(79,14,'Bengkulu Premium Hotel','Kota Bengkulu',750000.00,4.7,1),(80,14,'Enggano Island Resort','Bengkulu Utara',1100000.00,4.8,1),(81,15,'Pahawang Beach Homestay','Pesawaran',175000.00,4.5,1),(82,15,'Bandar Lampung Budget Hotel','Bandar Lampung',275000.00,4.4,1),(83,15,'Lampung City Hotel','Bandar Lampung',500000.00,4.6,1),(84,15,'Lampung Premium Hotel','Bandar Lampung',900000.00,4.7,1),(85,15,'Krui Beach Resort','Pesisir Barat',1300000.00,4.8,1),(86,18,'Lombok Beach Homestay','Lombok Tengah',175000.00,4.5,1),(87,18,'Mataram Budget Hotel','Mataram',275000.00,4.4,1),(88,18,'Senggigi City Hotel','Lombok Barat',500000.00,4.6,1),(89,18,'Mandalika Premium Hotel','Lombok Tengah',950000.00,4.8,1),(90,18,'Gili Trawangan Island Resort','Lombok Utara',1500000.00,4.9,1),(91,19,'Kelimutu Highland Homestay','Ende',175000.00,4.5,1),(92,19,'Kupang Budget Hotel','Kupang',275000.00,4.4,1),(93,19,'Flores Heritage Hotel','Sikka',500000.00,4.6,1),(94,19,'Labuan Bajo Premium Hotel','Manggarai Barat',1100000.00,4.8,1),(95,19,'Komodo Island Resort','Manggarai Barat',1800000.00,4.9,1),(96,20,'Singkawang Homestay','Singkawang',150000.00,4.5,1),(97,20,'Pontianak Budget Hotel','Pontianak',250000.00,4.4,1),(98,20,'Kapuas Riverside Hotel','Pontianak',450000.00,4.6,1),(99,20,'Singkawang Premium Hotel','Singkawang',800000.00,4.8,1),(100,20,'Pasir Panjang Beach Resort','Singkawang',1200000.00,4.9,1),(101,21,'Palangka Raya Homestay','Palangka Raya',150000.00,4.5,1),(102,21,'Sampit Budget Hotel','Kotawaringin Timur',250000.00,4.4,1),(103,21,'Kahayan Riverside Hotel','Palangka Raya',450000.00,4.6,1),(104,21,'Pangkalan Bun Premium Hotel','Kotawaringin Barat',850000.00,4.8,1),(105,21,'Tanjung Puting Eco Resort','Kotawaringin Barat',1400000.00,4.9,1),(106,22,'Banjar Homestay','Banjar',150000.00,4.5,1),(107,22,'Banjarmasin Budget Hotel','Banjarmasin',250000.00,4.4,1),(108,22,'Martapura City Hotel','Banjar',450000.00,4.6,1),(109,22,'Banjarbaru Premium Hotel','Banjarbaru',850000.00,4.8,1),(110,22,'Meratus Highland Resort','Hulu Sungai Selatan',1300000.00,4.9,1),(111,23,'Samarinda Homestay','Samarinda',175000.00,4.5,1),(112,23,'Balikpapan Budget Hotel','Balikpapan',300000.00,4.4,1),(113,23,'Mahakam Riverside Hotel','Samarinda',550000.00,4.6,1),(114,23,'Balikpapan Premium Hotel','Balikpapan',1000000.00,4.8,1),(115,23,'Derawan Island Resort','Berau',1750000.00,4.9,1),(116,24,'Tarakan Homestay','Tarakan',150000.00,4.5,1),(117,24,'Nunukan Budget Hotel','Nunukan',250000.00,4.4,1),(118,24,'Tanjung Selor City Hotel','Bulungan',450000.00,4.6,1),(119,24,'Tarakan Premium Hotel','Tarakan',850000.00,4.8,1),(120,24,'Malinau Nature Resort','Malinau',1300000.00,4.9,1),(121,25,'Tomohon Highland Homestay','Tomohon',150000.00,4.5,1),(122,25,'Manado Budget Hotel','Manado',250000.00,4.4,1),(123,25,'Manado City Hotel','Manado',500000.00,4.6,1),(124,25,'Minahasa Premium Hotel','Minahasa',900000.00,4.8,1),(125,25,'Bunaken Island Resort','Manado',1500000.00,4.9,1),(126,26,'Limboto Homestay','Kabupaten Gorontalo',150000.00,4.5,1),(127,26,'Gorontalo Budget Hotel','Kota Gorontalo',250000.00,4.4,1),(128,26,'Gorontalo City Hotel','Kota Gorontalo',450000.00,4.6,1),(129,26,'Bone Bolango Premium Hotel','Bone Bolango',800000.00,4.8,1),(130,26,'Ole Beach Resort','Bone Bolango',1200000.00,4.9,1),(131,27,'Poso Lake Homestay','Poso',150000.00,4.5,1),(132,27,'Palu Budget Hotel','Palu',250000.00,4.4,1),(133,27,'Palu City Hotel','Palu',450000.00,4.6,1),(134,27,'Luwuk Premium Hotel','Banggai',850000.00,4.8,1),(135,27,'Togean Island Resort','Tojo Una-Una',1500000.00,4.9,1),(136,28,'Majene Homestay','Majene',125000.00,4.5,1),(137,28,'Mamuju Budget Hotel','Mamuju',225000.00,4.4,1),(138,28,'Polewali City Hotel','Polewali Mandar',400000.00,4.6,1),(139,28,'Mamuju Premium Hotel','Mamuju',750000.00,4.8,1),(140,28,'Mamasa Highland Resort','Mamasa',1100000.00,4.9,1),(141,29,'Toraja Heritage Homestay','Tana Toraja',175000.00,4.5,1),(142,29,'Makassar Budget Hotel','Makassar',275000.00,4.4,1),(143,29,'Losari City Hotel','Makassar',550000.00,4.6,1),(144,29,'Makassar Premium Hotel','Makassar',1000000.00,4.8,1),(145,29,'Bira Beach Resort','Bulukumba',1600000.00,4.9,1),(146,30,'Baubau Homestay','Baubau',150000.00,4.5,1),(147,30,'Kendari Budget Hotel','Kendari',250000.00,4.4,1),(148,30,'Kendari City Hotel','Kendari',450000.00,4.6,1),(149,30,'Buton Premium Hotel','Buton',850000.00,4.8,1),(150,30,'Wakatobi Island Resort','Wakatobi',1800000.00,4.9,1),(151,31,'Ambon Seaside Homestay','Ambon',150000.00,4.5,1),(152,31,'Ambon Budget Hotel','Ambon',250000.00,4.4,1),(153,31,'Ambon City Hotel','Ambon',500000.00,4.6,1),(154,31,'Kei Islands Premium Hotel','Maluku Tenggara',900000.00,4.8,1),(155,31,'Banda Island Resort','Maluku Tengah',1500000.00,4.9,1),(156,32,'Tidore Heritage Homestay','Tidore Kepulauan',150000.00,4.5,1),(157,32,'Ternate Budget Hotel','Ternate',250000.00,4.4,1),(158,32,'Ternate City Hotel','Ternate',450000.00,4.6,1),(159,32,'Halmahera Premium Hotel','Halmahera Utara',850000.00,4.8,1),(160,32,'Morotai Island Resort','Pulau Morotai',1500000.00,4.9,1),(161,33,'Jayapura Budget Homestay','Jayapura',150000.00,4.3,1),(162,33,'Sentani Budget Hotel','Kabupaten Jayapura',300000.00,4.4,1),(163,33,'Jayapura City Hotel','Jayapura',550000.00,4.6,1),(164,33,'Biak Premium Hotel','Biak Numfor',900000.00,4.7,1),(165,33,'Jayapura Bay Resort','Jayapura',1500000.00,4.9,1),(166,34,'Manokwari Budget Homestay','Manokwari',150000.00,4.3,1),(167,34,'Manokwari Budget Hotel','Manokwari',300000.00,4.4,1),(168,34,'Fakfak City Hotel','Fakfak',500000.00,4.6,1),(169,34,'Kaimana Premium Hotel','Kaimana',900000.00,4.7,1),(170,34,'Triton Bay Resort','Kaimana',1800000.00,4.9,1),(171,35,'Sorong Budget Homestay','Sorong',150000.00,4.4,1),(172,35,'Sorong Budget Hotel','Sorong',300000.00,4.5,1),(173,35,'Sorong City Hotel','Sorong',550000.00,4.6,1),(174,35,'Waisai Premium Lodge','Raja Ampat',1000000.00,4.8,1),(175,35,'Raja Ampat Island Resort','Raja Ampat',2500000.00,4.9,1),(176,36,'Nabire Budget Homestay','Nabire',150000.00,4.3,1),(177,36,'Timika Budget Hotel','Mimika',300000.00,4.4,1),(178,36,'Nabire City Hotel','Nabire',500000.00,4.6,1),(179,36,'Timika Premium Hotel','Mimika',900000.00,4.7,1),(180,36,'Nabire Coastal Resort','Nabire',1500000.00,4.8,1),(181,37,'Wamena Budget Homestay','Jayawijaya',150000.00,4.3,1),(182,37,'Wamena Budget Hotel','Jayawijaya',300000.00,4.4,1),(183,37,'Wamena City Hotel','Jayawijaya',550000.00,4.6,1),(184,37,'Baliem Valley Premium Lodge','Jayawijaya',1000000.00,4.8,1),(185,37,'Baliem Highland Resort','Jayawijaya',1800000.00,4.9,1),(186,38,'Merauke Budget Homestay','Merauke',150000.00,4.3,1),(187,38,'Merauke Budget Hotel','Merauke',250000.00,4.4,1),(188,38,'Merauke City Hotel','Merauke',500000.00,4.6,1),(189,38,'Merauke Premium Hotel','Merauke',850000.00,4.7,1),(190,38,'Wasur Nature Lodge','Merauke',1500000.00,4.8,1);
/*!40000 ALTER TABLE `accommodations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admins`
--

DROP TABLE IF EXISTS `admins`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `admins` (
  `user_id` int(11) NOT NULL,
  `admin_level` int(11) NOT NULL DEFAULT 1,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `fk_admin_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_admin_level` CHECK (`admin_level` >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admins`
--

LOCK TABLES `admins` WRITE;
/*!40000 ALTER TABLE `admins` DISABLE KEYS */;
INSERT INTO `admins` VALUES (14,1);
/*!40000 ALTER TABLE `admins` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auth_tokens`
--

DROP TABLE IF EXISTS `auth_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `auth_tokens` (
  `token_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `token_hash` char(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `expires_at` datetime NOT NULL,
  `revoked_at` datetime DEFAULT NULL,
  PRIMARY KEY (`token_id`),
  UNIQUE KEY `uq_auth_token_hash` (`token_hash`),
  KEY `idx_auth_token_user` (`user_id`),
  KEY `idx_auth_token_expiry` (`expires_at`),
  CONSTRAINT `fk_auth_token_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_auth_token_expiry` CHECK (`expires_at` > `created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=74 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auth_tokens`
--

LOCK TABLES `auth_tokens` WRITE;
/*!40000 ALTER TABLE `auth_tokens` DISABLE KEYS */;
/*!40000 ALTER TABLE `auth_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `destinations`
--

DROP TABLE IF EXISTS `destinations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `destinations` (
  `destinasi_id` int(11) NOT NULL AUTO_INCREMENT,
  `province_id` int(11) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `lokasi` varchar(255) NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `harga` decimal(15,2) NOT NULL DEFAULT 0.00,
  `rating` decimal(2,1) NOT NULL DEFAULT 0.0,
  PRIMARY KEY (`destinasi_id`),
  KEY `fk_destination_province` (`province_id`),
  CONSTRAINT `fk_destination_province` FOREIGN KEY (`province_id`) REFERENCES `provinces` (`province_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_destination_price` CHECK (`harga` >= 0),
  CONSTRAINT `chk_destination_rating` CHECK (`rating` between 0 and 5)
) ENGINE=InnoDB AUTO_INCREMENT=194 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `destinations`
--

LOCK TABLES `destinations` WRITE;
/*!40000 ALTER TABLE `destinations` DISABLE KEYS */;
INSERT INTO `destinations` VALUES (3,1,'Gunung Bromo','Probolinggo, Jawa Timur','Wisata pegunungan dengan panorama matahari terbit dan lautan pasir.',35000.00,4.8),(4,1,'Kawah Ijen','Banyuwangi, Jawa Timur','Wisata kawah vulkanik dengan fenomena api biru dan pemandangan pegunungan.',20000.00,4.8),(5,1,'Pantai Papuma','Jember, Jawa Timur','Pantai dengan pasir putih dan formasi batu karang.',25000.00,4.6),(6,1,'Jatim Park 2','Batu, Jawa Timur','Destinasi rekreasi dan edukasi satwa untuk keluarga.',150000.00,4.7),(7,1,'Air Terjun Tumpak Sewu','Lumajang, Jawa Timur','Air terjun dengan aliran air yang membentuk panorama menyerupai tirai.',20000.00,4.8),(8,2,'Candi Borobudur','Magelang, Jawa Tengah','Destinasi wisata sejarah dan warisan budaya berupa candi Buddha.',50000.00,4.8),(9,2,'Dataran Tinggi Dieng','Banjarnegara dan Wonosobo, Jawa Tengah','Kawasan wisata pegunungan dengan kawah, telaga, dan kompleks candi.',30000.00,4.7),(10,2,'Lawang Sewu','Semarang, Jawa Tengah','Bangunan bersejarah dengan arsitektur kolonial.',20000.00,4.6),(11,2,'Karimunjawa','Jepara, Jawa Tengah','Kawasan kepulauan dengan wisata pantai dan bawah laut.',50000.00,4.8),(12,2,'Umbul Ponggok','Klaten, Jawa Tengah','Wisata mata air alami untuk berenang dan fotografi bawah air.',15000.00,4.5),(13,3,'Kawah Putih','Bandung, Jawa Barat','Danau kawah vulkanik dengan panorama air berwarna putih kehijauan.',30000.00,4.7),(14,3,'Tangkuban Perahu','Jawa Barat','Wisata gunung berapi dengan pemandangan kawah vulkanik.',30000.00,4.6),(15,3,'Pantai Pangandaran','Pangandaran, Jawa Barat','Wisata pantai dengan aktivitas rekreasi dan panorama laut.',20000.00,4.6),(16,3,'Kebun Raya Bogor','Bogor, Jawa Barat','Kawasan konservasi tumbuhan dan wisata edukasi botani.',25000.00,4.7),(17,3,'Green Canyon','Pangandaran, Jawa Barat','Wisata sungai dengan tebing batu dan pemandangan alam.',100000.00,4.7),(18,4,'Jalan Malioboro','Kota Yogyakarta, DI Yogyakarta','Kawasan wisata belanja, kuliner, dan budaya khas Yogyakarta.',0.00,4.7),(19,4,'Keraton Yogyakarta','Kota Yogyakarta, DI Yogyakarta','Kompleks istana bersejarah dengan koleksi budaya Jawa.',15000.00,4.7),(20,4,'Taman Sari','Kota Yogyakarta, DI Yogyakarta','Kompleks bangunan bersejarah bekas taman kerajaan.',15000.00,4.6),(21,4,'Pantai Parangtritis','Bantul, DI Yogyakarta','Wisata pantai dengan panorama laut selatan dan matahari terbenam.',10000.00,4.5),(22,4,'Goa Pindul','Gunungkidul, DI Yogyakarta','Wisata susur gua dengan aliran sungai bawah tanah.',50000.00,4.6),(23,16,'Pantai Anyer','Serang, Banten','Wisata pantai dengan panorama Selat Sunda.',20000.00,4.5),(24,16,'Pantai Sawarna','Lebak, Banten','Wisata pantai dengan batu karang dan pemandangan laut.',10000.00,4.7),(25,16,'Taman Nasional Ujung Kulon','Pandeglang, Banten','Kawasan konservasi alam dengan keanekaragaman flora dan fauna.',30000.00,4.7),(26,16,'Desa Wisata Baduy','Lebak, Banten','Destinasi wisata budaya masyarakat adat Baduy.',10000.00,4.7),(27,16,'Tanjung Lesung','Pandeglang, Banten','Kawasan wisata pesisir dengan aktivitas rekreasi bahari.',30000.00,4.6),(28,17,'Monumen Nasional','Jakarta Pusat, DKI Jakarta','Monumen bersejarah yang menjadi ikon nasional Indonesia.',24000.00,4.7),(29,17,'Kota Tua Jakarta','Jakarta Barat, DKI Jakarta','Kawasan wisata sejarah dengan bangunan kolonial dan museum.',0.00,4.6),(30,17,'Taman Mini Indonesia Indah','Jakarta Timur, DKI Jakarta','Kawasan wisata edukasi dan kebudayaan Indonesia.',35000.00,4.7),(31,17,'Dunia Fantasi','Jakarta Utara, DKI Jakarta','Taman hiburan dengan berbagai wahana rekreasi.',250000.00,4.7),(32,17,'Kebun Binatang Ragunan','Jakarta Selatan, DKI Jakarta','Kawasan rekreasi dan edukasi mengenai berbagai jenis satwa.',4000.00,4.6),(33,6,'Masjid Raya Baiturrahman','Banda Aceh, Aceh','Wisata religi dan sejarah dengan arsitektur masjid yang megah.',0.00,4.8),(34,6,'Museum Tsunami Aceh','Banda Aceh, Aceh','Museum edukasi dan memorial peristiwa tsunami Aceh.',10000.00,4.7),(35,6,'Pantai Iboih','Sabang, Aceh','Wisata pantai dengan air jernih dan aktivitas snorkeling.',10000.00,4.8),(36,6,'Danau Laut Tawar','Aceh Tengah, Aceh','Danau alami di kawasan dataran tinggi Gayo.',10000.00,4.7),(37,6,'Pantai Lampuuk','Aceh Besar, Aceh','Pantai berpasir putih dengan panorama laut.',10000.00,4.6),(38,7,'Danau Toba','Sumatera Utara','Danau vulkanik dengan panorama pegunungan dan budaya Batak.',15000.00,4.8),(39,7,'Bukit Lawang','Langkat, Sumatera Utara','Wisata alam dan pengamatan orangutan di kawasan hutan tropis.',50000.00,4.8),(40,7,'Air Terjun Sipiso-piso','Karo, Sumatera Utara','Air terjun tinggi dengan panorama kawasan Danau Toba.',10000.00,4.7),(41,7,'Istana Maimun','Medan, Sumatera Utara','Istana bersejarah peninggalan Kesultanan Deli.',10000.00,4.6),(42,7,'Bukit Holbung','Samosir, Sumatera Utara','Perbukitan hijau dengan pemandangan Danau Toba.',10000.00,4.8),(43,8,'Jam Gadang','Bukittinggi, Sumatera Barat','Menara jam bersejarah yang menjadi ikon Kota Bukittinggi.',0.00,4.7),(44,8,'Lembah Harau','Lima Puluh Kota, Sumatera Barat','Kawasan wisata alam dengan tebing tinggi dan air terjun.',10000.00,4.8),(45,8,'Danau Maninjau','Agam, Sumatera Barat','Danau vulkanik dengan panorama perbukitan.',10000.00,4.7),(46,8,'Istano Basa Pagaruyung','Tanah Datar, Sumatera Barat','Destinasi wisata budaya dengan arsitektur rumah gadang.',15000.00,4.7),(47,8,'Pantai Air Manis','Padang, Sumatera Barat','Pantai yang dikenal dengan legenda Malin Kundang.',10000.00,4.5),(48,9,'Istana Siak Sri Indrapura','Siak, Riau','Istana bersejarah peninggalan Kesultanan Siak.',10000.00,4.7),(49,9,'Candi Muara Takus','Kampar, Riau','Kompleks candi Buddha bersejarah.',10000.00,4.6),(50,9,'Danau Kayangan','Pekanbaru, Riau','Kawasan wisata danau untuk rekreasi alam.',10000.00,4.4),(51,9,'Air Terjun Batu Dinding','Kampar, Riau','Wisata air terjun dengan lingkungan hutan alami.',10000.00,4.6),(52,9,'Pantai Rupat Utara','Bengkalis, Riau','Kawasan pantai dengan panorama Selat Malaka.',10000.00,4.5),(53,10,'Pantai Trikora','Bintan, Kepulauan Riau','Pantai berpasir putih dengan pemandangan laut tropis.',10000.00,4.7),(54,10,'Pulau Penyengat','Tanjungpinang, Kepulauan Riau','Pulau wisata sejarah dan budaya Melayu.',10000.00,4.7),(55,10,'Jembatan Barelang','Batam, Kepulauan Riau','Jembatan ikonik yang menghubungkan beberapa pulau.',0.00,4.7),(56,10,'Gurun Pasir Busung','Bintan, Kepulauan Riau','Kawasan bukit pasir dengan panorama unik.',10000.00,4.6),(57,10,'Pantai Nongsa','Batam, Kepulauan Riau','Wisata pantai dengan suasana pesisir tropis.',20000.00,4.5),(58,11,'Candi Muaro Jambi','Muaro Jambi, Jambi','Kompleks percandian bersejarah dengan kawasan yang luas.',10000.00,4.7),(59,11,'Danau Kerinci','Kerinci, Jambi','Danau alami dengan panorama pegunungan.',10000.00,4.6),(60,11,'Gunung Kerinci','Kerinci, Jambi','Destinasi pendakian gunung berapi dengan panorama alam.',50000.00,4.8),(61,11,'Danau Kaco','Kerinci, Jambi','Danau dengan air jernih di kawasan hutan.',15000.00,4.8),(62,11,'Kebun Teh Kayu Aro','Kerinci, Jambi','Kawasan perkebunan teh dengan panorama Gunung Kerinci.',10000.00,4.7),(63,12,'Jembatan Ampera','Palembang, Sumatera Selatan','Jembatan bersejarah yang menjadi ikon Kota Palembang.',0.00,4.7),(64,12,'Pulau Kemaro','Palembang, Sumatera Selatan','Pulau di Sungai Musi dengan wisata budaya dan religi.',10000.00,4.6),(65,12,'Benteng Kuto Besak','Palembang, Sumatera Selatan','Kawasan wisata sejarah di tepi Sungai Musi.',0.00,4.6),(66,12,'Gunung Dempo','Pagar Alam, Sumatera Selatan','Wisata pegunungan dan perkebunan teh.',15000.00,4.8),(67,12,'Danau Ranau','Ogan Komering Ulu Selatan, Sumatera Selatan','Danau dengan panorama perbukitan dan pegunungan.',10000.00,4.7),(68,13,'Pantai Tanjung Tinggi','Belitung, Kepulauan Bangka Belitung','Pantai dengan pasir putih dan batu granit berukuran besar.',10000.00,4.8),(69,13,'Pulau Lengkuas','Belitung, Kepulauan Bangka Belitung','Pulau wisata bahari dengan mercusuar bersejarah.',100000.00,4.8),(70,13,'Pantai Tanjung Kelayang','Belitung, Kepulauan Bangka Belitung','Pantai dengan panorama batu granit dan laut jernih.',10000.00,4.7),(71,13,'Danau Kaolin','Belitung, Kepulauan Bangka Belitung','Danau bekas pertambangan dengan warna air yang khas.',10000.00,4.6),(72,13,'Pantai Parai Tenggiri','Bangka, Kepulauan Bangka Belitung','Pantai dengan batu granit dan panorama laut.',25000.00,4.6),(73,14,'Pantai Panjang','Kota Bengkulu, Bengkulu','Pantai dengan garis pesisir panjang dan panorama laut.',0.00,4.6),(74,14,'Benteng Marlborough','Kota Bengkulu, Bengkulu','Benteng bersejarah peninggalan kolonial Inggris.',10000.00,4.7),(75,14,'Rumah Pengasingan Bung Karno','Kota Bengkulu, Bengkulu','Bangunan bersejarah tempat pengasingan Soekarno.',10000.00,4.7),(76,14,'Danau Dendam Tak Sudah','Kota Bengkulu, Bengkulu','Danau alami dengan pemandangan kawasan hijau.',0.00,4.5),(77,14,'Pantai Sungai Suci','Bengkulu Tengah, Bengkulu','Wisata pesisir dengan tebing dan panorama laut.',10000.00,4.6),(78,15,'Taman Nasional Way Kambas','Lampung Timur, Lampung','Kawasan konservasi satwa dan ekosistem hutan.',30000.00,4.7),(79,15,'Pulau Pahawang','Pesawaran, Lampung','Wisata bahari dengan aktivitas snorkeling.',150000.00,4.8),(80,15,'Pantai Gigi Hiu','Tanggamus, Lampung','Pantai dengan formasi batu karang yang menyerupai gigi hiu.',20000.00,4.7),(81,15,'Pantai Mutun','Pesawaran, Lampung','Wisata pantai untuk rekreasi keluarga.',25000.00,4.5),(82,15,'Teluk Kiluan','Tanggamus, Lampung','Wisata bahari yang dikenal dengan pengamatan lumba-lumba.',100000.00,4.7),(83,5,'Pantai Kuta','Badung, Bali','Wisata pantai dengan panorama matahari terbenam dan aktivitas selancar.',0.00,4.7),(84,5,'Tanah Lot','Tabanan, Bali','Destinasi wisata budaya dengan pura di atas batu karang.',60000.00,4.8),(85,5,'Tegallalang Rice Terrace','Gianyar, Bali','Kawasan persawahan terasering dengan panorama alam yang hijau.',25000.00,4.7),(86,5,'Pura Uluwatu','Badung, Bali','Pura di atas tebing dengan pemandangan Samudra Hindia.',30000.00,4.8),(87,5,'Monkey Forest Ubud','Gianyar, Bali','Kawasan hutan wisata dengan habitat monyet dan lingkungan alami.',80000.00,4.7),(88,18,'Gili Trawangan','Lombok Utara, Nusa Tenggara Barat','Pulau wisata bahari dengan aktivitas snorkeling dan menyelam.',100000.00,4.8),(89,18,'Gunung Rinjani','Pulau Lombok, Nusa Tenggara Barat','Destinasi pendakian gunung dengan panorama danau dan pegunungan.',150000.00,4.9),(90,18,'Pantai Senggigi','Lombok Barat, Nusa Tenggara Barat','Wisata pantai dengan panorama laut dan matahari terbenam.',10000.00,4.6),(91,18,'Pantai Tanjung Aan','Lombok Tengah, Nusa Tenggara Barat','Pantai berpasir putih dengan air laut berwarna biru jernih.',10000.00,4.8),(92,18,'Desa Sade','Lombok Tengah, Nusa Tenggara Barat','Desa wisata budaya dengan rumah adat dan tradisi masyarakat Sasak.',25000.00,4.6),(93,19,'Taman Nasional Komodo','Manggarai Barat, Nusa Tenggara Timur','Kawasan konservasi komodo dengan keindahan alam dan wisata bahari.',250000.00,4.9),(94,19,'Pulau Padar','Manggarai Barat, Nusa Tenggara Timur','Pulau dengan panorama perbukitan dan teluk yang indah.',150000.00,4.9),(95,19,'Danau Kelimutu','Ende, Nusa Tenggara Timur','Danau kawah vulkanik yang dikenal dengan tiga warna air.',50000.00,4.8),(96,19,'Desa Adat Wae Rebo','Manggarai, Nusa Tenggara Timur','Desa adat di pegunungan dengan rumah tradisional berbentuk kerucut.',200000.00,4.8),(97,19,'Pantai Walakiri','Sumba Timur, Nusa Tenggara Timur','Pantai dengan pepohonan mangrove dan panorama matahari terbenam.',10000.00,4.7),(98,20,'Tugu Khatulistiwa','Pontianak, Kalimantan Barat','Monumen penanda garis khatulistiwa yang menjadi ikon Kota Pontianak.',10000.00,4.6),(99,20,'Pantai Pasir Panjang','Singkawang, Kalimantan Barat','Wisata pantai dengan hamparan pasir dan panorama laut.',20000.00,4.5),(100,20,'Taman Nasional Danau Sentarum','Kapuas Hulu, Kalimantan Barat','Kawasan konservasi danau dengan keanekaragaman flora dan fauna.',50000.00,4.8),(101,20,'Air Terjun Riam Merasap','Bengkayang, Kalimantan Barat','Destinasi air terjun dengan panorama hutan tropis.',15000.00,4.6),(102,20,'Keraton Kadriyah','Pontianak, Kalimantan Barat','Bangunan bersejarah peninggalan Kesultanan Pontianak.',10000.00,4.5),(103,21,'Taman Nasional Tanjung Puting','Kotawaringin Barat, Kalimantan Tengah','Kawasan konservasi orangutan dengan wisata menyusuri sungai.',150000.00,4.9),(104,21,'Taman Nasional Sebangau','Kalimantan Tengah','Kawasan hutan rawa gambut dengan keanekaragaman hayati.',50000.00,4.7),(105,21,'Danau Tahai','Palangka Raya, Kalimantan Tengah','Wisata danau dengan panorama alam dan lingkungan hutan gambut.',10000.00,4.4),(106,21,'Pantai Kubu','Kotawaringin Barat, Kalimantan Tengah','Destinasi wisata pantai dengan pemandangan laut dan pesisir.',15000.00,4.5),(107,21,'Museum Balanga','Palangka Raya, Kalimantan Tengah','Museum yang menyimpan koleksi sejarah dan kebudayaan masyarakat Dayak.',10000.00,4.6),(108,22,'Pasar Terapung Lok Baintan','Banjar, Kalimantan Selatan','Pasar tradisional di atas sungai dengan aktivitas perdagangan menggunakan perahu.',50000.00,4.8),(109,22,'Bukit Matang Kaladan','Banjar, Kalimantan Selatan','Wisata perbukitan dengan panorama waduk dan pulau-pulau kecil.',15000.00,4.7),(110,22,'Pantai Batakan','Tanah Laut, Kalimantan Selatan','Wisata pantai dengan panorama pesisir dan pepohonan.',15000.00,4.5),(111,22,'Air Terjun Haratai','Hulu Sungai Selatan, Kalimantan Selatan','Air terjun alami di kawasan Pegunungan Meratus.',10000.00,4.7),(112,22,'Museum Lambung Mangkurat','Banjarbaru, Kalimantan Selatan','Museum sejarah dan kebudayaan masyarakat Kalimantan Selatan.',10000.00,4.5),(113,23,'Pulau Derawan','Berau, Kalimantan Timur','Destinasi wisata bahari dengan terumbu karang dan kehidupan laut.',150000.00,4.9),(114,23,'Pulau Maratua','Berau, Kalimantan Timur','Pulau wisata dengan air laut jernih dan aktivitas menyelam.',200000.00,4.9),(115,23,'Danau Labuan Cermin','Berau, Kalimantan Timur','Danau dengan air jernih dan lapisan air tawar serta air asin.',50000.00,4.8),(116,23,'Pantai Lamaru','Balikpapan, Kalimantan Timur','Wisata pantai dengan hamparan pasir dan kawasan pepohonan.',25000.00,4.6),(117,23,'Museum Mulawarman','Kutai Kartanegara, Kalimantan Timur','Museum yang menyimpan peninggalan sejarah Kesultanan Kutai.',10000.00,4.6),(118,24,'Taman Nasional Kayan Mentarang','Kalimantan Utara','Kawasan konservasi hutan tropis dengan keanekaragaman hayati.',100000.00,4.8),(119,24,'Pantai Amal','Tarakan, Kalimantan Utara','Destinasi wisata pantai dengan panorama laut dan kuliner pesisir.',10000.00,4.5),(120,24,'Kawasan Konservasi Mangrove dan Bekantan','Tarakan, Kalimantan Utara','Kawasan ekowisata hutan mangrove dan habitat bekantan.',15000.00,4.7),(121,24,'Gunung Putih','Bulungan, Kalimantan Utara','Destinasi wisata perbukitan batu kapur dengan panorama alam.',10000.00,4.5),(122,24,'Air Terjun Semolon','Malinau, Kalimantan Utara','Destinasi wisata alam dengan aliran air dan sumber air panas.',20000.00,4.7),(123,25,'Taman Nasional Bunaken','Manado, Sulawesi Utara','Kawasan wisata bahari dengan keanekaragaman terumbu karang dan biota laut.',150000.00,4.9),(124,25,'Danau Linow','Tomohon, Sulawesi Utara','Danau vulkanik dengan warna air yang dapat berubah karena kandungan mineral.',30000.00,4.7),(125,25,'Gunung Lokon','Tomohon, Sulawesi Utara','Gunung berapi dengan panorama pegunungan dan lingkungan alam.',25000.00,4.7),(126,25,'Taman Wisata Alam Tangkoko','Bitung, Sulawesi Utara','Kawasan wisata alam yang menjadi habitat satwa endemik Sulawesi.',100000.00,4.8),(127,25,'Danau Tondano','Minahasa, Sulawesi Utara','Danau luas dengan panorama pegunungan dan wisata kuliner.',10000.00,4.6),(128,27,'Kepulauan Togean','Tojo Una-Una, Sulawesi Tengah','Kawasan kepulauan dengan wisata bahari dan keanekaragaman biota laut.',150000.00,4.9),(129,27,'Danau Poso','Poso, Sulawesi Tengah','Danau alami dengan air jernih dan panorama perbukitan.',15000.00,4.7),(130,27,'Taman Nasional Lore Lindu','Sigi dan Poso, Sulawesi Tengah','Kawasan konservasi dengan hutan tropis dan satwa endemik.',50000.00,4.8),(131,27,'Pantai Tanjung Karang','Donggala, Sulawesi Tengah','Wisata pantai dengan air laut jernih dan aktivitas snorkeling.',25000.00,4.7),(132,27,'Air Terjun Saluopa','Poso, Sulawesi Tengah','Air terjun bertingkat dengan lingkungan hutan alami.',20000.00,4.8),(133,29,'Pantai Losari','Makassar, Sulawesi Selatan','Destinasi wisata pesisir yang menjadi ikon Kota Makassar.',0.00,4.6),(134,29,'Kete Kesu','Toraja Utara, Sulawesi Selatan','Desa wisata budaya dengan rumah adat Tongkonan dan situs pemakaman tradisional.',30000.00,4.8),(135,29,'Rammang-Rammang','Maros, Sulawesi Selatan','Kawasan wisata karst dengan panorama pegunungan batu kapur dan sungai.',50000.00,4.8),(136,29,'Pantai Tanjung Bira','Bulukumba, Sulawesi Selatan','Destinasi wisata pantai berpasir putih dengan air laut jernih.',25000.00,4.8),(137,29,'Fort Rotterdam','Makassar, Sulawesi Selatan','Benteng bersejarah yang menjadi salah satu objek wisata budaya Makassar.',10000.00,4.6),(138,30,'Taman Nasional Wakatobi','Wakatobi, Sulawesi Tenggara','Kawasan konservasi laut dengan terumbu karang dan wisata menyelam.',150000.00,4.9),(139,30,'Pantai Nambo','Kendari, Sulawesi Tenggara','Destinasi wisata pantai dengan panorama laut dan pesisir.',10000.00,4.5),(140,30,'Danau Biru','Kolaka Utara, Sulawesi Tenggara','Danau alami dengan air berwarna biru dan lingkungan perbukitan.',15000.00,4.7),(141,30,'Benteng Keraton Buton','Baubau, Sulawesi Tenggara','Benteng bersejarah peninggalan Kesultanan Buton.',10000.00,4.7),(142,30,'Air Terjun Moramo','Konawe Selatan, Sulawesi Tenggara','Air terjun bertingkat dengan panorama hutan tropis.',20000.00,4.8),(143,26,'Pulau Saronde','Gorontalo Utara, Gorontalo','Pulau wisata dengan pantai berpasir putih dan air laut jernih.',100000.00,4.8),(144,26,'Pantai Botubarani','Bone Bolango, Gorontalo','Destinasi wisata bahari yang dikenal dengan pengamatan hiu paus.',75000.00,4.8),(145,26,'Benteng Otanaha','Kota Gorontalo, Gorontalo','Benteng bersejarah dengan panorama Danau Limboto.',10000.00,4.6),(146,26,'Danau Limboto','Gorontalo','Danau alami dengan panorama perairan dan aktivitas masyarakat sekitar.',10000.00,4.5),(147,26,'Pantai Olele','Bone Bolango, Gorontalo','Kawasan wisata bahari dengan terumbu karang dan aktivitas snorkeling.',50000.00,4.8),(148,28,'Pantai Manakarra','Mamuju, Sulawesi Barat','Destinasi wisata pesisir dengan panorama laut di pusat Kota Mamuju.',0.00,4.5),(149,28,'Pulau Karampuang','Mamuju, Sulawesi Barat','Pulau wisata dengan panorama laut dan aktivitas snorkeling.',50000.00,4.7),(150,28,'Pantai Dato','Majene, Sulawesi Barat','Wisata pantai dengan tebing batu karang dan hamparan pasir.',10000.00,4.7),(151,28,'Air Terjun Tamasapi','Mamuju, Sulawesi Barat','Destinasi air terjun dengan lingkungan alam dan pepohonan.',10000.00,4.5),(152,28,'Pantai Palippis','Polewali Mandar, Sulawesi Barat','Destinasi wisata pantai dengan panorama laut dan tebing batu.',15000.00,4.6),(153,31,'Pantai Ora','Maluku Tengah, Maluku','Destinasi wisata bahari dengan air laut jernih, terumbu karang, dan panorama pegunungan.',100000.00,4.9),(154,31,'Pantai Natsepa','Maluku Tengah, Maluku','Destinasi wisata pantai dengan hamparan pasir putih dan wisata kuliner khas Maluku.',10000.00,4.7),(155,31,'Kepulauan Banda','Maluku Tengah, Maluku','Kawasan kepulauan dengan wisata sejarah perdagangan rempah dan keindahan bawah laut.',150000.00,4.9),(156,31,'Pantai Ngurbloat','Maluku Tenggara, Maluku','Destinasi wisata pantai di Kepulauan Kei yang dikenal dengan pasir putihnya yang halus.',15000.00,4.8),(157,31,'Benteng Amsterdam','Maluku Tengah, Maluku','Benteng bersejarah peninggalan kolonial yang berada di kawasan pesisir Hila.',10000.00,4.6),(158,32,'Danau Tolire','Ternate, Maluku Utara','Danau vulkanik di kaki Gunung Gamalama dengan panorama tebing dan lingkungan alam.',10000.00,4.7),(159,32,'Pantai Sulamadaha','Ternate, Maluku Utara','Destinasi wisata pantai dengan air laut jernih dan aktivitas snorkeling.',15000.00,4.8),(160,32,'Pulau Dodola','Pulau Morotai, Maluku Utara','Destinasi wisata pulau dengan hamparan pasir putih dan panorama laut tropis.',100000.00,4.9),(161,32,'Benteng Oranje','Ternate, Maluku Utara','Benteng bersejarah peninggalan kolonial yang berkaitan dengan perdagangan rempah.',10000.00,4.6),(162,32,'Danau Laguna','Ternate, Maluku Utara','Danau alami dengan panorama perbukitan dan pemandangan pulau di sekitarnya.',10000.00,4.7),(163,33,'Danau Sentani','Jayapura, Papua','Danau dengan panorama perbukitan, pulau kecil, dan kebudayaan masyarakat lokal.',25000.00,4.8),(164,33,'Pantai Base-G','Kota Jayapura, Papua','Destinasi wisata pantai dengan hamparan pasir dan panorama laut yang indah.',15000.00,4.7),(165,33,'Pantai Hamadi','Kota Jayapura, Papua','Wisata pantai dengan panorama pesisir dan nilai sejarah Perang Dunia II.',10000.00,4.5),(166,33,'Danau Love','Jayapura, Papua','Danau yang dikenal dengan bentuk menyerupai hati dan panorama perbukitan.',15000.00,4.7),(167,33,'Pantai Bosnik','Biak Numfor, Papua','Destinasi wisata bahari dengan pasir putih dan air laut yang jernih.',10000.00,4.8),(168,34,'Pegunungan Arfak','Pegunungan Arfak, Papua Barat','Kawasan wisata pegunungan dengan keanekaragaman burung dan panorama alam.',50000.00,4.8),(169,34,'Danau Anggi Giji','Pegunungan Arfak, Papua Barat','Danau di dataran tinggi dengan panorama pegunungan dan udara sejuk.',25000.00,4.7),(170,34,'Pantai Pasir Putih Manokwari','Manokwari, Papua Barat','Destinasi wisata pantai dengan pasir putih dan pemandangan laut.',10000.00,4.6),(171,34,'Pulau Mansinam','Manokwari, Papua Barat','Pulau dengan wisata sejarah, religi, dan panorama bahari.',50000.00,4.8),(172,34,'Pantai Bakaro','Manokwari, Papua Barat','Destinasi wisata pesisir yang dikenal dengan tradisi pemanggilan ikan.',15000.00,4.6),(173,38,'Taman Nasional Wasur','Merauke, Papua Selatan','Kawasan konservasi dengan ekosistem rawa, savana, dan keanekaragaman satwa.',50000.00,4.8),(174,38,'Pantai Lampu Satu','Merauke, Papua Selatan','Destinasi wisata pantai dengan panorama matahari terbenam dan mercusuar.',10000.00,4.6),(175,38,'Pantai Payum','Merauke, Papua Selatan','Kawasan wisata pesisir dengan suasana alami dan panorama laut.',10000.00,4.5),(176,38,'Monumen Kapsul Waktu','Merauke, Papua Selatan','Monumen yang menyimpan simbol harapan dan cita-cita bangsa Indonesia.',0.00,4.7),(177,38,'Pantai Ndalir','Merauke, Papua Selatan','Destinasi wisata pesisir dengan hamparan pantai dan panorama alam.',15000.00,4.5),(178,36,'Danau Paniai','Paniai, Papua Tengah','Danau di kawasan dataran tinggi dengan panorama pegunungan dan budaya lokal.',25000.00,4.8),(179,36,'Danau Tigi','Deiyai, Papua Tengah','Danau alami dengan pemandangan perbukitan dan lingkungan pedesaan.',20000.00,4.7),(180,36,'Pantai Nabire','Nabire, Papua Tengah','Kawasan wisata pesisir dengan panorama laut dan suasana tropis.',15000.00,4.6),(181,36,'Pantai Gedo','Nabire, Papua Tengah','Destinasi wisata pantai dengan panorama laut dan kawasan rekreasi.',10000.00,4.6),(182,36,'Wisata Hiu Paus Kwatisore','Nabire, Papua Tengah','Kawasan wisata bahari yang dikenal dengan aktivitas pengamatan hiu paus.',500000.00,4.9),(183,37,'Lembah Baliem','Jayawijaya, Papua Pegunungan','Kawasan lembah dengan panorama pegunungan dan kebudayaan masyarakat lokal.',50000.00,4.9),(184,37,'Danau Habema','Jayawijaya, Papua Pegunungan','Danau di dataran tinggi dengan panorama pegunungan dan ekosistem alami.',50000.00,4.8),(185,37,'Pasir Putih Aikima','Jayawijaya, Papua Pegunungan','Kawasan dengan hamparan pasir putih yang berada di lingkungan pegunungan.',15000.00,4.6),(186,37,'Mumi Jiwika','Jayawijaya, Papua Pegunungan','Destinasi wisata budaya yang memperkenalkan tradisi pengawetan leluhur.',50000.00,4.7),(187,37,'Gua Kontilola','Jayawijaya, Papua Pegunungan','Destinasi wisata gua alami dengan formasi batuan dan panorama sekitar.',25000.00,4.6),(188,35,'Piaynemo','Raja Ampat, Papua Barat Daya','Destinasi wisata bahari dengan panorama gugusan pulau karst dan laut biru.',100000.00,4.9),(189,35,'Wayag','Raja Ampat, Papua Barat Daya','Kawasan kepulauan dengan formasi karst dan keindahan panorama laut.',250000.00,4.9),(190,35,'Desa Wisata Arborek','Raja Ampat, Papua Barat Daya','Desa wisata dengan kebudayaan masyarakat pesisir dan keindahan bawah laut.',100000.00,4.8),(191,35,'Pasir Timbul Mansuar','Raja Ampat, Papua Barat Daya','Destinasi wisata berupa hamparan pasir yang muncul ketika air laut surut.',50000.00,4.8),(192,35,'Pantai Tanjung Kasuari','Kota Sorong, Papua Barat Daya','Destinasi wisata pantai dengan pepohonan tropis dan panorama pesisir.',15000.00,4.6);
/*!40000 ALTER TABLE `destinations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `itineraries`
--

DROP TABLE IF EXISTS `itineraries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `itineraries` (
  `itinerary_id` int(11) NOT NULL AUTO_INCREMENT,
  `traveler_id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `total_hari` int(11) NOT NULL DEFAULT 1,
  `total_biaya` decimal(15,2) NOT NULL DEFAULT 0.00,
  `budget` decimal(15,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`itinerary_id`),
  KEY `fk_itinerary_traveler` (`traveler_id`),
  CONSTRAINT `fk_itinerary_traveler` FOREIGN KEY (`traveler_id`) REFERENCES `travelers` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_itinerary_days` CHECK (`total_hari` >= 1),
  CONSTRAINT `chk_itinerary_cost` CHECK (`total_biaya` >= 0),
  CONSTRAINT `chk_itineraries_budget_nonnegative` CHECK (`budget` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `itineraries`
--

LOCK TABLES `itineraries` WRITE;
/*!40000 ALTER TABLE `itineraries` DISABLE KEYS */;
INSERT INTO `itineraries` VALUES (4,13,'Liburan ke banyuwangi',3,1300000.00,2000000.00),(5,13,'Contoh Rencana Perjalanan Keluarga',3,0.00,0.00),(8,13,'Liburan ke Jawa Timur Part 2',3,490000.00,1000000.00);
/*!40000 ALTER TABLE `itineraries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `itinerary_day_destinations`
--

DROP TABLE IF EXISTS `itinerary_day_destinations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `itinerary_day_destinations` (
  `day_id` int(11) NOT NULL,
  `destinasi_id` int(11) NOT NULL,
  PRIMARY KEY (`day_id`,`destinasi_id`),
  KEY `fk_idd_destination` (`destinasi_id`),
  CONSTRAINT `fk_idd_day` FOREIGN KEY (`day_id`) REFERENCES `itinerary_days` (`day_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_idd_destination` FOREIGN KEY (`destinasi_id`) REFERENCES `destinations` (`destinasi_id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `itinerary_day_destinations`
--

LOCK TABLES `itinerary_day_destinations` WRITE;
/*!40000 ALTER TABLE `itinerary_day_destinations` DISABLE KEYS */;
INSERT INTO `itinerary_day_destinations` VALUES (5,4),(43,3),(44,4),(45,5);
/*!40000 ALTER TABLE `itinerary_day_destinations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `itinerary_day_transports`
--

DROP TABLE IF EXISTS `itinerary_day_transports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `itinerary_day_transports` (
  `day_id` int(11) NOT NULL,
  `transport_id` int(11) NOT NULL,
  PRIMARY KEY (`day_id`,`transport_id`),
  KEY `fk_idt_transport` (`transport_id`),
  CONSTRAINT `fk_idt_day` FOREIGN KEY (`day_id`) REFERENCES `itinerary_days` (`day_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_idt_transport` FOREIGN KEY (`transport_id`) REFERENCES `transports` (`transport_id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `itinerary_day_transports`
--

LOCK TABLES `itinerary_day_transports` WRITE;
/*!40000 ALTER TABLE `itinerary_day_transports` DISABLE KEYS */;
INSERT INTO `itinerary_day_transports` VALUES (5,1),(43,3);
/*!40000 ALTER TABLE `itinerary_day_transports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `itinerary_days`
--

DROP TABLE IF EXISTS `itinerary_days`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `itinerary_days` (
  `day_id` int(11) NOT NULL AUTO_INCREMENT,
  `itinerary_id` int(11) NOT NULL,
  `hari_ke` int(11) NOT NULL,
  `catatan` text DEFAULT NULL,
  `jumlah_malam` int(11) NOT NULL DEFAULT 0,
  `accommodation_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`day_id`),
  UNIQUE KEY `uq_itinerary_day` (`itinerary_id`,`hari_ke`),
  KEY `fk_day_accommodation` (`accommodation_id`),
  CONSTRAINT `fk_day_accommodation` FOREIGN KEY (`accommodation_id`) REFERENCES `accommodations` (`accommodation_id`) ON UPDATE CASCADE,
  CONSTRAINT `fk_day_itinerary` FOREIGN KEY (`itinerary_id`) REFERENCES `itineraries` (`itinerary_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_day_number` CHECK (`hari_ke` >= 1),
  CONSTRAINT `chk_nights` CHECK (`jumlah_malam` >= 0),
  CONSTRAINT `chk_day_accommodation` CHECK (`accommodation_id` is null and `jumlah_malam` = 0 or `accommodation_id` is not null and `jumlah_malam` >= 1)
) ENGINE=InnoDB AUTO_INCREMENT=49 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `itinerary_days`
--

LOCK TABLES `itinerary_days` WRITE;
/*!40000 ALTER TABLE `itinerary_days` DISABLE KEYS */;
INSERT INTO `itinerary_days` VALUES (5,4,1,NULL,1,5),(6,4,2,NULL,0,NULL),(7,4,3,NULL,0,NULL),(8,5,1,NULL,0,NULL),(9,5,2,NULL,0,NULL),(10,5,3,NULL,0,NULL),(43,8,1,NULL,2,1),(44,8,2,NULL,0,NULL),(45,8,3,NULL,0,NULL);
/*!40000 ALTER TABLE `itinerary_days` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `provinces`
--

DROP TABLE IF EXISTS `provinces`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `provinces` (
  `province_id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `deskripsi` text DEFAULT NULL,
  PRIMARY KEY (`province_id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `provinces`
--

LOCK TABLES `provinces` WRITE;
/*!40000 ALTER TABLE `provinces` DISABLE KEYS */;
INSERT INTO `provinces` VALUES (1,'Jawa Timur','Provinsi dengan beragam wisata alam, pegunungan, pantai, budaya, dan kuliner.'),(2,'Jawa Tengah','Provinsi dengan destinasi wisata sejarah, budaya, pegunungan, dan peninggalan candi.'),(3,'Jawa Barat','Provinsi dengan destinasi wisata alam, perkebunan, pegunungan, dan wisata perkotaan.'),(4,'DI Yogyakarta','Daerah istimewa dengan destinasi wisata budaya, sejarah, pendidikan, dan pantai.'),(5,'Bali','Provinsi dengan destinasi wisata pantai, budaya, seni, dan keindahan alam.'),(6,'Aceh','Provinsi dengan wisata bahari, sejarah, budaya, dan wisata religi.'),(7,'Sumatera Utara','Provinsi dengan wisata Danau Toba, pegunungan, budaya Batak, dan wisata alam.'),(8,'Sumatera Barat','Provinsi dengan wisata alam, budaya Minangkabau, pegunungan, dan kuliner.'),(9,'Riau','Provinsi dengan wisata budaya Melayu, sejarah, sungai, dan wisata alam.'),(10,'Kepulauan Riau','Provinsi kepulauan dengan wisata pantai, bahari, dan budaya Melayu.'),(11,'Jambi','Provinsi dengan wisata pegunungan, candi, hutan tropis, dan budaya lokal.'),(12,'Sumatera Selatan','Provinsi dengan wisata sejarah, Sungai Musi, budaya, dan kuliner khas.'),(13,'Kepulauan Bangka Belitung','Provinsi dengan wisata pantai berpasir putih, pulau, dan batu granit.'),(14,'Bengkulu','Provinsi dengan wisata pantai, sejarah, dan keanekaragaman flora.'),(15,'Lampung','Provinsi dengan wisata pantai, taman nasional, dan wisata bahari.'),(16,'Banten','Provinsi dengan wisata pantai, taman nasional, sejarah, dan budaya.'),(17,'DKI Jakarta','Provinsi dengan wisata perkotaan, sejarah, museum, kuliner, dan kepulauan.'),(18,'Nusa Tenggara Barat','Provinsi dengan wisata pantai, Gunung Rinjani, pulau, dan budaya Sasak.'),(19,'Nusa Tenggara Timur','Provinsi dengan wisata alam, Pulau Komodo, pantai, dan budaya tradisional.'),(20,'Kalimantan Barat','Provinsi dengan wisata sungai, hutan tropis, budaya, dan kawasan khatulistiwa.'),(21,'Kalimantan Tengah','Provinsi dengan wisata hutan tropis, konservasi orangutan, dan budaya Dayak.'),(22,'Kalimantan Selatan','Provinsi dengan wisata pasar terapung, sungai, pegunungan, dan budaya Banjar.'),(23,'Kalimantan Timur','Provinsi dengan wisata bahari, hutan tropis, sungai, dan budaya lokal.'),(24,'Kalimantan Utara','Provinsi dengan wisata alam, hutan tropis, sungai, dan kawasan perbatasan.'),(25,'Sulawesi Utara','Provinsi dengan wisata bawah laut, pegunungan, dan budaya Minahasa.'),(26,'Gorontalo','Provinsi dengan wisata bahari, pantai, sejarah, dan budaya lokal.'),(27,'Sulawesi Tengah','Provinsi dengan wisata kepulauan, danau, pegunungan, dan taman nasional.'),(28,'Sulawesi Barat','Provinsi dengan wisata pantai, pegunungan, dan budaya Mandar.'),(29,'Sulawesi Selatan','Provinsi dengan wisata budaya Toraja, pantai, sejarah, dan kuliner.'),(30,'Sulawesi Tenggara','Provinsi dengan wisata bahari, kepulauan, dan keindahan bawah laut.'),(31,'Maluku','Provinsi kepulauan dengan wisata bahari, sejarah rempah, dan budaya lokal.'),(32,'Maluku Utara','Provinsi dengan wisata kepulauan, gunung berapi, sejarah, dan bahari.'),(33,'Papua','Provinsi dengan wisata danau, pantai, alam tropis, dan budaya lokal.'),(34,'Papua Barat','Provinsi dengan wisata pegunungan, hutan tropis, teluk, dan budaya lokal.'),(35,'Papua Barat Daya','Provinsi dengan wisata kepulauan Raja Ampat dan keanekaragaman bawah laut.'),(36,'Papua Tengah','Provinsi dengan wisata pegunungan, danau, hutan, dan budaya masyarakat adat.'),(37,'Papua Pegunungan','Provinsi dengan wisata lembah, pegunungan, dan budaya masyarakat adat.'),(38,'Papua Selatan','Provinsi dengan wisata savana, rawa, taman nasional, dan budaya lokal.');
/*!40000 ALTER TABLE `provinces` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transports`
--

DROP TABLE IF EXISTS `transports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `transports` (
  `transport_id` int(11) NOT NULL AUTO_INCREMENT,
  `province_id` int(11) DEFAULT NULL,
  `jenis` varchar(100) NOT NULL,
  `provider` varchar(150) NOT NULL,
  `harga` decimal(15,2) NOT NULL,
  PRIMARY KEY (`transport_id`),
  KEY `fk_transport_province` (`province_id`),
  CONSTRAINT `fk_transport_province` FOREIGN KEY (`province_id`) REFERENCES `provinces` (`province_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_transport_price` CHECK (`harga` >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=192 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transports`
--

LOCK TABLES `transports` WRITE;
/*!40000 ALTER TABLE `transports` DISABLE KEYS */;
INSERT INTO `transports` VALUES (1,1,'Sewa Motor','Simulasi Sewa Motor - Jawa Timur',80000.00),(2,1,'Sewa Mobil','Simulasi Sewa Mobil - Jawa Timur',350000.00),(3,1,'Bus','Simulasi Bus - Jawa Timur',50000.00),(4,1,'Shuttle / Travel','Simulasi Shuttle / Travel - Jawa Timur',150000.00),(5,1,'Taksi','Simulasi Taksi - Jawa Timur',100000.00),(6,2,'Sewa Motor','Simulasi Sewa Motor - Jawa Tengah',80000.00),(7,2,'Sewa Mobil','Simulasi Sewa Mobil - Jawa Tengah',350000.00),(8,2,'Bus','Simulasi Bus - Jawa Tengah',50000.00),(9,2,'Shuttle / Travel','Simulasi Shuttle / Travel - Jawa Tengah',150000.00),(10,2,'Taksi','Simulasi Taksi - Jawa Tengah',100000.00),(11,3,'Sewa Motor','Simulasi Sewa Motor - Jawa Barat',80000.00),(12,3,'Sewa Mobil','Simulasi Sewa Mobil - Jawa Barat',350000.00),(13,3,'Bus','Simulasi Bus - Jawa Barat',50000.00),(14,3,'Shuttle / Travel','Simulasi Shuttle / Travel - Jawa Barat',150000.00),(15,3,'Taksi','Simulasi Taksi - Jawa Barat',100000.00),(16,4,'Sewa Motor','Simulasi Sewa Motor - DI Yogyakarta',80000.00),(17,4,'Sewa Mobil','Simulasi Sewa Mobil - DI Yogyakarta',350000.00),(18,4,'Bus','Simulasi Bus - DI Yogyakarta',50000.00),(19,4,'Shuttle / Travel','Simulasi Shuttle / Travel - DI Yogyakarta',150000.00),(20,4,'Taksi','Simulasi Taksi - DI Yogyakarta',100000.00),(21,5,'Sewa Motor','Simulasi Sewa Motor - Bali',80000.00),(22,5,'Sewa Mobil','Simulasi Sewa Mobil - Bali',350000.00),(23,5,'Bus','Simulasi Bus - Bali',50000.00),(24,5,'Shuttle / Travel','Simulasi Shuttle / Travel - Bali',150000.00),(25,5,'Taksi','Simulasi Taksi - Bali',100000.00),(26,6,'Sewa Motor','Simulasi Sewa Motor - Aceh',80000.00),(27,6,'Sewa Mobil','Simulasi Sewa Mobil - Aceh',350000.00),(28,6,'Bus','Simulasi Bus - Aceh',50000.00),(29,6,'Shuttle / Travel','Simulasi Shuttle / Travel - Aceh',150000.00),(30,6,'Taksi','Simulasi Taksi - Aceh',100000.00),(31,7,'Sewa Motor','Simulasi Sewa Motor - Sumatera Utara',80000.00),(32,7,'Sewa Mobil','Simulasi Sewa Mobil - Sumatera Utara',350000.00),(33,7,'Bus','Simulasi Bus - Sumatera Utara',50000.00),(34,7,'Shuttle / Travel','Simulasi Shuttle / Travel - Sumatera Utara',150000.00),(35,7,'Taksi','Simulasi Taksi - Sumatera Utara',100000.00),(36,8,'Sewa Motor','Simulasi Sewa Motor - Sumatera Barat',80000.00),(37,8,'Sewa Mobil','Simulasi Sewa Mobil - Sumatera Barat',350000.00),(38,8,'Bus','Simulasi Bus - Sumatera Barat',50000.00),(39,8,'Shuttle / Travel','Simulasi Shuttle / Travel - Sumatera Barat',150000.00),(40,8,'Taksi','Simulasi Taksi - Sumatera Barat',100000.00),(41,9,'Sewa Motor','Simulasi Sewa Motor - Riau',80000.00),(42,9,'Sewa Mobil','Simulasi Sewa Mobil - Riau',350000.00),(43,9,'Bus','Simulasi Bus - Riau',50000.00),(44,9,'Shuttle / Travel','Simulasi Shuttle / Travel - Riau',150000.00),(45,9,'Taksi','Simulasi Taksi - Riau',100000.00),(46,10,'Sewa Motor','Simulasi Sewa Motor - Kepulauan Riau',80000.00),(47,10,'Sewa Mobil','Simulasi Sewa Mobil - Kepulauan Riau',350000.00),(48,10,'Bus','Simulasi Bus - Kepulauan Riau',50000.00),(49,10,'Shuttle / Travel','Simulasi Shuttle / Travel - Kepulauan Riau',150000.00),(50,10,'Taksi','Simulasi Taksi - Kepulauan Riau',100000.00),(51,11,'Sewa Motor','Simulasi Sewa Motor - Jambi',80000.00),(52,11,'Sewa Mobil','Simulasi Sewa Mobil - Jambi',350000.00),(53,11,'Bus','Simulasi Bus - Jambi',50000.00),(54,11,'Shuttle / Travel','Simulasi Shuttle / Travel - Jambi',150000.00),(55,11,'Taksi','Simulasi Taksi - Jambi',100000.00),(56,12,'Sewa Motor','Simulasi Sewa Motor - Sumatera Selatan',80000.00),(57,12,'Sewa Mobil','Simulasi Sewa Mobil - Sumatera Selatan',350000.00),(58,12,'Bus','Simulasi Bus - Sumatera Selatan',50000.00),(59,12,'Shuttle / Travel','Simulasi Shuttle / Travel - Sumatera Selatan',150000.00),(60,12,'Taksi','Simulasi Taksi - Sumatera Selatan',100000.00),(61,13,'Sewa Motor','Simulasi Sewa Motor - Kepulauan Bangka Belitung',80000.00),(62,13,'Sewa Mobil','Simulasi Sewa Mobil - Kepulauan Bangka Belitung',350000.00),(63,13,'Bus','Simulasi Bus - Kepulauan Bangka Belitung',50000.00),(64,13,'Shuttle / Travel','Simulasi Shuttle / Travel - Kepulauan Bangka Belitung',150000.00),(65,13,'Taksi','Simulasi Taksi - Kepulauan Bangka Belitung',100000.00),(66,14,'Sewa Motor','Simulasi Sewa Motor - Bengkulu',80000.00),(67,14,'Sewa Mobil','Simulasi Sewa Mobil - Bengkulu',350000.00),(68,14,'Bus','Simulasi Bus - Bengkulu',50000.00),(69,14,'Shuttle / Travel','Simulasi Shuttle / Travel - Bengkulu',150000.00),(70,14,'Taksi','Simulasi Taksi - Bengkulu',100000.00),(71,15,'Sewa Motor','Simulasi Sewa Motor - Lampung',80000.00),(72,15,'Sewa Mobil','Simulasi Sewa Mobil - Lampung',350000.00),(73,15,'Bus','Simulasi Bus - Lampung',50000.00),(74,15,'Shuttle / Travel','Simulasi Shuttle / Travel - Lampung',150000.00),(75,15,'Taksi','Simulasi Taksi - Lampung',100000.00),(76,16,'Sewa Motor','Simulasi Sewa Motor - Banten',80000.00),(77,16,'Sewa Mobil','Simulasi Sewa Mobil - Banten',350000.00),(78,16,'Bus','Simulasi Bus - Banten',50000.00),(79,16,'Shuttle / Travel','Simulasi Shuttle / Travel - Banten',150000.00),(80,16,'Taksi','Simulasi Taksi - Banten',100000.00),(81,17,'Sewa Motor','Simulasi Sewa Motor - DKI Jakarta',80000.00),(82,17,'Sewa Mobil','Simulasi Sewa Mobil - DKI Jakarta',350000.00),(83,17,'Bus','Simulasi Bus - DKI Jakarta',50000.00),(84,17,'Shuttle / Travel','Simulasi Shuttle / Travel - DKI Jakarta',150000.00),(85,17,'Taksi','Simulasi Taksi - DKI Jakarta',100000.00),(86,18,'Sewa Motor','Simulasi Sewa Motor - Nusa Tenggara Barat',80000.00),(87,18,'Sewa Mobil','Simulasi Sewa Mobil - Nusa Tenggara Barat',350000.00),(88,18,'Bus','Simulasi Bus - Nusa Tenggara Barat',50000.00),(89,18,'Shuttle / Travel','Simulasi Shuttle / Travel - Nusa Tenggara Barat',150000.00),(90,18,'Taksi','Simulasi Taksi - Nusa Tenggara Barat',100000.00),(91,19,'Sewa Motor','Simulasi Sewa Motor - Nusa Tenggara Timur',80000.00),(92,19,'Sewa Mobil','Simulasi Sewa Mobil - Nusa Tenggara Timur',350000.00),(93,19,'Bus','Simulasi Bus - Nusa Tenggara Timur',50000.00),(94,19,'Shuttle / Travel','Simulasi Shuttle / Travel - Nusa Tenggara Timur',150000.00),(95,19,'Taksi','Simulasi Taksi - Nusa Tenggara Timur',100000.00),(96,20,'Sewa Motor','Simulasi Sewa Motor - Kalimantan Barat',80000.00),(97,20,'Sewa Mobil','Simulasi Sewa Mobil - Kalimantan Barat',350000.00),(98,20,'Bus','Simulasi Bus - Kalimantan Barat',50000.00),(99,20,'Shuttle / Travel','Simulasi Shuttle / Travel - Kalimantan Barat',150000.00),(100,20,'Taksi','Simulasi Taksi - Kalimantan Barat',100000.00),(101,21,'Sewa Motor','Simulasi Sewa Motor - Kalimantan Tengah',80000.00),(102,21,'Sewa Mobil','Simulasi Sewa Mobil - Kalimantan Tengah',350000.00),(103,21,'Bus','Simulasi Bus - Kalimantan Tengah',50000.00),(104,21,'Shuttle / Travel','Simulasi Shuttle / Travel - Kalimantan Tengah',150000.00),(105,21,'Taksi','Simulasi Taksi - Kalimantan Tengah',100000.00),(106,22,'Sewa Motor','Simulasi Sewa Motor - Kalimantan Selatan',80000.00),(107,22,'Sewa Mobil','Simulasi Sewa Mobil - Kalimantan Selatan',350000.00),(108,22,'Bus','Simulasi Bus - Kalimantan Selatan',50000.00),(109,22,'Shuttle / Travel','Simulasi Shuttle / Travel - Kalimantan Selatan',150000.00),(110,22,'Taksi','Simulasi Taksi - Kalimantan Selatan',100000.00),(111,23,'Sewa Motor','Simulasi Sewa Motor - Kalimantan Timur',80000.00),(112,23,'Sewa Mobil','Simulasi Sewa Mobil - Kalimantan Timur',350000.00),(113,23,'Bus','Simulasi Bus - Kalimantan Timur',50000.00),(114,23,'Shuttle / Travel','Simulasi Shuttle / Travel - Kalimantan Timur',150000.00),(115,23,'Taksi','Simulasi Taksi - Kalimantan Timur',100000.00),(116,24,'Sewa Motor','Simulasi Sewa Motor - Kalimantan Utara',80000.00),(117,24,'Sewa Mobil','Simulasi Sewa Mobil - Kalimantan Utara',350000.00),(118,24,'Bus','Simulasi Bus - Kalimantan Utara',50000.00),(119,24,'Shuttle / Travel','Simulasi Shuttle / Travel - Kalimantan Utara',150000.00),(120,24,'Taksi','Simulasi Taksi - Kalimantan Utara',100000.00),(121,25,'Sewa Motor','Simulasi Sewa Motor - Sulawesi Utara',80000.00),(122,25,'Sewa Mobil','Simulasi Sewa Mobil - Sulawesi Utara',350000.00),(123,25,'Bus','Simulasi Bus - Sulawesi Utara',50000.00),(124,25,'Shuttle / Travel','Simulasi Shuttle / Travel - Sulawesi Utara',150000.00),(125,25,'Taksi','Simulasi Taksi - Sulawesi Utara',100000.00),(126,26,'Sewa Motor','Simulasi Sewa Motor - Gorontalo',80000.00),(127,26,'Sewa Mobil','Simulasi Sewa Mobil - Gorontalo',350000.00),(128,26,'Bus','Simulasi Bus - Gorontalo',50000.00),(129,26,'Shuttle / Travel','Simulasi Shuttle / Travel - Gorontalo',150000.00),(130,26,'Taksi','Simulasi Taksi - Gorontalo',100000.00),(131,27,'Sewa Motor','Simulasi Sewa Motor - Sulawesi Tengah',80000.00),(132,27,'Sewa Mobil','Simulasi Sewa Mobil - Sulawesi Tengah',350000.00),(133,27,'Bus','Simulasi Bus - Sulawesi Tengah',50000.00),(134,27,'Shuttle / Travel','Simulasi Shuttle / Travel - Sulawesi Tengah',150000.00),(135,27,'Taksi','Simulasi Taksi - Sulawesi Tengah',100000.00),(136,28,'Sewa Motor','Simulasi Sewa Motor - Sulawesi Barat',80000.00),(137,28,'Sewa Mobil','Simulasi Sewa Mobil - Sulawesi Barat',350000.00),(138,28,'Bus','Simulasi Bus - Sulawesi Barat',50000.00),(139,28,'Shuttle / Travel','Simulasi Shuttle / Travel - Sulawesi Barat',150000.00),(140,28,'Taksi','Simulasi Taksi - Sulawesi Barat',100000.00),(141,29,'Sewa Motor','Simulasi Sewa Motor - Sulawesi Selatan',80000.00),(142,29,'Sewa Mobil','Simulasi Sewa Mobil - Sulawesi Selatan',350000.00),(143,29,'Bus','Simulasi Bus - Sulawesi Selatan',50000.00),(144,29,'Shuttle / Travel','Simulasi Shuttle / Travel - Sulawesi Selatan',150000.00),(145,29,'Taksi','Simulasi Taksi - Sulawesi Selatan',100000.00),(146,30,'Sewa Motor','Simulasi Sewa Motor - Sulawesi Tenggara',80000.00),(147,30,'Sewa Mobil','Simulasi Sewa Mobil - Sulawesi Tenggara',350000.00),(148,30,'Bus','Simulasi Bus - Sulawesi Tenggara',50000.00),(149,30,'Shuttle / Travel','Simulasi Shuttle / Travel - Sulawesi Tenggara',150000.00),(150,30,'Taksi','Simulasi Taksi - Sulawesi Tenggara',100000.00),(151,31,'Sewa Motor','Simulasi Sewa Motor - Maluku',80000.00),(152,31,'Sewa Mobil','Simulasi Sewa Mobil - Maluku',350000.00),(153,31,'Bus','Simulasi Bus - Maluku',50000.00),(154,31,'Shuttle / Travel','Simulasi Shuttle / Travel - Maluku',150000.00),(155,31,'Taksi','Simulasi Taksi - Maluku',100000.00),(156,32,'Sewa Motor','Simulasi Sewa Motor - Maluku Utara',80000.00),(157,32,'Sewa Mobil','Simulasi Sewa Mobil - Maluku Utara',350000.00),(158,32,'Bus','Simulasi Bus - Maluku Utara',50000.00),(159,32,'Shuttle / Travel','Simulasi Shuttle / Travel - Maluku Utara',150000.00),(160,32,'Taksi','Simulasi Taksi - Maluku Utara',100000.00),(161,33,'Sewa Motor','Simulasi Sewa Motor - Papua',80000.00),(162,33,'Sewa Mobil','Simulasi Sewa Mobil - Papua',350000.00),(163,33,'Bus','Simulasi Bus - Papua',50000.00),(164,33,'Shuttle / Travel','Simulasi Shuttle / Travel - Papua',150000.00),(165,33,'Taksi','Simulasi Taksi - Papua',100000.00),(166,34,'Sewa Motor','Simulasi Sewa Motor - Papua Barat',80000.00),(167,34,'Sewa Mobil','Simulasi Sewa Mobil - Papua Barat',350000.00),(168,34,'Bus','Simulasi Bus - Papua Barat',50000.00),(169,34,'Shuttle / Travel','Simulasi Shuttle / Travel - Papua Barat',150000.00),(170,34,'Taksi','Simulasi Taksi - Papua Barat',100000.00),(171,35,'Sewa Motor','Simulasi Sewa Motor - Papua Barat Daya',80000.00),(172,35,'Sewa Mobil','Simulasi Sewa Mobil - Papua Barat Daya',350000.00),(173,35,'Bus','Simulasi Bus - Papua Barat Daya',50000.00),(174,35,'Shuttle / Travel','Simulasi Shuttle / Travel - Papua Barat Daya',150000.00),(175,35,'Taksi','Simulasi Taksi - Papua Barat Daya',100000.00),(176,36,'Sewa Motor','Simulasi Sewa Motor - Papua Tengah',80000.00),(177,36,'Sewa Mobil','Simulasi Sewa Mobil - Papua Tengah',350000.00),(178,36,'Bus','Simulasi Bus - Papua Tengah',50000.00),(179,36,'Shuttle / Travel','Simulasi Shuttle / Travel - Papua Tengah',150000.00),(180,36,'Taksi','Simulasi Taksi - Papua Tengah',100000.00),(181,37,'Sewa Motor','Simulasi Sewa Motor - Papua Pegunungan',80000.00),(182,37,'Sewa Mobil','Simulasi Sewa Mobil - Papua Pegunungan',350000.00),(183,37,'Bus','Simulasi Bus - Papua Pegunungan',50000.00),(184,37,'Shuttle / Travel','Simulasi Shuttle / Travel - Papua Pegunungan',150000.00),(185,37,'Taksi','Simulasi Taksi - Papua Pegunungan',100000.00),(186,38,'Sewa Motor','Simulasi Sewa Motor - Papua Selatan',80000.00),(187,38,'Sewa Mobil','Simulasi Sewa Mobil - Papua Selatan',350000.00),(188,38,'Bus','Simulasi Bus - Papua Selatan',50000.00),(189,38,'Shuttle / Travel','Simulasi Shuttle / Travel - Papua Selatan',150000.00),(190,38,'Taksi','Simulasi Taksi - Papua Selatan',100000.00);
/*!40000 ALTER TABLE `transports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `travelers`
--

DROP TABLE IF EXISTS `travelers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `travelers` (
  `user_id` int(11) NOT NULL,
  `preference` varchar(255) DEFAULT NULL,
  `budget` decimal(15,2) NOT NULL DEFAULT 0.00,
  `account_type` varchar(50) NOT NULL DEFAULT 'regular',
  PRIMARY KEY (`user_id`),
  CONSTRAINT `fk_traveler_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_traveler_budget` CHECK (`budget` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `travelers`
--

LOCK TABLES `travelers` WRITE;
/*!40000 ALTER TABLE `travelers` DISABLE KEYS */;
INSERT INTO `travelers` VALUES (11,NULL,0.00,'regular'),(12,NULL,0.00,'regular'),(13,NULL,0.00,'regular'),(15,NULL,0.00,'regular'),(16,NULL,0.00,'regular');
/*!40000 ALTER TABLE `travelers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (11,'Demo User 11','demo11@example.com','$2y$10$osa1Z52Gf5WlddwzWh./Lup9906ljZ9XNDz1Xum3zZFYGWhrM2UjS'),(12,'Demo User 12','demo12@example.com','$2y$10$osa1Z52Gf5WlddwzWh./Lup9906ljZ9XNDz1Xum3zZFYGWhrM2UjS'),(13,'Demo Traveler','traveler.demo@example.com','$2y$10$osa1Z52Gf5WlddwzWh./Lup9906ljZ9XNDz1Xum3zZFYGWhrM2UjS'),(14,'Demo Administrator','admin.demo@example.com','$2y$10$SukAHy.3wOpfYz80Sr6KmeK4TRpUJVfMnKEolUhctFtQ8u1OcoE0y'),(15,'Demo User 15','demo15@example.com','$2y$10$osa1Z52Gf5WlddwzWh./Lup9906ljZ9XNDz1Xum3zZFYGWhrM2UjS'),(16,'Demo User 16','demo16@example.com','$2y$10$osa1Z52Gf5WlddwzWh./Lup9906ljZ9XNDz1Xum3zZFYGWhrM2UjS');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'tripinaja_submission'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-30  8:39:18
