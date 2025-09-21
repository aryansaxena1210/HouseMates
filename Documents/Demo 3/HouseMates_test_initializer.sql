-- ===== Reset DB =====
DROP DATABASE IF EXISTS frat_app;
CREATE DATABASE frat_app CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE frat_app;

-- ===== Core =====
CREATE TABLE houses (
  house_id   BIGINT PRIMARY KEY AUTO_INCREMENT,
  name       VARCHAR(120) NOT NULL UNIQUE,
  address    VARCHAR(255),
  is_greek   BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE users (
  user_id       BIGINT PRIMARY KEY AUTO_INCREMENT,
  house_id      BIGINT NULL,                                  -- Lives At
  email         VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  first_name    VARCHAR(100),
  last_name     VARCHAR(100),
  status        ENUM('active','alumni','inactive') NOT NULL DEFAULT 'active',
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_users_house
    FOREIGN KEY (house_id) REFERENCES houses(house_id)
    ON UPDATE CASCADE ON DELETE SET NULL
);

-- ===== Tasks & Assignments (Todo) =====
CREATE TABLE tasks (
  task_id     BIGINT PRIMARY KEY AUTO_INCREMENT,
  house_id    BIGINT NOT NULL,
  task_name   VARCHAR(200) NOT NULL,
  type        ENUM('dish','cleaning','payment','other') NOT NULL DEFAULT 'other',
  due_at      DATETIME NULL,
  completed   BOOLEAN NOT NULL DEFAULT FALSE,
  created_by  BIGINT NULL,                                    -- who posted the task
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_tasks_house
    FOREIGN KEY (house_id) REFERENCES houses(house_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_tasks_creator
    FOREIGN KEY (created_by) REFERENCES users(user_id)
    ON UPDATE CASCADE ON DELETE SET NULL
);

CREATE TABLE task_assignments (                             -- User ↔ Task (M:N)
  task_id     BIGINT NOT NULL,
  user_id     BIGINT NOT NULL,
  status      ENUM('assigned','in_progress','done','skipped') NOT NULL DEFAULT 'assigned',
  assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  completed_at TIMESTAMP NULL,
  PRIMARY KEY (task_id, user_id),
  CONSTRAINT fk_ta_task FOREIGN KEY (task_id) REFERENCES tasks(task_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_ta_user FOREIGN KEY (user_id) REFERENCES users(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE
);

-- ===== Events (Posted) =====
CREATE TABLE events (
  event_id   BIGINT PRIMARY KEY AUTO_INCREMENT,
  house_id   BIGINT NOT NULL,
  name       VARCHAR(200) NOT NULL,
  description TEXT,
  location   VARCHAR(200),
  starts_at  DATETIME NOT NULL,
  ends_at    DATETIME NULL,
  created_by BIGINT NULL,                                     -- who posted the event
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_events_house
    FOREIGN KEY (house_id) REFERENCES houses(house_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_events_creator
    FOREIGN KEY (created_by) REFERENCES users(user_id)
    ON UPDATE CASCADE ON DELETE SET NULL
);

-- ===== Payments (Pay) =====
CREATE TABLE payments (
  payment_id  BIGINT PRIMARY KEY AUTO_INCREMENT,
  house_id    BIGINT NOT NULL,
  user_id     BIGINT NOT NULL,                               -- who owes / pays
  details     VARCHAR(255),
  amount      DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
  pay_by_date DATETIME NULL,
  is_paid     BOOLEAN NOT NULL DEFAULT FALSE,
  paid_at     DATETIME NULL,
  created_by  BIGINT NULL,                                   -- who created the charge
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pay_house   FOREIGN KEY (house_id) REFERENCES houses(house_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_pay_user    FOREIGN KEY (user_id)  REFERENCES users(user_id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_pay_creator FOREIGN KEY (created_by) REFERENCES users(user_id)
    ON UPDATE CASCADE ON DELETE SET NULL
);

-- ===== Minimal seed (optional) =====
INSERT INTO houses (name, address) VALUES ('Alpha House', '123 Greek Row');
INSERT INTO users  (house_id, email, password_hash, first_name, last_name)
VALUES (1, 'president@alpha.edu', '$2y$hashed', 'Alex', 'President');

INSERT INTO tasks (house_id, task_name, type, due_at, created_by)
VALUES (1, 'Dish duty', 'dish', DATE_ADD(NOW(), INTERVAL 1 DAY), 1);

INSERT INTO task_assignments (task_id, user_id) VALUES (1, 1);

INSERT INTO events (house_id, name, location, starts_at, created_by)
VALUES (1, 'Chapter Meeting', 'Living Room', DATE_ADD(NOW(), INTERVAL 3 DAY), 1);

INSERT INTO payments (house_id, user_id, details, amount, pay_by_date, created_by)
VALUES (1, 1, 'House dues September', 50.00, DATE_ADD(NOW(), INTERVAL 7 DAY), 1);