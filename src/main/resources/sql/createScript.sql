create table if not exists barcode (
                                       id int primary key,
                                       barcode varchar(255) ,
                                       created_at timestamp
);

SELECT EXTRACT(MONTH FROM created_at) AS month, COUNT(*)
FROM barcode
WHERE EXTRACT(YEAR FROM created_at) = 2024
GROUP BY month
ORDER BY month;

SELECT EXTRACT(MONTH FROM created_at) AS month, COUNT(*)
FROM barcode
WHERE EXTRACT(YEAR FROM created_at) = 2024
GROUP BY month
ORDER BY month;
