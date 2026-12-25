# Database Dump - dementia_care

```sql
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: dementia_care
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `activity`
--

DROP TABLE IF EXISTS `activity`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `activity` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `activity_type` enum('MUSIC','ART','MEMORY_GAME','READING','GARDENING','EXERCISE','GROUP','OTHER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `room_id` int DEFAULT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `max_participants` smallint unsigned NOT NULL DEFAULT '10',
  `created_by` int NOT NULL,
  `caregiver_id` int DEFAULT NULL COMMENT 'Điều dưỡng phụ trách',
  `medical_note` text COLLATE utf8mb4_unicode_ci COMMENT 'Lưu ý của bác sĩ về khả năng tham gia',
  `status` enum('PLANNED','ONGOING','DONE','CANCELLED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PLANNED',
  PRIMARY KEY (`id`),
  KEY `ix_act_time` (`start_time`),
  KEY `fk_act_room` (`room_id`),
  KEY `fk_act_creator` (`created_by`),
  KEY `fk_act_caregiver` (`caregiver_id`),
  CONSTRAINT `fk_act_caregiver` FOREIGN KEY (`caregiver_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_act_creator` FOREIGN KEY (`created_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_act_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`),
  CONSTRAINT `ck_act_time` CHECK ((`end_time` > `start_time`))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `activity`
--

LOCK TABLES `activity` WRITE;
/*!40000 ALTER TABLE `activity` DISABLE KEYS */;
/*!40000 ALTER TABLE `activity` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `activity_participation`
--

DROP TABLE IF EXISTS `activity_participation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `activity_participation` (
  `id` int NOT NULL AUTO_INCREMENT,
  `activity_id` int NOT NULL,
  `patient_id` int NOT NULL,
  `attendance` enum('REGISTERED','ATTENDED','ABSENT') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'REGISTERED',
  `participation_level` enum('NONE','LOW','MEDIUM','HIGH') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reaction` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `recorded_by` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_participation` (`activity_id`,`patient_id`),
  KEY `fk_ap_patient` (`patient_id`),
  KEY `fk_ap_staff` (`recorded_by`),
  CONSTRAINT `fk_ap_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ap_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_ap_staff` FOREIGN KEY (`recorded_by`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `activity_participation`
--

LOCK TABLES `activity_participation` WRITE;
/*!40000 ALTER TABLE `activity_participation` DISABLE KEYS */;
/*!40000 ALTER TABLE `activity_participation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_logs` (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL,
  `actor_role` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `action` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `resource_type` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `resource_id` varchar(180) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `http_method` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ip_address` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_agent` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `details` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`log_id`),
  KEY `idx_audit_user_created` (`user_id`,`created_at`),
  KEY `idx_audit_action_created` (`action`,`created_at`),
  KEY `idx_audit_status_created` (`status`,`created_at`),
  KEY `idx_audit_ip_created` (`ip_address`,`created_at`),
  KEY `idx_audit_created` (`created_at`),
  CONSTRAINT `fk_audit_logs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
INSERT INTO `audit_logs` VALUES (1,1,'ADMIN','ACCESS_DENIED','HTTP_REQUEST','/manager/dashboard','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 14:44:25'),(2,1,'ADMIN','LOCK_ACCOUNT','USER','3','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','revoked_sessions=1','2026-12-25 14:46:18'),(3,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/doctor/care-history','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','DENIED',NULL,'2026-12-25 14:46:35'),(4,1,'ADMIN','UNLOCK_ACCOUNT','USER','3','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','Account unlocked','2026-12-25 14:46:58'),(5,1,'ADMIN','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 14:48:01'),(6,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/task-assign','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 15:03:46'),(7,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/staff','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 15:41:00'),(8,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/staff','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 16:09:47'),(9,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/task-assign','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 16:20:03'),(10,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/task-assign','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 16:21:10'),(11,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/task-assign','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 16:29:13'),(12,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/task-assign','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 16:52:03'),(13,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/manager/task-assign','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 17:01:21'),(14,4,'MANAGER','RELEASE_BED','BED_ASSIGNMENT','18','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:02:19'),(15,4,'MANAGER','ASSIGN_BED','BED','3','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:02:25'),(16,4,'MANAGER','ASSIGN_BED','BED','7','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:03:02'),(17,4,'MANAGER','ASSIGN_BED','BED','2','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:03:12'),(18,4,'MANAGER','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:05:30'),(19,9,'NURSE','RECORD_CARE_TASK_RESULT','CARE_TASK','63','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','result=DONE','2026-12-25 17:06:51'),(20,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/care/task-result','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 17:09:43'),(21,9,'NURSE','RECORD_CARE_TASK_RESULT','CARE_TASK','69','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','result=MISSED','2026-12-25 17:10:20'),(22,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/care/my-tasks','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 17:17:06'),(23,9,'NURSE','RECORD_CARE_TASK_RESULT','CARE_TASK','69','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','result=MISSED','2026-12-25 17:17:52'),(24,9,'NURSE','RECORD_CARE_TASK_RESULT','CARE_TASK','73','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','result=MISSED','2026-12-25 17:18:04'),(25,9,'NURSE','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:24:19'),(26,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/doctor/care-history','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 17:28:38'),(27,3,'DOCTOR','ACCESS_DENIED','HTTP_REQUEST','/care/admission-request','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 17:31:33'),(28,3,'DOCTOR','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:31:35'),(29,9,'NURSE','RECORD_CARE_TASK_RESULT','CARE_TASK','67','POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS','result=DONE','2026-12-25 17:32:42'),(30,9,'NURSE','ACCESS_DENIED','HTTP_REQUEST','/doctor/care-history','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 17:32:55'),(31,9,'NURSE','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:32:57'),(32,3,'DOCTOR','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:41:35'),(33,4,'MANAGER','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:42:05'),(34,3,'DOCTOR','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:44:57'),(35,9,'NURSE','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:47:18'),(36,3,'DOCTOR','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 17:48:51'),(37,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/care/my-tasks','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','DENIED',NULL,'2026-12-25 18:09:04'),(38,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/doctor/care-history','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','DENIED',NULL,'2026-12-25 18:09:46'),(39,3,'DOCTOR','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 18:10:12'),(40,4,'MANAGER','LOGOUT','SESSION',NULL,'POST','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 18:10:53'),(41,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/care/my-tasks','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','DENIED',NULL,'2026-12-25 18:15:37'),(42,NULL,NULL,'ACCESS_DENIED','HTTP_REQUEST','/care/my-tasks','GET','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','DENIED',NULL,'2026-12-25 18:20:57');
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bed`
--

DROP TABLE IF EXISTS `bed`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bed` (
  `id` int NOT NULL AUTO_INCREMENT,
  `room_id` int NOT NULL,
  `bed_number` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('AVAILABLE','OCCUPIED','MAINTENANCE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'AVAILABLE',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_bed` (`room_id`,`bed_number`),
  CONSTRAINT `fk_bed_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bed`
--

LOCK TABLES `bed` WRITE;
/*!40000 ALTER TABLE `bed` DISABLE KEYS */;
INSERT INTO `bed` VALUES (1,2,'g11','OCCUPIED'),(2,2,'g15','OCCUPIED'),(3,3,'1212121212','OCCUPIED'),(4,3,'llllllllll','OCCUPIED'),(5,3,'1111','OCCUPIED'),(6,4,'G1','OCCUPIED'),(7,4,'G2','OCCUPIED'),(8,5,'G1','MAINTENANCE');
/*!40000 ALTER TABLE `bed` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bed_reservation`
--

DROP TABLE IF EXISTS `bed_reservation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bed_reservation` (
  `family_request_id` int NOT NULL,
  `bed_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`family_request_id`),
  UNIQUE KEY `bed_id` (`bed_id`),
  CONSTRAINT `fk_bed_reservation_bed` FOREIGN KEY (`bed_id`) REFERENCES `bed` (`id`),
  CONSTRAINT `fk_bed_reservation_request` FOREIGN KEY (`family_request_id`) REFERENCES `family_request` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bed_reservation`
--

LOCK TABLES `bed_reservation` WRITE;
/*!40000 ALTER TABLE `bed_reservation` DISABLE KEYS */;
INSERT INTO `bed_reservation` VALUES (9,5,'2026-12-18 23:08:10');
/*!40000 ALTER TABLE `bed_reservation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `care_plan`
--

DROP TABLE IF EXISTS `care_plan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `care_plan` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int NOT NULL,
  `doctor_id` int NOT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `goals` text COLLATE utf8mb4_unicode_ci,
  `special_notes` text COLLATE utf8mb4_unicode_ci,
  `version` int NOT NULL DEFAULT '1',
  `status` enum('DRAFT','ACTIVE','SUPERSEDED','COMPLETED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT',
  `start_date` date NOT NULL,
  `end_date` date DEFAULT NULL,
  `last_reviewed_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_cp_version` (`patient_id`,`version`),
  KEY `fk_cp_doctor` (`doctor_id`),
  CONSTRAINT `fk_cp_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_cp_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `care_plan`
--

LOCK TABLES `care_plan` WRITE;
/*!40000 ALTER TABLE `care_plan` DISABLE KEYS */;
/*!40000 ALTER TABLE `care_plan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `care_plan_item`
--

DROP TABLE IF EXISTS `care_plan_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `care_plan_item` (
  `id` int NOT NULL AUTO_INCREMENT,
  `care_plan_id` int NOT NULL,
  `task_type` enum('HYGIENE','MEAL','REST','MOBILITY','COGNITIVE','MEDICATION','INJECTION','BLOOD_SAMPLE','MONITORING','OTHER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `scheduled_time` time NOT NULL,
  `repeat_days` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'MON,TUE,WED,THU,FRI,SAT,SUN',
  `required_role` enum('NURSE','CAREGIVER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date DEFAULT NULL,
  `medication_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Chỉ dùng cho y lệnh thuốc/tiêm',
  `dosage` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `route` enum('ORAL','INJECTION','TOPICAL','OTHER') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `instructions` text COLLATE utf8mb4_unicode_ci,
  `status` enum('ACTIVE','COMPLETED','CANCELLED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`),
  KEY `ix_cpi_plan` (`care_plan_id`,`status`),
  CONSTRAINT `fk_cpi_plan` FOREIGN KEY (`care_plan_id`) REFERENCES `care_plan` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `care_plan_item`
--

LOCK TABLES `care_plan_item` WRITE;
/*!40000 ALTER TABLE `care_plan_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `care_plan_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `care_task`
--

DROP TABLE IF EXISTS `care_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `care_task` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int NOT NULL,
  `care_plan_item_id` int DEFAULT NULL COMMENT 'NULL nếu là nhiệm vụ phát sinh ngoài kế hoạch',
  `task_type` enum('HYGIENE','MEAL','REST','MOBILITY','COGNITIVE','MEDICATION','INJECTION','BLOOD_SAMPLE','MONITORING','OTHER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `scheduled_at` datetime NOT NULL,
  `assigned_staff_id` int NOT NULL,
  `assigned_by` int DEFAULT NULL COMMENT 'Manager phân công',
  `status` enum('PENDING','IN_PROGRESS','DONE','MISSED','REFUSED','CANCELLED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `performed_by` int DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `patient_condition` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Tình trạng bệnh nhân khi thực hiện',
  `result_note` text COLLATE utf8mb4_unicode_ci,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `template_id` int DEFAULT NULL,
  `is_danger` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_ct_template_patient_time` (`template_id`,`patient_id`,`scheduled_at`),
  KEY `ix_ct_staff` (`assigned_staff_id`,`scheduled_at`),
  KEY `ix_ct_patient` (`patient_id`,`scheduled_at`),
  KEY `fk_ct_item` (`care_plan_item_id`),
  KEY `fk_ct_assigner` (`assigned_by`),
  KEY `fk_ct_performer` (`performed_by`),
  CONSTRAINT `fk_ct_assignee` FOREIGN KEY (`assigned_staff_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ct_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ct_item` FOREIGN KEY (`care_plan_item_id`) REFERENCES `care_plan_item` (`id`),
  CONSTRAINT `fk_ct_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_ct_performer` FOREIGN KEY (`performed_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ct_template` FOREIGN KEY (`template_id`) REFERENCES `care_task_template` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=144 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `care_task`
--

LOCK TABLES `care_task` WRITE;
/*!40000 ALTER TABLE `care_task` DISABLE KEYS */;
INSERT INTO `care_task` VALUES (1,4,NULL,'OTHER','kiểm tra huyết áp bênh nhân','2026-12-15 16:00:00',4,2,'DONE',4,'2026-12-14 16:09:33','Bệnh nhân huyết áp ổn định','có tình trạng sốt','2026-12-14 22:07:03',NULL,0),(2,6,NULL,'MEDICATION','Phát thuốc huyết áp buổi sáng','2026-12-14 07:30:00',3,2,'DONE',3,'2026-12-14 07:40:00','Tỉnh táo, hợp tác','Đã uống đủ thuốc','2026-12-14 23:14:49',NULL,0),(3,6,NULL,'MONITORING','Đo huyết áp và mạch','2026-12-14 09:00:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-14 23:14:49',NULL,0),(4,7,NULL,'INJECTION','Tiêm theo y lệnh','2026-12-14 10:30:00',4,2,'DONE',4,'2026-12-15 06:11:43','Bệnh nhân huyết áp ổn định',NULL,'2026-12-14 23:14:49',NULL,0),(5,7,NULL,'MEDICATION','Phát thuốc buổi trưa','2026-12-14 11:30:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-14 23:14:49',NULL,0),(6,6,NULL,'BLOOD_SAMPLE','Lấy máu xét nghiệm đường huyết','2026-12-13 08:00:00',3,2,'DONE',3,'2026-12-13 08:20:00','Bình thường','Đã lấy mẫu gửi phòng xét nghiệm','2026-12-14 23:14:49',NULL,0),(7,6,NULL,'HYGIENE','Hỗ trợ vệ sinh cá nhân','2026-12-14 08:00:00',4,2,'DONE',4,'2026-12-14 08:25:00','Hợp tác',NULL,'2026-12-14 23:14:49',NULL,0),(8,7,NULL,'COGNITIVE','Hoạt động ghép hình','2026-12-14 10:00:00',4,2,'MISSED',4,'2026-12-14 10:30:00','Mệt','Bệnh nhân ngủ, không tham gia được','2026-12-14 23:14:49',NULL,0),(9,7,NULL,'MEAL','Hỗ trợ ăn trưa','2026-12-14 12:00:00',4,2,'DONE',4,'2026-12-15 06:11:52','hoàn thành',NULL,'2026-12-14 23:14:49',NULL,0),(10,6,NULL,'MOBILITY','Đi bộ nhẹ trong vườn','2026-12-14 15:00:00',4,2,'DONE',4,'2026-12-15 06:12:00','hoàn thành',NULL,'2026-12-14 23:14:49',NULL,0),(11,7,NULL,'OTHER','cho ăn cháo','2026-12-15 01:00:00',3,2,'DONE',3,'2026-12-15 05:04:27','Bệnh nhân huyết áp ổn định','không có','2026-12-15 11:12:59',NULL,0),(12,4,NULL,'OTHER','Đưa đi dạo quanh công viên','2026-12-17 01:04:00',4,2,'DONE',4,'2026-12-15 06:12:12','hoàn thành',NULL,'2026-12-15 11:49:38',NULL,0),(13,4,NULL,'OTHER','đưa đi dạo','2026-12-15 17:00:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-15 11:51:13',NULL,0),(14,5,NULL,'OTHER','đưa đi dạo','2026-12-15 01:00:00',4,2,'DONE',4,'2026-12-15 05:16:31','Bệnh nhân huyết áp ổn định','không có','2026-12-15 11:55:22',NULL,0),(15,7,NULL,'OTHER','đưa đi wc','2026-12-16 16:03:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-15 11:55:57',NULL,0),(16,7,NULL,'OTHER','đưa đi wc','2026-12-22 17:00:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-15 11:56:18',NULL,0),(17,2,NULL,'OTHER','đi ăn cháo','2027-01-09 01:00:00',4,2,'DONE',4,'2026-12-15 06:12:18','hoàn thành',NULL,'2026-12-15 11:56:39',NULL,0),(18,7,NULL,'OTHER','uống thuốc','2026-12-15 13:01:00',4,2,'DONE',4,'2026-12-15 06:26:06','đã cho bệnh nhân uống thuốc đầy đủ','bệnh nhân muốn xin thêm thuốc đau chân','2026-12-15 13:24:36',NULL,0),(19,4,NULL,'OTHER','cho bệnh nhân đi dạo quanh khuôn viên vườn','2026-12-15 01:00:00',3,2,'DONE',3,'2026-12-15 06:39:50','ổn định','không','2026-12-15 13:39:00',NULL,0),(20,1,NULL,'OTHER','cho uống thuốc','2026-12-25 09:00:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 00:23:46',NULL,0),(21,5,NULL,'OTHER','đi dạo quanh vườn','2026-12-25 09:00:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 00:24:13',NULL,0),(22,1,NULL,'OTHER','UỐNG THUỐC','2026-12-25 10:00:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 00:30:11',NULL,0),(23,1,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(24,2,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(25,3,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(26,4,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(27,5,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(28,8,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(29,9,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(30,6,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(31,7,NULL,'MONITORING','Đo huyết áp','2026-12-25 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:52:54',1,0),(46,1,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(47,2,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(48,3,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(49,4,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(50,5,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(51,8,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(52,9,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(53,6,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(54,7,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-25 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-25 23:57:52',2,0),(62,1,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(63,1,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'DONE',11,'2026-12-26 00:06:50',NULL,NULL,'2026-12-26 00:01:34',1,0),(64,2,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(65,2,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',1,0),(66,3,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(67,3,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'DONE',11,'2026-12-26 00:32:42','Huyết áp bất thường, bênh nhân sốt',NULL,'2026-12-26 00:01:34',1,0),(68,4,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(69,4,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'MISSED',11,'2026-12-26 00:17:52',NULL,'quên','2026-12-26 00:01:34',1,0),(70,5,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(71,5,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',8,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',1,0),(72,8,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(73,8,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'MISSED',11,'2026-12-26 00:18:04',NULL,'quên','2026-12-26 00:01:34',1,0),(74,9,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(75,9,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'DONE',11,'2026-12-26 01:21:30','ổn định','tốt','2026-12-26 00:01:34',1,0),(76,6,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(77,6,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',1,0),(78,7,NULL,'MOBILITY','đưa đi 1 vòng sân','2026-12-26 04:02:00',10,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',2,0),(79,7,NULL,'MONITORING','Đo huyết áp','2026-12-26 08:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:01:34',1,0),(94,1,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',11,2,'DONE',11,'2026-12-26 01:11:28','sốt cao','bệnh nhân sốt 40 độ','2026-12-26 00:03:59',3,1),(95,2,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0),(96,3,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',3,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0),(97,4,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',11,2,'DONE',11,'2026-12-26 01:13:12','sốt cao','s','2026-12-26 00:03:59',3,1),(98,5,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',8,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0),(99,8,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0),(100,9,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0),(101,6,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',11,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0),(102,7,NULL,'MONITORING','đo huyết áp','2026-12-26 11:00:00',8,2,'PENDING',NULL,NULL,NULL,NULL,'2026-12-26 00:03:59',3,0);
/*!40000 ALTER TABLE `care_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `care_task_template`
--

DROP TABLE IF EXISTS `care_task_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `care_task_template` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int DEFAULT NULL,
  `task_type` varchar(13) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'OTHER',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `time_of_day` time NOT NULL,
  `days_of_week` varchar(13) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1,2,3,4,5,6,7',
  `start_date` date NOT NULL,
  `end_date` date DEFAULT NULL,
  `assigned_staff_id` int NOT NULL,
  `created_by` int DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_ctt_patient` (`patient_id`),
  KEY `fk_ctt_assignee` (`assigned_staff_id`),
  KEY `fk_ctt_creator` (`created_by`),
  CONSTRAINT `fk_ctt_assignee` FOREIGN KEY (`assigned_staff_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ctt_creator` FOREIGN KEY (`created_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ctt_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `care_task_template`
--

LOCK TABLES `care_task_template` WRITE;
/*!40000 ALTER TABLE `care_task_template` DISABLE KEYS */;
INSERT INTO `care_task_template` VALUES (1,NULL,'MONITORING','Đo huyết áp','08:00:00','1,2,3,4,5,6,7','2026-12-25',NULL,11,2,1,'2026-12-25 23:52:54'),(2,NULL,'MOBILITY','đưa đi 1 vòng sân','04:02:00','1,2,3,4,5,6,7','2026-12-25',NULL,10,2,1,'2026-12-25 23:57:52'),(3,NULL,'MONITORING','đo huyết áp','11:00:00','1,2,3,4,5,6,7','2026-12-26',NULL,11,2,1,'2026-12-26 00:03:59');
/*!40000 ALTER TABLE `care_task_template` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `equipment`
--

DROP TABLE IF EXISTS `equipment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `equipment` (
  `id` int NOT NULL AUTO_INCREMENT,
  `equipment_code` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `room_id` int DEFAULT NULL,
  `status` enum('AVAILABLE','IN_USE','BROKEN','MAINTENANCE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'AVAILABLE',
  `purchase_date` date DEFAULT NULL,
  `last_maintenance_date` date DEFAULT NULL,
  `next_maintenance_date` date DEFAULT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `equipment_code` (`equipment_code`),
  KEY `fk_eq_room` (`room_id`),
  CONSTRAINT `fk_eq_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `equipment`
--

LOCK TABLES `equipment` WRITE;
/*!40000 ALTER TABLE `equipment` DISABLE KEYS */;
INSERT INTO `equipment` VALUES (1,'EQ-SPO2-01','Máy đo SpO2 kẹp ngón',NULL,'AVAILABLE','2025-05-01','2026-10-01','2027-04-01','Dự phòng cho hoạt động nhóm'),(2,'EQ-FALL-01','Cảm biến chống té ngã giường',4,'MAINTENANCE','2024-11-10','2026-06-10','2026-12-20','Đang hiệu chuẩn pin');
/*!40000 ALTER TABLE `equipment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `family_request`
--

DROP TABLE IF EXISTS `family_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `family_request` (
  `id` int NOT NULL AUTO_INCREMENT,
  `request_type` enum('ADMISSION','CARE_REQUEST','QUESTION','BEHAVIOR_CHANGE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `family_user_id` int NOT NULL,
  `patient_id` int DEFAULT NULL COMMENT 'NULL với ADMISSION cho tới khi được chấp nhận và tạo hồ sơ',
  `patient_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `patient_dob` date DEFAULT NULL,
  `patient_gender` enum('M','F','O') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `desired_admit_date` date DEFAULT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('SUBMITTED','RECEIVED','ASSESSING','ACCEPTED','REJECTED','IN_PROGRESS','RESOLVED','CLOSED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SUBMITTED',
  `received_by` int DEFAULT NULL COMMENT 'Manager tiếp nhận',
  `doctor_id` int DEFAULT NULL COMMENT 'Bác sĩ đánh giá / tư vấn',
  `assigned_staff_id` int DEFAULT NULL COMMENT 'Nhân viên xử lý',
  `capacity_note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Kết quả kiểm tra sức chứa (giường + nhân sự)',
  `assessment_note` text COLLATE utf8mb4_unicode_ci,
  `assessed_at` datetime DEFAULT NULL,
  `response` text COLLATE utf8mb4_unicode_ci COMMENT 'Quyết định / phản hồi gửi Family',
  `responded_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `ix_fr_status` (`status`,`request_type`),
  KEY `fk_fr_family` (`family_user_id`),
  KEY `fk_fr_patient` (`patient_id`),
  KEY `fk_fr_manager` (`received_by`),
  KEY `fk_fr_doctor` (`doctor_id`),
  KEY `fk_fr_staff` (`assigned_staff_id`),
  CONSTRAINT `fk_fr_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_fr_family` FOREIGN KEY (`family_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_fr_manager` FOREIGN KEY (`received_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_fr_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_fr_staff` FOREIGN KEY (`assigned_staff_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `ck_fr_admission` CHECK (((`request_type` <> _utf8mb4'ADMISSION') or ((`patient_name` is not null) and (`patient_dob` is not null))))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `family_request`
--

LOCK TABLES `family_request` WRITE;
/*!40000 ALTER TABLE `family_request` DISABLE KEYS */;
INSERT INTO `family_request` VALUES (1,'ADMISSION',2,NULL,'Đỗ Thành Sơn','2022-02-08','M','2026-12-24','nguuu','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2026-12-30\nnguuu','SUBMITTED',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'2026-12-12 19:59:55','2026-12-12 19:59:55'),(2,'ADMISSION',2,NULL,'Đỗ Thành Sơn','2026-12-14','M','2026-12-15','bị ốm','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2027-01-09\nbị ốm','SUBMITTED',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'2026-12-14 12:41:16','2026-12-14 12:41:16'),(3,'ADMISSION',2,1,'hahahah','2026-12-08','M','2026-12-15','rể','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2026-12-22 | Giường mong muốn: #1 - Tầng 2 - h2 - Giường g11 | CCCD: 001203038217 | Địa chỉ: hhdhdfdfdf\nêrerererere','ACCEPTED',2,1,4,'Giường trống: 2, Suất chăm sóc còn: 5',NULL,NULL,'Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','2026-12-14 16:06:57','2026-12-14 15:47:16','2026-12-14 16:06:57'),(4,'ADMISSION',2,NULL,'Đỗ Thành Sơn','2026-12-01','M','2026-12-15','qew','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2026-12-30 | Giường mong muốn: #2 - Tầng 2 - h2 - Giường g15 | CCCD: 001203038217 | Địa chỉ: hhdhdfdfdf\nqưqwqw','SUBMITTED',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'2026-12-14 17:15:32','2026-12-14 17:15:32'),(5,'ADMISSION',2,2,'Đỗ Thành Sơn','2026-12-09','M','2026-12-23','qưq','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2027-01-04 | Giường mong muốn: #2 - Tầng 2 - h2 - Giường g15 | CCCD: 001203038217 | Địa chỉ: hhdhdfdfdf\nqưqw','ACCEPTED',2,1,4,'Giường trống: 1, Suất chăm sóc còn: 4',NULL,NULL,'Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','2026-12-14 17:20:37','2026-12-14 17:20:06','2026-12-14 17:20:37'),(6,'ADMISSION',2,3,'Hoàng Văn Nam','2026-12-08','F','2026-12-17','11111111111111111111111111111','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2027-01-09 | CCCD: 001203038217 | Địa chỉ: aaaaaa\n11111111111111111111111111111','ACCEPTED',2,1,4,'Giường trống: 1, Suất chăm sóc còn: 3',NULL,NULL,'Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','2026-12-14 17:23:46','2026-12-14 17:22:42','2026-12-14 17:23:46'),(7,'ADMISSION',2,4,'Hoàng Nam Khánh','2026-12-13','M','2027-01-07','ưerwwwwwwwwwwwwwwwwwwwwwwwwww','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2027-01-09 | CCCD: 001203038217 | Địa chỉ: ưeeeeeeeeeee\nưeeeeeeeeeeeeeeeeeeeeeeeeeeee','ACCEPTED',2,1,4,'Giường trống: 1, Suất chăm sóc còn: 2',NULL,NULL,'Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','2026-12-14 17:36:43','2026-12-14 17:35:35','2026-12-14 17:36:43'),(8,'ADMISSION',2,5,'Vũ Phương','2026-12-01','M','2026-12-15','ốm','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2026-12-24 | CCCD: 001203038217 | Địa chỉ: ưeeeeeeeeeee\nốm','ACCEPTED',2,1,4,'Giường trống: 1, Suất chăm sóc còn: 1',NULL,NULL,'Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','2026-12-14 21:32:33','2026-12-14 21:31:03','2026-12-14 21:32:33'),(9,'ADMISSION',2,NULL,'DO THANH SON','1999-06-05','M','2026-12-25','Đăng ký tiếp nhận DO THANH SON','Hình thức lưu trú: Lâu dài | Dự kiến rời viện: 2027-01-12 | Nhu cầu phòng: Phòng tiêu chuẩn (nhiều giường) | CCCD: 001203038217 | Địa chỉ: LAI YEN\nTiền sử bệnh: Tăng huyết áp, Đái tháo đường, Bệnh tim mạch, Bệnh thần kinh / sa sút trí tuệ\r\nThuốc đang dùng: KHONG CO\r\nChỉ số thể lực: HA 120/80 | Mạch 120 | Cao 177 cm | Nặng 50 kg | Thể lực: Loại 5\r\nThần kinh - tâm thần: KH\r\nPhân loại sức khỏe: Loại 3\r\nKết luận khám: KH','SUBMITTED',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'2026-12-18 23:08:10','2026-12-18 23:08:10');
/*!40000 ALTER TABLE `family_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `health_exam_form`
--

DROP TABLE IF EXISTS `health_exam_form`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `health_exam_form` (
  `id` int NOT NULL AUTO_INCREMENT,
  `request_id` int NOT NULL,
  `original_file_name` varchar(255) DEFAULT NULL,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ho_ten` varchar(100) DEFAULT NULL,
  `ngay_sinh` varchar(20) DEFAULT NULL,
  `gioi_tinh` varchar(10) DEFAULT NULL,
  `cccd` varchar(20) DEFAULT NULL,
  `dia_chi` varchar(255) DEFAULT NULL,
  `ts_tang_huyet_ap` tinyint(1) NOT NULL DEFAULT '0',
  `ts_dai_thao_duong` tinyint(1) NOT NULL DEFAULT '0',
  `ts_tim_mach` tinyint(1) NOT NULL DEFAULT '0',
  `ts_than_kinh` tinyint(1) NOT NULL DEFAULT '0',
  `thuoc_dang_dung` text,
  `chieu_cao` varchar(10) DEFAULT NULL,
  `can_nang` varchar(10) DEFAULT NULL,
  `bmi` varchar(10) DEFAULT NULL,
  `mach` varchar(10) DEFAULT NULL,
  `huyet_ap` varchar(20) DEFAULT NULL,
  `phan_loai_the_luc` varchar(10) DEFAULT NULL,
  `tuan_hoan` varchar(500) DEFAULT NULL,
  `ho_hap` varchar(500) DEFAULT NULL,
  `tieu_hoa` varchar(500) DEFAULT NULL,
  `than_kinh` varchar(500) DEFAULT NULL,
  `co_xuong_khop` varchar(500) DEFAULT NULL,
  `duong_huyet` varchar(20) DEFAULT NULL,
  `cong_thuc_mau` varchar(500) DEFAULT NULL,
  `nuoc_tieu` varchar(500) DEFAULT NULL,
  `phan_loai_suc_khoe` varchar(10) DEFAULT NULL,
  `ket_luan` text,
  `bac_si_kham` varchar(100) DEFAULT NULL,
  `ngay_kham` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_exam_request` (`request_id`),
  CONSTRAINT `fk_exam_request` FOREIGN KEY (`request_id`) REFERENCES `family_request` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `health_exam_form`
--

LOCK TABLES `health_exam_form` WRITE;
/*!40000 ALTER TABLE `health_exam_form` DISABLE KEYS */;
INSERT INTO `health_exam_form` VALUES (1,7,'Mau03.docx','2026-12-14 17:35:35','đôx thành sơn','1111',NULL,'001203038217','lại yên',1,1,1,1,'không có','160','40','40','120','120','Loại 3','dsds','sdsdsds','sds','sdsd','sdsd','khong','không','không','Loại 2','tốt','ssssss','1/1/2025'),(2,8,'Mau03.docx','2026-12-14 21:31:03','đôx thành sơn','1111',NULL,'001203038217','lại yên',1,1,1,1,'không có','160','40','40','120','120','Loại 3','dsds','sdsdsds','sds','sdsd','sdsd','khong','không','không','Loại 2','tốt','ssssss','1/1/2025'),(3,9,'TEST.docx','2026-12-18 23:08:10','DO THANH SON','05/06/1950','Nam','001203038217','LAI YEN',0,1,1,1,'cho uống thuốc chuột','177','50','50','120','120/80','Loại 1','tốt','JH','KH','KH','KH','12','12','12','Loại 3','KH','HIY','01/01/2025');
/*!40000 ALTER TABLE `health_exam_form` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `health_record`
--

DROP TABLE IF EXISTS `health_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `health_record` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int NOT NULL,
  `record_type` enum('VITAL_SIGN','EXAM','DIAGNOSIS','LAB_RESULT') COLLATE utf8mb4_unicode_ci NOT NULL,
  `recorded_by` int NOT NULL,
  `recorded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `systolic_bp` smallint unsigned DEFAULT NULL,
  `diastolic_bp` smallint unsigned DEFAULT NULL,
  `heart_rate` smallint unsigned DEFAULT NULL,
  `temperature` decimal(4,1) DEFAULT NULL,
  `spo2` tinyint unsigned DEFAULT NULL,
  `weight_kg` decimal(5,1) DEFAULT NULL,
  `blood_glucose` decimal(5,1) DEFAULT NULL,
  `content` text COLLATE utf8mb4_unicode_ci,
  `diagnosis` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `icd_code` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_abnormal` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `ix_hr_patient` (`patient_id`,`record_type`,`recorded_at`),
  KEY `fk_hr_staff` (`recorded_by`),
  CONSTRAINT `fk_hr_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_hr_staff` FOREIGN KEY (`recorded_by`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `health_record`
--

LOCK TABLES `health_record` WRITE;
/*!40000 ALTER TABLE `health_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `health_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `incident`
--

DROP TABLE IF EXISTS `incident`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `incident` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int NOT NULL,
  `incident_type` enum('WANDERING','FALL','BEHAVIOR','HEALTH','INJURY','OTHER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') COLLATE utf8mb4_unicode_ci NOT NULL,
  `occurred_at` datetime NOT NULL,
  `location` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `reported_by` int NOT NULL,
  `handled_by` int DEFAULT NULL COMMENT 'Manager điều phối',
  `medical_handler_id` int DEFAULT NULL COMMENT 'Doctor/Nurse xử lý y tế',
  `family_notified` tinyint(1) NOT NULL DEFAULT '0',
  `family_notified_at` datetime DEFAULT NULL,
  `status` enum('REPORTED','IN_PROGRESS','RESOLVED','CLOSED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'REPORTED',
  `resolution` text COLLATE utf8mb4_unicode_ci,
  `closed_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `ix_inc_status` (`status`,`severity`),
  KEY `fk_inc_patient` (`patient_id`),
  KEY `fk_inc_reporter` (`reported_by`),
  KEY `fk_inc_manager` (`handled_by`),
  KEY `fk_inc_medical` (`medical_handler_id`),
  CONSTRAINT `fk_inc_manager` FOREIGN KEY (`handled_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_inc_medical` FOREIGN KEY (`medical_handler_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_inc_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_inc_reporter` FOREIGN KEY (`reported_by`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `incident`
--

LOCK TABLES `incident` WRITE;
/*!40000 ALTER TABLE `incident` DISABLE KEYS */;
/*!40000 ALTER TABLE `incident` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `login_history`
--

DROP TABLE IF EXISTS `login_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login_history` (
  `login_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL,
  `attempted_email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ip_address` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_agent` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` enum('SUCCESS','FAILED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `failure_reason` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`login_id`),
  KEY `idx_login_history_user_created` (`user_id`,`created_at`),
  KEY `idx_login_history_email_created` (`attempted_email`(100),`created_at`),
  KEY `idx_login_history_status_created` (`status`,`created_at`),
  KEY `idx_login_history_ip_created` (`ip_address`,`created_at`),
  KEY `idx_login_history_created` (`created_at`),
  CONSTRAINT `fk_login_history_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_history`
--

LOCK TABLES `login_history` WRITE;
/*!40000 ALTER TABLE `login_history` DISABLE KEYS */;
INSERT INTO `login_history` VALUES (1,1,'admin@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 14:43:13'),(2,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','FAILED','AUTH_REJECTED','2026-12-25 14:45:30'),(3,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 14:45:37'),(4,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','FAILED','AUTH_REJECTED','2026-12-25 14:46:42'),(5,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 14:48:10'),(6,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 15:03:55'),(7,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 15:41:10'),(8,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 16:09:57'),(9,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 16:20:11'),(10,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 16:21:18'),(11,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 16:29:24'),(12,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 16:52:21'),(13,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:01:31'),(14,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:05:35'),(15,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:08:09'),(16,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:09:53'),(17,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:17:17'),(18,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:24:26'),(19,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:28:51'),(20,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:31:48'),(21,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:33:06'),(22,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:41:42'),(23,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:42:13'),(24,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:45:10'),(25,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 17:47:23'),(26,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 17:48:35'),(27,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 17:49:06'),(28,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 18:09:13'),(29,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 18:09:54'),(30,4,'binh.tran@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 18:10:20'),(31,3,'son@gmail.com','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36 OPR/142.0.0.0','SUCCESS',NULL,'2026-12-25 18:11:03'),(32,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 18:15:47'),(33,9,'ha.dang@dscc.vn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36','SUCCESS',NULL,'2026-12-25 18:21:12');
/*!40000 ALTER TABLE `login_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `news_posts`
--

DROP TABLE IF EXISTS `news_posts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `news_posts` (
  `post_id` int NOT NULL AUTO_INCREMENT,
  `author_user_id` int NOT NULL,
  `title` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `summary` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `image_storage_key` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `image_content_type` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `image_original_filename` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('PENDING','PUBLISHED','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `reviewer_user_id` int DEFAULT NULL,
  `review_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `reviewed_at` timestamp NULL DEFAULT NULL,
  `published_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`post_id`),
  KEY `idx_news_posts_status_published` (`status`,`published_at`),
  KEY `idx_news_posts_author_created` (`author_user_id`,`created_at`),
  KEY `fk_news_posts_reviewer` (`reviewer_user_id`),
  CONSTRAINT `fk_news_posts_author` FOREIGN KEY (`author_user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_news_posts_reviewer` FOREIGN KEY (`reviewer_user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `news_posts`
--

LOCK TABLES `news_posts` WRITE;
/*!40000 ALTER TABLE `news_posts` DISABLE KEYS */;
/*!40000 ALTER TABLE `news_posts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification`
--

DROP TABLE IF EXISTS `notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification` (
  `id` int NOT NULL AUTO_INCREMENT,
  `recipient_user_id` int NOT NULL,
  `notif_type` enum('INCIDENT_ALERT','TASK_ASSIGNED','REQUEST_UPDATE','CARE_PLAN_UPDATE','FAMILY_UPDATE','SYSTEM') COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text COLLATE utf8mb4_unicode_ci,
  `ref_type` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Ví dụ: incident, care_task, family_request',
  `ref_id` int DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `read_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_notif_user` (`recipient_user_id`,`is_read`,`created_at`),
  CONSTRAINT `fk_notif_user` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification`
--

LOCK TABLES `notification` WRITE;
/*!40000 ALTER TABLE `notification` DISABLE KEYS */;
INSERT INTO `notification` VALUES (1,3,'TASK_ASSIGNED','Phân công bệnh nhân mới: hahahah','Bệnh nhân hahahah (BN00001) vừa được tiếp nhận.','patient',1,0,'2026-12-14 16:06:57',NULL),(2,6,'TASK_ASSIGNED','Phân công chăm sóc bệnh nhân: hahahah','Bạn được phân công chăm sóc bệnh nhân hahahah (BN00001).','patient',1,0,'2026-12-14 16:06:57',NULL),(3,2,'REQUEST_UPDATE','Yêu cầu tiếp nhận đã được chấp nhận (BN00001)','Hồ sơ bệnh nhân hahahah đã được tạo với mã BN00001. Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','family_request',3,1,'2026-12-14 16:06:57','2026-12-14 17:11:21'),(4,3,'TASK_ASSIGNED','Phân công bệnh nhân mới: Đỗ Thành Sơn','Bệnh nhân Đỗ Thành Sơn (BN00002) vừa được tiếp nhận.','patient',2,0,'2026-12-14 17:20:37',NULL),(5,6,'TASK_ASSIGNED','Phân công chăm sóc bệnh nhân: Đỗ Thành Sơn','Bạn được phân công chăm sóc bệnh nhân Đỗ Thành Sơn (BN00002).','patient',2,0,'2026-12-14 17:20:37',NULL),(6,2,'REQUEST_UPDATE','Yêu cầu tiếp nhận đã được chấp nhận (BN00002)','Hồ sơ bệnh nhân Đỗ Thành Sơn đã được tạo với mã BN00002. Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','family_request',5,0,'2026-12-14 17:20:37',NULL),(7,3,'TASK_ASSIGNED','Phân công bệnh nhân mới: Hoàng Văn Nam','Bệnh nhân Hoàng Văn Nam (BN00003) vừa được tiếp nhận.','patient',3,0,'2026-12-14 17:23:46',NULL),(8,6,'TASK_ASSIGNED','Phân công chăm sóc bệnh nhân: Hoàng Văn Nam','Bạn được phân công chăm sóc bệnh nhân Hoàng Văn Nam (BN00003).','patient',3,0,'2026-12-14 17:23:46',NULL),(9,2,'REQUEST_UPDATE','Yêu cầu tiếp nhận đã được chấp nhận (BN00003)','Hồ sơ bệnh nhân Hoàng Văn Nam đã được tạo với mã BN00003. Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','family_request',6,0,'2026-12-14 17:23:46',NULL),(10,3,'TASK_ASSIGNED','Phân công bệnh nhân mới: Hoàng Nam Khánh','Bệnh nhân Hoàng Nam Khánh (BN00004) vừa được tiếp nhận.','patient',4,0,'2026-12-14 17:36:43',NULL),(11,6,'TASK_ASSIGNED','Phân công chăm sóc bệnh nhân: Hoàng Nam Khánh','Bạn được phân công chăm sóc bệnh nhân Hoàng Nam Khánh (BN00004).','patient',4,0,'2026-12-14 17:36:43',NULL),(12,2,'REQUEST_UPDATE','Yêu cầu tiếp nhận đã được chấp nhận (BN00004)','Hồ sơ bệnh nhân Hoàng Nam Khánh đã được tạo với mã BN00004. Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','family_request',7,0,'2026-12-14 17:36:43',NULL),(13,3,'TASK_ASSIGNED','Phân công bệnh nhân mới: Vũ Phương','Bệnh nhân Vũ Phương (BN00005) vừa được tiếp nhận.','patient',5,0,'2026-12-14 21:32:33',NULL),(14,6,'TASK_ASSIGNED','Phân công chăm sóc bệnh nhân: Vũ Phương','Bạn được phân công chăm sóc bệnh nhân Vũ Phương (BN00005).','patient',5,0,'2026-12-14 21:32:33',NULL),(15,2,'REQUEST_UPDATE','Yêu cầu tiếp nhận đã được chấp nhận (BN00005)','Hồ sơ bệnh nhân Vũ Phương đã được tạo với mã BN00005. Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.','family_request',8,0,'2026-12-14 21:32:33',NULL),(16,6,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò CAREGIVER.','room_staff',3,0,'2026-12-24 00:13:52',NULL),(17,5,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò NURSE.','room_staff',4,0,'2026-12-24 00:16:09',NULL),(18,3,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò DOCTOR.','room_staff',3,0,'2026-12-24 00:25:01',NULL),(19,3,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò DOCTOR.','room_staff',4,0,'2026-12-24 00:27:26',NULL),(20,10,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò CAREGIVER.','room_staff',3,0,'2026-12-25 00:22:16',NULL),(21,10,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò CAREGIVER.','room_staff',2,0,'2026-12-25 00:22:53',NULL),(22,9,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò NURSE.','room_staff',3,0,'2026-12-25 00:25:53',NULL),(23,14,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò DOCTOR.','room_staff',2,0,'2026-12-25 23:54:25',NULL),(24,8,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò NURSE.','room_staff',2,0,'2026-12-25 23:54:38',NULL),(25,9,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò NURSE.','room_staff',1,0,'2026-12-26 00:03:24',NULL),(26,10,'TASK_ASSIGNED','Cập nhật phân công phòng phụ trách','Bạn được phân công phụ trách 1 phòng chăm sóc với vai trò CAREGIVER.','room_staff',1,0,'2026-12-26 00:03:34',NULL);
/*!40000 ALTER TABLE `notification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient`
--

DROP TABLE IF EXISTS `patient`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patient` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `date_of_birth` date NOT NULL,
  `gender` enum('M','F','O') COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_card_no` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `admission_status` enum('ADMITTED','DISCHARGED','DECEASED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ADMITTED',
  `admitted_at` datetime DEFAULT NULL,
  `discharged_at` datetime DEFAULT NULL,
  `cognitive_level` enum('MILD','MODERATE','SEVERE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `mmse_score` tinyint unsigned DEFAULT NULL,
  `medical_history` text COLLATE utf8mb4_unicode_ci,
  `allergies` text COLLATE utf8mb4_unicode_ci,
  `mobility_level` enum('INDEPENDENT','ASSISTED','WHEELCHAIR','BEDRIDDEN') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'INDEPENDENT',
  `self_care_level` enum('INDEPENDENT','PARTIAL','FULL_ASSISTANCE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PARTIAL',
  `diet_habits` text COLLATE utf8mb4_unicode_ci,
  `hobbies` text COLLATE utf8mb4_unicode_ci,
  `wandering_risk` enum('LOW','MEDIUM','HIGH') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'LOW',
  `fall_risk` enum('LOW','MEDIUM','HIGH') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'LOW',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `doctor_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `doctor_note_at` datetime DEFAULT NULL,
  `doctor_note_by` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `patient_code` (`patient_code`),
  KEY `fk_patient_note_by` (`doctor_note_by`),
  CONSTRAINT `fk_patient_note_by` FOREIGN KEY (`doctor_note_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `ck_patient_mmse` CHECK (((`mmse_score` is null) or (`mmse_score` <= 30)))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient`
--

LOCK TABLES `patient` WRITE;
/*!40000 ALTER TABLE `patient` DISABLE KEYS */;
INSERT INTO `patient` VALUES (1,'BN00001','hahahah','2026-12-08','M','001203038217','hhdhdfdfdf','ADMITTED','2026-12-14 16:06:57',NULL,'MODERATE',NULL,'êrerererere',NULL,'ASSISTED','PARTIAL',NULL,NULL,'MEDIUM','MEDIUM','2026-12-14 16:06:57','2026-12-26 01:12:15','Cho bệnh nhân uống thuốc hạ sôt, sau đó đo lại nhiệt độ sau 5p','2026-12-26 01:12:15',1),(2,'BN00002','Đỗ Thành Sơn','2026-12-09','M','001203038217','hhdhdfdfdf','ADMITTED','2026-12-14 17:20:37',NULL,'MODERATE',NULL,'qưqw',NULL,'ASSISTED','PARTIAL',NULL,NULL,'MEDIUM','MEDIUM','2026-12-14 17:20:37','2026-12-14 17:20:37',NULL,NULL,NULL),(3,'BN00003','Hoàng Văn Nam','2026-12-08','F','001203038217','aaaaaa','ADMITTED','2026-12-14 17:23:46',NULL,'MODERATE',NULL,'11111111111111111111111111111',NULL,'ASSISTED','PARTIAL',NULL,NULL,'MEDIUM','MEDIUM','2026-12-14 17:23:46','2026-12-14 17:23:46',NULL,NULL,NULL),(4,'BN00004','Hoàng Nam Khánh','2026-12-13','M','001203038217','ưeeeeeeeeeee','ADMITTED','2026-12-14 17:36:43',NULL,'MODERATE',NULL,'ưeeeeeeeeeeeeeeeeeeeeeeeeeeee',NULL,'ASSISTED','PARTIAL',NULL,NULL,'MEDIUM','MEDIUM','2026-12-14 17:36:43','2026-12-14 17:36:43',NULL,NULL,NULL),(5,'BN00005','Vũ Phương','2026-12-01','M','001203038217','ưeeeeeeeeeee','ADMITTED','2026-12-14 21:32:33',NULL,'MODERATE',NULL,'ốm',NULL,'ASSISTED','PARTIAL',NULL,NULL,'MEDIUM','MEDIUM','2026-12-14 21:32:33','2026-12-14 21:32:33',NULL,NULL,NULL),(6,'BN901','Nguyễn Văn Lộc','1945-03-12','M',NULL,NULL,'ADMITTED',NULL,NULL,'MODERATE',NULL,NULL,NULL,'ASSISTED','PARTIAL',NULL,NULL,'LOW','LOW','2026-12-14 23:14:49','2026-12-14 23:14:49',NULL,NULL,NULL),(7,'BN902','Trần Thị Mai','1948-07-25','F',NULL,NULL,'ADMITTED',NULL,NULL,'MILD',NULL,NULL,NULL,'INDEPENDENT','PARTIAL',NULL,NULL,'LOW','LOW','2026-12-14 23:14:49','2026-12-14 23:14:49',NULL,NULL,NULL),(8,'BN003','Phạm Văn Dũng','1943-02-18','M','001043005566','45 Nguyễn Chí Thanh, Ba Đình, Hà Nội','ADMITTED','2026-11-20 08:45:00',NULL,'SEVERE',11,'Sa sút trí tuệ mạch máu, di chứng tai biến nhẹ','Dị ứng Sulfonamide','','','Cháo xay, bổ sung đạm','Nghe đài tiếng nói Việt Nam','LOW','HIGH','2026-12-18 22:36:30','2026-12-18 22:36:30',NULL,NULL,NULL),(9,'BN004','Lê Thị Mai','1952-08-09','F','001152007788','102 Cầu Giấy, Cầu Giấy, Hà Nội','',NULL,NULL,'MILD',24,'Rối loạn giấc ngủ, suy giảm trí nhớ tuổi già','Không ghi nhận dị ứng','INDEPENDENT','INDEPENDENT','Ăn bình thường, hạn chế cà phê','Vẽ tranh màu nước','MEDIUM','LOW','2026-12-18 22:36:30','2026-12-18 22:36:30',NULL,NULL,NULL);
/*!40000 ALTER TABLE `patient` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient_assignment`
--

DROP TABLE IF EXISTS `patient_assignment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patient_assignment` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int NOT NULL,
  `assign_type` enum('BED','DOCTOR','NURSE','CAREGIVER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `bed_id` int DEFAULT NULL,
  `staff_id` int DEFAULT NULL,
  `from_date` date NOT NULL,
  `to_date` date DEFAULT NULL,
  `assigned_by` int DEFAULT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `active_bed_key` int GENERATED ALWAYS AS (if(((`assign_type` = _utf8mb4'BED') and (`to_date` is null)),`bed_id`,NULL)) STORED,
  `active_patient_bed` int GENERATED ALWAYS AS (if(((`assign_type` = _utf8mb4'BED') and (`to_date` is null)),`patient_id`,NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_active_bed` (`active_bed_key`),
  UNIQUE KEY `uq_active_patient_bed` (`active_patient_bed`),
  KEY `ix_pa_staff` (`staff_id`,`assign_type`,`to_date`),
  KEY `fk_pa_patient` (`patient_id`),
  KEY `fk_pa_bed` (`bed_id`),
  KEY `fk_pa_assigner` (`assigned_by`),
  CONSTRAINT `fk_pa_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_pa_bed` FOREIGN KEY (`bed_id`) REFERENCES `bed` (`id`),
  CONSTRAINT `fk_pa_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_pa_staff` FOREIGN KEY (`staff_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `ck_pa_target` CHECK ((((`assign_type` = _utf8mb4'BED') and (`bed_id` is not null) and (`staff_id` is null)) or ((`assign_type` <> _utf8mb4'BED') and (`staff_id` is not null) and (`bed_id` is null))))
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient_assignment`
--

LOCK TABLES `patient_assignment` WRITE;
/*!40000 ALTER TABLE `patient_assignment` DISABLE KEYS */;
INSERT INTO `patient_assignment` (`id`, `patient_id`, `assign_type`, `bed_id`, `staff_id`, `from_date`, `to_date`, `assigned_by`, `note`) VALUES (1,1,'BED',1,NULL,'2026-12-14','2026-12-18',2,'Phân giường khi tiếp nhận'),(2,1,'DOCTOR',NULL,1,'2026-12-14',NULL,2,'Bác sĩ phụ trách tiếp nhận'),(3,1,'CAREGIVER',NULL,4,'2026-12-14','2026-12-25',2,'Caregiver phụ trách khi tiếp nhận'),(4,2,'BED',2,NULL,'2026-12-14','2026-12-18',2,'Phân giường khi tiếp nhận'),(5,2,'DOCTOR',NULL,1,'2026-12-14',NULL,2,'Bác sĩ phụ trách tiếp nhận'),(6,2,'CAREGIVER',NULL,4,'2026-12-14',NULL,2,'Caregiver phụ trách khi tiếp nhận'),(7,3,'BED',3,NULL,'2026-12-14','2026-12-18',2,'Phân giường khi tiếp nhận'),(8,3,'DOCTOR',NULL,1,'2026-12-14',NULL,2,'Bác sĩ phụ trách tiếp nhận'),(9,3,'CAREGIVER',NULL,4,'2026-12-14',NULL,2,'Caregiver phụ trách khi tiếp nhận'),(10,4,'BED',4,NULL,'2026-12-14','2026-12-18',2,'Phân giường khi tiếp nhận'),(11,4,'DOCTOR',NULL,1,'2026-12-14',NULL,2,'Bác sĩ phụ trách tiếp nhận'),(12,4,'CAREGIVER',NULL,4,'2026-12-14',NULL,2,'Caregiver phụ trách khi tiếp nhận'),(13,5,'BED',5,NULL,'2026-12-14','2026-12-18',2,'Phân giường khi tiếp nhận'),(14,5,'DOCTOR',NULL,1,'2026-12-14','2026-12-25',2,'Bác sĩ phụ trách tiếp nhận'),(15,5,'CAREGIVER',NULL,4,'2026-12-14',NULL,2,'Caregiver phụ trách khi tiếp nhận'),(16,2,'BED',6,NULL,'2026-12-23',NULL,2,''),(17,2,'NURSE',NULL,3,'2026-12-24',NULL,2,'Đồng bộ từ phân công phòng P102'),(18,7,'BED',3,NULL,'2026-12-24','2026-12-26',2,'Bệnh nhân có tình trạng xa sút trí tuệ nặng, cần được chăm sóc đắc biệt'),(19,7,'DOCTOR',NULL,1,'2026-12-24',NULL,2,'Đồng bộ từ phân công phòng a121'),(20,1,'BED',4,NULL,'2026-12-25',NULL,2,''),(21,7,'CAREGIVER',NULL,10,'2026-12-25',NULL,2,'Đồng bộ từ phân công phòng a121'),(22,1,'CAREGIVER',NULL,10,'2026-12-25',NULL,2,'Đồng bộ từ phân công phòng a121'),(23,5,'BED',1,NULL,'2026-12-25',NULL,2,''),(24,7,'NURSE',NULL,11,'2026-12-25',NULL,2,'Đồng bộ từ phân công phòng a121'),(25,1,'NURSE',NULL,11,'2026-12-25',NULL,2,'Đồng bộ từ phân công phòng a121'),(26,5,'DOCTOR',NULL,5,'2026-12-25',NULL,2,'Đồng bộ từ phân công phòng h2'),(27,5,'NURSE',NULL,8,'2026-12-25',NULL,2,'Đồng bộ từ phân công phòng h2'),(28,4,'BED',3,NULL,'2026-12-26',NULL,2,''),(29,3,'BED',7,NULL,'2026-12-26',NULL,2,''),(30,7,'BED',2,NULL,'2026-12-26',NULL,2,'');
/*!40000 ALTER TABLE `patient_assignment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient_family`
--

DROP TABLE IF EXISTS `patient_family`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `patient_family` (
  `id` int NOT NULL AUTO_INCREMENT,
  `patient_id` int NOT NULL,
  `family_user_id` int NOT NULL,
  `relationship` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `is_primary` tinyint(1) NOT NULL DEFAULT '0',
  `notify_level` enum('ALL','INCIDENT_ONLY','NONE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ALL',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_patient_family` (`patient_id`,`family_user_id`),
  KEY `fk_pf_family` (`family_user_id`),
  CONSTRAINT `fk_pf_family` FOREIGN KEY (`family_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `fk_pf_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient_family`
--

LOCK TABLES `patient_family` WRITE;
/*!40000 ALTER TABLE `patient_family` DISABLE KEYS */;
INSERT INTO `patient_family` VALUES (1,1,2,'Người thân',1,'ALL'),(2,2,2,'Người thân',1,'ALL'),(3,3,2,'Người thân',1,'ALL'),(4,4,2,'Người thân',1,'ALL'),(5,5,2,'Người thân',1,'ALL'),(6,8,22,'Con gái',1,''),(7,9,23,'Con trai',1,'ALL');
/*!40000 ALTER TABLE `patient_family` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `role_id` int NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `role_name` (`role_name`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN','Quản trị hệ thống'),(2,'MANAGER','Quản lý trung tâm'),(3,'DOCTOR','Bác sĩ'),(4,'NURSE','Y tá'),(5,'CAREGIVER','Điều dưỡng / người chăm sóc'),(6,'FAMILY','Người nhà bệnh nhân');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `room`
--

DROP TABLE IF EXISTS `room`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `room` (
  `id` int NOT NULL AUTO_INCREMENT,
  `room_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `room_type` enum('PATIENT_ROOM','MEDICAL','REHAB','ACTIVITY','DINING','OTHER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `floor_no` tinyint DEFAULT NULL,
  `capacity` smallint unsigned NOT NULL DEFAULT '1',
  `status` enum('ACTIVE','MAINTENANCE','CLOSED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`),
  UNIQUE KEY `room_code` (`room_code`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `room`
--

LOCK TABLES `room` WRITE;
/*!40000 ALTER TABLE `room` DISABLE KEYS */;
INSERT INTO `room` VALUES (1,'P101','PHÒNG 1','PATIENT_ROOM',2,7,'ACTIVE'),(2,'h2','h2','PATIENT_ROOM',2,5,'ACTIVE'),(3,'a121','a1212121','PATIENT_ROOM',2,9,'ACTIVE'),(4,'P102','Phòng bệnh nhân 102','PATIENT_ROOM',1,2,'ACTIVE'),(5,'P201','Phòng bệnh nhân 201','PATIENT_ROOM',2,2,'MAINTENANCE');
/*!40000 ALTER TABLE `room` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `room_staff`
--

DROP TABLE IF EXISTS `room_staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `room_staff` (
  `id` int NOT NULL AUTO_INCREMENT,
  `room_id` int NOT NULL,
  `staff_id` int NOT NULL,
  `staff_role` enum('DOCTOR','NURSE','CAREGIVER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `from_date` date NOT NULL,
  `to_date` date DEFAULT NULL,
  `assigned_by` int DEFAULT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `active_room_role` varchar(30) COLLATE utf8mb4_unicode_ci GENERATED ALWAYS AS (if((`to_date` is null),concat(`room_id`,_utf8mb4'-',`staff_role`),NULL)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_active_room_role` (`active_room_role`),
  KEY `ix_rs_staff` (`staff_id`,`to_date`),
  KEY `fk_rs_room` (`room_id`),
  KEY `fk_rs_assigner` (`assigned_by`),
  CONSTRAINT `fk_rs_assigner` FOREIGN KEY (`assigned_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_rs_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`),
  CONSTRAINT `fk_rs_staff` FOREIGN KEY (`staff_id`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `room_staff`
--

LOCK TABLES `room_staff` WRITE;
/*!40000 ALTER TABLE `room_staff` DISABLE KEYS */;
INSERT INTO `room_staff` (`id`, `room_id`, `staff_id`, `staff_role`, `from_date`, `to_date`, `assigned_by`, `note`) VALUES (1,1,5,'DOCTOR','2026-12-08',NULL,NULL,'Phụ trách chuyên môn khu tầng 1'),(2,3,4,'CAREGIVER','2026-12-24','2026-12-25',2,''),(3,4,3,'NURSE','2026-12-24',NULL,2,''),(4,3,1,'DOCTOR','2026-12-24',NULL,2,''),(5,4,1,'DOCTOR','2026-12-24',NULL,2,''),(6,3,10,'CAREGIVER','2026-12-25',NULL,2,''),(7,2,10,'CAREGIVER','2026-12-25',NULL,2,''),(8,3,11,'NURSE','2026-12-25',NULL,2,''),(9,2,5,'DOCTOR','2026-12-25',NULL,2,''),(10,2,8,'NURSE','2026-12-25',NULL,2,''),(11,1,11,'NURSE','2026-12-26',NULL,2,''),(12,1,10,'CAREGIVER','2026-12-26',NULL,2,'');
/*!40000 ALTER TABLE `room_staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shift_leave_preference`
--

DROP TABLE IF EXISTS `shift_leave_preference`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shift_leave_preference` (
  `id` int NOT NULL AUTO_INCREMENT,
  `staff_id` int NOT NULL,
  `leave_date` date NOT NULL,
  `shift_type` enum('MORNING','AFTERNOON','NIGHT','ALL_DAY') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ALL_DAY',
  `reason` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('PENDING','APPROVED','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `reviewed_by` int DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `ix_slp_date` (`leave_date`,`status`),
  KEY `fk_slp_staff` (`staff_id`),
  KEY `fk_slp_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_slp_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_slp_staff` FOREIGN KEY (`staff_id`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shift_leave_preference`
--

LOCK TABLES `shift_leave_preference` WRITE;
/*!40000 ALTER TABLE `shift_leave_preference` DISABLE KEYS */;
/*!40000 ALTER TABLE `shift_leave_preference` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shift_swap_request`
--

DROP TABLE IF EXISTS `shift_swap_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shift_swap_request` (
  `id` int NOT NULL AUTO_INCREMENT,
  `requester_shift_id` int NOT NULL,
  `target_shift_id` int NOT NULL,
  `requester_staff_id` int NOT NULL,
  `target_staff_id` int NOT NULL,
  `reason` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('PENDING_PEER','PENDING_MANAGER','APPROVED','REJECTED','CANCELLED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING_PEER',
  `reviewed_by` int DEFAULT NULL,
  `reviewed_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `ix_ssr_status` (`status`),
  KEY `fk_ssr_req_shift` (`requester_shift_id`),
  KEY `fk_ssr_tgt_shift` (`target_shift_id`),
  KEY `fk_ssr_req_staff` (`requester_staff_id`),
  KEY `fk_ssr_tgt_staff` (`target_staff_id`),
  KEY `fk_ssr_reviewer` (`reviewed_by`),
  CONSTRAINT `fk_ssr_req_shift` FOREIGN KEY (`requester_shift_id`) REFERENCES `work_shift` (`id`),
  CONSTRAINT `fk_ssr_req_staff` FOREIGN KEY (`requester_staff_id`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ssr_reviewer` FOREIGN KEY (`reviewed_by`) REFERENCES `staff` (`id`),
  CONSTRAINT `fk_ssr_tgt_shift` FOREIGN KEY (`target_shift_id`) REFERENCES `work_shift` (`id`),
  CONSTRAINT `fk_ssr_tgt_staff` FOREIGN KEY (`target_staff_id`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shift_swap_request`
--

LOCK TABLES `shift_swap_request` WRITE;
/*!40000 ALTER TABLE `shift_swap_request` DISABLE KEYS */;
/*!40000 ALTER TABLE `shift_swap_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shift_week_schedule`
--

DROP TABLE IF EXISTS `shift_week_schedule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shift_week_schedule` (
  `id` int NOT NULL AUTO_INCREMENT,
  `week_start_date` date NOT NULL COMMENT 'Ngày Thứ Hai đầu tuần',
  `status` enum('DRAFT','LOCKED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT',
  `min_doctor` tinyint unsigned NOT NULL DEFAULT '1',
  `min_nurse` tinyint unsigned NOT NULL DEFAULT '1',
  `min_caregiver` tinyint unsigned NOT NULL DEFAULT '1',
  `locked_by` int DEFAULT NULL,
  `locked_at` datetime DEFAULT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `week_start_date` (`week_start_date`),
  KEY `fk_sws_locker` (`locked_by`),
  CONSTRAINT `fk_sws_locker` FOREIGN KEY (`locked_by`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shift_week_schedule`
--

LOCK TABLES `shift_week_schedule` WRITE;
/*!40000 ALTER TABLE `shift_week_schedule` DISABLE KEYS */;
INSERT INTO `shift_week_schedule` VALUES (1,'2026-12-14','DRAFT',1,1,1,NULL,NULL,'Lịch trực 3 ca 8 tiếng mặc định');
/*!40000 ALTER TABLE `shift_week_schedule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `staff`
--

DROP TABLE IF EXISTS `staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `staff_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `job_title` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `specialty` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `license_no` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `hire_date` date DEFAULT NULL,
  `max_patients` tinyint unsigned DEFAULT NULL COMMENT 'Số bệnh nhân tối đa phụ trách cùng lúc (Nurse/Caregiver)',
  `employment_status` enum('WORKING','ON_LEAVE','RESIGNED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'WORKING',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  UNIQUE KEY `staff_code` (`staff_code`),
  CONSTRAINT `fk_staff_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff`
--

LOCK TABLES `staff` WRITE;
/*!40000 ALTER TABLE `staff` DISABLE KEYS */;
INSERT INTO `staff` VALUES (1,3,'DOC001','Bác sĩ',NULL,NULL,NULL,NULL,'WORKING'),(2,4,'MGR001','Quản lý',NULL,NULL,NULL,NULL,'WORKING'),(3,5,'NUR001','Y tá',NULL,NULL,NULL,5,'WORKING'),(4,6,'CG001','Nhân viên chăm sóc',NULL,NULL,NULL,5,'WORKING'),(5,14,'STF-DOC-01','Bác sĩ điều trị','Lão khoa & Thần kinh','BS-001245','2026-06-21',NULL,'WORKING'),(6,15,'STF-DOC-02','Bác sĩ điều trị','Tâm thần kinh','BS-001889','2026-06-21',NULL,'WORKING'),(8,8,'STF007','Điều dưỡng ca','Theo dõi sinh hiệu & thuốc','CCHN-007766','2024-07-15',6,'WORKING'),(9,11,'STF008','Nhân viên chăm sóc (Caregiver)','Hỗ trợ vệ sinh & ăn uống',NULL,'2025-01-10',4,'ON_LEAVE'),(10,10,'STF10','CAREGIVER',NULL,NULL,NULL,NULL,'WORKING'),(11,9,'STF9','NURSE',NULL,NULL,NULL,NULL,'WORKING');
/*!40000 ALTER TABLE `staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_documents`
--

DROP TABLE IF EXISTS `user_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_documents` (
  `document_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `document_type` enum('AVATAR','CERTIFICATE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `storage_key` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `original_filename` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content_type` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_size` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`document_id`),
  UNIQUE KEY `storage_key` (`storage_key`),
  KEY `idx_user_documents_user_type` (`user_id`,`document_type`),
  CONSTRAINT `fk_user_documents_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_documents`
--

LOCK TABLES `user_documents` WRITE;
/*!40000 ALTER TABLE `user_documents` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Lưu mật khẩu đã băm, không lưu plaintext',
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role_id` int NOT NULL,
  `status` enum('PENDING','ACTIVE','LOCKED') COLLATE utf8mb4_unicode_ci DEFAULT 'PENDING',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','pbkdf2_sha256$600000$+LRrGqzrWrVnZUTPfo7DFg==$3R/RyPrsnZ3wT1ZV7jh3Ew0y4PKcc8A0tB8aOr4J46E=','Quản Trị Viên Hệ Thống','admin@dscc.vn','0901234567',1,'ACTIVE','2026-12-12 03:20:40'),(2,'family01','pbkdf2_sha256$600000$MgZljU5mePgtOP7ZfdB7RA==$5Vg/W7s80eFV/4DWI2ToKjLxs+O9C+DpUxz5Ap9PMnw=','Nguyễn Văn An','an.nguyen@gmail.com','0912345678',6,'ACTIVE','2026-12-12 03:20:40'),(3,'doctor1','pbkdf2_sha256$600000$qe8B1V2Tvbwi0xDkuhSxng==$7xuVQrTkraHvEocXZCaQ7tg4HNJWe2fCGCh2kbH1Sj0=','Đỗ Thành Sơn','son@gmail.com','0398658745',3,'ACTIVE','2026-12-14 03:20:40'),(4,'manager01','pbkdf2_sha256$600000$y/CE0oA8iCVvSRLESauDug==$zEA34xIFF/wxYWdMmo7v0GPkYTowvXLGrQuNRiYu6vc=','Trần Thị Bình','binh.tran@dscc.vn','0923456789',2,'ACTIVE','2026-12-14 05:45:16'),(5,'nurse01','pbkdf2_sha256$600000$Xga6yOau+LCuy49/gajHWQ==$hrJI44u2mFt0Aynh9hNTvM9S3MOzn1trmmQin2wxoog=','Lê Thị Hương','huong.le@dscc.vn','0934567890',4,'ACTIVE','2026-12-14 08:55:47'),(6,'caregiver01','pbkdf2_sha256$600000$DKVucigI4/l5hEuTbkUpMA==$anfgBlhxa3Srifg/8g2NPAAoP+nJ/riuShm+Iu6yrjA=','Phạm Minh Tuấn','tuan.pham@dscc.vn','0945678901',5,'ACTIVE','2026-12-14 08:55:47'),(8,'nurse02','pbkdf2_sha256$600000$VvonEgNoTkm7xk6yCIG5eQ==$ZAPBG72cSIWIaDc9l5ACAGvIIL+pLAn0PweXHAk3kKY=','Nguyễn Thị Mai','mai.nguyen@dscc.vn','0934567892',4,'ACTIVE','2026-12-15 04:15:17'),(9,'nurse03','pbkdf2_sha256$600000$WydGFoDz18pt/sM4ocaplw==$vTkhCWj6egtW3XV+qwFwIF/joq+GITzAAGLl8HXcDBo=','Đặng Thu Hà','ha.dang@dscc.vn','0934567893',4,'ACTIVE','2026-12-15 04:15:17'),(10,'caregiver02','pbkdf2_sha256$600000$BGgtfgTEwN97oq81tUwy6A==$Of8aZzKoewPYWQeQ7qO3s1+nSVwnlHIFNpv++cIgMEc=','Hoàng Văn Nam','nam.hoang@dscc.vn','0945678902',5,'ACTIVE','2026-12-15 04:15:17'),(11,'caregiver03','123456','Vũ Thị Lan','lan.vu@dscc.vn','0945678903',5,'ACTIVE','2026-12-15 04:15:17'),(12,'dothanhson1133@gmail.com','pbkdf2_sha256$600000$gbLruJEnfiUMTaRFqcLSKg==$Hwv0PBBgkp3HqR6GDmyOf8gWLEsYs40aT2sE3oR+890=','Đỗ Thành Sơn','dothanhson1133@gmail.com','0385008775',6,'ACTIVE','2026-12-15 05:21:59'),(13,'admin01','123456','Quản Trị Hệ Thống','admin01@dementiacare.local','0900000000',1,'ACTIVE','2026-12-18 15:17:07'),(14,'doctor01','123456','BS. Trần Minh Đức','doctor01@dementiacare.local','0900000011',3,'ACTIVE','2026-12-18 15:17:07'),(15,'doctor02','123456','BS. Lê Thu Hà','doctor02@dementiacare.local','0900000012',3,'ACTIVE','2026-12-18 15:17:07'),(20,'dothanhson@gmail.com','pbkdf2_sha256$600000$k/kJJ+Q9xHMALyH+40c4ZQ==$J+UTqGdicsBxuADEaVE5Tzaio3vyA5lh8/yZn4XfGnk=','Vũ Văn Anh','dothanhson@gmail.com','pbkdf2_sha256$600000$ARJN4ivELWqPxqgmSBHrwQ==$XGVLZ47dzWwrOifaoUhiEqLbKgeY8ahfMFqm55YJ3xM=',6,'ACTIVE','2026-12-18 15:20:10'),(21,'admin02','$2a$10$7EqJtq98hPqEX7fNZaFWoOHiAA9S8K.7m7N.8u1x2Y3z4A5B6C7D8','Nguyễn Minh Tuấn','admin2@dementiacare.vn','0901000011',1,'ACTIVE','2026-12-18 15:36:29'),(22,'family03','$2a$10$7EqJtq98hPqEX7fNZaFWoOHiAA9S8K.7m7N.8u1x2Y3z4A5B6C7D8','Phạm Thu Trang','trang.pham@gmail.com','0912000003',6,'ACTIVE','2026-12-18 15:36:29'),(23,'family04','$2a$10$7EqJtq98hPqEX7fNZaFWoOHiAA9S8K.7m7N.8u1x2Y3z4A5B6C7D8','Lê Quốc Bảo','bao.le@gmail.com','0912000004',6,'LOCKED','2026-12-18 15:36:29');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `v_admission_capacity`
--

DROP TABLE IF EXISTS `v_admission_capacity`;
/*!50001 DROP VIEW IF EXISTS `v_admission_capacity`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_admission_capacity` AS SELECT 
 1 AS `total_beds`,
 1 AS `occupied_beds`,
 1 AS `free_beds`,
 1 AS `caregiver_slots`,
 1 AS `active_patients`,
 1 AS `free_caregiver_slots`,
 1 AS `can_admit_more`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_staff_workload`
--

DROP TABLE IF EXISTS `v_staff_workload`;
/*!50001 DROP VIEW IF EXISTS `v_staff_workload`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_staff_workload` AS SELECT 
 1 AS `staff_id`,
 1 AS `full_name`,
 1 AS `role`,
 1 AS `max_patients`,
 1 AS `current_patients`*/;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `work_shift`
--

DROP TABLE IF EXISTS `work_shift`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `work_shift` (
  `id` int NOT NULL AUTO_INCREMENT,
  `staff_id` int NOT NULL,
  `shift_date` date NOT NULL,
  `shift_type` enum('MORNING','AFTERNOON','NIGHT') COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `status` enum('SCHEDULED','WORKING','DONE','ABSENT','LEAVE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SCHEDULED',
  `note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_shift` (`staff_id`,`shift_date`,`shift_type`),
  CONSTRAINT `fk_ws_staff` FOREIGN KEY (`staff_id`) REFERENCES `staff` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `work_shift`
--

LOCK TABLES `work_shift` WRITE;
/*!40000 ALTER TABLE `work_shift` DISABLE KEYS */;
INSERT INTO `work_shift` VALUES (1,5,'2026-12-14','AFTERNOON','14:00:00','22:00:00','SCHEDULED','Trực chiều T2 (ngoài giờ HC)'),(2,6,'2026-12-14','NIGHT','22:00:00','06:00:00','SCHEDULED','Trực đêm T2'),(3,5,'2026-12-15','AFTERNOON','14:00:00','22:00:00','SCHEDULED','Trực chiều T3'),(4,6,'2026-12-15','NIGHT','22:00:00','06:00:00','SCHEDULED','Trực đêm T3'),(5,5,'2026-12-19','MORNING','06:00:00','14:00:00','SCHEDULED','Trực sáng Thứ 7');
/*!40000 ALTER TABLE `work_shift` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'dementia_care'
--

--
-- Final view structure for view `v_admission_capacity`
--

/*!50001 DROP VIEW IF EXISTS `v_admission_capacity`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_admission_capacity` AS select `b`.`total_beds` AS `total_beds`,`b`.`occupied_beds` AS `occupied_beds`,`b`.`free_beds` AS `free_beds`,`s`.`caregiver_slots` AS `caregiver_slots`,`p`.`active_patients` AS `active_patients`,greatest(0,(`s`.`caregiver_slots` - `p`.`active_patients`)) AS `free_caregiver_slots`,greatest(0,least(`b`.`free_beds`,(`s`.`caregiver_slots` - `p`.`active_patients`))) AS `can_admit_more` from (((select count(0) AS `total_beds`,coalesce(sum((`bd`.`status` = 'OCCUPIED')),0) AS `occupied_beds`,coalesce(sum((`bd`.`status` = 'AVAILABLE')),0) AS `free_beds` from (`bed` `bd` join `room` `r` on((`r`.`id` = `bd`.`room_id`))) where ((`r`.`room_type` = 'PATIENT_ROOM') and (`r`.`status` = 'ACTIVE'))) `b` join (select coalesce(sum(`st`.`max_patients`),0) AS `caregiver_slots` from ((`staff` `st` join `users` `u` on((`u`.`user_id` = `st`.`user_id`))) join `roles` `r` on((`r`.`role_id` = `u`.`role_id`))) where ((`r`.`role_name` = 'CAREGIVER') and (`u`.`status` = 'ACTIVE') and (`st`.`employment_status` = 'WORKING'))) `s`) join (select count(0) AS `active_patients` from `patient` where (`patient`.`admission_status` = 'ADMITTED')) `p`) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_staff_workload`
--

/*!50001 DROP VIEW IF EXISTS `v_staff_workload`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_staff_workload` AS select `st`.`id` AS `staff_id`,`u`.`full_name` AS `full_name`,`r`.`role_name` AS `role`,`st`.`max_patients` AS `max_patients`,count(`pa`.`id`) AS `current_patients` from (((`staff` `st` join `users` `u` on((`u`.`user_id` = `st`.`user_id`))) join `roles` `r` on((`r`.`role_id` = `u`.`role_id`))) left join `patient_assignment` `pa` on(((`pa`.`staff_id` = `st`.`id`) and (`pa`.`to_date` is null) and (`pa`.`assign_type` in ('NURSE','CAREGIVER'))))) where (`st`.`employment_status` = 'WORKING') group by `st`.`id`,`u`.`full_name`,`r`.`role_name`,`st`.`max_patients` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-26  1:24:14
```
-- BEGIN BP06
CREATE TABLE activity_month_plan (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    plan_month date NOT NULL UNIQUE CHECK (DAYOFMONTH(plan_month) = 1),
    title VARCHAR(200) NOT NULL,
    objectives TEXT NOT NULL,
    budget_limit DECIMAL(16,0) NOT NULL CHECK (budget_limit>0),
    manager_id INT NOT NULL,
    created_by_staff_id INT NOT NULL,
    coordinator_id INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK(status IN ('DRAFT','SUBMITTED','APPROVED','REJECTED','CLOSED')),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closed_at DATETIME,
    CONSTRAINT fk_bp06_month_plan_1 FOREIGN KEY (manager_id) REFERENCES staff(id),
    CONSTRAINT fk_bp06_month_plan_2 FOREIGN KEY (created_by_staff_id) REFERENCES staff(id),
    CONSTRAINT fk_bp06_month_plan_3 FOREIGN KEY (coordinator_id) REFERENCES staff(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE activity
    ADD COLUMN month_plan_id INT NULL,
    ADD COLUMN objective TEXT NULL,
    ADD COLUMN materials TEXT NULL,
    ADD COLUMN procedure_steps TEXT NULL,
    ADD COLUMN safety_notes TEXT NULL,
    ADD COLUMN target_level VARCHAR(20) NULL CHECK(target_level IN ('ALL','MILD','MODERATE','SEVERE')),
    ADD COLUMN evaluation TEXT NULL,
    ADD COLUMN evaluated_at DATETIME NULL,
    ADD UNIQUE KEY uq_bp06_act (id, month_plan_id),
    ADD INDEX ix_bp06_month_time (month_plan_id, start_time),
    ADD CONSTRAINT fk_bp06_month_plan_id FOREIGN KEY (month_plan_id) REFERENCES activity_month_plan(id);

ALTER TABLE activity_participation
    ADD COLUMN caregiver_note TEXT NULL,
    ADD COLUMN memory_observation VARCHAR(20) NULL CHECK(memory_observation IN ('NOT_ASSESSED','UNCHANGED','CONCERN','POSITIVE')),
    ADD COLUMN doctor_note TEXT NULL,
    ADD COLUMN reviewed_by INT NULL,
    ADD COLUMN reviewed_at DATETIME NULL,
    ADD COLUMN recorded_at DATETIME NULL,
    ADD COLUMN doctor_guidance TEXT NULL,
    ADD COLUMN guidance_by INT NULL,
    ADD COLUMN guidance_at DATETIME NULL,
    ADD UNIQUE KEY uq_bp06_part (id, activity_id),
    ADD CONSTRAINT fk_bp06_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES staff(id),
    ADD CONSTRAINT fk_bp06_guidance_by FOREIGN KEY (guidance_by) REFERENCES staff(id);

CREATE TABLE activity_budget_line (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    plan_id INT NOT NULL,
    activity_id INT NOT NULL,
    category VARCHAR(50) NOT NULL CHECK(category IN ('MATERIAL','FOOD','SERVICE','TRANSPORT','OTHER')),
    item_name VARCHAR(200) NOT NULL,
    quantity INT NOT NULL CHECK(quantity BETWEEN 1 AND 100000),
    unit_price DECIMAL(14,0) NOT NULL CHECK(unit_price>0),
    no_expense_note TEXT,
    settled_by INT,
    settled_at DATETIME,
    UNIQUE(id,plan_id),
    CONSTRAINT fk_bp06_budget_line_1 FOREIGN KEY (plan_id) REFERENCES activity_month_plan(id),
    CONSTRAINT fk_bp06_budget_line_2 FOREIGN KEY (activity_id) REFERENCES activity(id),
    CONSTRAINT fk_bp06_budget_line_3 FOREIGN KEY (settled_by) REFERENCES users(user_id),
    CONSTRAINT fk_bp06_budget_line_4 FOREIGN KEY (activity_id,plan_id) REFERENCES activity(id,month_plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE activity_invoice (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    plan_id INT NOT NULL,
    budget_line_id INT NOT NULL,
    vendor VARCHAR(200) NOT NULL,
    invoice_no VARCHAR(100) NOT NULL,
    invoice_date date NOT NULL,
    amount DECIMAL(16,0) NOT NULL CHECK(amount>0),
    content_type VARCHAR(30) NOT NULL CHECK(content_type IN ('application/pdf','image/jpeg')),
    file_data MEDIUMBLOB NOT NULL CHECK(OCTET_LENGTH(file_data) BETWEEN 1 AND 5242880),
    submitted_by INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','APPROVED','REJECTED')),
    review_note TEXT,
    reviewed_by INT,
    reviewed_at DATETIME,
    UNIQUE(vendor,invoice_no),
    CONSTRAINT fk_bp06_invoice_1 FOREIGN KEY (plan_id) REFERENCES activity_month_plan(id),
    CONSTRAINT fk_bp06_invoice_2 FOREIGN KEY (submitted_by) REFERENCES staff(id),
    CONSTRAINT fk_bp06_invoice_3 FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
    CONSTRAINT fk_bp06_invoice_4 FOREIGN KEY (budget_line_id,plan_id) REFERENCES activity_budget_line(id,plan_id),
    INDEX ix_bp06_invoice (plan_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE activity_media (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    activity_id INT NOT NULL,
    participation_id INT,
    kind VARCHAR(20) NOT NULL CHECK(kind IN ('ILLUSTRATION','PATIENT_PHOTO')),
    caption VARCHAR(250) NOT NULL,
    image_data MEDIUMBLOB NOT NULL CHECK(OCTET_LENGTH(image_data) BETWEEN 1 AND 5242880),
    uploaded_by INT NOT NULL,
    consent_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL CHECK(status IN ('PRIVATE','PENDING','APPROVED','REJECTED','REVOKED')),
    reviewed_by INT,
    reviewed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK((kind='ILLUSTRATION' AND participation_id IS NULL AND status='PRIVATE') OR
           (kind='PATIENT_PHOTO' AND participation_id IS NOT NULL AND consent_confirmed = 1 AND status IN ('PENDING','APPROVED','REJECTED','REVOKED'))),
    CONSTRAINT fk_bp06_media_1 FOREIGN KEY (activity_id) REFERENCES activity(id),
    CONSTRAINT fk_bp06_media_2 FOREIGN KEY (participation_id) REFERENCES activity_participation(id),
    CONSTRAINT fk_bp06_media_3 FOREIGN KEY (uploaded_by) REFERENCES staff(id),
    CONSTRAINT fk_bp06_media_4 FOREIGN KEY (reviewed_by) REFERENCES users(user_id),
    CONSTRAINT fk_bp06_media_5 FOREIGN KEY (participation_id,activity_id) REFERENCES activity_participation(id,activity_id),
    INDEX ix_bp06_media (activity_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE activity_plan_review (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    plan_id INT NOT NULL,
    actor_user_id INT NOT NULL,
    decision VARCHAR(20) NOT NULL CHECK(decision IN ('SUBMITTED','APPROVED','REJECTED','CLOSED','REOPENED')),
    note TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bp06_plan_review_1 FOREIGN KEY (plan_id) REFERENCES activity_month_plan(id),
    CONSTRAINT fk_bp06_plan_review_2 FOREIGN KEY (actor_user_id) REFERENCES users(user_id),
    INDEX ix_bp06_plan_review (plan_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE activity_review_event (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    invoice_id INT,
    media_id INT,
    actor_user_id INT NOT NULL,
    decision VARCHAR(20) NOT NULL CHECK(decision IN ('SUBMITTED','RESUBMITTED','APPROVED','REJECTED','REVOKED')),
    note TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK((invoice_id IS NULL) <> (media_id IS NULL)),
    CONSTRAINT fk_bp06_review_event_1 FOREIGN KEY (invoice_id) REFERENCES activity_invoice(id),
    CONSTRAINT fk_bp06_review_event_2 FOREIGN KEY (media_id) REFERENCES activity_media(id),
    CONSTRAINT fk_bp06_review_event_3 FOREIGN KEY (actor_user_id) REFERENCES users(user_id),
    INDEX ix_bp06_review_event (actor_user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- END BP06
