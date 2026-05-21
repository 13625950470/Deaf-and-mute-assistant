-- Scene table
CREATE TABLE IF NOT EXISTS `scene` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `description` VARCHAR(255),
  `user_id` INT NOT NULL,
  `is_recommended` TINYINT(1) DEFAULT 0,
  `status` TINYINT(1) DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_recommended` (`is_recommended`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Scene device association table
CREATE TABLE IF NOT EXISTS `scene_device` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `scene_id` INT NOT NULL,
  `device_mac` VARCHAR(20) NOT NULL,
  `device_name` VARCHAR(50),
  `device_type` VARCHAR(20),
  `order_index` INT DEFAULT 0,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_scene_id` (`scene_id`),
  KEY `idx_device_mac` (`device_mac`),
  CONSTRAINT `fk_scene_device_scene` FOREIGN KEY (`scene_id`) REFERENCES `scene` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Scene command table
CREATE TABLE IF NOT EXISTS `scene_command` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `scene_device_id` INT NOT NULL,
  `command_type` VARCHAR(20) NOT NULL,
  `command_value` TEXT NOT NULL,
  `delay_ms` INT DEFAULT 0,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_scene_device_id` (`scene_device_id`),
  CONSTRAINT `fk_scene_command_scene_device` FOREIGN KEY (`scene_device_id`) REFERENCES `scene_device` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Recommended scenes data
INSERT INTO `scene` (`name`, `description`, `user_id`, `is_recommended`, `status`) VALUES
('Welcome Home', 'Welcome mode: green status light, white ambient light, curtain open', 0, 1, 1),
('Movie Mode', 'Movie mode: blue ambient light, curtain closed', 0, 1, 1),
('Sleep Mode', 'Sleep mode: warm yellow ambient light, curtain closed', 0, 1, 1),
('Reading Mode', 'Reading mode: white ambient light, curtain half open', 0, 1, 1),
('Party Mode', 'Party mode: purple ambient light, curtain open', 0, 1, 1);

-- Scene device association data
INSERT INTO `scene_device` (`scene_id`, `device_mac`, `device_name`, `device_type`, `order_index`) VALUES
(1, '00:00:00:00:00:00', 'Smart Control Center', 'esp32', 1),
(2, '00:00:00:00:00:00', 'Smart Control Center', 'esp32', 1),
(3, '00:00:00:00:00:00', 'Smart Control Center', 'esp32', 1),
(4, '00:00:00:00:00:00', 'Smart Control Center', 'esp32', 1),
(5, '00:00:00:00:00:00', 'Smart Control Center', 'esp32', 1);

-- Scene command data
INSERT INTO `scene_command` (`scene_device_id`, `command_type`, `command_value`, `delay_ms`) VALUES
-- Welcome Home
(1, 'trafficlight', '{"value":"0,0,1"}', 0),
(1, 'rgb', '{"value":"255,255,255"}', 100),
(1, 'steering', '{"value":180}', 200),
(1, 'tts', '{"value":"Welcome home!"}', 300),
-- Movie Mode
(2, 'rgb', '{"value":"0,0,255"}', 0),
(2, 'steering', '{"value":0}', 100),
(2, 'tts', '{"value":"Movie mode activated"}', 200),
-- Sleep Mode
(3, 'rgb', '{"value":"255,180,107"}', 0),
(3, 'steering', '{"value":0}', 100),
(3, 'tts', '{"value":"Sleep mode activated, good night"}', 200),
-- Reading Mode
(4, 'rgb', '{"value":"255,255,255"}', 0),
(4, 'steering', '{"value":90}', 100),
(4, 'tts', '{"value":"Reading mode activated"}', 200),
-- Party Mode
(5, 'rgb', '{"value":"128,0,128"}', 0),
(5, 'steering', '{"value":180}', 100),
(5, 'tts', '{"value":"Party mode activated, enjoy!"}', 200);

-- Task schedule table
CREATE TABLE IF NOT EXISTS `task_schedule` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `scene_id` INT NOT NULL,
  `user_id` INT NOT NULL,
  `schedule_type` ENUM('daily', 'weekly') NOT NULL,
  `time` TIME NOT NULL,
  `days_of_week` VARCHAR(10) DEFAULT NULL,
  `status` TINYINT(1) DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_scene_id` (`scene_id`),
  CONSTRAINT `fk_task_schedule_scene` FOREIGN KEY (`scene_id`) REFERENCES `scene` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;