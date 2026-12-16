CREATE DATABASE  IF NOT EXISTS `fidness_web` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `fidness_web`;
-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: fidness_web
-- ------------------------------------------------------
-- Server version	9.2.0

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
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id_categoria` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(80) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `series_recomendadas` int DEFAULT NULL,
  `repeticiones_recomendadas` varchar(30) DEFAULT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_categoria`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,'Pecho','Ejercicios enfocados en el desarrollo de los músculos pectorales.',4,'10-12',1),(2,'Piernas','Ejercicios para fortalecer cuádriceps, femorales y glúteos.',4,'10-12',1),(3,'Espalda','Ejercicios para desarrollar la musculatura de la espalda.',4,'12-15',1),(4,'Brazos','Ejercicios para fortalecer bíceps y tríceps.',3,'12-15',1),(5,'Cardio','Ejercicios aeróbicos para mejorar la resistencia cardiovascular.',3,'20-30 min',1),(6,'Hombros','Ejercicios para desarrollar los deltoides anteriores, laterales y posteriores.',3,'12-15',1),(7,'Cuádriceps','Ejercicios orientados al fortalecimiento de la parte anterior del muslo.',4,'8-12',1),(8,'Femorales','Ejercicios para desarrollar la musculatura posterior del muslo.',3,'8-12',1),(9,'Glúteos','Ejercicios orientados al desarrollo de los músculos glúteos.',3,'10-15',1),(10,'Pantorrillas','Ejercicios para fortalecer los músculos gastrocnemios y sóleo.',3,'12-20',1),(11,'Abdomen','Ejercicios para fortalecer la musculatura abdominal y la estabilidad del tronco.',3,'12-20',1);
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clases`
--

DROP TABLE IF EXISTS `clases`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clases` (
  `id_clase` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text,
  `fecha` date NOT NULL,
  `hora_inicio` time NOT NULL,
  `duracion_minutos` int NOT NULL,
  `capacidad_maxima` int NOT NULL,
  `id_entrenador` int NOT NULL,
  `estado` varchar(20) NOT NULL DEFAULT 'PROGRAMADA',
  `fecha_creacion` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_clase`),
  KEY `fk_clase_entrenador` (`id_entrenador`),
  CONSTRAINT `fk_clase_entrenador` FOREIGN KEY (`id_entrenador`) REFERENCES `entrenadores` (`id_entrenador`),
  CONSTRAINT `chk_clase_capacidad` CHECK ((`capacidad_maxima` > 0)),
  CONSTRAINT `chk_clase_duracion` CHECK ((`duracion_minutos` > 0)),
  CONSTRAINT `chk_clase_estado` CHECK ((`estado` in (_utf8mb4'PROGRAMADA',_utf8mb4'CANCELADA',_utf8mb4'FINALIZADA')))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clases`
--

LOCK TABLES `clases` WRITE;
/*!40000 ALTER TABLE `clases` DISABLE KEYS */;
INSERT INTO `clases` VALUES (1,'Entrenamiento funcional avanzado','Sesión de entrenamiento de fuerza, resistencia y acondicionamiento físico.','2026-11-18','10:00:00',75,20,1,'CANCELADA','2026-11-10 03:44:05'),(2,'Entrenamiento de fuerza','Sesión de entrenamiento de fuerza para todos los niveles.','2026-11-20','09:00:00',60,10,1,'PROGRAMADA','2026-11-10 04:33:51'),(3,'Entreno Pierna','Ejercicios de Pierna','2026-11-14','10:00:00',70,25,1,'PROGRAMADA','2026-11-10 05:02:07');
/*!40000 ALTER TABLE `clases` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente_membresias`
--

DROP TABLE IF EXISTS `cliente_membresias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente_membresias` (
  `id_cliente_membresia` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `id_membresia` int NOT NULL,
  `fecha_inicio` date NOT NULL,
  `fecha_vencimiento` date NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_cliente_membresia`),
  KEY `fk_cliente_membresia_cliente` (`id_cliente`),
  KEY `fk_cliente_membresia_plan` (`id_membresia`),
  CONSTRAINT `fk_cliente_membresia_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_cliente_membresia_plan` FOREIGN KEY (`id_membresia`) REFERENCES `membresias` (`id_membresia`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_membresia_fechas` CHECK ((`fecha_vencimiento` >= `fecha_inicio`))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente_membresias`
--

LOCK TABLES `cliente_membresias` WRITE;
/*!40000 ALTER TABLE `cliente_membresias` DISABLE KEYS */;
INSERT INTO `cliente_membresias` VALUES (1,1,6,'2026-12-11','2027-01-24',1),(2,2,1,'2026-12-11','2027-01-09',0),(3,1,6,'2027-01-25','2027-03-10',1);
/*!40000 ALTER TABLE `cliente_membresias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente_rutinas`
--

DROP TABLE IF EXISTS `cliente_rutinas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente_rutinas` (
  `id_cliente_rutina` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `id_rutina` int NOT NULL,
  `fecha_asignacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_inicio` date NOT NULL,
  `fecha_fin` date NOT NULL,
  `observaciones` text,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_cliente_rutina`),
  KEY `fk_cliente_rutina_cliente` (`id_cliente`),
  KEY `fk_cliente_rutina_rutina` (`id_rutina`),
  CONSTRAINT `fk_cliente_rutina_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_cliente_rutina_rutina` FOREIGN KEY (`id_rutina`) REFERENCES `rutinas` (`id_rutina`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_cliente_rutina_fechas` CHECK ((`fecha_fin` >= `fecha_inicio`))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente_rutinas`
--

LOCK TABLES `cliente_rutinas` WRITE;
/*!40000 ALTER TABLE `cliente_rutinas` DISABLE KEYS */;
INSERT INTO `cliente_rutinas` VALUES (1,1,1,'2026-12-12 08:26:39','2026-12-12','2027-02-05','Realizar cuatro sesiones de entrenamiento semanales, respetando los períodos de recuperación entre sesiones. Mantener una técnica adecuada durante la ejecución de los ejercicios, incrementar progresivamente las cargas y comunicar al entrenador cualquier dificultad durante el programa.',0),(2,2,1,'2026-12-12 19:41:27','2026-12-12','2027-02-05','Programa de entrenamiento orientado al desarrollo de masa muscular y fuerza. Incrementar progresivamente las cargas y respetar los períodos de recuperación.',0),(3,1,1,'2026-12-12 19:56:52','2026-12-12','2027-02-05','Plan de ganancia muscular ',1);
/*!40000 ALTER TABLE `cliente_rutinas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `id_cliente` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int NOT NULL,
  PRIMARY KEY (`id_cliente`),
  UNIQUE KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `fk_cliente_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES (1,2),(2,4),(3,5);
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ejercicios`
--

DROP TABLE IF EXISTS `ejercicios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ejercicios` (
  `id_ejercicio` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text,
  `instrucciones` text,
  `nivel` varchar(30) NOT NULL,
  `imagen` varchar(255) DEFAULT NULL,
  `id_categoria` int NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_ejercicio`),
  KEY `fk_ejercicio_categoria` (`id_categoria`),
  CONSTRAINT `fk_ejercicio_categoria` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`)
) ENGINE=InnoDB AUTO_INCREMENT=136 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ejercicios`
--

LOCK TABLES `ejercicios` WRITE;
/*!40000 ALTER TABLE `ejercicios` DISABLE KEYS */;
INSERT INTO `ejercicios` VALUES (1,'Press de banca','Ejercicio de fuerza para desarrollar el pecho.','Acuéstate sobre el banco, baja la barra de forma controlada y empuja hasta extender los brazos.','Intermedio','press_banca.jpg',1,1),(2,'Sentadilla','Ejercicio compuesto para desarrollar piernas y glúteos.','Coloca los pies a la anchura de los hombros, flexiona las rodillas y vuelve a la posición inicial.','Intermedio','sentadilla.jpg',2,1),(3,'Dominadas','Ejercicio de tracción para fortalecer la espalda.','Sujeta la barra, eleva el cuerpo de forma controlada y desciende lentamente.','Avanzado','dominadas.jpg',3,1),(4,'Curl de bíceps','Ejercicio de aislamiento para fortalecer los bíceps.','Flexiona los codos manteniendo los brazos cerca del cuerpo y controla el descenso.','Principiante','curl_biceps.jpg',4,1),(5,'Burpees','Ejercicio cardiovascular de cuerpo completo.','Realiza una sentadilla, lleva los pies hacia atrás, vuelve a incorporarte y termina con un salto.','Principiante','burpees.jpg',5,1),(6,'Press inclinado','Ejercicio para desarrollar la región superior del pecho.','Ajusta el banco en posición inclinada y realiza el movimiento de empuje de manera controlada.','Intermedio','press_inclinado.jpg',1,1),(7,'Press militar con mancuernas','Ejercicio de fuerza para desarrollar los deltoides mediante un movimiento de empuje vertical.','Sentarse con la espalda apoyada, sostener las mancuernas a la altura de los hombros y extender los brazos hacia arriba de forma controlada.','Intermedio','press_militar.jpg',6,1),(8,'Abducción de cadera','Ejercicio de aislamiento para la musculatura lateral de la cadera.','Sentarse en la máquina de abductores y separar las piernas controlando el movimiento.','Principiante',NULL,9,1),(9,'Abducción de cadera en polea','Ejercicio unilateral para fortalecer los abductores de cadera.','Colocar una tobillera en la polea baja y separar la pierna lateralmente.','Intermedio',NULL,9,1),(10,'Aperturas con mancuernas','Ejercicio de aislamiento para los músculos pectorales.','Acostarse sobre un banco y abrir los brazos manteniendo una ligera flexión de los codos.','Intermedio',NULL,1,1),(11,'Aperturas en máquina Pec Deck','Ejercicio de aislamiento del pecho mediante resistencia guiada.','Ajustar el asiento y juntar los brazos frente al pecho de forma controlada.','Principiante',NULL,1,1),(12,'Aperturas inclinadas con mancuernas','Ejercicio de aislamiento para la región superior del pectoral.','Utilizar un banco inclinado y realizar aperturas controladas sin exceder un rango cómodo.','Intermedio',NULL,1,1),(13,'Belt squat','Ejercicio de sentadilla con carga aplicada mediante un cinturón.','Ajustar el cinturón de la máquina y descender flexionando las rodillas y las caderas.','Intermedio',NULL,7,1),(14,'Bicicleta estática','Ejercicio cardiovascular de bajo impacto.','Ajustar la altura del asiento y pedalear con una resistencia apropiada.','Principiante',NULL,5,1),(15,'Carrera en cinta','Ejercicio cardiovascular para mejorar la resistencia aeróbica.','Ajustar la velocidad de la cinta y mantener un ritmo de carrera adecuado al nivel físico.','Principiante',NULL,5,1),(16,'Cruce de poleas altas','Ejercicio de aislamiento del pectoral mediante cables.','Sujetar las poleas superiores y acercar las manos hacia adelante y abajo.','Intermedio',NULL,1,1),(17,'Cruce de poleas bajas','Ejercicio orientado a la porción superior del pectoral.','Sujetar las poleas inferiores y elevar las manos hacia adelante manteniendo los codos ligeramente flexionados.','Intermedio',NULL,1,1),(18,'Crunch abdominal','Ejercicio de flexión controlada del tronco.','Acostarse boca arriba y elevar ligeramente los hombros sin tirar del cuello.','Principiante',NULL,11,1),(19,'Crunch en máquina','Ejercicio guiado para fortalecer la musculatura abdominal.','Ajustar el asiento y realizar una flexión controlada del tronco.','Principiante',NULL,11,1),(20,'Crunch en polea','Ejercicio de flexión abdominal con resistencia mediante cable.','Arrodillarse frente a una polea alta y flexionar el tronco de forma controlada.','Intermedio',NULL,11,1),(21,'Curl concentrado','Ejercicio unilateral de aislamiento para bíceps.','Sentarse y apoyar el brazo contra el muslo antes de elevar la mancuerna.','Principiante',NULL,4,1),(22,'Curl de bíceps con barra recta','Ejercicio de flexión de codo para desarrollar los bíceps.','Sujetar la barra con agarre supino y flexionar los codos sin balancear el torso.','Principiante',NULL,4,1),(23,'Curl de bíceps con barra Z','Ejercicio para bíceps utilizando una barra de agarre angulado.','Sujetar la barra Z y elevarla mediante la flexión de los codos.','Principiante',NULL,4,1),(24,'Curl de bíceps en máquina','Ejercicio guiado para fortalecer los bíceps.','Ajustar el asiento y flexionar los codos manteniendo los brazos sobre los apoyos.','Principiante',NULL,4,1),(25,'Curl de bíceps en polea','Ejercicio de flexión de codo mediante resistencia de cable.','Sujetar la barra de la polea baja y flexionar los codos manteniendo el torso estable.','Principiante',NULL,4,1),(26,'Curl femoral acostado','Ejercicio de aislamiento de femorales en posición horizontal.','Acostarse sobre la máquina y flexionar las rodillas acercando el rodillo hacia los glúteos.','Principiante',NULL,8,1),(27,'Curl femoral sentado','Ejercicio guiado de flexión de rodilla para los femorales.','Ajustar los apoyos de la máquina y flexionar las rodillas llevando el rodillo hacia abajo.','Principiante',NULL,8,1),(28,'Curl femoral unilateral de pie','Ejercicio de aislamiento de femorales realizado individualmente.','Ajustar la máquina y flexionar una rodilla manteniendo la cadera estable.','Intermedio',NULL,8,1),(29,'Curl inclinado con mancuernas','Ejercicio de bíceps realizado sobre un banco inclinado.','Sentarse en un banco inclinado y flexionar los codos sin desplazar excesivamente los hombros.','Intermedio',NULL,4,1),(30,'Curl martillo','Ejercicio para bíceps, braquial y braquiorradial.','Sujetar las mancuernas con agarre neutro y flexionar los codos de forma controlada.','Principiante',NULL,4,1),(31,'Curl nórdico','Ejercicio de alta exigencia para fortalecer los femorales.','Fijar los tobillos y descender el torso lentamente utilizando asistencia cuando sea necesario.','Avanzado',NULL,8,1),(32,'Curl predicador','Ejercicio de aislamiento para bíceps con apoyo de los brazos.','Apoyar los brazos sobre el banco predicador y flexionar los codos sin perder el control.','Intermedio',NULL,4,1),(33,'Dead bug','Ejercicio de coordinación y estabilidad abdominal.','Acostarse boca arriba y extender alternativamente un brazo y la pierna contraria manteniendo el control lumbar.','Principiante',NULL,11,1),(34,'Dominadas agarre neutro','Ejercicio de tracción vertical utilizando un agarre paralelo.','Sujetar las barras paralelas y elevar el cuerpo sin utilizar impulso excesivo.','Avanzado',NULL,3,1),(35,'Dominadas agarre supino','Ejercicio de tracción vertical con peso corporal y participación de bíceps.','Sujetar la barra con las palmas hacia el cuerpo y elevarse de forma controlada.','Avanzado',NULL,3,1),(36,'Dominadas asistidas en máquina','Ejercicio de tracción vertical con asistencia regulable.','Seleccionar la asistencia adecuada y elevar el cuerpo mediante la flexión de los codos.','Principiante',NULL,3,1),(37,'Elevación de pantorrillas de pie','Ejercicio de flexión plantar para desarrollar los gastrocnemios.','Elevar los talones de forma controlada y descender dentro de un rango cómodo.','Principiante',NULL,10,1),(38,'Elevación de pantorrillas en prensa','Ejercicio de flexión plantar utilizando una prensa de piernas.','Colocar la parte anterior de los pies sobre una zona segura de la plataforma y realizar la flexión plantar.','Intermedio',NULL,10,1),(39,'Elevación de pantorrillas en Smith','Ejercicio de pantorrillas utilizando una barra de trayectoria guiada.','Colocar la barra sobre los hombros y elevar los talones manteniendo el equilibrio.','Intermedio',NULL,10,1),(40,'Elevación de pantorrillas sentado','Ejercicio de flexión plantar con énfasis en el músculo sóleo.','Ajustar el apoyo sobre los muslos y elevar los talones sin utilizar impulso.','Principiante',NULL,10,1),(41,'Elevación de piernas acostado','Ejercicio para fortalecer el abdomen y controlar la posición de la pelvis.','Acostarse boca arriba y elevar las piernas evitando arquear excesivamente la zona lumbar.','Intermedio',NULL,11,1),(42,'Elevación de rodillas colgado','Ejercicio abdominal realizado en suspensión.','Sujetarse de una barra y elevar las rodillas hacia el torso sin balancearse.','Intermedio',NULL,11,1),(43,'Elevación unilateral de pantorrillas','Ejercicio de flexión plantar realizado con una pierna.','Apoyarse sobre un pie y elevar el talón utilizando un soporte estable para mantener el equilibrio.','Principiante',NULL,10,1),(44,'Elevaciones frontales','Ejercicio de aislamiento para el deltoides anterior.','Elevar las mancuernas hacia adelante hasta la altura aproximada de los hombros.','Principiante',NULL,6,1),(45,'Elevaciones laterales','Ejercicio de aislamiento para el deltoides lateral.','Elevar las mancuernas hacia los lados hasta una altura cómoda y descender lentamente.','Principiante',NULL,6,1),(46,'Elevaciones laterales en máquina','Ejercicio guiado de aislamiento para el deltoides lateral.','Ajustar los apoyos de la máquina y elevar los brazos de manera controlada.','Principiante',NULL,6,1),(47,'Elevaciones laterales en polea','Ejercicio para el deltoides lateral con resistencia mediante cable.','Sujetar la polea baja y elevar el brazo lateralmente sin balancear el cuerpo.','Intermedio',NULL,6,1),(48,'Elíptica','Ejercicio cardiovascular de bajo impacto que involucra el tren superior e inferior.','Colocar los pies sobre los pedales y realizar movimientos continuos manteniendo una postura estable.','Principiante',NULL,5,1),(49,'Extensión de cuádriceps','Ejercicio de aislamiento para la musculatura anterior del muslo.','Ajustar el rodillo sobre la parte inferior de las piernas y extender las rodillas de forma controlada.','Principiante',NULL,7,1),(50,'Extensión de tríceps con cuerda','Ejercicio de aislamiento de tríceps mediante cuerda y polea.','Extender los codos hacia abajo y separar ligeramente los extremos de la cuerda.','Principiante',NULL,4,1),(51,'Extensión de tríceps en máquina','Ejercicio guiado para fortalecer los tríceps.','Ajustar los apoyos y extender los codos siguiendo la trayectoria de la máquina.','Principiante',NULL,4,1),(52,'Extensión de tríceps en polea','Ejercicio de aislamiento para desarrollar los tríceps.','Sujetar la barra de la polea alta y extender los codos manteniendo los brazos cerca del torso.','Principiante',NULL,4,1),(53,'Extensión de tríceps sobre la cabeza','Ejercicio de extensión de codo con los brazos elevados.','Sujetar una mancuerna sobre la cabeza, flexionar los codos y regresar de forma controlada.','Intermedio',NULL,4,1),(54,'Extensión unilateral de cuádriceps','Ejercicio de aislamiento de cuádriceps realizado con una pierna.','Ajustar la máquina y extender una rodilla a la vez controlando el descenso.','Principiante',NULL,7,1),(55,'Extensión unilateral de tríceps en polea','Ejercicio unilateral de aislamiento para tríceps.','Sujetar una empuñadura individual y extender el codo sin desplazar el brazo.','Principiante',NULL,4,1),(56,'Face pull','Ejercicio de tracción para deltoides posteriores y musculatura escapular.','Sujetar una cuerda en polea alta y llevarla hacia el rostro separando las manos.','Intermedio',NULL,6,1),(57,'Flexiones de pecho','Ejercicio de empuje utilizando el peso corporal.','Colocar las manos sobre el suelo, mantener el cuerpo alineado y flexionar los codos antes de regresar.','Principiante',NULL,1,1),(58,'Fondos para pecho','Ejercicio compuesto con peso corporal para pecho y tríceps.','Sujetarse de las barras paralelas, inclinar ligeramente el torso y descender dentro de un rango cómodo.','Avanzado',NULL,1,1),(59,'Fondos para tríceps','Ejercicio compuesto con peso corporal orientado a los tríceps.','Sujetarse de las barras paralelas, mantener el torso relativamente vertical y flexionar los codos.','Avanzado',NULL,4,1),(60,'Hip thrust','Ejercicio de extensión de cadera para desarrollar los glúteos.','Apoyar la parte superior de la espalda sobre un banco y elevar las caderas sin hiperextender la zona lumbar.','Intermedio',NULL,9,1),(61,'Hip thrust en máquina','Ejercicio guiado de extensión de cadera para glúteos.','Ajustar el apoyo de la máquina sobre la pelvis y elevar las caderas de manera controlada.','Principiante',NULL,9,1),(62,'Hiperextensiones para glúteos','Ejercicio de extensión de cadera sobre un banco de hiperextensiones.','Ajustar el apoyo por debajo de la cadera y elevar el torso hasta una posición alineada.','Intermedio',NULL,9,1),(63,'Jalón al pecho','Ejercicio de tracción vertical para desarrollar los dorsales.','Sujetar la barra de la polea y llevarla hacia la parte superior del pecho sin balancear el torso.','Principiante',NULL,3,1),(64,'Jalón al pecho agarre cerrado','Ejercicio de tracción vertical con agarre estrecho.','Sujetar el accesorio cerrado y llevarlo hacia el pecho controlando el regreso.','Principiante',NULL,3,1),(65,'Jalón al pecho agarre supino','Ejercicio para dorsales con participación de los bíceps.','Sujetar la barra con las palmas hacia el cuerpo y llevarla hacia el pecho.','Intermedio',NULL,3,1),(66,'Pájaros con mancuernas','Ejercicio orientado al desarrollo del deltoides posterior.','Inclinar el torso y abrir los brazos lateralmente manteniendo los codos ligeramente flexionados.','Intermedio',NULL,6,1),(67,'Patada de glúteo en polea','Ejercicio unilateral de extensión de cadera mediante cable.','Colocar una tobillera y extender la pierna hacia atrás sin arquear excesivamente la espalda.','Principiante',NULL,9,1),(68,'Pec Deck inverso','Ejercicio guiado para fortalecer los deltoides posteriores.','Sentarse frente al respaldo de la máquina y abrir los brazos hacia los lados.','Principiante',NULL,6,1),(69,'Peso muerto rumano','Ejercicio de bisagra de cadera para femorales y glúteos.','Mantener las rodillas ligeramente flexionadas y desplazar las caderas hacia atrás con la barra cerca del cuerpo.','Intermedio',NULL,8,1),(70,'Peso muerto rumano con mancuernas','Variante de bisagra de cadera realizada con mancuernas.','Descender las mancuernas cerca de las piernas desplazando las caderas hacia atrás.','Intermedio',NULL,8,1),(71,'Peso muerto rumano en Smith','Ejercicio de bisagra de cadera con barra de trayectoria guiada.','Ajustar la posición de los pies y descender la barra mediante una flexión controlada de cadera.','Intermedio',NULL,8,1),(72,'Peso muerto rumano unilateral','Ejercicio unilateral para femorales, glúteos y estabilidad.','Apoyarse sobre una pierna e inclinar el torso mediante una bisagra de cadera.','Avanzado',NULL,8,1),(73,'Plancha abdominal','Ejercicio isométrico para fortalecer la estabilidad del tronco.','Apoyar los antebrazos y los pies sobre el suelo manteniendo el cuerpo alineado.','Principiante',NULL,11,1),(74,'Plancha lateral','Ejercicio isométrico para fortalecer los músculos oblicuos.','Apoyarse sobre un antebrazo y mantener la cadera elevada con el cuerpo alineado.','Intermedio',NULL,11,1),(75,'Prensa de piernas','Ejercicio compuesto en máquina para fortalecer el tren inferior.','Colocar los pies sobre la plataforma y flexionar las rodillas manteniendo la pelvis apoyada.','Principiante',NULL,7,1),(76,'Prensa horizontal','Ejercicio guiado de empuje horizontal con las piernas.','Ajustar el asiento y empujar la plataforma sin bloquear bruscamente las rodillas.','Principiante',NULL,7,1),(77,'Prensa unilateral','Ejercicio de prensa realizado individualmente con cada pierna.','Colocar un pie sobre la plataforma y realizar el movimiento manteniendo la pelvis estable.','Intermedio',NULL,7,1),(78,'Press Arnold','Variante de press con mancuernas que incorpora rotación de los brazos.','Iniciar con las palmas hacia el cuerpo y rotarlas progresivamente durante el empuje.','Intermedio',NULL,6,1),(79,'Press de banca agarre cerrado','Ejercicio compuesto de empuje con énfasis en los tríceps.','Utilizar un agarre moderadamente estrecho y bajar la barra hacia el pecho antes de empujar.','Intermedio',NULL,4,1),(80,'Press de hombros en máquina','Ejercicio guiado para fortalecer los deltoides.','Ajustar el asiento y empujar las empuñaduras hacia arriba de forma controlada.','Principiante',NULL,6,1),(81,'Press de pecho en máquina','Ejercicio guiado para fortalecer el pectoral.','Ajustar el asiento, sujetar las empuñaduras y empujar hacia adelante sin bloquear bruscamente los codos.','Principiante',NULL,1,1),(82,'Press declinado con barra','Ejercicio de empuje orientado a la región inferior del pectoral.','Colocarse en un banco declinado, bajar la barra de forma controlada y empujar hacia arriba.','Intermedio',NULL,1,1),(83,'Press francés con barra Z','Ejercicio de aislamiento para fortalecer los tríceps.','Acostarse sobre un banco y flexionar los codos para bajar la barra antes de extenderlos.','Intermedio',NULL,4,1),(84,'Press inclinado con mancuernas','Ejercicio enfocado en la porción superior del pectoral.','Ajustar el banco en posición inclinada, bajar las mancuernas hacia el pecho y extender los brazos.','Intermedio',NULL,1,1),(85,'Press inclinado en máquina','Ejercicio guiado para estimular la parte superior del pecho.','Ajustar el asiento y empujar las empuñaduras siguiendo la trayectoria de la máquina.','Principiante',NULL,1,1),(86,'Press militar con barra','Ejercicio compuesto para desarrollar los deltoides y tríceps.','Sujetar la barra a la altura de los hombros y empujarla sobre la cabeza manteniendo el tronco estable.','Intermedio',NULL,6,1),(87,'Press Pallof','Ejercicio de resistencia a la rotación para fortalecer el tronco.','Colocarse lateralmente a una polea y extender los brazos sin permitir que el torso gire.','Intermedio',NULL,11,1),(88,'Press plano con mancuernas','Ejercicio compuesto para desarrollar los músculos pectorales.','Acostarse sobre un banco plano, bajar las mancuernas de forma controlada y empujarlas hacia arriba.','Intermedio',NULL,1,1),(89,'Puente de glúteos','Ejercicio de extensión de cadera realizado sobre el suelo.','Acostarse boca arriba con las rodillas flexionadas y elevar la pelvis.','Principiante',NULL,9,1),(90,'Pullover con mancuerna','Ejercicio para estimular los dorsales y otros músculos del tren superior.','Acostarse sobre un banco y desplazar la mancuerna detrás de la cabeza dentro de un rango cómodo.','Intermedio',NULL,3,1),(91,'Pullover en polea','Ejercicio de aislamiento para los dorsales.','Mantener los brazos ligeramente flexionados y llevar la barra desde arriba hacia los muslos.','Intermedio',NULL,3,1),(92,'Remo con barra','Ejercicio compuesto para desarrollar el grosor de la espalda.','Inclinar el torso mediante una bisagra de cadera y llevar la barra hacia el abdomen manteniendo la espalda estable.','Intermedio',NULL,3,1),(93,'Remo con pecho apoyado','Ejercicio de espalda que reduce la demanda de estabilización lumbar.','Apoyar el pecho sobre un banco inclinado y elevar las mancuernas hacia el torso.','Intermedio',NULL,3,1),(94,'Remo en máquina','Ejercicio guiado para fortalecer la espalda media.','Ajustar el asiento y llevar las empuñaduras hacia el torso manteniendo el pecho estable.','Principiante',NULL,3,1),(95,'Remo en polea','Ejercicio de tracción horizontal mediante cables.','Sentarse con el torso estable y llevar el agarre hacia el abdomen.','Principiante',NULL,3,1),(96,'Remo ergómetro','Ejercicio cardiovascular que involucra piernas, espalda y brazos.','Impulsarse primero con las piernas y completar la tracción con el torso y los brazos.','Intermedio',NULL,5,1),(97,'Remo T','Ejercicio de tracción horizontal para dorsales y espalda media.','Sujetar el agarre de la máquina o barra T y llevarlo hacia el torso de forma controlada.','Intermedio',NULL,3,1),(98,'Remo unilateral con mancuerna','Ejercicio unilateral para desarrollar los dorsales.','Apoyarse sobre un banco y elevar la mancuerna hacia la cadera sin girar excesivamente el torso.','Intermedio',NULL,3,1),(99,'Rueda abdominal','Ejercicio de estabilidad abdominal mediante una rueda de entrenamiento.','Desde una posición de rodillas, desplazar la rueda hacia adelante manteniendo el control del tronco.','Avanzado',NULL,11,1),(100,'Salto de cuerda','Ejercicio cardiovascular para mejorar la coordinación y resistencia.','Girar la cuerda mediante las muñecas y realizar saltos pequeños y controlados.','Intermedio',NULL,5,1),(101,'Sentadilla búlgara','Ejercicio unilateral para cuádriceps y glúteos.','Apoyar el pie posterior sobre un banco y descender flexionando la pierna delantera.','Intermedio',NULL,7,1),(102,'Sentadilla frontal','Ejercicio compuesto con barra colocada en la parte anterior de los hombros.','Mantener los codos elevados y descender mediante la flexión de rodillas y caderas.','Avanzado',NULL,7,1),(103,'Sentadilla goblet','Ejercicio de sentadilla sosteniendo una mancuerna frente al pecho.','Sujetar la mancuerna cerca del pecho y descender manteniendo una posición estable.','Principiante',NULL,7,1),(104,'Sentadilla hack','Ejercicio compuesto en máquina para desarrollar los cuádriceps.','Apoyar la espalda en la máquina, flexionar las rodillas y regresar mediante la extensión de las piernas.','Intermedio',NULL,7,1),(105,'Sentadilla Safety Bar','Variante de sentadilla utilizando una barra de seguridad.','Colocar la barra acolchada sobre los hombros y realizar una sentadilla manteniendo el tronco estable.','Intermedio',NULL,7,1),(106,'Sentadilla Smith','Variante de sentadilla realizada con una barra de trayectoria guiada.','Colocar la barra sobre la parte superior de la espalda y realizar una sentadilla controlada.','Intermedio',NULL,7,1),(107,'Step up con mancuernas','Ejercicio unilateral de subida a plataforma para glúteos y piernas.','Colocar un pie sobre una plataforma estable y elevar el cuerpo mediante la pierna apoyada.','Intermedio',NULL,9,1),(135,'Remo unilateral en polea baja','Ejercicio unilateral de tracción horizontal orientado al fortalecimiento del dorsal ancho, los romboides y la musculatura de la espalda media. Permite trabajar cada lado de forma independiente y mejorar el control muscular.','1. Coloca un agarre individual en la polea baja.\r\n2. Adopta una posición estable y mantén la columna neutra.\r\n3. Sujeta el agarre con una mano.\r\n4. Lleva el codo hacia atrás de manera controlada.\r\n5. Evita la rotación excesiva del torso.\r\n6. Regresa lentamente a la posición inicial.\r\n7. Repite el movimiento con el brazo contrario.','Intermedio',NULL,3,1);
/*!40000 ALTER TABLE `ejercicios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `entrenadores`
--

DROP TABLE IF EXISTS `entrenadores`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `entrenadores` (
  `id_entrenador` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int NOT NULL,
  PRIMARY KEY (`id_entrenador`),
  UNIQUE KEY `id_usuario` (`id_usuario`),
  CONSTRAINT `fk_entrenador_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `entrenadores`
--

LOCK TABLES `entrenadores` WRITE;
/*!40000 ALTER TABLE `entrenadores` DISABLE KEYS */;
INSERT INTO `entrenadores` VALUES (1,3),(2,6);
/*!40000 ALTER TABLE `entrenadores` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membresias`
--

DROP TABLE IF EXISTS `membresias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membresias` (
  `id_membresia` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text,
  `precio` decimal(10,2) NOT NULL,
  `duracion_dias` int NOT NULL,
  `beneficios` text,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_membresia`),
  UNIQUE KEY `nombre` (`nombre`),
  CONSTRAINT `chk_membresia_duracion` CHECK ((`duracion_dias` > 0)),
  CONSTRAINT `chk_membresia_precio` CHECK ((`precio` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membresias`
--

LOCK TABLES `membresias` WRITE;
/*!40000 ALTER TABLE `membresias` DISABLE KEYS */;
INSERT INTO `membresias` VALUES (1,'Basico','Plan mensual de acceso general al gimnasio.',18000.00,30,'Acceso a maquinas y areas de entrenamiento.',1),(2,'Premium','Plan mensual con beneficios adicionales.',28000.00,30,'Acceso ilimitado, clases grupales y asesoria de entrenadores.',1),(3,'Anual','Plan de entrenamiento con vigencia de un año.',220000.00,365,'Acceso ilimitado, clases grupales y seguimiento personalizado.',1),(4,'Estudiante','Plan mensual especial para estudiantes.',15000.00,30,'Acceso a instalaciones y equipos de entrenamiento.',1),(5,'Familiar','Plan mensual con beneficios orientados a familias.',45000.00,30,'Acceso a instalaciones y clases grupales.',1),(6,'Premium Plus','Plan avanzado de entrenamiento, acondicionamiento físico y seguimiento personalizado.',38000.00,45,'Acceso ilimitado al gimnasio, clases grupales, asesoría personalizada, evaluación física y seguimiento de progreso.',1);
/*!40000 ALTER TABLE `membresias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservas`
--

DROP TABLE IF EXISTS `reservas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reservas` (
  `id_reserva` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `id_clase` int NOT NULL,
  `fecha_reserva` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `estado` varchar(20) NOT NULL DEFAULT 'PENDIENTE',
  PRIMARY KEY (`id_reserva`),
  KEY `fk_reserva_cliente` (`id_cliente`),
  KEY `fk_reserva_clase` (`id_clase`),
  CONSTRAINT `fk_reserva_clase` FOREIGN KEY (`id_clase`) REFERENCES `clases` (`id_clase`),
  CONSTRAINT `fk_reserva_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
  CONSTRAINT `chk_reserva_estado` CHECK ((`estado` in (_utf8mb4'PENDIENTE',_utf8mb4'CONFIRMADA',_utf8mb4'RECHAZADA',_utf8mb4'CANCELADA')))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservas`
--

LOCK TABLES `reservas` WRITE;
/*!40000 ALTER TABLE `reservas` DISABLE KEYS */;
INSERT INTO `reservas` VALUES (1,1,2,'2026-11-10 04:35:28','CONFIRMADA'),(2,1,3,'2026-11-10 05:02:42','RECHAZADA');
/*!40000 ALTER TABLE `reservas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) NOT NULL,
  `descripcion` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMINISTRADOR','Gestion general del sistema'),(2,'ENTRENADOR','Gestion de rutinas y ejercicios'),(3,'CLIENTE','Consulta de rutinas y membresias');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rutina_ejercicios`
--

DROP TABLE IF EXISTS `rutina_ejercicios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rutina_ejercicios` (
  `id_rutina_ejercicio` int NOT NULL AUTO_INCREMENT,
  `id_rutina` int NOT NULL,
  `id_ejercicio` int NOT NULL,
  `dia` int NOT NULL,
  `orden` int NOT NULL DEFAULT '1',
  `series` int NOT NULL,
  `repeticiones` varchar(30) NOT NULL,
  `descanso_segundos` int NOT NULL DEFAULT '60',
  `observaciones` text,
  PRIMARY KEY (`id_rutina_ejercicio`),
  UNIQUE KEY `uq_rutina_dia_orden` (`id_rutina`,`dia`,`orden`),
  KEY `fk_rutina_ejercicio_ejercicio` (`id_ejercicio`),
  CONSTRAINT `fk_rutina_ejercicio_ejercicio` FOREIGN KEY (`id_ejercicio`) REFERENCES `ejercicios` (`id_ejercicio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_rutina_ejercicio_rutina` FOREIGN KEY (`id_rutina`) REFERENCES `rutinas` (`id_rutina`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_rutina_ejercicio_descanso` CHECK ((`descanso_segundos` between 0 and 600)),
  CONSTRAINT `chk_rutina_ejercicio_dia` CHECK ((`dia` between 1 and 7)),
  CONSTRAINT `chk_rutina_ejercicio_orden` CHECK ((`orden` > 0)),
  CONSTRAINT `chk_rutina_ejercicio_series` CHECK ((`series` between 1 and 30))
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rutina_ejercicios`
--

LOCK TABLES `rutina_ejercicios` WRITE;
/*!40000 ALTER TABLE `rutina_ejercicios` DISABLE KEYS */;
INSERT INTO `rutina_ejercicios` VALUES (1,1,1,1,1,3,'8-12',120,'Mantener una ejecución controlada, retracción escapular y una técnica adecuada durante todas las repeticiones.'),(2,1,63,1,2,3,'8-12',120,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(3,1,92,1,3,3,'8-12',120,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(4,1,86,1,4,3,'8-12',120,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(5,1,4,1,5,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(6,1,50,1,6,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(7,1,2,2,1,4,'6-10',180,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(8,1,69,2,2,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(9,1,75,2,3,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(10,1,27,2,4,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(11,1,49,2,5,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(12,1,40,1,7,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(13,1,6,3,1,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(14,1,3,3,2,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(15,1,30,3,3,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(16,1,52,3,4,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(17,1,104,4,1,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(18,1,60,4,2,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(19,1,101,4,3,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(20,1,26,4,4,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.'),(21,1,8,4,5,3,'10-12',60,'Mantener una técnica adecuada, controlar la ejecución del movimiento y respetar los tiempos de descanso establecidos.');
/*!40000 ALTER TABLE `rutina_ejercicios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rutinas`
--

DROP TABLE IF EXISTS `rutinas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rutinas` (
  `id_rutina` int NOT NULL AUTO_INCREMENT,
  `id_entrenador` int NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text,
  `objetivo` varchar(50) NOT NULL,
  `nivel` varchar(30) NOT NULL,
  `dias_semana` int NOT NULL,
  `duracion_semanas` int NOT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_rutina`),
  UNIQUE KEY `uq_rutina_entrenador_nombre` (`id_entrenador`,`nombre`),
  CONSTRAINT `fk_rutina_entrenador` FOREIGN KEY (`id_entrenador`) REFERENCES `entrenadores` (`id_entrenador`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_rutina_dias` CHECK ((`dias_semana` between 1 and 7)),
  CONSTRAINT `chk_rutina_duracion` CHECK ((`duracion_semanas` between 1 and 52))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rutinas`
--

LOCK TABLES `rutinas` WRITE;
/*!40000 ALTER TABLE `rutinas` DISABLE KEYS */;
INSERT INTO `rutinas` VALUES (1,1,'Hipertrofia Upper / Lower','Programa de entrenamiento de cuatro días semanales orientado al desarrollo de masa muscular y fuerza, mediante una distribución equilibrada del tren superior e inferior.','HIPERTROFIA','INTERMEDIO',4,8,'2026-12-11 23:02:41',1);
/*!40000 ALTER TABLE `rutinas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(80) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `contrasena` varchar(255) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  `id_rol` int NOT NULL,
  `fecha_registro` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `correo` (`correo`),
  KEY `fk_usuario_rol` (`id_rol`),
  CONSTRAINT `fk_usuario_rol` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,'Administrador','Fidness','admin@fidness.com','$2a$10$iX8Yp0LneW7MVvu7Q2R.veElxe2J5GbOt49EQYRFjc8nNyRoFz09S','88888888',NULL,1,1,'2026-11-09 14:46:11'),(2,'Carlos Alberto','Rodríguez López','carlos.prueba@fidness.com','$2a$10$GnuX9iUIc1buPDdAm3zB/uqaOJ2MbWTEpe8hrhihpNV54slfj9NoG','88881122','2000-06-15',1,3,'2026-11-10 00:44:47'),(3,'Andrés Felipe','Martínez Vargas','andres.prueba@fidness.com','$2a$10$jLL2UBZ0sLi8ekUO/OECNe8KWfc20AvvUIKbReV3kEJ0g3PD0rh5i','87779900','1995-03-12',1,2,'2026-11-10 01:41:45'),(4,'Luis','Rivero Fallas','luis@prueba.com','$2a$10$5EvOUVpJ9N/L4T.P5k5COu/axiPjvRZouBUxNy7EUUXh7yy3.oiWy','12345678','2002-03-12',1,3,'2026-11-10 06:18:12'),(5,'María Fernanda','Solano Vargas','maria.prueba@fidness.com','$2a$10$cX840swjQ11KDuzVBRXOJOC370v5jL8KmerILOBPFVNn9IvYY8j/m','8888-7744','1998-06-05',1,3,'2026-12-12 22:02:30'),(6,'Daniel Alejandro','Jiménez Castro','daniel.prueba@fidness.com','$2a$10$xd4Bc0VA/BOT3eXYn.K0TehOJ0qi2kR7bjt32a02GevXU2yEo.GtW','8666-5544','1995-08-20',1,2,'2026-12-12 22:14:02');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-12 19:26:01
