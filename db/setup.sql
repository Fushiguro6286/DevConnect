-- One-time local database setup for DevConnect (Group B).
-- Run as a PostgreSQL superuser, e.g.:
--   psql -U postgres -f db/setup.sql
-- Pick your own password and put the same value in local.properties (never commit it).

CREATE ROLE devconnect_b LOGIN PASSWORD 'choose-a-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;

-- Tables are created by Hibernate on first start (spring.jpa.hibernate.ddl-auto=update).
