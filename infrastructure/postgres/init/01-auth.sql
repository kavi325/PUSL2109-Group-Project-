\connect auth_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE users (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name          VARCHAR(120) NOT NULL,
  email         VARCHAR(200) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,           -- BCrypt hash, never plain text
  role          VARCHAR(20)  NOT NULL DEFAULT 'PUBLIC'
                CHECK (role IN ('PUBLIC','TECHNICIAN','COLLECTOR','FACILITY','ADMIN')),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
-- Demo users. Password for all = "Password123!" (hash generated with pgcrypto bcrypt;
-- Spring's BCryptPasswordEncoder can verify $2a$ hashes)
INSERT INTO users (id,name,email,password_hash,role) VALUES
 ('00000000-0000-0000-0000-0000000000a1','Admin Perera','admin@circularloop.lk',crypt('Password123!',gen_salt('bf')),'ADMIN'),
 ('00000000-0000-0000-0000-0000000000a2','Nimali Silva','nimali@example.lk',crypt('Password123!',gen_salt('bf')),'PUBLIC'),
 ('00000000-0000-0000-0000-0000000000a3','Kasun Collector','kasun@example.lk',crypt('Password123!',gen_salt('bf')),'COLLECTOR'),
 ('00000000-0000-0000-0000-0000000000a4','Tharindu Technician','tharindu@example.lk',crypt('Password123!',gen_salt('bf')),'TECHNICIAN'),
 ('00000000-0000-0000-0000-0000000000a5','Recovery Centre Staff','recovery@example.lk',crypt('Password123!',gen_salt('bf')),'FACILITY'),
 ('00000000-0000-0000-0000-0000000000a6','Dilshan Student','dilshan@example.lk',crypt('Password123!',gen_salt('bf')),'PUBLIC');
