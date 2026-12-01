-- MySQL dump 10.13  Distrib 8.0.30, for Win64 (x86_64)
--
-- Host: localhost    Database: restaurantdb
-- ------------------------------------------------------
-- Server version	8.0.30

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `r_category`
--
CREATE DATABASE /*!32312 IF NOT EXISTS*/`restaurantdb` /*!40100 DEFAULT CHARACTER SET utf8 */;

USE `restaurantdb`;

DROP TABLE IF EXISTS `r_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_category` (
  `id` int NOT NULL AUTO_INCREMENT,
  `categoryname` varchar(225) DEFAULT NULL,
  `categorystatus` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_category`
--

LOCK TABLES `r_category` WRITE;
/*!40000 ALTER TABLE `r_category` DISABLE KEYS */;
INSERT INTO `r_category` VALUES (1,'Rice ','Active'),(3,'Chicken','Inactive'),(4,'Noodles','Active');
/*!40000 ALTER TABLE `r_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `r_company`
--

DROP TABLE IF EXISTS `r_company`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_company` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cname` varchar(45) DEFAULT NULL,
  `chargeamount` varchar(25) DEFAULT NULL,
  `vatcharge` varchar(25) DEFAULT NULL,
  `address` varchar(252) DEFAULT NULL,
  `phone` varchar(45) DEFAULT NULL,
  `country` varchar(45) DEFAULT NULL,
  `message` varchar(225) DEFAULT NULL,
  `currency` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_company`
--

LOCK TABLES `r_company` WRITE;
/*!40000 ALTER TABLE `r_company` DISABLE KEYS */;
INSERT INTO `r_company` VALUES (1,'ABC Restaurant','0','13','A.B Street','8806793322','India','Hey, this is just for testing!!!','INR');
/*!40000 ALTER TABLE `r_company` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `r_order`
--

DROP TABLE IF EXISTS `r_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_order` (
  `oid` int NOT NULL AUTO_INCREMENT,
  `tableid` int DEFAULT NULL,
  `productid` int DEFAULT NULL,
  `quantity` int DEFAULT NULL,
  `rate` varchar(45) DEFAULT NULL,
  `grossamount` varchar(45) DEFAULT NULL,
  `discount` varchar(45) DEFAULT NULL,
  `netamount` varchar(45) DEFAULT NULL,
  `dateandtime` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `vat` varchar(45) DEFAULT NULL,
  `ostatus` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`oid`),
  KEY `tableid` (`tableid`),
  KEY `productid` (`productid`),
  CONSTRAINT `r_order_ibfk_1` FOREIGN KEY (`tableid`) REFERENCES `r_table` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `r_order_ibfk_2` FOREIGN KEY (`productid`) REFERENCES `r_product` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1000042 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_order`
--

LOCK TABLES `r_order` WRITE;
/*!40000 ALTER TABLE `r_order` DISABLE KEYS */;
INSERT INTO `r_order` VALUES (1000040,16,23,2,'50.0',NULL,NULL,'113.0','2023-05-05 12:47:55','13','paid'),(1000041,16,22,1,'200.0',NULL,NULL,'226.0','2023-05-05 12:52:49','13','paid');
/*!40000 ALTER TABLE `r_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `r_product`
--

DROP TABLE IF EXISTS `r_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_product` (
  `id` int NOT NULL AUTO_INCREMENT,
  `pname` varchar(45) DEFAULT NULL,
  `price` varchar(45) DEFAULT NULL,
  `description` varchar(225) DEFAULT NULL,
  `categoryid` int DEFAULT NULL,
  `storenameid` int DEFAULT NULL,
  `status` varchar(45) DEFAULT NULL,
  `tableid` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `storenameid` (`storenameid`),
  KEY `categoryid` (`categoryid`),
  KEY `tableid` (`tableid`),
  CONSTRAINT `r_product_ibfk_1` FOREIGN KEY (`storenameid`) REFERENCES `r_store` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `r_product_ibfk_2` FOREIGN KEY (`categoryid`) REFERENCES `r_category` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `r_product_ibfk_3` FOREIGN KEY (`tableid`) REFERENCES `r_table` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_product`
--

LOCK TABLES `r_product` WRITE;
/*!40000 ALTER TABLE `r_product` DISABLE KEYS */;
INSERT INTO `r_product` VALUES (22,'Chicken tikka','200','Get Special chicken tikka with sauce',3,33,'Active',NULL),(23,'Manchurian Rice','50','Manchurian Rice',1,34,'Active',NULL);
/*!40000 ALTER TABLE `r_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `r_store`
--

DROP TABLE IF EXISTS `r_store`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_store` (
  `id` int NOT NULL AUTO_INCREMENT,
  `sname` varchar(45) NOT NULL,
  `status` varchar(25) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_store`
--

LOCK TABLES `r_store` WRITE;
/*!40000 ALTER TABLE `r_store` DISABLE KEYS */;
INSERT INTO `r_store` VALUES (33,'Store 1','Active'),(34,'Store 2','Active'),(35,'Store 3','Active');
/*!40000 ALTER TABLE `r_store` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `r_table`
--

DROP TABLE IF EXISTS `r_table`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_table` (
  `id` int NOT NULL AUTO_INCREMENT,
  `tname` varchar(45) DEFAULT NULL,
  `tcapacity` varchar(45) DEFAULT NULL,
  `tstatus` varchar(45) DEFAULT NULL,
  `tstoreid` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `tstoreid` (`tstoreid`),
  CONSTRAINT `r_table_ibfk_2` FOREIGN KEY (`tstoreid`) REFERENCES `r_store` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_table`
--

LOCK TABLES `r_table` WRITE;
/*!40000 ALTER TABLE `r_table` DISABLE KEYS */;
INSERT INTO `r_table` VALUES (16,'TB1','50','Active',33),(17,'TB2','50','Active',34);
/*!40000 ALTER TABLE `r_table` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `r_user`
--

DROP TABLE IF EXISTS `r_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `r_user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(45) DEFAULT NULL,
  `email` varchar(45) DEFAULT NULL,
  `fname` varchar(45) DEFAULT NULL,
  `lname` varchar(45) DEFAULT NULL,
  `phone` varchar(45) DEFAULT NULL,
  `gender` varchar(45) DEFAULT NULL,
  `password` varchar(45) DEFAULT NULL,
  `roleid` int DEFAULT NULL,
  `groupname` varchar(225) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username_UNIQUE` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `r_user`
--

LOCK TABLES `r_user` WRITE;
/*!40000 ALTER TABLE `r_user` DISABLE KEYS */;
INSERT INTO `r_user` VALUES (1,'admin','admin@admin.com','admin','admin','9999999989','female','Admin@123',1,NULL),(7,'Demo','hello1@gmail.com','Demo','Demo','8888888888','on','Demo@123',2,'staff');
/*!40000 ALTER TABLE `r_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2023-05-05 18:44:29
