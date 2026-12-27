-- ============================================================
-- 课程智慧教学平台 数据库结构 (MySQL 5.7+)
-- 字符集: utf8mb4
-- ============================================================
SET NAMES utf8mb4;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL COMMENT '登录名',
  password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
  real_name VARCHAR(50) DEFAULT NULL COMMENT '姓名',
  role VARCHAR(20) NOT NULL COMMENT '角色 ADMIN/TEACHER/STUDENT',
  student_no VARCHAR(30) DEFAULT NULL COMMENT '学号(学生)',
  email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  phone VARCHAR(20) DEFAULT NULL COMMENT '电话',
  avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  UNIQUE KEY uk_student_no (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 课程表
CREATE TABLE IF NOT EXISTS course (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL COMMENT '课程名称',
  code VARCHAR(50) DEFAULT NULL COMMENT '课程编号',
  teacher_id BIGINT DEFAULT NULL COMMENT '授课教师',
  intro MEDIUMTEXT COMMENT '课程介绍(富文本)',
  outline MEDIUMTEXT COMMENT '课程大纲',
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN开课 CLOSED结课',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_name (name),
  KEY idx_teacher (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 班级表
CREATE TABLE IF NOT EXISTS clazz (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL COMMENT '班级名称',
  grade VARCHAR(20) DEFAULT NULL COMMENT '年级 如2024级',
  major VARCHAR(100) DEFAULT NULL COMMENT '专业',
  head_teacher_id BIGINT DEFAULT NULL COMMENT '班主任',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 课程班级关联表
CREATE TABLE IF NOT EXISTS course_class (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  class_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_course_class (course_id, class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程班级关联表';

-- 班级学生关联表
CREATE TABLE IF NOT EXISTS class_student (
  id BIGINT NOT NULL AUTO_INCREMENT,
  class_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_class_student (class_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级学生关联表';

-- 题型表
CREATE TABLE IF NOT EXISTS question_type (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL COMMENT '题型名称',
  description VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_course_type (course_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题型表';

-- 题目表
CREATE TABLE IF NOT EXISTS question (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  type_id BIGINT NOT NULL COMMENT '题型',
  stem TEXT NOT NULL COMMENT '题干',
  options TEXT COMMENT '选项JSON(客观题)',
  answer TEXT COMMENT '答案',
  analysis TEXT COMMENT '解析',
  difficulty TINYINT NOT NULL DEFAULT 1 COMMENT '难度1简单2中等3困难',
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_course (course_id),
  KEY idx_type (type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 作业表
CREATE TABLE IF NOT EXISTS homework (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  class_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  content MEDIUMTEXT COMMENT '作业要求(富文本)',
  start_time DATETIME DEFAULT NULL COMMENT '开始时间',
  deadline DATETIME DEFAULT NULL COMMENT '截止时间',
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_course (course_id),
  KEY idx_class (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

-- 作业提交表
CREATE TABLE IF NOT EXISTS homework_submission (
  id BIGINT NOT NULL AUTO_INCREMENT,
  homework_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  content MEDIUMTEXT COMMENT '提交内容',
  attachments TEXT COMMENT '附件JSON [{"name":"","url":"","size":0}]',
  score DECIMAL(5,1) DEFAULT NULL COMMENT '得分0-100',
  comment TEXT COMMENT '教师评语',
  submit_time DATETIME DEFAULT NULL,
  grade_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_hw_student (homework_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

-- 考试表
CREATE TABLE IF NOT EXISTS exam (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  duration INT NOT NULL DEFAULT 60 COMMENT '时长(分钟)',
  start_time DATETIME DEFAULT NULL,
  end_time DATETIME DEFAULT NULL,
  total_score DECIMAL(6,1) DEFAULT 100,
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

-- 考试班级关联表
CREATE TABLE IF NOT EXISTS exam_class (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exam_id BIGINT NOT NULL,
  class_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_exam_class (exam_id, class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试班级关联表';

-- 考试题目表
CREATE TABLE IF NOT EXISTS exam_question (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exam_id BIGINT NOT NULL,
  question_id BIGINT NOT NULL,
  score DECIMAL(6,1) NOT NULL DEFAULT 5 COMMENT '该题分值',
  PRIMARY KEY (id),
  UNIQUE KEY uk_exam_question (exam_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试题目表';

-- 考试记录表
CREATE TABLE IF NOT EXISTS exam_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  exam_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  answers TEXT COMMENT '答案JSON',
  objective_score DECIMAL(6,1) DEFAULT NULL COMMENT '客观题得分',
  final_score DECIMAL(6,1) DEFAULT NULL COMMENT '最终得分',
  status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS' COMMENT 'IN_PROGRESS/SUBMITTED/GRADED',
  start_time DATETIME DEFAULT NULL,
  submit_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_exam_student (exam_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- 知识图谱章节表
CREATE TABLE IF NOT EXISTS knowledge_chapter (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  description TEXT,
  sort_no INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识图谱章节表';

-- 知识点表
CREATE TABLE IF NOT EXISTS knowledge_point (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  chapter_id BIGINT DEFAULT NULL,
  name VARCHAR(200) NOT NULL,
  description TEXT,
  sort_no INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_course (course_id),
  KEY idx_chapter (chapter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点表';

-- 知识点关联表(题目/作业/实验 -> 知识点)
CREATE TABLE IF NOT EXISTS point_link (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  kp_id BIGINT NOT NULL,
  source_type VARCHAR(20) NOT NULL COMMENT 'question/homework/experiment',
  source_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_link (kp_id, source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点关联表';

-- 实验表
CREATE TABLE IF NOT EXISTS experiment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description MEDIUMTEXT COMMENT '实验要求',
  language VARCHAR(20) NOT NULL DEFAULT 'java' COMMENT '语言',
  starter_code MEDIUMTEXT COMMENT '起始模板代码',
  test_cases TEXT COMMENT '测试用例JSON [{"input":"","expected":""}]',
  time_limit_ms INT NOT NULL DEFAULT 5000 COMMENT '运行时限(毫秒)',
  created_by BIGINT DEFAULT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验表';

-- 实验提交表
CREATE TABLE IF NOT EXISTS experiment_submission (
  id BIGINT NOT NULL AUTO_INCREMENT,
  experiment_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  code MEDIUMTEXT,
  result TEXT COMMENT '评测结果JSON',
  score DECIMAL(6,1) DEFAULT NULL COMMENT '得分',
  status VARCHAR(30) DEFAULT NULL COMMENT 'PASS/FAIL/COMPILE_ERROR/RUNTIME_ERROR',
  submit_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_exp (experiment_id),
  KEY idx_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验提交表';

-- AI会话表
CREATE TABLE IF NOT EXISTS ai_session (
  id BIGINT NOT NULL AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  title VARCHAR(200) DEFAULT '新会话',
  course_id BIGINT DEFAULT NULL,
  homework_id BIGINT DEFAULT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会话表';

-- AI消息表
CREATE TABLE IF NOT EXISTS ai_message (
  id BIGINT NOT NULL AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  role VARCHAR(20) NOT NULL COMMENT 'user/assistant',
  content MEDIUMTEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS op_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT DEFAULT NULL COMMENT '操作人ID',
  username VARCHAR(50) DEFAULT NULL COMMENT '操作人用户名',
  role VARCHAR(20) DEFAULT NULL COMMENT '操作人角色',
  module VARCHAR(30) DEFAULT NULL COMMENT '业务模块',
  action VARCHAR(50) DEFAULT NULL COMMENT '操作动作',
  detail VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
  ip VARCHAR(50) DEFAULT NULL COMMENT '来源IP',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_module (module),
  KEY idx_created (created_at),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
