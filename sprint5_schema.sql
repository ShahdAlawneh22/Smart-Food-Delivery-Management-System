-- ============================================================
-- Smart Food Delivery Management System
-- Sprint 5 - Order Types and Driver Polymorphism
-- Safe to rerun: adds columns and refreshes named constraints.
-- ============================================================

BEGIN;

ALTER TABLE public.orders
    ADD COLUMN IF NOT EXISTS order_type VARCHAR(20)
        NOT NULL DEFAULT 'STANDARD';
ALTER TABLE public.orders
    ADD COLUMN IF NOT EXISTS express_fee NUMERIC(10,2)
        NOT NULL DEFAULT 0;
ALTER TABLE public.orders
    ADD COLUMN IF NOT EXISTS scheduled_delivery_time TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE public.orders
    DROP CONSTRAINT IF EXISTS chk_orders_order_type;
ALTER TABLE public.orders
    ADD CONSTRAINT chk_orders_order_type
        CHECK (order_type IN ('STANDARD', 'EXPRESS', 'SCHEDULED'));
ALTER TABLE public.orders
    DROP CONSTRAINT IF EXISTS chk_orders_express_fee;
ALTER TABLE public.orders
    ADD CONSTRAINT chk_orders_express_fee
        CHECK (
            express_fee >= 0
            AND ((order_type = 'EXPRESS' AND express_fee > 0)
                 OR (order_type <> 'EXPRESS' AND express_fee = 0))
        );
ALTER TABLE public.orders
    DROP CONSTRAINT IF EXISTS chk_orders_schedule_time;
ALTER TABLE public.orders
    ADD CONSTRAINT chk_orders_schedule_time
        CHECK (
            (order_type = 'SCHEDULED'
                AND scheduled_delivery_time IS NOT NULL)
            OR
            (order_type <> 'SCHEDULED'
                AND scheduled_delivery_time IS NULL)
        );

ALTER TABLE public.drivers
    ADD COLUMN IF NOT EXISTS driver_type VARCHAR(30)
        NOT NULL DEFAULT 'GENERIC';
ALTER TABLE public.drivers
    ADD COLUMN IF NOT EXISTS max_delivery_distance_km NUMERIC(10,2);
ALTER TABLE public.drivers
    ADD COLUMN IF NOT EXISTS max_order_items INTEGER;
ALTER TABLE public.drivers
    ADD COLUMN IF NOT EXISTS battery_range_km NUMERIC(10,2);

ALTER TABLE public.drivers
    DROP CONSTRAINT IF EXISTS chk_drivers_driver_type;
ALTER TABLE public.drivers
    ADD CONSTRAINT chk_drivers_driver_type
        CHECK (driver_type IN (
            'GENERIC', 'BICYCLE', 'MOTORCYCLE', 'CAR', 'ELECTRIC_VEHICLE'));
ALTER TABLE public.drivers
    DROP CONSTRAINT IF EXISTS chk_drivers_type_capacity;
ALTER TABLE public.drivers
    ADD CONSTRAINT chk_drivers_type_capacity
        CHECK (
            (driver_type NOT IN ('BICYCLE', 'MOTORCYCLE')
                OR (max_delivery_distance_km IS NOT NULL
                    AND max_delivery_distance_km > 0))
            AND (driver_type <> 'CAR'
                OR (max_order_items IS NOT NULL AND max_order_items > 0))
            AND (driver_type <> 'ELECTRIC_VEHICLE'
                OR battery_range_km IS NOT NULL)
        );
ALTER TABLE public.drivers
    DROP CONSTRAINT IF EXISTS chk_drivers_capacity_values;
ALTER TABLE public.drivers
    ADD CONSTRAINT chk_drivers_capacity_values
        CHECK (
            (max_delivery_distance_km IS NULL
                OR max_delivery_distance_km > 0)
            AND (max_order_items IS NULL OR max_order_items > 0)
            AND (battery_range_km IS NULL OR battery_range_km >= 0)
        );

COMMIT;

-- Existing orders remain STANDARD and existing drivers remain GENERIC.
-- Set vehicle type and the matching capacity columns when configuring a
-- driver; assignment then applies the corresponding polymorphic rule.
