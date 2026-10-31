-- Sprint 3: Driver Assignment Database Schema
-- Run on PostgreSQL after completing Sprint 1 and Sprint 2.

CREATE TABLE IF NOT EXISTS drivers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    distance_km DOUBLE PRECISION NOT NULL,
    estimated_arrival_minutes INTEGER NOT NULL,

    CONSTRAINT chk_driver_status
        CHECK (status IN ('AVAILABLE', 'BUSY')),

    CONSTRAINT chk_driver_distance
        CHECK (distance_km >= 0),

    CONSTRAINT chk_driver_arrival
        CHECK (estimated_arrival_minutes >= 0)
);

ALTER TABLE orders
ADD COLUMN IF NOT EXISTS driver_id INTEGER;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_orders_driver'
          AND conrelid = 'public.orders'::regclass
    ) THEN
        ALTER TABLE public.orders
        ADD CONSTRAINT fk_orders_driver
        FOREIGN KEY (driver_id)
        REFERENCES public.drivers(id)
        ON DELETE RESTRICT;
    END IF;
END $$;


-- Sprint 3: Customer Email Notifications
-- Email address used by the Observer Pattern

ALTER TABLE public.users
ADD COLUMN IF NOT EXISTS email VARCHAR(255);
