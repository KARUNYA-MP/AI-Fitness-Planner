-- ============================================================
-- AuraFit Fitness Planner - Complete MySQL Database Setup
-- ============================================================
-- Run this in MySQL Workbench or mysql command line:
--   mysql -u root -p < database_setup.sql
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS fitplannerdb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE fitplannerdb;

-- ============================================================
-- 2. USERS TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    username        VARCHAR(255)    NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    password        VARCHAR(255)    NOT NULL,
    reset_token     VARCHAR(255)    DEFAULT NULL,
    reset_token_expiry DATETIME(6) DEFAULT NULL,
    created_at      DATETIME(6)     DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. USER_PROFILES TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS user_profiles (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    user_id             BIGINT          NOT NULL,
    full_name           VARCHAR(255)    NOT NULL,
    age                 INT             NOT NULL,
    gender              VARCHAR(255)    NOT NULL,
    height              DOUBLE          NOT NULL,
    weight              DOUBLE          NOT NULL,
    bmi                 DOUBLE          NOT NULL,
    fitness_goal        VARCHAR(255)    NOT NULL,
    activity_level      VARCHAR(255)    NOT NULL,
    workout_experience  VARCHAR(255)    NOT NULL,
    food_preference     VARCHAR(255)    NOT NULL,
    water_intake_goal   DOUBLE          NOT NULL,
    sleep_hours_goal    DOUBLE          NOT NULL,
    medical_conditions  VARCHAR(1000)   DEFAULT NULL,
    created_at          DATETIME(6)     DEFAULT NULL,
    updated_at          DATETIME(6)     DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_profiles_user (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. FITNESS_PLANS TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS fitness_plans (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    user_id             BIGINT          NOT NULL,
    calories_target     INT             NOT NULL,
    diet_plan_json      TEXT            DEFAULT NULL,
    workout_plan_json   TEXT            DEFAULT NULL,
    created_at          DATETIME(6)     DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fitness_plans_user (user_id),
    CONSTRAINT fk_fitness_plans_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. DAILY_LOGS TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS daily_logs (
    id                      BIGINT      NOT NULL AUTO_INCREMENT,
    user_id                 BIGINT      NOT NULL,
    log_date                DATE        NOT NULL,
    current_weight          DOUBLE      DEFAULT NULL,
    water_intake            DOUBLE      DEFAULT NULL,
    calories_consumed       INT         DEFAULT NULL,
    calories_burned         INT         DEFAULT NULL,
    workout_completed       TINYINT(1)  DEFAULT 0,
    sleep_hours             DOUBLE      DEFAULT NULL,
    body_measurements_json  TEXT        DEFAULT NULL,
    created_at              DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_daily_logs_user_date (user_id, log_date),
    CONSTRAINT fk_daily_logs_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. CHAT_MESSAGES TABLE
-- ============================================================
CREATE TABLE IF NOT EXISTS chat_messages (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    user_id     BIGINT          NOT NULL,
    sender      VARCHAR(255)    NOT NULL,
    message     TEXT            NOT NULL,
    created_at  DATETIME(6)     DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- DONE! All 5 tables created successfully.
-- ============================================================
-- Tables:
--   1. users           - User accounts (login, registration)
--   2. user_profiles   - Health assessment data (BMI, goals, diet preference)
--   3. fitness_plans   - AI-generated workout & diet plans (JSON)
--   4. daily_logs      - Daily progress tracking (weight, water, calories, sleep)
--   5. chat_messages   - AI chatbot conversation history
-- ============================================================
