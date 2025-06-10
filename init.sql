-- init.sql jest używany tylko podczas pierwszego uruchomienia kontenera
-- PostgreSQL z Dockera, ale nie jest uruchamiany ponownie 
-- przy każdym starcie aplikacji.

-- Tworzenie tabel

CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id INTEGER NOT NULL,
    role_id INTEGER NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE work_hours (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL,
    work_date DATE NOT NULL,
    hours_worked NUMERIC(4,2) NOT NULL CHECK (hours_worked > 0 AND hours_worked <= 24),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE(user_id, work_date)
);

-- Dodanie indeksów

CREATE INDEX idx_work_hours_user_id ON work_hours(user_id);
CREATE INDEX idx_work_hours_date ON work_hours(work_date);
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);

-- Wstawienie domyślnych ról (zgodnie z konwencją Spring Security z prefiksem 'ROLE_')

INSERT INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_USER');

-- Wstawienie użytkownika admina z zahashowanym hasłem: "admin"
-- Używamy BCrypt hash dla hasła "admin"

INSERT INTO users (username, email, password, first_name, last_name)
VALUES ('admin', 'admin@example.com', '$2a$10$GRLdNijSQMUvl/au9ofL.eDwmoohzzS7.rmNSJZ.0FxO/BTk76klW', 'Admin', 'User');

-- Przypisanie roli ROLE_ADMIN dla użytkownika admin

INSERT INTO user_roles (user_id, role_id)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM roles WHERE name = 'ROLE_ADMIN')
);

-- Tworzenie funkcji do automatycznej aktualizacji pola updated_at

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE 'plpgsql';

-- Tworzenie triggerów dla automatycznej aktualizacji pola updated_at

CREATE TRIGGER update_users_updated_at
BEFORE UPDATE ON users
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_work_hours_updated_at
BEFORE UPDATE ON work_hours
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();
