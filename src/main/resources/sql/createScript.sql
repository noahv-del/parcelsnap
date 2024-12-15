create table if not exists barcode (
                                       id int primary key,
                                       barcode varchar(255) ,
                                       created_at timestamp
);

SELECT
    EXTRACT(MONTH FROM created_at) AS month,
    COUNT(id) AS parcels_received
FROM barcode
GROUP BY month
ORDER BY month;
