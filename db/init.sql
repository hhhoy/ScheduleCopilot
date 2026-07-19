-- MySQL dump placeholder
-- Host: localhost    Database: schedule_db

CREATE DATABASE IF NOT EXISTS schedule_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE schedule_db;

DROP TABLE IF EXISTS i_analysis_record;
CREATE TABLE i_analysis_record (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL,
  nalysis_type varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  input_summary text COLLATE utf8mb4_unicode_ci,
  nalysis_result text COLLATE utf8mb4_unicode_ci,
  user_adopted tinyint DEFAULT NULL,
  user_feedback text COLLATE utf8mb4_unicode_ci,
  process_time bigint DEFAULT NULL,
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS chat_history;
CREATE TABLE chat_history (
  id int NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  user_id int NOT NULL COMMENT 'User ID',
  ole varchar(20) NOT NULL COMMENT 'Role (user/assistant)',
  content text NOT NULL COMMENT 'Chat content',
  created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='User chat history';

DROP TABLE IF EXISTS schedule_event;
CREATE TABLE schedule_event (
  id bigint NOT NULL AUTO_INCREMENT,
  user_id bigint NOT NULL,
  	itle varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  description text COLLATE utf8mb4_unicode_ci,
  event_type varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'task',
  event_date date NOT NULL,
  start_time time DEFAULT NULL,
  end_time time DEFAULT NULL,
  ll_day tinyint DEFAULT '0',
  priority int DEFAULT '2',
  location varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  completed tinyint DEFAULT '0',
  epeat_rule varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  	ags varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  i_analysis text COLLATE utf8mb4_unicode_ci,
  i_suggested_time varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  i_generated tinyint DEFAULT '0',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted tinyint DEFAULT '0',
  PRIMARY KEY (id),
  KEY idx_user_date (user_id,event_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id bigint NOT NULL AUTO_INCREMENT,
  username varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  password varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  email varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  vatar varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  phone varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  preferences varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted tinyint DEFAULT '0',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  UNIQUE KEY uk_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

DROP TABLE IF EXISTS user_preferences;
CREATE TABLE user_preferences (
  id int NOT NULL AUTO_INCREMENT COMMENT 'Primary key ID',
  user_id int NOT NULL COMMENT 'User ID',
  preference_key varchar(100) NOT NULL COMMENT 'Preference key',
  preference_value varchar(255) DEFAULT NULL COMMENT 'Preference value',
  created_at datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_key (user_id,preference_key),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='User preference memory';

-- Sample data: default admin user (password: 123456)
INSERT INTO sys_user (id, username, password, email) VALUES
(1, 'admin', '/mdou7c.ctOs.JzdhxBhvzlfBptK', 'admin@example.com'),
(2, 'test',  '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'test@example.com');

-- Sample data: demo schedule events
INSERT INTO schedule_event (id, user_id, title, description, event_type, event_date, start_time, end_time, all_day, priority, completed, ai_generated) VALUES
(1, 1, 'Project Review Meeting', 'Quarterly project review with team', 'personal', '2026-07-20', '19:00:00', '20:00:00', 1, 3, 0, 1),
(2, 1, 'Plan Next Week', 'Weekly work planning session', 'ai_suggested', '2026-07-21', '14:00:00', '15:00:00', 0, 2, 0, 1),
(3, 1, 'Interview', 'Candidate interview', 'ai_suggested', '2026-07-22', '18:00:00', '19:30:00', 0, 2, 0, 1);