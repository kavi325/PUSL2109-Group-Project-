\connect passport_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE passports (
  id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id  UUID NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE passport_events (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  passport_id UUID NOT NULL REFERENCES passports(id),
  device_id   UUID NOT NULL,
  event_type  VARCHAR(30) NOT NULL CHECK (event_type IN
    ('REGISTERED','DONATION_LISTED','DONATION_TRANSFERRED','COLLECTION_REQUESTED','COLLECTION_COMPLETED',
     'ASSESSED','REPAIR_STARTED','REPAIRED','REFURBISHED','PARTS_HARVESTED','PART_LISTED','PART_TRANSFERRED',
     'SENT_TO_RECYCLING','RECYCLED','CLOSED')),
  part_id     UUID,                                -- set for PART_LISTED / PART_TRANSFERRED (parts story)
  actor_id    UUID,                                -- user who caused it
  source      VARCHAR(30),                         -- which service wrote it, e.g. 'collection-service'
  description VARCHAR(500),
  occurred_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_events_device_time ON passport_events(device_id, occurred_at);
CREATE INDEX idx_events_part ON passport_events(part_id);

-- Diary lines can be ADDED but never edited or deleted (enforced in the database itself)
CREATE FUNCTION passport_events_immutable() RETURNS trigger AS $$
BEGIN
  RAISE EXCEPTION 'passport_events are append-only: % not allowed', TG_OP;
END; $$ LANGUAGE plpgsql;
CREATE TRIGGER trg_events_no_update BEFORE UPDATE ON passport_events FOR EACH ROW EXECUTE FUNCTION passport_events_immutable();
CREATE TRIGGER trg_events_no_delete BEFORE DELETE ON passport_events FOR EACH ROW EXECUTE FUNCTION passport_events_immutable();

-- Seed: full journey of the Dell laptop (Story 1) + start of the other devices
INSERT INTO passports (id,device_id) VALUES
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001'),
 ('80000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002'),
 ('80000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000003'),
 ('80000000-0000-0000-0000-000000000004','10000000-0000-0000-0000-000000000004'),
 ('80000000-0000-0000-0000-000000000005','10000000-0000-0000-0000-000000000005');
INSERT INTO passport_events (passport_id,device_id,event_type,part_id,source,description,occurred_at) VALUES
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','REGISTERED',NULL,'device-service','Dell Latitude 5490 registered',now()-interval '8 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','COLLECTION_REQUESTED',NULL,'collection-service','Pickup requested in Negombo',now()-interval '7 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','COLLECTION_COMPLETED',NULL,'collection-service','Delivered to Colombo Component Recovery Centre',now()-interval '6 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','ASSESSED',NULL,'repair-service','Main board dead; decision Harvest Parts',now()-interval '5 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','PARTS_HARVESTED',NULL,'component-service','RAM, SSD, keyboard removed and tested',now()-interval '4 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','PART_LISTED','30000000-0000-0000-0000-000000000001','component-service','RAM listed on exchange',now()-interval '4 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','PART_TRANSFERRED','30000000-0000-0000-0000-000000000001','component-service','RAM transferred to new user',now()-interval '3 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','SENT_TO_RECYCLING',NULL,'recycling-service','Remains accepted by GreenCycle',now()-interval '2 days'),
 ('80000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','RECYCLED',NULL,'recycling-service','Materials recorded; battery to authorised handler',now()-interval '1 day'),
 ('80000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002','REGISTERED',NULL,'device-service','Samsung Galaxy A32 registered',now()-interval '3 days'),
 ('80000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002','DONATION_LISTED',NULL,'donation-service','Listed for free donation',now()-interval '2 days'),
 ('80000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000003','REGISTERED',NULL,'device-service','HP Pavilion 15 registered',now()-interval '3 days'),
 ('80000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000003','ASSESSED',NULL,'repair-service','Weak battery, broken keys; decision Repair',now()-interval '1 day'),
 ('80000000-0000-0000-0000-000000000004','10000000-0000-0000-0000-000000000004','REGISTERED',NULL,'device-service','Samsung Galaxy J7 registered',now()-interval '2 days'),
 ('80000000-0000-0000-0000-000000000005','10000000-0000-0000-0000-000000000005','REGISTERED',NULL,'device-service','Lenovo Tab M10 registered',now()-interval '1 day');
