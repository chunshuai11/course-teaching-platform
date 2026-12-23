-- MySQL dump 10.13  Distrib 5.7.24, for Win64 (x86_64)
--
-- Host: localhost    Database: teaching_platform
-- ------------------------------------------------------
-- Server version	5.7.24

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
-- Current Database: `teaching_platform`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `teaching_platform` /*!40100 DEFAULT CHARACTER SET utf8 */;

USE `teaching_platform`;

--
-- Table structure for table `ai_message`
--

DROP TABLE IF EXISTS `ai_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ai_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `session_id` bigint(20) NOT NULL,
  `role` varchar(20) NOT NULL COMMENT 'user/assistant',
  `content` mediumtext,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COMMENT='AI消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_message`
--

LOCK TABLES `ai_message` WRITE;
/*!40000 ALTER TABLE `ai_message` DISABLE KEYS */;
INSERT INTO `ai_message` VALUES (1,1,'user','帮我解析一下作业一','2026-12-23 16:04:58'),(2,1,'assistant','📚 作业解析：作业一：Java基础编程练习\n\n【涉及知识点】\n· 基本语法与数据类型\n· 运算符与流程控制\n\n【解题思路建议】\n1. 先通读作业要求，明确输入输出或交付物；\n2. 拆解问题为若干子问题逐个击破；\n3. 完成初稿后自查边界情况。','2026-12-23 16:04:58'),(3,2,'user','???????????','2026-12-23 16:05:35'),(4,2,'assistant','抱歉，我暂时没有找到与「???????????」直接相关的内容。\n\n你可以尝试：\n· 输入具体知识点名称，如\"排序算法\"、\"HTTP协议\"\n· 在作业页面点击\"AI解析\"，让我自动分析作业题目\n· 换一种说法描述你的问题','2026-12-23 16:05:35'),(5,3,'assistant','📚 作业解析：作业一：Java基础编程练习\n\n所属课程：Java程序设计\n截止时间：2026-12-28T16:04:45\n\n【作业要求】\n作业要求1. 完成教材第一章课后习题第1-5题；2. 编写程序：从键盘输入两个整数，输出它们的和（在实验模块提交验证）；3. 编写程序：输出1~100之间所有能被3整除的数。提交说明：将代码与运行结果截图整理后提交。\n\n【涉及知识点】\n· 基本语法与数据类型：关键字、标识符、8种基本数据类型与引用类型\n· 运算符与流程控制：算术/关系/逻辑运算符，if/switch/循环语句\n\n【相关练习题】(可参考解题方法)\n1. Java中用于定义常量的关键字是？\n   解析：final修饰的变量为常量，一旦赋值不可修改。\n2. 下列哪个不是Java的基本数据类型？\n   解析：String是引用类型，位于java.lang包；int/boolean/double都是基本类型。\n3. Java中用于定义类的关键字是____。\n   解析：class关键字用于声明类。\n\n【解题思路建议】\n1. 先通读作业要求，明确输入输出或交付物；\n2. 拆解问题为若干子问题，对应上述知识点逐个击破；\n3. 完成初稿后对照题目要求自查，注意边界情况；\n4. 如有编程题，可到\"实验在线评测\"模块提交代码自动验证。\n','2026-12-23 16:05:35'),(6,4,'user','讲讲基本语法与数据类型','2026-12-23 16:06:24'),(7,4,'assistant','📖 知识点：基本语法与数据类型\n\n关键字、标识符、8种基本数据类型与引用类型\n\n【相关题目】\n1. Java中用于定义常量的关键字是？\n   解析：final修饰的变量为常量，一旦赋值不可修改。\n2. 下列哪个不是Java的基本数据类型？\n   解析：String是引用类型，位于java.lang包；int/boolean/double都是基本类型。\n','2026-12-23 16:06:24'),(8,4,'user','什么是继承与多态？','2026-12-23 16:06:24'),(9,4,'assistant','📖 知识点：继承与多态\n\n继承、方法重写、多态、Object类\n\n【相关题目】\n1. Object类的equals方法默认比较的是？\n   解析：Object的equals默认使用==比较引用地址，需要按值比较时应重写。\n2. 简述方法重载(Overload)和方法重写(Override)的区别。\n   解析：从定义位置、方法签名、多态类型三方面作答。\n','2026-12-23 16:06:24');
/*!40000 ALTER TABLE `ai_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_session`
--

DROP TABLE IF EXISTS `ai_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ai_session` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `student_id` bigint(20) NOT NULL,
  `title` varchar(200) DEFAULT '新会话',
  `course_id` bigint(20) DEFAULT NULL,
  `homework_id` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='AI会话表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_session`
--

LOCK TABLES `ai_session` WRITE;
/*!40000 ALTER TABLE `ai_session` DISABLE KEYS */;
INSERT INTO `ai_session` VALUES (1,4,'请教作业一的问题',1,NULL,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(2,4,'????',1,NULL,'2026-12-23 16:05:35','2026-12-23 16:05:36'),(3,4,'AI解析：作业一：Java基础编程练习',1,1,'2026-12-23 16:05:35','2026-12-23 16:05:35'),(4,6,'测试',1,NULL,'2026-12-23 16:06:24','2026-12-23 16:06:25');
/*!40000 ALTER TABLE `ai_session` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `class_student`
--

DROP TABLE IF EXISTS `class_student`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `class_student` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `class_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_class_student` (`class_id`,`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COMMENT='班级学生关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `class_student`
--

LOCK TABLES `class_student` WRITE;
/*!40000 ALTER TABLE `class_student` DISABLE KEYS */;
INSERT INTO `class_student` VALUES (1,1,4,'2026-12-23 16:04:46'),(2,1,5,'2026-12-23 16:04:46'),(3,1,6,'2026-12-23 16:04:46'),(4,1,7,'2026-12-23 16:04:47'),(5,1,8,'2026-12-23 16:04:47'),(6,1,9,'2026-12-23 16:04:47'),(7,1,10,'2026-12-23 16:04:48'),(8,1,11,'2026-12-23 16:04:48'),(9,1,12,'2026-12-23 16:04:48'),(10,1,13,'2026-12-23 16:04:48'),(11,2,14,'2026-12-23 16:04:49'),(12,2,15,'2026-12-23 16:04:49'),(13,2,16,'2026-12-23 16:04:49'),(14,2,17,'2026-12-23 16:04:50'),(15,2,18,'2026-12-23 16:04:50'),(16,2,19,'2026-12-23 16:04:50'),(17,2,20,'2026-12-23 16:04:51'),(18,2,21,'2026-12-23 16:04:51'),(19,2,22,'2026-12-23 16:04:51'),(20,2,23,'2026-12-23 16:04:51'),(21,3,24,'2026-12-23 16:04:52'),(22,3,25,'2026-12-23 16:04:52'),(23,3,26,'2026-12-23 16:04:52'),(24,3,27,'2026-12-23 16:04:53'),(25,3,28,'2026-12-23 16:04:53'),(26,3,29,'2026-12-23 16:04:53'),(27,3,30,'2026-12-23 16:04:53'),(28,3,31,'2026-12-23 16:04:54'),(29,3,32,'2026-12-23 16:04:54'),(30,3,33,'2026-12-23 16:04:54'),(31,4,34,'2026-12-23 16:04:55'),(32,4,35,'2026-12-23 16:04:55'),(33,4,36,'2026-12-23 16:04:55'),(34,4,37,'2026-12-23 16:04:55'),(35,4,38,'2026-12-23 16:04:56'),(36,4,39,'2026-12-23 16:04:56'),(37,4,40,'2026-12-23 16:04:56'),(38,4,41,'2026-12-23 16:04:57'),(39,4,42,'2026-12-23 16:04:57'),(40,4,43,'2026-12-23 16:04:57');
/*!40000 ALTER TABLE `class_student` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clazz`
--

DROP TABLE IF EXISTS `clazz`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `clazz` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '班级名称',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级 如2024级',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `head_teacher_id` bigint(20) DEFAULT NULL COMMENT '班主任',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='班级表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clazz`
--

LOCK TABLES `clazz` WRITE;
/*!40000 ALTER TABLE `clazz` DISABLE KEYS */;
INSERT INTO `clazz` VALUES (1,'计算机科学与技术1班','2024级','计算机科学与技术',2,'2026-12-23 16:04:45'),(2,'计算机科学与技术2班','2024级','计算机科学与技术',2,'2026-12-23 16:04:45'),(3,'软件工程1班','2023级','软件工程',3,'2026-12-23 16:04:45'),(4,'软件工程2班','2023级','软件工程',3,'2026-12-23 16:04:45');
/*!40000 ALTER TABLE `clazz` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course`
--

DROP TABLE IF EXISTS `course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `course` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '课程名称',
  `code` varchar(50) DEFAULT NULL COMMENT '课程编号',
  `teacher_id` bigint(20) DEFAULT NULL COMMENT '授课教师',
  `intro` mediumtext COMMENT '课程介绍(富文本)',
  `outline` mediumtext COMMENT '课程大纲',
  `status` varchar(20) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN开课 CLOSED结课',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_teacher` (`teacher_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='课程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course`
--

LOCK TABLES `course` WRITE;
/*!40000 ALTER TABLE `course` DISABLE KEYS */;
INSERT INTO `course` VALUES (1,'Java程序设计','CS101',2,'<h3>课程介绍</h3><p>本课程系统讲授Java语言基础、面向对象编程思想、集合框架与IO、异常处理等内容，通过大量编程实践培养学生的程序设计能力。</p>','<ol><li>Java语言基础</li><li>面向对象编程</li><li>集合框架与IO</li><li>异常处理与多线程</li></ol>','OPEN','2026-12-23 16:04:57','2026-12-23 16:04:57'),(2,'数据库原理','CS203',3,'<h3>课程介绍</h3><p>本课程讲授关系数据库基础理论、SQL语言、数据库设计与事务管理等核心知识，结合MySQL进行实践训练。</p>','<ol><li>关系数据库基础</li><li>SQL语言</li><li>数据库设计</li><li>事务管理</li></ol>','OPEN','2026-12-23 16:04:57','2026-12-23 16:04:57');
/*!40000 ALTER TABLE `course` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_class`
--

DROP TABLE IF EXISTS `course_class`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `course_class` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `class_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_class` (`course_id`,`class_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='课程班级关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_class`
--

LOCK TABLES `course_class` WRITE;
/*!40000 ALTER TABLE `course_class` DISABLE KEYS */;
INSERT INTO `course_class` VALUES (1,1,1),(2,1,2),(3,2,3),(4,2,4);
/*!40000 ALTER TABLE `course_class` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exam`
--

DROP TABLE IF EXISTS `exam`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `exam` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `duration` int(11) NOT NULL DEFAULT '60' COMMENT '时长(分钟)',
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `total_score` decimal(6,1) DEFAULT '100.0',
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='考试表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exam`
--

LOCK TABLES `exam` WRITE;
/*!40000 ALTER TABLE `exam` DISABLE KEYS */;
INSERT INTO `exam` VALUES (1,1,'Java程序设计期中测验',90,'2026-12-23 15:04:45','2026-12-23 18:04:45',60.0,2,'2026-12-23 16:04:58'),(2,2,'数据库原理期末测验',60,'2026-12-20 16:04:45','2026-12-22 16:04:45',40.0,3,'2026-12-23 16:04:58');
/*!40000 ALTER TABLE `exam` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exam_class`
--

DROP TABLE IF EXISTS `exam_class`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `exam_class` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `exam_id` bigint(20) NOT NULL,
  `class_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_class` (`exam_id`,`class_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='考试班级关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exam_class`
--

LOCK TABLES `exam_class` WRITE;
/*!40000 ALTER TABLE `exam_class` DISABLE KEYS */;
INSERT INTO `exam_class` VALUES (1,1,1),(2,1,2),(3,2,3),(4,2,4);
/*!40000 ALTER TABLE `exam_class` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exam_question`
--

DROP TABLE IF EXISTS `exam_question`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `exam_question` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `exam_id` bigint(20) NOT NULL,
  `question_id` bigint(20) NOT NULL,
  `score` decimal(6,1) NOT NULL DEFAULT '5.0' COMMENT '该题分值',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_question` (`exam_id`,`question_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COMMENT='考试题目表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exam_question`
--

LOCK TABLES `exam_question` WRITE;
/*!40000 ALTER TABLE `exam_question` DISABLE KEYS */;
INSERT INTO `exam_question` VALUES (1,1,1,5.0),(2,1,2,5.0),(3,1,3,5.0),(4,1,4,5.0),(5,1,5,5.0),(6,1,6,5.0),(7,1,7,5.0),(8,1,9,5.0),(9,1,10,5.0),(10,1,12,15.0),(11,2,16,4.0),(12,2,17,4.0),(13,2,18,4.0),(14,2,19,4.0),(15,2,21,4.0),(16,2,22,4.0),(17,2,23,16.0);
/*!40000 ALTER TABLE `exam_question` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exam_record`
--

DROP TABLE IF EXISTS `exam_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `exam_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `exam_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `answers` text COMMENT '答案JSON',
  `objective_score` decimal(6,1) DEFAULT NULL COMMENT '客观题得分',
  `final_score` decimal(6,1) DEFAULT NULL COMMENT '最终得分',
  `status` varchar(20) NOT NULL DEFAULT 'IN_PROGRESS' COMMENT 'IN_PROGRESS/SUBMITTED/GRADED',
  `start_time` datetime DEFAULT NULL,
  `submit_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_student` (`exam_id`,`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exam_record`
--

LOCK TABLES `exam_record` WRITE;
/*!40000 ALTER TABLE `exam_record` DISABLE KEYS */;
INSERT INTO `exam_record` VALUES (1,1,4,'[{\"score\":5,\"auto\":true,\"questionId\":1,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":2,\"answer\":\"D\",\"correct\":false},{\"score\":5,\"auto\":true,\"questionId\":3,\"answer\":\"D\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":4,\"answer\":\"A\",\"correct\":false},{\"score\":5,\"auto\":true,\"questionId\":5,\"answer\":\"C\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":6,\"answer\":\"正确\",\"correct\":false},{\"score\":5,\"auto\":true,\"questionId\":7,\"answer\":\"正确\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":9,\"answer\":\"class\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":10,\"answer\":\"interface\",\"correct\":true},{\"auto\":false,\"questionId\":12,\"answer\":\"重载是同一个类中方法名相同参数不同；重写是子类覆盖父类方法，运行时多态。\"}]',25.0,NULL,'SUBMITTED','2026-12-23 15:24:45','2026-12-23 15:44:45'),(2,1,5,'[{\"score\":5,\"auto\":true,\"questionId\":1,\"answer\":\"A\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":2,\"answer\":\"C\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":3,\"answer\":\"D\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":4,\"answer\":\"B\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":5,\"answer\":\"C\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":6,\"answer\":\"错误\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":7,\"answer\":\"正确\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":9,\"answer\":\"class\",\"correct\":true},{\"score\":5,\"auto\":true,\"questionId\":10,\"answer\":\"interface\",\"correct\":true},{\"auto\":false,\"questionId\":12,\"answer\":\"重载发生在同一个类中，参数列表不同；重写发生在父子类之间，方法签名相同。\"}]',45.0,NULL,'SUBMITTED','2026-12-23 15:34:45','2026-12-23 15:54:45'),(3,2,24,'[{\"score\":0,\"auto\":true,\"questionId\":16,\"answer\":\"B\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":17,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":18,\"answer\":\"A\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":19,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":21,\"answer\":\"错误\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":22,\"answer\":\"正确\",\"correct\":false},{\"score\":87,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',8.0,95.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(4,2,25,'[{\"score\":4,\"auto\":true,\"questionId\":16,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":17,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":19,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":21,\"answer\":\"正确\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":72,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',16.0,88.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(5,2,26,'[{\"score\":4,\"auto\":true,\"questionId\":16,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":17,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":19,\"answer\":\"C\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":21,\"answer\":\"错误\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":60,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',16.0,76.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(6,2,27,'[{\"score\":0,\"auto\":true,\"questionId\":16,\"answer\":\"B\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":17,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":19,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":21,\"answer\":\"正确\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":52,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',16.0,68.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(7,2,28,'[{\"score\":4,\"auto\":true,\"questionId\":16,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":17,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":18,\"answer\":\"A\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":19,\"answer\":\"C\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":21,\"answer\":\"错误\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":47,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',12.0,59.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(8,2,29,'[{\"score\":4,\"auto\":true,\"questionId\":16,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":17,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":19,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":21,\"answer\":\"正确\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":22,\"answer\":\"正确\",\"correct\":false},{\"score\":70,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',12.0,82.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(9,2,30,'[{\"score\":0,\"auto\":true,\"questionId\":16,\"answer\":\"B\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":17,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":19,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":21,\"answer\":\"错误\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":75,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',16.0,91.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(10,2,31,'[{\"score\":4,\"auto\":true,\"questionId\":16,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":17,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":19,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":21,\"answer\":\"正确\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":29,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',16.0,45.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(11,2,32,'[{\"score\":4,\"auto\":true,\"questionId\":16,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":17,\"answer\":\"A\",\"correct\":true},{\"score\":0,\"auto\":true,\"questionId\":18,\"answer\":\"A\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":19,\"answer\":\"C\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":21,\"answer\":\"错误\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":61,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',12.0,73.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(12,2,33,'[{\"score\":0,\"auto\":true,\"questionId\":16,\"answer\":\"B\",\"correct\":false},{\"score\":0,\"auto\":true,\"questionId\":17,\"answer\":\"C\",\"correct\":false},{\"score\":4,\"auto\":true,\"questionId\":18,\"answer\":\"B\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":19,\"answer\":\"A\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":21,\"answer\":\"正确\",\"correct\":true},{\"score\":4,\"auto\":true,\"questionId\":22,\"answer\":\"错误\",\"correct\":true},{\"score\":69,\"auto\":false,\"questionId\":23,\"answer\":\"内连接只返回匹配行，外连接保留一侧全部行。\"}]',16.0,85.0,'GRADED','2026-12-21 16:04:45','2026-12-21 16:44:45'),(13,1,6,'[{\"score\":5.0,\"auto\":true,\"questionId\":1,\"answer\":\"A\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":2,\"answer\":\"C\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":3,\"answer\":\"D\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":4,\"answer\":\"B\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":5,\"answer\":\"C\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":6,\"answer\":\"错误\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":7,\"answer\":\"正确\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":9,\"answer\":\"class\",\"correct\":true},{\"score\":5.0,\"auto\":true,\"questionId\":10,\"answer\":\"interface\",\"correct\":true},{\"auto\":false,\"questionId\":12,\"answer\":\"重载发生在同类不同参数；重写发生在父子类之间\"}]',45.0,NULL,'SUBMITTED','2026-12-23 16:06:25','2026-12-23 16:06:25');
/*!40000 ALTER TABLE `exam_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `experiment`
--

DROP TABLE IF EXISTS `experiment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `experiment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` mediumtext COMMENT '实验要求',
  `language` varchar(20) NOT NULL DEFAULT 'java' COMMENT '语言',
  `starter_code` mediumtext COMMENT '起始模板代码',
  `test_cases` text COMMENT '测试用例JSON [{"input":"","expected":""}]',
  `time_limit_ms` int(11) NOT NULL DEFAULT '5000' COMMENT '运行时限(毫秒)',
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='实验表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `experiment`
--

LOCK TABLES `experiment` WRITE;
/*!40000 ALTER TABLE `experiment` DISABLE KEYS */;
INSERT INTO `experiment` VALUES (1,1,'实验一：两数之和','<p>从标准输入读取两个整数，输出它们的和。</p><p><b>输入格式</b>：一行两个整数，空格分隔。</p><p><b>输出格式</b>：一个整数，表示两数之和。</p>','java','import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // TODO: 读取两个整数并输出它们的和\n    }\n}','[{\"input\":\"2 3\",\"expected\":\"5\"},{\"input\":\"10 20\",\"expected\":\"30\"},{\"input\":\"-5 5\",\"expected\":\"0\"}]',5000,2,'2026-12-23 16:04:58'),(2,1,'实验二：计算阶乘','<p>从标准输入读取一个非负整数n，输出n的阶乘(n!)。</p>','java','import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // TODO: 计算阶乘并输出\n    }\n}','[{\"input\":\"5\",\"expected\":\"120\"},{\"input\":\"0\",\"expected\":\"1\"},{\"input\":\"10\",\"expected\":\"3628800\"}]',5000,2,'2026-12-23 16:04:58');
/*!40000 ALTER TABLE `experiment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `experiment_submission`
--

DROP TABLE IF EXISTS `experiment_submission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `experiment_submission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `experiment_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `code` mediumtext,
  `result` text COMMENT '评测结果JSON',
  `score` decimal(6,1) DEFAULT NULL COMMENT '得分',
  `status` varchar(30) DEFAULT NULL COMMENT 'PASS/FAIL/COMPILE_ERROR/RUNTIME_ERROR',
  `submit_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_exp` (`experiment_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='实验提交表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `experiment_submission`
--

LOCK TABLES `experiment_submission` WRITE;
/*!40000 ALTER TABLE `experiment_submission` DISABLE KEYS */;
INSERT INTO `experiment_submission` VALUES (1,1,4,'import java.util.Scanner;\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}','{\"compileOk\":true,\"status\":\"PASS\",\"passed\":3,\"total\":3,\"score\":100}',100.0,'PASS','2026-12-23 16:04:59'),(2,1,6,'import java.util.Scanner;\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in;\n    }\n}','{\"compileOk\":false,\"status\":\"COMPILE_ERROR\",\"score\":0}',0.0,'COMPILE_ERROR','2026-12-23 16:04:59'),(3,1,4,'import java.util.Scanner;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    int a = sc.nextInt();\n    int b = sc.nextInt();\n    System.out.println(a + b);\n  }\n}','{\"score\":100,\"total\":3,\"cases\":[{\"index\":1,\"input\":\"2 3\",\"expected\":\"5\",\"actual\":\"5\\r\\n\",\"pass\":true,\"error\":null,\"timeMs\":822},{\"index\":2,\"input\":\"10 20\",\"expected\":\"30\",\"actual\":\"30\\r\\n\",\"pass\":true,\"error\":null,\"timeMs\":710},{\"index\":3,\"input\":\"-5 5\",\"expected\":\"0\",\"actual\":\"0\\r\\n\",\"pass\":true,\"error\":null,\"timeMs\":735}],\"compileOk\":true,\"compileMessage\":\"编译成功\",\"passed\":3,\"status\":\"PASS\",\"timeMs\":3696}',100.0,'PASS','2026-12-23 16:05:35');
/*!40000 ALTER TABLE `experiment_submission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `homework`
--

DROP TABLE IF EXISTS `homework`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `homework` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `class_id` bigint(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `content` mediumtext COMMENT '作业要求(富文本)',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`),
  KEY `idx_class` (`class_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='作业表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `homework`
--

LOCK TABLES `homework` WRITE;
/*!40000 ALTER TABLE `homework` DISABLE KEYS */;
INSERT INTO `homework` VALUES (1,1,1,'作业一：Java基础编程练习','<h3>作业要求</h3><p>1. 完成教材第一章课后习题第1-5题；</p><p>2. 编写程序：从键盘输入两个整数，输出它们的和（在实验模块提交验证）；</p><p>3. 编写程序：输出1~100之间所有能被3整除的数。</p><p><b>提交说明</b>：将代码与运行结果截图整理后提交。</p>','2026-12-21 16:04:45','2026-12-28 16:04:45',2,'2026-12-23 16:04:58'),(2,1,1,'作业二：面向对象设计','<h3>作业要求</h3><p>设计一个学生类Student，包含姓名、学号、成绩属性，实现成绩统计方法，并编写测试类验证。</p><p>要求体现封装、继承与多态的应用。</p>','2026-12-13 16:04:45','2026-12-21 16:04:45',2,'2026-12-23 16:04:58'),(3,2,3,'SQL查询练习','<h3>作业要求</h3><p>基于学生选课数据库完成以下查询：</p><p>1. 查询所有学生的姓名与年龄；</p><p>2. 查询选修了\"数据库原理\"课程的学生名单；</p><p>3. 统计每门课程的选课人数并按人数降序排列。</p>','2026-12-22 16:04:45','2026-12-26 16:04:45',3,'2026-12-23 16:04:58');
/*!40000 ALTER TABLE `homework` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `homework_submission`
--

DROP TABLE IF EXISTS `homework_submission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `homework_submission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `homework_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `content` mediumtext COMMENT '提交内容',
  `score` decimal(5,1) DEFAULT NULL COMMENT '得分0-100',
  `comment` text COMMENT '教师评语',
  `submit_time` datetime DEFAULT NULL,
  `grade_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_hw_student` (`homework_id`,`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `homework_submission`
--

LOCK TABLES `homework_submission` WRITE;
/*!40000 ALTER TABLE `homework_submission` DISABLE KEYS */;
INSERT INTO `homework_submission` VALUES (1,1,4,'??????',90.0,'完成质量高，注意代码注释规范。','2026-12-23 16:05:36','2026-12-22 18:04:45'),(2,1,5,'完成了全部题目，编程题使用Scanner实现。',85.0,'思路正确，变量命名可再规范。','2026-12-22 16:04:45','2026-12-22 18:04:45'),(3,1,6,'已完成基础题，编程题第二题未完成。',70.0,'第2题未完成，请补充。','2026-12-22 20:04:45','2026-12-22 22:04:45'),(4,1,7,'全部完成，两题程序均通过自测。',NULL,NULL,'2026-12-23 06:04:45',NULL),(5,1,8,'已完成，代码有详细注释。',NULL,NULL,'2026-12-23 11:04:45',NULL),(6,2,4,'实现了Student类及子类，含成绩统计方法。',92.0,'设计合理，继承与多态运用得当。','2026-12-19 16:04:45','2026-12-19 18:04:45'),(7,2,5,'完成Student类设计，测试通过。',88.0,'整体不错。','2026-12-19 16:04:45','2026-12-19 18:04:45'),(8,2,6,'实现了基本封装，多态部分欠缺。',75.0,'多态体现不足。','2026-12-20 16:04:45','2026-12-20 18:04:45'),(9,2,7,'完成全部要求，附测试截图。',95.0,'优秀。','2026-12-20 16:04:45','2026-12-20 18:04:45'),(10,2,8,'基本完成。',80.0,'可进一步优化设计。','2026-12-20 16:04:45','2026-12-20 18:04:45'),(11,2,9,'已完成设计，请批改。',NULL,NULL,'2026-12-20 16:04:45',NULL),(12,3,24,'已完成三条SQL查询，结果正确。',NULL,NULL,'2026-12-23 10:04:45',NULL),(13,3,25,'第3题分组统计使用了HAVING。',88.0,'SQL书写规范。','2026-12-23 10:04:45','2026-12-23 12:04:45'),(14,3,26,'已完成。',NULL,NULL,'2026-12-23 14:04:45',NULL);
/*!40000 ALTER TABLE `homework_submission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `knowledge_chapter`
--

DROP TABLE IF EXISTS `knowledge_chapter`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `knowledge_chapter` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `name` varchar(200) NOT NULL,
  `description` text,
  `sort_no` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='知识图谱章节表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `knowledge_chapter`
--

LOCK TABLES `knowledge_chapter` WRITE;
/*!40000 ALTER TABLE `knowledge_chapter` DISABLE KEYS */;
INSERT INTO `knowledge_chapter` VALUES (1,1,'第1章 Java语言基础','Java语法、数据类型、运算符与流程控制',1),(2,1,'第2章 面向对象编程','类与对象、继承、多态、接口',2),(3,1,'第3章 集合框架与IO','常用集合类与IO流',3),(4,2,'第1章 关系数据库基础','关系模型与数据库设计',1),(5,2,'第2章 SQL语言','数据查询与更新',2);
/*!40000 ALTER TABLE `knowledge_chapter` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `knowledge_point`
--

DROP TABLE IF EXISTS `knowledge_point`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `knowledge_point` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `chapter_id` bigint(20) DEFAULT NULL,
  `name` varchar(200) NOT NULL,
  `description` text,
  `sort_no` int(11) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`),
  KEY `idx_chapter` (`chapter_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COMMENT='知识点表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `knowledge_point`
--

LOCK TABLES `knowledge_point` WRITE;
/*!40000 ALTER TABLE `knowledge_point` DISABLE KEYS */;
INSERT INTO `knowledge_point` VALUES (1,1,1,'基本语法与数据类型','关键字、标识符、8种基本数据类型与引用类型',1),(2,1,1,'运算符与流程控制','算术/关系/逻辑运算符，if/switch/循环语句',2),(3,1,2,'类与对象','类的定义、对象创建、构造方法、封装',1),(4,1,2,'继承与多态','继承、方法重写、多态、Object类',2),(5,1,2,'接口与抽象类','接口定义与实现、抽象类、二者区别',3),(6,1,3,'集合框架','List/Set/Map接口及常用实现类',1),(7,1,3,'文件与IO流','File类、字节流与字符流',2),(8,2,4,'关系模型','关系、元组、属性、主键与外键',1),(9,2,4,'数据库设计范式','第一/二/三范式的定义与应用',2),(10,2,5,'数据查询','SELECT语句、连接查询、分组与聚合',1),(11,2,5,'数据更新与事务','INSERT/UPDATE/DELETE、事务ACID',2);
/*!40000 ALTER TABLE `knowledge_point` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `point_link`
--

DROP TABLE IF EXISTS `point_link`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `point_link` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `kp_id` bigint(20) NOT NULL,
  `source_type` varchar(20) NOT NULL COMMENT 'question/homework/experiment',
  `source_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_link` (`kp_id`,`source_type`,`source_id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COMMENT='知识点关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `point_link`
--

LOCK TABLES `point_link` WRITE;
/*!40000 ALTER TABLE `point_link` DISABLE KEYS */;
INSERT INTO `point_link` VALUES (1,1,1,'question',1),(2,1,1,'question',2),(3,1,1,'question',9),(4,1,1,'question',10),(5,1,1,'question',11),(6,1,1,'question',14),(7,1,3,'question',3),(8,1,4,'question',4),(9,1,4,'question',12),(10,1,4,'question',13),(11,1,5,'question',7),(12,1,5,'question',8),(13,1,6,'question',5),(14,1,2,'question',15),(15,2,8,'question',19),(16,2,8,'question',21),(17,2,8,'question',22),(18,2,9,'question',21),(19,2,10,'question',16),(20,2,10,'question',17),(21,2,10,'question',23),(22,2,11,'question',18),(23,2,11,'question',24),(24,2,11,'question',25),(25,1,1,'homework',1),(26,1,2,'homework',1),(27,1,3,'homework',2),(28,1,4,'homework',2),(29,2,10,'homework',3),(30,1,1,'experiment',1),(31,1,2,'experiment',2);
/*!40000 ALTER TABLE `point_link` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `question`
--

DROP TABLE IF EXISTS `question`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `question` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `type_id` bigint(20) NOT NULL COMMENT '题型',
  `stem` text NOT NULL COMMENT '题干',
  `options` text COMMENT '选项JSON(客观题)',
  `answer` text COMMENT '答案',
  `analysis` text COMMENT '解析',
  `difficulty` tinyint(4) NOT NULL DEFAULT '1' COMMENT '难度1简单2中等3困难',
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`),
  KEY `idx_type` (`type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COMMENT='题目表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `question`
--

LOCK TABLES `question` WRITE;
/*!40000 ALTER TABLE `question` DISABLE KEYS */;
INSERT INTO `question` VALUES (1,1,1,'Java中用于定义常量的关键字是？','[\"A. final\",\"B. static\",\"C. const\",\"D. abstract\"]','A','final修饰的变量为常量，一旦赋值不可修改。',1,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(2,1,1,'下列哪个不是Java的基本数据类型？','[\"A. int\",\"B. boolean\",\"C. String\",\"D. double\"]','C','String是引用类型，位于java.lang包；int/boolean/double都是基本类型。',1,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(3,1,1,'面向对象三大特性不包括下列哪一项？','[\"A. 封装\",\"B. 继承\",\"C. 多态\",\"D. 反射\"]','D','封装、继承、多态是面向对象三大特性，反射是语言机制。',1,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(4,1,1,'Object类的equals方法默认比较的是？','[\"A. 对象的值\",\"B. 引用地址\",\"C. 哈希码\",\"D. 类型\"]','B','Object的equals默认使用==比较引用地址，需要按值比较时应重写。',2,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(5,1,1,'下列集合类中线程安全的是？','[\"A. ArrayList\",\"B. HashMap\",\"C. Vector\",\"D. HashSet\"]','C','Vector的方法使用synchronized修饰，是线程安全的。',2,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(6,1,2,'Java是纯面向对象的编程语言，不支持面向过程编程。',NULL,'错误','Java支持在静态方法中编写面向过程风格的代码。',1,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(7,1,2,'接口中的方法默认是public abstract的。',NULL,'正确','Java 8之前接口方法默认public abstract；Java 8后新增default/static方法。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(8,1,2,'Java中一个类可以同时继承多个父类。',NULL,'错误','Java是单继承，一个类只能有一个直接父类，但可以实现多个接口。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(9,1,3,'Java中用于定义类的关键字是____。',NULL,'class','class关键字用于声明类。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(10,1,3,'Java中用于定义接口的关键字是____。',NULL,'interface','interface关键字用于声明接口。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(11,1,3,'Java源文件编译后生成的字节码文件扩展名是____。',NULL,'.class','javac编译.java源文件生成.class字节码文件。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(12,1,4,'简述方法重载(Overload)和方法重写(Override)的区别。',NULL,'重载：同一类中方法名相同、参数列表不同，与返回值无关，编译期多态；重写：子类重新定义父类方法，方法签名相同，运行期多态，配合继承使用。','从定义位置、方法签名、多态类型三方面作答。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(13,1,4,'简述Java中\"==\"与equals方法的区别。',NULL,'==比较基本类型时比较值，比较引用类型时比较地址；equals默认与==相同，String等类重写后按内容比较。','区分基本类型与引用类型两种情况说明。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(14,1,5,'从键盘输入两个整数，输出它们的和。',NULL,'import java.util.Scanner;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    int a = sc.nextInt();\n    int b = sc.nextInt();\n    System.out.println(a + b);\n  }\n}','使用Scanner读取两个整数相加输出。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(15,1,5,'输出1到100之间所有能被3整除的数，每行一个。',NULL,'public class Main {\n  public static void main(String[] args) {\n    for (int i = 1; i <= 100; i++) {\n      if (i % 3 == 0) System.out.println(i);\n    }\n  }\n}','for循环遍历并用%判断整除。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(16,2,6,'SQL中用于查询数据的关键字是？','[\"A. SELECT\",\"B. UPDATE\",\"C. DELETE\",\"D. INSERT\"]','A','SELECT用于数据查询，其余为增删改关键字。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(17,2,6,'用于消除查询结果中重复行的关键字是？','[\"A. DISTINCT\",\"B. UNIQUE\",\"C. GROUP BY\",\"D. ORDER BY\"]','A','SELECT DISTINCT可去除重复行。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(18,2,6,'能避免脏读、但可能出现不可重复读的隔离级别是？','[\"A. 读未提交\",\"B. 读已提交\",\"C. 可重复读\",\"D. 串行化\"]','B','读已提交(READ COMMITTED)避免脏读，仍可能出现不可重复读与幻读。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(19,2,6,'关系数据库中主键的主要作用是？','[\"A. 唯一标识一行记录\",\"B. 加快排序\",\"C. 减少存储空间\",\"D. 以上都不是\"]','A','主键唯一且非空，用于唯一标识表中的每一行。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(20,2,6,'下列哪个不是MySQL的存储引擎？','[\"A. InnoDB\",\"B. MyISAM\",\"C. Memory\",\"D. Oracle\"]','D','Oracle是数据库产品而非MySQL存储引擎。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(21,2,7,'第一范式(1NF)要求表中每个字段不可再分。',NULL,'正确','1NF要求属性的原子性，字段不可再分。',1,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(22,2,7,'GROUP BY子句必须与聚合函数一起使用。',NULL,'错误','GROUP BY可单独使用进行分组去重，不强制搭配聚合函数。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(23,2,8,'简述内连接(INNER JOIN)和外连接(OUTER JOIN)的区别。',NULL,'内连接只返回两表均满足连接条件的行；左外连接保留左表全部行、右表无匹配时补NULL，右外连接相反，全外连接保留两表全部行。','从返回结果集范围说明。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(24,2,8,'简述数据库事务的ACID特性。',NULL,'A原子性：事务操作要么全部成功要么全部回滚；C一致性：事务前后数据满足约束；I隔离性：并发事务互不干扰；D持久性：提交后修改永久保存。','四个特性各写一句解释。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58'),(25,2,8,'简述索引的作用及优缺点。',NULL,'作用：加快数据查询速度。优点：提升检索效率；缺点：占用额外存储空间，插入/更新/删除数据时需要维护索引，降低写性能。','从查询与写入两个角度说明。',2,1,'2026-12-23 16:04:58','2026-12-23 16:04:58');
/*!40000 ALTER TABLE `question` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `question_type`
--

DROP TABLE IF EXISTS `question_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `question_type` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_id` bigint(20) NOT NULL,
  `name` varchar(50) NOT NULL COMMENT '题型名称',
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_type` (`course_id`,`name`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COMMENT='题型表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `question_type`
--

LOCK TABLES `question_type` WRITE;
/*!40000 ALTER TABLE `question_type` DISABLE KEYS */;
INSERT INTO `question_type` VALUES (1,1,'单选题','四选一'),(2,1,'判断题','判断对错'),(3,1,'填空题','填写空白'),(4,1,'简答题','文字作答'),(5,1,'编程题','编写代码'),(6,2,'单选题','四选一'),(7,2,'判断题','判断对错'),(8,2,'简答题','文字作答');
/*!40000 ALTER TABLE `question_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '登录名',
  `password` varchar(100) NOT NULL COMMENT '密码(BCrypt加密)',
  `real_name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `role` varchar(20) NOT NULL COMMENT '角色 ADMIN/TEACHER/STUDENT',
  `student_no` varchar(30) DEFAULT NULL COMMENT '学号(学生)',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '1正常 0禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_student_no` (`student_no`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$.Xo7Zs3ye8cMG8wFgfu9hufRxMuHFQTJVtM0Uwtifg/TJCVeQOULO','系统管理员','ADMIN',NULL,NULL,NULL,NULL,1,'2026-12-23 16:04:45','2026-12-23 16:04:45'),(2,'teacher1','$2a$10$5W4Hk3FQeDEKrqYdruBrbu3o38Jni8cIsFWtllD9Sk9Er35zevj.G','王老师','TEACHER',NULL,NULL,NULL,NULL,1,'2026-12-23 16:04:45','2026-12-23 16:04:45'),(3,'teacher2','$2a$10$Z3iB7CbV/ywNFYojIgQHeuhDBtPggSvq/9rUdQ2irA5Q.d8Gklnj.','李老师','TEACHER',NULL,NULL,NULL,NULL,1,'2026-12-23 16:04:45','2026-12-23 16:04:45'),(4,'2024010101','$2a$10$Ln7bo46PRWD6hXstJpn1/ey50kceY1JoTojJG9Ku/cSnG.nqBbE3W','张伟','STUDENT','2024010101',NULL,NULL,NULL,1,'2026-12-23 16:04:46','2026-12-23 16:04:46'),(5,'2024010102','$2a$10$Fdjf.IUYA3pSAFUyI.FfOeT4aYLD2dRTHl.BNrPyHr0qrMAw37OCy','李娜','STUDENT','2024010102',NULL,NULL,NULL,1,'2026-12-23 16:04:46','2026-12-23 16:04:46'),(6,'2024010103','$2a$10$Rn/mHlU6Tc9DcFRGTd6aQOrBwFS3zEllBKoJaByPzNP2w/JU58UTy','王芳','STUDENT','2024010103',NULL,NULL,NULL,1,'2026-12-23 16:04:46','2026-12-23 16:04:46'),(7,'2024010104','$2a$10$KVX1S2XYHaJi7uNesjlCaOStNl8eR/W/XXpuZ9vbaaYAnKrFR/3qa','刘洋','STUDENT','2024010104',NULL,NULL,NULL,1,'2026-12-23 16:04:47','2026-12-23 16:04:47'),(8,'2024010105','$2a$10$ADEG4eGF28UO6GKmFLSrk.x6NORbqN05bNMA25u9hP2Ezx17bJmd6','陈静','STUDENT','2024010105',NULL,NULL,NULL,1,'2026-12-23 16:04:47','2026-12-23 16:04:47'),(9,'2024010106','$2a$10$odIlT2EL0fdY0ZKqSL7GxuRvtzcQ7b5Kv8MDn.LUku3PTyjwmr5B2','杨帆','STUDENT','2024010106',NULL,NULL,NULL,1,'2026-12-23 16:04:47','2026-12-23 16:04:47'),(10,'2024010107','$2a$10$VcOwaFItzSCCc1YHX54tf..9zMCh4ZDUGtfuKvIMuIErrgHTLUh4K','赵磊','STUDENT','2024010107',NULL,NULL,NULL,1,'2026-12-23 16:04:48','2026-12-23 16:04:48'),(11,'2024010108','$2a$10$y1K.dagSSmj.PQ2Ycs/Pv.yRH2pLuVXl5RUgZ31wnyURxAq4tAuvm','孙丽','STUDENT','2024010108',NULL,NULL,NULL,1,'2026-12-23 16:04:48','2026-12-23 16:04:48'),(12,'2024010109','$2a$10$GUiqxyxkgtdjt1zjLxzA8ejDXc3Nzedqt927P/4LoJPaTuO6bGpD2','周强','STUDENT','2024010109',NULL,NULL,NULL,1,'2026-12-23 16:04:48','2026-12-23 16:04:48'),(13,'2024010110','$2a$10$PXFW0SFdQAQut4QddU8SC.Vo7.e8P7sdy8Qzm/7aaNvsW1O68mbVq','吴敏','STUDENT','2024010110',NULL,NULL,NULL,1,'2026-12-23 16:04:48','2026-12-23 16:04:48'),(14,'2024010201','$2a$10$g5JOA6CV9y.N2j5ICKP3QO4b9SN.3YKUkHexx7FU9inAgrQ4L1.mm','张伟','STUDENT','2024010201',NULL,NULL,NULL,1,'2026-12-23 16:04:49','2026-12-23 16:04:49'),(15,'2024010202','$2a$10$pRF2hndAQBCKq/4J9afHDebvUN0zLdF2Gwi6G/bSALLOm3n7MRn5y','李娜','STUDENT','2024010202',NULL,NULL,NULL,1,'2026-12-23 16:04:49','2026-12-23 16:04:49'),(16,'2024010203','$2a$10$N8.hkzgDAXiRAteJh9ujge70r6AmYo4whxewzhS.XDFNnqJaaqrna','王芳','STUDENT','2024010203',NULL,NULL,NULL,1,'2026-12-23 16:04:49','2026-12-23 16:04:49'),(17,'2024010204','$2a$10$cg8soI5l7QwpdEBBJnvy.eFzhV7D85DySVmPuLEUeldAGDXFwmsHu','刘洋','STUDENT','2024010204',NULL,NULL,NULL,1,'2026-12-23 16:04:50','2026-12-23 16:04:50'),(18,'2024010205','$2a$10$N09e9i/XdhmSnoLoQf8Xz.vd3DqMaqrrAIrxXBPmb7LmX4XDMPL6S','陈静','STUDENT','2024010205',NULL,NULL,NULL,1,'2026-12-23 16:04:50','2026-12-23 16:04:50'),(19,'2024010206','$2a$10$bJsd43D2YL1TYyC4uqU.7.QB9NbHh/OObYhC79w6AMCt6aWN6v1BK','杨帆','STUDENT','2024010206',NULL,NULL,NULL,1,'2026-12-23 16:04:50','2026-12-23 16:04:50'),(20,'2024010207','$2a$10$KThdlljpiJVnlEqzRUu1GOz6DQTVpjAb5euxx/ed2WTAZGQoNQw02','赵磊','STUDENT','2024010207',NULL,NULL,NULL,1,'2026-12-23 16:04:51','2026-12-23 16:04:51'),(21,'2024010208','$2a$10$9SriSg957mNRKDzKC8vTz.lgdiv9qtnojz8WXJA414U4aDOacp2yS','孙丽','STUDENT','2024010208',NULL,NULL,NULL,1,'2026-12-23 16:04:51','2026-12-23 16:04:51'),(22,'2024010209','$2a$10$fMXWVV9y7hwVMW.bn3AEuOHfL8oG3lpH9B2GO/YcqPS4m0qXyu7cu','周强','STUDENT','2024010209',NULL,NULL,NULL,1,'2026-12-23 16:04:51','2026-12-23 16:04:51'),(23,'2024010210','$2a$10$7HAEY79ul3aq9JIWGh6syO/5xCR7TMdHgMx0J9GZHL4TmgMLJlQgW','吴敏','STUDENT','2024010210',NULL,NULL,NULL,1,'2026-12-23 16:04:51','2026-12-23 16:04:51'),(24,'2023010101','$2a$10$6xoOVG5ADrIrHbUGhSWL2.EBOBS0/REDKDnm7nyqKbTlmi4P9.oBe','张伟','STUDENT','2023010101',NULL,NULL,NULL,1,'2026-12-23 16:04:52','2026-12-23 16:04:52'),(25,'2023010102','$2a$10$.m6fPQ3Prf8XqQim.PtKFu.33pf7KBuU/qpL0VpDZIRGypVDoZG2S','李娜','STUDENT','2023010102',NULL,NULL,NULL,1,'2026-12-23 16:04:52','2026-12-23 16:04:52'),(26,'2023010103','$2a$10$HD3rZe8BGmPDAycHMIGAtOa.FwY.JQfrhp/bWJRK4t6lR2fA7Vf6e','王芳','STUDENT','2023010103',NULL,NULL,NULL,1,'2026-12-23 16:04:52','2026-12-23 16:04:52'),(27,'2023010104','$2a$10$d4StboV9LCrIWbJIPzWig.qbVb97yArIBNyBg2hN0C.OPgpFs6qm2','刘洋','STUDENT','2023010104',NULL,NULL,NULL,1,'2026-12-23 16:04:53','2026-12-23 16:04:53'),(28,'2023010105','$2a$10$7jiaB1/FgHbVgx7AgEa/V.s3r3Q2EDJOfIhTHFqH9.Zrr99BdUryO','陈静','STUDENT','2023010105',NULL,NULL,NULL,1,'2026-12-23 16:04:53','2026-12-23 16:04:53'),(29,'2023010106','$2a$10$kX1vi5cL5i7LKrxAMNrLFeJh6nJ29f58u7DCnPDurwpHyYJLu/omG','杨帆','STUDENT','2023010106',NULL,NULL,NULL,1,'2026-12-23 16:04:53','2026-12-23 16:04:53'),(30,'2023010107','$2a$10$.5Geg/MqNpUQY322n7oMIOacOWFnGdCZYSJazK0k3h9vAhLXzjam6','赵磊','STUDENT','2023010107',NULL,NULL,NULL,1,'2026-12-23 16:04:53','2026-12-23 16:04:53'),(31,'2023010108','$2a$10$9jsWJu8htKnWe7PvyB4m3eRZCqM9yjQL8nTthEjAM72zoKBzewvIS','孙丽','STUDENT','2023010108',NULL,NULL,NULL,1,'2026-12-23 16:04:54','2026-12-23 16:04:54'),(32,'2023010109','$2a$10$AN339ZCAi/T3SPWazZqz/O2rW5C/GnqM2GeGLh5j7eh/gpIkhe3Wa','周强','STUDENT','2023010109',NULL,NULL,NULL,1,'2026-12-23 16:04:54','2026-12-23 16:04:54'),(33,'2023010110','$2a$10$U6FNHSEsKDQnzcge/DyyWON/NyWRD5Ju8YGdwCMda31GyFel66g3G','吴敏','STUDENT','2023010110',NULL,NULL,NULL,1,'2026-12-23 16:04:54','2026-12-23 16:04:54'),(34,'2023010201','$2a$10$sJBty0VZZUCL8MDDGQO4gOF82nSF2L1uLoBtX4dt5ZbdtvmB7NNTO','张伟','STUDENT','2023010201',NULL,NULL,NULL,1,'2026-12-23 16:04:55','2026-12-23 16:04:55'),(35,'2023010202','$2a$10$FEYNYEbu7EEa1tJNJgyGB.UPiqWD/kSeOzaWpKphTaPIkTU0Fy42O','李娜','STUDENT','2023010202',NULL,NULL,NULL,1,'2026-12-23 16:04:55','2026-12-23 16:04:55'),(36,'2023010203','$2a$10$qMH7e7fQfgrXupJkTCQFS.CI0PZjKZkw5SERfoAvZgGo/jYGtnoDO','王芳','STUDENT','2023010203',NULL,NULL,NULL,1,'2026-12-23 16:04:55','2026-12-23 16:04:55'),(37,'2023010204','$2a$10$ZTEbn4onN2NVnEK4A2g00ulnwxkPw8aAqX1EYo7qWWBzkq/z4bLFK','刘洋','STUDENT','2023010204',NULL,NULL,NULL,1,'2026-12-23 16:04:55','2026-12-23 16:04:55'),(38,'2023010205','$2a$10$VUuZyI1biNlb/l0BUsWZhu1VaNrQJM/QShNoG.dP9.pBmo0/Ov2Ke','陈静','STUDENT','2023010205',NULL,NULL,NULL,1,'2026-12-23 16:04:56','2026-12-23 16:04:56'),(39,'2023010206','$2a$10$xcQ1Z5sp0tq0GtuAsp.CDuc5A45Q3RTlvBSKc0KR3.8i99IXwQlBK','杨帆','STUDENT','2023010206',NULL,NULL,NULL,1,'2026-12-23 16:04:56','2026-12-23 16:04:56'),(40,'2023010207','$2a$10$Ij3HXYX.kr51tczpiRZQ2eedbnPVu8nGlPtobthlOjDizQI0vcEWC','赵磊','STUDENT','2023010207',NULL,NULL,NULL,1,'2026-12-23 16:04:56','2026-12-23 16:04:56'),(41,'2023010208','$2a$10$SATWR0viTu9d.UXwRU6qdeVYws0kXtv5qw2IqUIBhIPMixmuIgcR6','孙丽','STUDENT','2023010208',NULL,NULL,NULL,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(42,'2023010209','$2a$10$kBbs1PAcIxBBO2pjLLHJQeXPu4EMllC3IN1apfOOJXrzRclQAhSBC','周强','STUDENT','2023010209',NULL,NULL,NULL,1,'2026-12-23 16:04:57','2026-12-23 16:04:57'),(43,'2023010210','$2a$10$icheu3o8LpzAs6p8o.dLfeO4wqNtN9qYSq.f/QUzUSFyNusnalX0y','吴敏','STUDENT','2023010210',NULL,NULL,NULL,1,'2026-12-23 16:04:57','2026-12-23 16:04:57');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-23 16:21:02
