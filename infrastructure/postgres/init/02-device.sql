\connect device_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE devices (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id    UUID NOT NULL,                       -- user id from auth-service (no FK across DBs)
  type        VARCHAR(20) NOT NULL CHECK (type IN ('LAPTOP','PHONE','TABLET','OTHER')),
  brand       VARCHAR(80) NOT NULL,
  model       VARCHAR(120) NOT NULL,
  condition   VARCHAR(20) NOT NULL CHECK (condition IN ('WORKING','MINOR_FAULT','DAMAGED','DEAD')),
  photo_url   VARCHAR(500),
  description VARCHAR(1000),
  status      VARCHAR(30) NOT NULL DEFAULT 'REGISTERED'
              CHECK (status IN ('REGISTERED','AWAITING_COLLECTION','IN_ASSESSMENT','IN_REPAIR',
                                'DONATED','HARVESTED','SENT_TO_RECYCLING','RECYCLED','CLOSED')),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_devices_owner  ON devices(owner_id);
CREATE INDEX idx_devices_status ON devices(status);
CREATE INDEX idx_devices_type   ON devices(type);

INSERT INTO devices (id,owner_id,type,brand,model,condition,description,status) VALUES
 ('10000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-0000000000a2','LAPTOP','Dell','Latitude 5490','DAMAGED','Main board dead. RAM, SSD, keyboard still good.','CLOSED'),   -- Story 1
 ('10000000-0000-0000-0000-000000000002','00000000-0000-0000-0000-0000000000a2','PHONE','Samsung','Galaxy A32','WORKING','Works perfectly, upgraded to a new phone.','REGISTERED'),           -- Story 2
 ('10000000-0000-0000-0000-000000000003','00000000-0000-0000-0000-0000000000a2','LAPTOP','HP','Pavilion 15','MINOR_FAULT','Weak battery and two broken keys.','REGISTERED'),                    -- Story 3
 ('10000000-0000-0000-0000-000000000004','00000000-0000-0000-0000-0000000000a6','PHONE','Samsung','Galaxy J7','DEAD','Will not switch on. Screen unbroken.','AWAITING_COLLECTION'),                   -- Story 4
 ('10000000-0000-0000-0000-000000000005','00000000-0000-0000-0000-0000000000a6','TABLET','Lenovo','Tab M10','MINOR_FAULT','Charging port loose.','REGISTERED');
