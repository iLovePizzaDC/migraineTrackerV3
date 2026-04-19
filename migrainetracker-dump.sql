/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19-11.6.2-MariaDB, for osx10.20 (arm64)
--
-- Host: localhost    Database: migrainetracker
-- ------------------------------------------------------
-- Server version	11.6.2-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;

--
-- Table structure for table `google_tokens`
--

DROP TABLE IF EXISTS `google_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `google_tokens` (
  `user_id` int(11) NOT NULL,
  `access_token` text DEFAULT NULL,
  `refresh_token` text DEFAULT NULL,
  `expires_at` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `google_tokens`
--

LOCK TABLES `google_tokens` WRITE;
/*!40000 ALTER TABLE `google_tokens` DISABLE KEYS */;
INSERT INTO `google_tokens` VALUES
(6,'ya29.a0Aa7MYir0BQ63eB4BzKQv44RB0QXArHHicW1zAbnzGtOXW-tC4iSp2cB069zgWrkS5WX4i-LA3ti1dPedrv3VBdvpjxOsn4vtM3GjY3R-_T8j5kNAafqGKr5chJdxkKv_aKDYoWfkIAAVoE9SKIEUBoHzFPE_5ADkCLCxeMYxXZYFISjxGoiWa3QHA5e5Pf8wrUZKyp8aCgYKAa0SARYSFQHGX2MiwoLhkymN7qfjfbS0BcGJPQ0206','1//03rI4wqRw6ZGqCgYIARAAGAMSNwF-L9IrfBQhCL4NBvDc2DyzLIG87VGvqQc2SZa2tmBSkfiSFh-cpX__3t5VWluK3QGRogQL90g',1774889715732),
(11,'ya29.a0Aa7MYioSVmAcJ_QaSYqRdKrpc7zN5_vqie2vkACZZIHHBF40_sEIAhwkChpnrnf7HtdngMRQI1GycPnXGRE3b1CAjGleKii8kuSuV_bwo8umXwIdd7alQ1rQO_-Gtumel-G79n5fngoR1aLcQWGlhkAaepAz5YvX2LGKDiHElUSV-KZ8G5R0-1IB2wfYo-ir2cs_IbkaCgYKAY4SARMSFQHGX2MiQf4_LM4tJ8141ctCFDkgnQ0206','1//03g5lRHYXJUawCgYIARAAGAMSNwF-L9IrMyb7oFmcpnrbZQYE47zoXNLD07VMXs4sKHzcPDPlhPtHi157iaplYJJbonI2kXZIR9g',1774548727307),
(13,'ya29.a0Aa7MYirtsqVP6gZ5h6-5QBhEeVPcOH3ATzwqarCy74iJkRryCswMpJXAgv3FI8yfNyeda89bI9Ep8BeQaSJ98771D-3UnXRGaVJ2gD20L34wigaaclQasC3HcswYTO9Fhex_lI7TMdrOkr8-6cBLnGEbP1Y1kSmyJZ4CSOThFOO0rXdpmr_wsBdfpZ9SESbOTMqpW7KzaCgYKASMSARMSFQHGX2Mi_3fuOaVyecuIpLvpuzmEug0207','1//03lctADY6A1_FCgYIARAAGAMSNwF-L9IrHX3Y3a-3jY4HY8UqRFu8QUBbxn93tgatbT1rEua28rCagUIGKJlxRXbKIWAE87xub4Q',1774795477612);
/*!40000 ALTER TABLE `google_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medicines`
--

DROP TABLE IF EXISTS `medicines`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `medicines` (
  `medicine_id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `abbreviation` varchar(50) NOT NULL,
  `type` varchar(100) NOT NULL,
  PRIMARY KEY (`medicine_id`),
  UNIQUE KEY `unique_abbreviation_index` (`abbreviation`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medicines`
--

LOCK TABLES `medicines` WRITE;
/*!40000 ALTER TABLE `medicines` DISABLE KEYS */;
INSERT INTO `medicines` VALUES
(2,'Sumatriptan','st','migraine-painkiller'),
(3,'AscopTop (nasal)','at','migraine-painkiller'),
(4,'Zolmitriptan (Schmelztablette)','zt-smt','migraine-painkiller'),
(22,'Vomex (Dragee)','vmx-drg','others'),
(23,'Melperon (Filmtablette)','mel-fta','others'),
(24,'Prednisolon (Filmtablette)','pred-fta','others'),
(25,'Metamizol (Tropfen)','mmz-trpf','painkiller'),
(26,'Eletriptan (Filmtablette)','et-fta','migraine-painkiller'),
(27,'Test','test','painkiller');
/*!40000 ALTER TABLE `medicines` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `orders` (
  `order_id` int(11) NOT NULL AUTO_INCREMENT,
  `order_date` date NOT NULL,
  `plan_id` int(11) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `subscription_id` varchar(100) NOT NULL,
  PRIMARY KEY (`order_id`),
  KEY `order_date` (`order_date`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sessions`
--

DROP TABLE IF EXISTS `sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sessions` (
  `session_id` varchar(255) NOT NULL,
  `user_id` int(11) NOT NULL,
  `expires_at` bigint(20) NOT NULL,
  PRIMARY KEY (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sessions`
--

LOCK TABLES `sessions` WRITE;
/*!40000 ALTER TABLE `sessions` DISABLE KEYS */;
INSERT INTO `sessions` VALUES
('06ec9aa8-dfd1-4662-8cd6-b4668c757759',6,1777059671816),
('097fbc41-6cf2-497f-821b-219ac98358d5',6,1777055415045),
('0a652042-8b9a-4cc4-9200-b4d864473b3e',6,1777055353393),
('24860411-6092-481b-9c6b-e388ec983e56',11,1777137128309),
('2874690a-d797-47ef-9cc9-a6f7f6e18592',6,1777133444963),
('41fba1fc-6151-4cc0-9d4f-a5f91dc5c149',6,1777130955934),
('44b595e4-5f98-40aa-bea7-f9fdfdaf2d43',6,1777054632532),
('4d6b64b7-b52f-490d-8b81-36dee56f2d70',6,1777470993912),
('5353d154-08a8-4fe5-956f-d232f10e5511',6,1777070990909),
('612ac315-8f0f-4f83-9067-b97a272f1b23',6,1777058780046),
('7adf26c5-29cb-445d-8125-04a21c06e675',11,1777137097613),
('82424d3a-d7bd-4066-83e8-03806437c127',6,1777054935008),
('9c09d8c9-0479-448d-9a9b-7af9e7e24e2e',6,1777058780046),
('9fb81017-68f9-4c7a-8d07-15ef94dd42c1',6,1777387220918),
('cf1be881-1499-4fc8-8976-372c3a8cbc7e',6,1777054597417),
('f170b79a-7086-4cae-962a-d2f21019ba3a',11,1777137128309);
/*!40000 ALTER TABLE `sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_medicines`
--

DROP TABLE IF EXISTS `user_medicines`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `user_medicines` (
  `user_id` int(11) NOT NULL,
  `medicine_id` int(11) NOT NULL,
  PRIMARY KEY (`user_id`,`medicine_id`),
  KEY `user_id` (`user_id`),
  KEY `medicine_id` (`medicine_id`),
  CONSTRAINT `user_medicines_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `user_medicines_ibfk_2` FOREIGN KEY (`medicine_id`) REFERENCES `medicines` (`medicine_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_medicines`
--

LOCK TABLES `user_medicines` WRITE;
/*!40000 ALTER TABLE `user_medicines` DISABLE KEYS */;
INSERT INTO `user_medicines` VALUES
(6,2),
(6,3),
(6,4),
(6,22),
(6,23),
(6,24),
(6,25),
(6,26);
/*!40000 ALTER TABLE `user_medicines` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_created_date` date NOT NULL,
  `last_login_date` date NOT NULL,
  `email` varchar(255) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `google_user_id` varchar(100) NOT NULL,
  `is_premium_active` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `google_user_id` (`google_user_id`),
  KEY `last_login_date` (`last_login_date`),
  KEY `google_user_id_2` (`google_user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES
(6,'2024-07-26','2026-03-26','undefined','Alina','Himmelreich','112027926127133062794',1),
(13,'2026-03-26','2026-03-26','n.betz1102@gmail.com','Nico','Betz','117152581077546914640',0);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

-- Dump completed on 2026-04-19 13:39:45
