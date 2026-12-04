CREATE TABLE IF NOT EXISTS customer_totals (
    run_date       DATE NOT NULL,
    customer       VARCHAR(100) NOT NULL,
    partition_name VARCHAR(50) NOT NULL,
    total_amount   DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (run_date, customer, partition_name)
);
