\connect facility_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE facilities (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name                VARCHAR(160) NOT NULL,
  type                VARCHAR(30) NOT NULL CHECK (type IN ('COLLECTION_POINT','REPAIR_SHOP','RECOVERY_CENTRE','RECYCLING_FACILITY')),
  area                VARCHAR(120) NOT NULL,
  contact             VARCHAR(200),
  capacity_per_month  INTEGER CHECK (capacity_per_month >= 0),
  active              BOOLEAN NOT NULL DEFAULT TRUE,
  verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (verification_status IN ('PENDING','VERIFIED','REJECTED')),
  created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_fac_type_area ON facilities(type, area);

CREATE TABLE facility_capabilities (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  facility_id UUID NOT NULL REFERENCES facilities(id) ON DELETE CASCADE,
  kind        VARCHAR(10) NOT NULL CHECK (kind IN ('ACCEPTS','OFFERS')),
  value       VARCHAR(80) NOT NULL,                -- e.g. 'laptops', 'parts_harvesting'
  UNIQUE (facility_id, kind, value)
);

INSERT INTO facilities (id,name,type,area,contact,capacity_per_month,verification_status) VALUES
 ('70000000-0000-0000-0000-000000000001','Negombo Drop-off Point','COLLECTION_POINT','Negombo','negombo.drop@example.lk',200,'VERIFIED'),
 ('70000000-0000-0000-0000-000000000002','Colombo Fix-It Repair Shop','REPAIR_SHOP','Colombo','fixit@example.lk',80,'VERIFIED'),
 ('70000000-0000-0000-0000-000000000003','Colombo Component Recovery Centre','RECOVERY_CENTRE','Colombo','recovery@example.lk',120,'VERIFIED'),
 ('70000000-0000-0000-0000-000000000004','GreenCycle Recycling Facility','RECYCLING_FACILITY','Gampaha','greencycle@example.lk',500,'VERIFIED'),
 ('70000000-0000-0000-0000-000000000005','Kandy Repair Hub','REPAIR_SHOP','Kandy','kandyrepair@example.lk',60,'VERIFIED'),
 ('70000000-0000-0000-0000-000000000006','Galle Collection Point','COLLECTION_POINT','Galle','galle.drop@example.lk',100,'PENDING'),
 ('70000000-0000-0000-0000-000000000007','Unverified Scrap Dealer','RECYCLING_FACILITY','Colombo',NULL,50,'REJECTED');
INSERT INTO facility_capabilities (facility_id,kind,value) VALUES
 ('70000000-0000-0000-0000-000000000001','ACCEPTS','phones'),('70000000-0000-0000-0000-000000000001','ACCEPTS','laptops'),
 ('70000000-0000-0000-0000-000000000002','ACCEPTS','phones'),('70000000-0000-0000-0000-000000000002','ACCEPTS','laptops'),
 ('70000000-0000-0000-0000-000000000002','OFFERS','repair'),('70000000-0000-0000-0000-000000000002','OFFERS','refurbishment'),
 ('70000000-0000-0000-0000-000000000003','ACCEPTS','laptops'),('70000000-0000-0000-0000-000000000003','ACCEPTS','phones'),
 ('70000000-0000-0000-0000-000000000003','OFFERS','parts_harvesting'),('70000000-0000-0000-0000-000000000003','OFFERS','parts_testing'),
 ('70000000-0000-0000-0000-000000000004','ACCEPTS','circuit_boards'),('70000000-0000-0000-0000-000000000004','ACCEPTS','laptops'),
 ('70000000-0000-0000-0000-000000000004','OFFERS','recycling'),
 ('70000000-0000-0000-0000-000000000005','ACCEPTS','laptops'),('70000000-0000-0000-0000-000000000005','OFFERS','repair');
