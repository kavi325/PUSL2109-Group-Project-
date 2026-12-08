\connect analytics_db
CREATE EXTENSION IF NOT EXISTS pgcrypto;
-- Analytics owns ONLY saved snapshots. Live numbers come from other services' APIs.
CREATE TABLE analytics_snapshots (
  id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  taken_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  totals   JSONB NOT NULL                          -- {"registered":5,"donated":0,...}
);
CREATE INDEX idx_snapshots_time ON analytics_snapshots(taken_at DESC);
INSERT INTO analytics_snapshots (totals) VALUES
 ('{"registered":5,"donated":0,"repaired":0,"refurbished":0,"harvested":2,"recycled":1,"materials":{"received_kg":1.7,"recovered_kg":1.08}}');
