CREATE DATABASE IF NOT EXISTS `tcm_prescription`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `tcm_prescription`;

CREATE TABLE IF NOT EXISTS `sys_admin_user`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `username`      VARCHAR(64)  NOT NULL,
    `password_hash` VARCHAR(255) NOT NULL,
    `password_salt` VARCHAR(64)  NOT NULL,
    `display_name`  VARCHAR(64)  NOT NULL,
    `role_code`     VARCHAR(32)           DEFAULT NULL,
    `status`        VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_admin_user_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_role`
(
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `role_code`  VARCHAR(32)  NOT NULL,
    `role_name`  VARCHAR(64)  NOT NULL,
    `status`     VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    `remark`     VARCHAR(255)          DEFAULT NULL,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_role_role_code` (`role_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_permission`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `permission_code` VARCHAR(64)  NOT NULL,
    `permission_name` VARCHAR(64)  NOT NULL,
    `module_code`     VARCHAR(32)  NOT NULL,
    `status`          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    `remark`          VARCHAR(255)          DEFAULT NULL,
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_permission_permission_code` (`permission_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_admin_user_role`
(
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL,
    `role_id`    BIGINT   NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_admin_user_role` (`user_id`, `role_id`),
    KEY `idx_sys_admin_user_role_role_id` (`role_id`),
    CONSTRAINT `fk_sys_admin_user_role_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_admin_user` (`id`),
    CONSTRAINT `fk_sys_admin_user_role_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_role_permission`
(
    `id`            BIGINT   NOT NULL AUTO_INCREMENT,
    `role_id`       BIGINT   NOT NULL,
    `permission_id` BIGINT   NOT NULL,
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_role_permission` (`role_id`, `permission_id`),
    KEY `idx_sys_role_permission_permission_id` (`permission_id`),
    CONSTRAINT `fk_sys_role_permission_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`),
    CONSTRAINT `fk_sys_role_permission_permission_id` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_jwt_blacklist`
(
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `jti`        VARCHAR(64)  NOT NULL,
    `expire_at`  DATETIME     NOT NULL,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_jwt_blacklist_jti` (`jti`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `patient_profile`
(
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT,
    `name`                VARCHAR(64)  NOT NULL,
    `gender`              TINYINT      NOT NULL,
    `age`                 INT          NOT NULL,
    `phone`               VARCHAR(32)           DEFAULT NULL,
    `constitution_type`   VARCHAR(64)           DEFAULT NULL,
    `pregnancy_status`    TINYINT               DEFAULT 0,
    `allergy_history`     VARCHAR(500)          DEFAULT NULL,
    `current_medications` VARCHAR(500)          DEFAULT NULL,
    `remark`              VARCHAR(500)          DEFAULT NULL,
    `status`              VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    `created_at`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `consultation_record`
(
    `id`                     BIGINT       NOT NULL AUTO_INCREMENT,
    `patient_id`             BIGINT       NOT NULL,
    `chief_complaint`        VARCHAR(500) NOT NULL,
    `symptom_tags`           VARCHAR(500)          DEFAULT NULL,
    `tongue_image_url`       VARCHAR(255)          DEFAULT NULL,
    `pulse_type`             VARCHAR(64)           DEFAULT NULL,
    `result_token`           VARCHAR(64)           DEFAULT NULL,
    `ai_syndrome`            VARCHAR(128)          DEFAULT NULL,
    `ai_treatment_principle` VARCHAR(255)          DEFAULT NULL,
    `ai_confidence`          DECIMAL(5, 2)         DEFAULT NULL,
    `emergency_flag`         TINYINT      NOT NULL DEFAULT 0,
    `status`                 VARCHAR(32)  NOT NULL DEFAULT 'DRAFT',
    `created_at`             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_consultation_patient_id` (`patient_id`),
    UNIQUE KEY `uk_consultation_result_token` (`result_token`),
    CONSTRAINT `fk_consultation_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient_profile` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `consultation_analysis_result`
(
    `id`                       BIGINT        NOT NULL AUTO_INCREMENT,
    `consultation_id`          BIGINT        NOT NULL,
    `provider`                 VARCHAR(32)   NOT NULL,
    `model_name`               VARCHAR(64)   NOT NULL,
    `syndrome`                 VARCHAR(128)           DEFAULT NULL,
    `treatment_principle`      VARCHAR(255)           DEFAULT NULL,
    `recommended_formula_name` VARCHAR(128)           DEFAULT NULL,
    `formula_summary`          VARCHAR(1000)          DEFAULT NULL,
    `herbs_json`               TEXT                   DEFAULT NULL,
    `decoction_method`         VARCHAR(500)           DEFAULT NULL,
    `medication_advice`        VARCHAR(500)           DEFAULT NULL,
    `cautions_json`            TEXT                   DEFAULT NULL,
    `confidence`               DECIMAL(5, 2)          DEFAULT NULL,
    `disclaimer`               VARCHAR(1000)          DEFAULT NULL,
    `raw_response`             MEDIUMTEXT             DEFAULT NULL,
    `created_at`               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_consultation_analysis_result_consultation_id` (`consultation_id`),
    CONSTRAINT `fk_consultation_analysis_result_consultation` FOREIGN KEY (`consultation_id`) REFERENCES `consultation_record` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `herb`
(
    `id`                         BIGINT       NOT NULL AUTO_INCREMENT,
    `herb_code`                  VARCHAR(64)  NOT NULL,
    `name`                       VARCHAR(64)  NOT NULL,
    `alias_name`                 VARCHAR(128)          DEFAULT NULL,
    `pinyin`                     VARCHAR(64)           DEFAULT NULL,
    `latin_name`                 VARCHAR(255)          DEFAULT NULL,
    `category_name`              VARCHAR(64)           DEFAULT NULL,
    `source`                     VARCHAR(255)          DEFAULT NULL,
    `processing_spec`            VARCHAR(128)          DEFAULT NULL,
    `nature_property`            VARCHAR(64)           DEFAULT NULL,
    `flavor`                     VARCHAR(64)           DEFAULT NULL,
    `meridian`                   VARCHAR(128)          DEFAULT NULL,
    `efficacy`                   VARCHAR(500)          DEFAULT NULL,
    `indications`                VARCHAR(500)          DEFAULT NULL,
    `usage_guidance`             VARCHAR(500)          DEFAULT NULL,
    `toxicity_level`             TINYINT      NOT NULL DEFAULT 0,
    `dosage_min_g`               DECIMAL(8, 2)         DEFAULT NULL,
    `dosage_max_g`               DECIMAL(8, 2)         DEFAULT NULL,
    `pregnancy_contraindication` TINYINT      NOT NULL DEFAULT 0,
    `contraindication_notes`     VARCHAR(500)          DEFAULT NULL,
    `status`                     VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    `created_at`                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_herb_code` (`herb_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `herb_pair_contraindication`
(
    `id`               BIGINT      NOT NULL AUTO_INCREMENT,
    `herb_id`          BIGINT      NOT NULL,
    `conflict_herb_id` BIGINT      NOT NULL,
    `conflict_type`    VARCHAR(32) NOT NULL,
    `risk_level`       VARCHAR(32) NOT NULL,
    `notes`            VARCHAR(500)         DEFAULT NULL,
    `created_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_herb_pair` (`herb_id`, `conflict_herb_id`, `conflict_type`),
    KEY `idx_herb_pair_conflict_herb_id` (`conflict_herb_id`),
    CONSTRAINT `fk_herb_pair_herb_id` FOREIGN KEY (`herb_id`) REFERENCES `herb` (`id`),
    CONSTRAINT `fk_herb_pair_conflict_herb_id` FOREIGN KEY (`conflict_herb_id`) REFERENCES `herb` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `prescription`
(
    `id`                     BIGINT       NOT NULL AUTO_INCREMENT,
    `prescription_no`        VARCHAR(32)  NOT NULL,
    `source_type`            VARCHAR(32)  NOT NULL,
    `patient_id`             BIGINT       NOT NULL,
    `consultation_record_id` BIGINT                DEFAULT NULL,
    `syndrome`               VARCHAR(128)          DEFAULT NULL,
    `treatment_principle`    VARCHAR(255)          DEFAULT NULL,
    `status`                 VARCHAR(32)  NOT NULL DEFAULT 'DRAFT',
    `total_herb_count`       INT          NOT NULL DEFAULT 0,
    `total_dose_g`           DECIMAL(10, 2)        DEFAULT NULL,
    `risk_level`             VARCHAR(32)           DEFAULT NULL,
    `audit_summary`          VARCHAR(500)          DEFAULT NULL,
    `decoction_method`       VARCHAR(500)          DEFAULT NULL,
    `medication_advice`      VARCHAR(500)          DEFAULT NULL,
    `created_by`             BIGINT                DEFAULT NULL,
    `created_at`             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_prescription_no` (`prescription_no`),
    KEY `idx_prescription_patient_id` (`patient_id`),
    KEY `idx_prescription_consultation_record_id` (`consultation_record_id`),
    CONSTRAINT `fk_prescription_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient_profile` (`id`),
    CONSTRAINT `fk_prescription_consultation` FOREIGN KEY (`consultation_record_id`) REFERENCES `consultation_record` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `prescription_item`
(
    `id`                 BIGINT        NOT NULL AUTO_INCREMENT,
    `prescription_id`    BIGINT        NOT NULL,
    `herb_id`            BIGINT        NOT NULL,
    `herb_name_snapshot` VARCHAR(64)   NOT NULL,
    `dosage_g`           DECIMAL(8, 2) NOT NULL,
    `role_type`          VARCHAR(32)            DEFAULT NULL,
    `decoction_sequence` INT                    DEFAULT NULL,
    `notes`              VARCHAR(255)           DEFAULT NULL,
    `created_at`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_prescription_item_prescription_id` (`prescription_id`),
    KEY `idx_prescription_item_herb_id` (`herb_id`),
    CONSTRAINT `fk_prescription_item_prescription` FOREIGN KEY (`prescription_id`) REFERENCES `prescription` (`id`),
    CONSTRAINT `fk_prescription_item_herb` FOREIGN KEY (`herb_id`) REFERENCES `herb` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS `prescription_review`
(
    `id`                    BIGINT        NOT NULL AUTO_INCREMENT,
    `prescription_id`       BIGINT        NOT NULL,
    `review_type`           VARCHAR(32)   NOT NULL,
    `safety_score`          DECIMAL(5, 2)          DEFAULT NULL,
    `rationality_score`     DECIMAL(5, 2)          DEFAULT NULL,
    `effectiveness_score`   DECIMAL(5, 2)          DEFAULT NULL,
    `personalization_score` DECIMAL(5, 2)          DEFAULT NULL,
    `conclusion`            VARCHAR(500)           DEFAULT NULL,
    `risk_alerts`           VARCHAR(1000)          DEFAULT NULL,
    `evidence_refs`         VARCHAR(1000)          DEFAULT NULL,
    `reviewer_id`           BIGINT                 DEFAULT NULL,
    `created_at`            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_prescription_review_prescription_id` (`prescription_id`),
    CONSTRAINT `fk_prescription_review_prescription` FOREIGN KEY (`prescription_id`) REFERENCES `prescription` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

INSERT IGNORE INTO `sys_admin_user`
(`id`, `username`, `password_hash`, `password_salt`, `display_name`, `role_code`, `status`)
VALUES (1, 'admin', 'fdf2d584882836c8e698829cbf3c7ba5386f5fcbbc6752d88ff9cfe7cbeae644',
        'tcm-admin-salt-001', 'System Admin', 'SUPER_ADMIN', 'ACTIVE');

INSERT IGNORE INTO `sys_role`
(`id`, `role_code`, `role_name`, `status`, `remark`)
VALUES (1, 'SUPER_ADMIN', 'Super Admin', 'ACTIVE', 'Full platform access'),
       (2, 'PHARMACIST', 'Pharmacist', 'ACTIVE', 'Review prescriptions and herbs');

INSERT IGNORE INTO `sys_permission`
(`id`, `permission_code`, `permission_name`, `module_code`, `status`, `remark`)
VALUES (1, 'system:user:view', 'View admin users', 'system', 'ACTIVE', NULL),
       (2, 'system:role:view', 'View roles', 'system', 'ACTIVE', NULL),
       (3, 'system:permission:view', 'View permissions', 'system', 'ACTIVE', NULL),
       (4, 'herb:view', 'View herbs', 'herb', 'ACTIVE', NULL),
       (5, 'herb:edit', 'Edit herbs', 'herb', 'ACTIVE', NULL),
       (6, 'patient:view', 'View patients', 'patient', 'ACTIVE', NULL),
       (7, 'patient:edit', 'Edit patients', 'patient', 'ACTIVE', NULL),
       (8, 'consultation:view', 'View consultations', 'consultation', 'ACTIVE', NULL),
       (9, 'consultation:edit', 'Edit consultations', 'consultation', 'ACTIVE', NULL),
       (10, 'prescription:view', 'View prescriptions', 'prescription', 'ACTIVE', NULL),
       (11, 'prescription:review', 'Review prescriptions', 'prescription', 'ACTIVE', NULL);

INSERT IGNORE INTO `sys_admin_user_role`
(`id`, `user_id`, `role_id`)
VALUES (1, 1, 1);

INSERT IGNORE INTO `sys_role_permission`
(`id`, `role_id`, `permission_id`)
VALUES (1, 1, 1),
       (2, 1, 2),
       (3, 1, 3),
       (4, 1, 4),
       (5, 1, 5),
       (6, 1, 6),
       (7, 1, 7),
       (8, 1, 8),
       (9, 1, 9),
       (10, 1, 10),
       (11, 1, 11),
       (12, 2, 4),
       (13, 2, 6),
       (14, 2, 8),
       (15, 2, 10),
       (16, 2, 11);

INSERT IGNORE INTO `herb`
(`id`, `herb_code`, `name`, `alias_name`, `pinyin`, `latin_name`, `category_name`, `source`,
 `processing_spec`, `nature_property`, `flavor`, `meridian`, `efficacy`, `indications`,
 `usage_guidance`, `toxicity_level`, `dosage_min_g`, `dosage_max_g`, `pregnancy_contraindication`,
 `contraindication_notes`, `status`)
VALUES (1, 'HERB_GAN_CAO', '甘草', '国老', 'gancao', 'Glycyrrhizae Radix Et Rhizoma', '补益', '豆科植物甘草根及根茎',
        '炙甘草', '平', '甘', '心、肺、脾、胃经', '补脾益气，清热解毒，调和诸药', '脾胃虚弱，咳嗽痰多，药性协调',
        '常规水煎服', 0, 3.00, 10.00, 0, '反甘遂、大戟、海藻、芫花', 'ACTIVE'),
       (2, 'HERB_GAN_SUI', '甘遂', NULL, 'gansui', 'Kansui Radix', '泻下', '大戟科植物甘遂块根',
        '生品', '寒', '苦、甘', '肺、肾、大肠经', '泻水逐饮，消肿散结', '水肿胀满，胸腹积水',
        '入丸散较多，内服宜谨慎', 2, 0.50, 1.50, 1, '反甘草，孕妇慎用', 'ACTIVE'),
       (3, 'HERB_HUANG_QI', '黄芪', NULL, 'huangqi', 'Astragali Radix', '补益', '豆科植物蒙古黄芪或膜荚黄芪根',
        '生黄芪', '微温', '甘', '肺、脾经', '补气升阳，益卫固表，托毒生肌，利水消肿', '气虚乏力，自汗，水肿',
        '常规水煎服', 0, 9.00, 30.00, 0, NULL, 'ACTIVE'),
       (4, 'HERB_FU_ZI', '附子', NULL, 'fuzi', 'Aconiti Lateralis Radix Praeparata', '温里', '毛茛科植物乌头子根加工品',
        '制附子', '热', '辛、甘', '心、肾、脾经', '回阳救逆，补火助阳，散寒止痛', '亡阳虚脱，肾阳不足，寒湿痹痛',
        '先煎，严格控制剂量', 3, 3.00, 15.00, 1, '有毒，需严格炮制并控制剂量', 'ACTIVE');

INSERT IGNORE INTO `herb_pair_contraindication`
(`id`, `herb_id`, `conflict_herb_id`, `conflict_type`, `risk_level`, `notes`)
VALUES (1, 1, 2, '十八反', 'HIGH', '甘草与甘遂同用存在经典配伍禁忌');
