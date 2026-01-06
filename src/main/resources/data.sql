-- -- filepath: d:\animal-adopt\src\main\resources\data.sql
-- -- Comprehensive schema for the animal-adopt application
-- -- Includes: users, sellers, pet types, pets, images, vaccination records,
-- -- adoption requests, messages, evaluations, conversations and helper tables.

DROP DATABASE IF EXISTS animaladopt;

CREATE DATABASE IF NOT EXISTS `animaladopt`
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE `animaladopt`;
SET NAMES utf8mb4;
DROP TABLE IF EXISTS `conversation_message`;
DROP TABLE IF EXISTS `conversation`;
DROP TABLE IF EXISTS `evaluation_videos`;
DROP TABLE IF EXISTS `evaluation_images`;
DROP TABLE IF EXISTS `evaluation`;
DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `adoption_env_photos`;
DROP TABLE IF EXISTS `adoption_request`;
DROP TABLE IF EXISTS `vaccination_record`;
DROP TABLE IF EXISTS `pet_image`;
DROP TABLE IF EXISTS `pet`;
DROP TABLE IF EXISTS `pet_type`;
DROP TABLE IF EXISTS `seller`;
DROP TABLE IF EXISTS `user_account`;

-- Users
CREATE TABLE `user_account` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(80) NOT NULL UNIQUE,
  `password` VARCHAR(200) NOT NULL,
  `email` VARCHAR(150) DEFAULT NULL,
  `phone` VARCHAR(50) DEFAULT NULL,
  `address` VARCHAR(300) DEFAULT NULL,
  `occupation` VARCHAR(120) DEFAULT NULL,
  `experience` TEXT DEFAULT NULL,
  `profile_pic` VARCHAR(500) DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Application users (adopters)';

-- Sellers
CREATE TABLE `seller` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(150) NOT NULL,
  `contact_info` VARCHAR(300) DEFAULT NULL,
  `location` VARCHAR(300) DEFAULT NULL,
  `profile_pic` VARCHAR(500) DEFAULT NULL,
  `login_name` VARCHAR(80) NOT NULL UNIQUE,
  `password` VARCHAR(200) NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Pet sellers or providers';

-- Pet types
CREATE TABLE `pet_type` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Pet categories/types';

-- Pets
CREATE TABLE `pet` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(150) NOT NULL,
  `type_id` INT NOT NULL,
  `age` INT DEFAULT NULL,
  `gender` ENUM('M','F','U') DEFAULT 'U',
  `breed` VARCHAR(150) DEFAULT NULL,
  `health_status` TEXT DEFAULT NULL,
  `personality_description` TEXT DEFAULT NULL,
  `adoption_requirements` TEXT DEFAULT NULL,
  `adopted_status` TINYINT(1) NOT NULL DEFAULT 0,
  `seller_id` BIGINT DEFAULT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_pet_type` (`type_id`),
  KEY `idx_pet_seller` (`seller_id`),
  CONSTRAINT `fk_pet_type` FOREIGN KEY (`type_id`) REFERENCES `pet_type`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_pet_seller` FOREIGN KEY (`seller_id`) REFERENCES `seller`(`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Pets available for adoption';

-- Pet images
CREATE TABLE `pet_image` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pet_id` BIGINT NOT NULL,
  `url` VARCHAR(1000) NOT NULL,
  `caption` VARCHAR(300) DEFAULT NULL,
  `is_primary` TINYINT(1) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_pet_image_pet` (`pet_id`),
  CONSTRAINT `fk_pet_image_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Images for pets';

-- Vaccination records
CREATE TABLE `vaccination_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `pet_id` BIGINT NOT NULL,
  `vaccine_name` VARCHAR(200) NOT NULL,
  `date_administered` DATE DEFAULT NULL,
  `notes` TEXT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_vacc_pet` (`pet_id`),
  CONSTRAINT `fk_vaccination_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Pet vaccination records';

-- Adoption requests
CREATE TABLE `adoption_request` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_number` VARCHAR(60) NOT NULL UNIQUE,
  `user_id` BIGINT NOT NULL,
  `pet_id` BIGINT NOT NULL,
  `address` VARCHAR(500) DEFAULT NULL,
  `occupation` VARCHAR(200) DEFAULT NULL,
  `experience` TEXT DEFAULT NULL,
  `status` ENUM('PENDING','APPROVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `rejection_reason` TEXT DEFAULT NULL,
  `submission_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_request_user` (`user_id`),
  KEY `idx_request_pet` (`pet_id`),
  CONSTRAINT `fk_request_user` FOREIGN KEY (`user_id`) REFERENCES `user_account`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_request_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Adoption applications from users';

-- Adoption environment photos (multiple photos per request)
CREATE TABLE `adoption_env_photos` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `url` VARCHAR(1000) NOT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_env_request` (`request_id`),
  CONSTRAINT `fk_env_request` FOREIGN KEY (`request_id`) REFERENCES `adoption_request`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Environment photos attached to adoption requests';

-- Messages (system notifications or simple chat messages)
CREATE TABLE `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `message_type` ENUM('NOTIFICATION','CHAT','SYSTEM') NOT NULL DEFAULT 'NOTIFICATION',
  `message_content` TEXT NOT NULL,
  `date_sent` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `is_read` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_message_user` (`user_id`),
  CONSTRAINT `fk_message_user` FOREIGN KEY (`user_id`) REFERENCES `user_account`(`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Notifications and messages';

-- Evaluations / reviews
CREATE TABLE `evaluation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `pet_id` BIGINT NOT NULL,
  `health_rating` TINYINT NOT NULL DEFAULT 5,
  `process_rating` TINYINT NOT NULL DEFAULT 5,
  `service_rating` TINYINT NOT NULL DEFAULT 5,
  `comment` TEXT DEFAULT NULL,
  `like_count` INT DEFAULT 0,
  `date_submitted` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_eval_user` (`user_id`),
  KEY `idx_eval_pet` (`pet_id`),
  CONSTRAINT `fk_eval_user` FOREIGN KEY (`user_id`) REFERENCES `user_account`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_eval_pet` FOREIGN KEY (`pet_id`) REFERENCES `pet`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='User evaluations after adoption';

CREATE TABLE `evaluation_images` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `evaluation_id` BIGINT NOT NULL,
  `url` VARCHAR(1000) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_eval_img_eval` (`evaluation_id`),
  CONSTRAINT `fk_eval_img_eval` FOREIGN KEY (`evaluation_id`) REFERENCES `evaluation`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

CREATE TABLE `evaluation_videos` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `evaluation_id` BIGINT NOT NULL,
  `url` VARCHAR(1000) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_eval_vid_eval` (`evaluation_id`),
  CONSTRAINT `fk_eval_vid_eval` FOREIGN KEY (`evaluation_id`) REFERENCES `evaluation`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;

CREATE TABLE `evaluation_reply` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `evaluation_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `content` TEXT NOT NULL,
  `date_submitted` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_reply_eval` (`evaluation_id`),
  CONSTRAINT `fk_reply_eval` FOREIGN KEY (`evaluation_id`) REFERENCES `evaluation`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Replies to evaluations';

-- Conversations (user <-> seller) and their messages
CREATE TABLE `conversation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `seller_id` BIGINT DEFAULT NULL,
  `is_unread` TINYINT(1) DEFAULT 1,
  `last_updated` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_conv_user` (`user_id`),
  KEY `idx_conv_seller` (`seller_id`),
  CONSTRAINT `fk_conv_user` FOREIGN KEY (`user_id`) REFERENCES `user_account`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_conv_seller` FOREIGN KEY (`seller_id`) REFERENCES `seller`(`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Conversation threads between user and seller';

CREATE TABLE `conversation_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `conversation_id` BIGINT NOT NULL,
  `sender_type` ENUM('USER','SELLER','SYSTEM') NOT NULL,
  `sender_id` BIGINT DEFAULT NULL,
  `message_content` TEXT NOT NULL,
  `sent_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `is_read` TINYINT(1) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_conv_msg_conv` (`conversation_id`),
  CONSTRAINT `fk_conv_msg_conv` FOREIGN KEY (`conversation_id`) REFERENCES `conversation`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Messages within a conversation';

-- Create seller image table to store seller profile pictures
CREATE TABLE IF NOT EXISTS `seller_image` (
                                              `id` BIGINT NOT NULL AUTO_INCREMENT,
                                              `seller_id` BIGINT NOT NULL,
                                              `url` VARCHAR(1000) NOT NULL,
    `image_type` VARCHAR(50) DEFAULT 'PROFILE',
    PRIMARY KEY (`id`),
    KEY `idx_seller_image_seller` (`seller_id`),
    CONSTRAINT `fk_seller_image_seller` FOREIGN KEY (`seller_id`) REFERENCES `seller`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='Seller profile images';

-- End of file
-- filepath: d:/animal-adopt/src/main/resources/data.sql
-- Comprehensive schema for the animal-adopt application


