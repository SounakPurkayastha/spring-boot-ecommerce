--    While ddl-auto: update feels like magic during development, it is a ticking time bomb for a production environment.
--
--    1. Lack of Control and Predictability
--    Destructive Changes: If you rename a field in your Java class, Hibernate
--    won't "rename" the column. It will create a new column and leave the old one there with all the old data,
--    or in some configurations, it might even drop the old column entirely.

--    2. Performance Risks
--    Locking: Running an ALTER TABLE command on a table with 10 million rows can "lock" the table. This means your app can't
--    read or write to that table while the change is happening, causing a complete system outage.

--    3. Auditability and Rollbacks
--    With tools like Flyway or Liquibase, your SQL changes are stored in your Git repository. You can see exactly who changed
--    a column and why.
--    Versioned migration scripts allow you to "roll back" to a previous version of the database schema if something goes wrong.
--    With ddl-auto, there is no "undo" button.

CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- This index is what makes your API fast when users filter by category
CREATE INDEX idx_product_category ON products(category);