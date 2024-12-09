    create table if not exists barcode (
        id int primary key,
        barcode varchar(255) ,
        created_at timestamp
    );


    CREATE table if not exists backup_barcode(
    id int primary key,
    barcode varchar(255) ,
    created_at timestamp,
    picked_up_at timestamp

);


SELECT * FROM barcode where id = 107 order by 1 ;
SELECT * FROM backup_barcode where id = 107  order by 1;

SELECT * FROM barcode WHERE created_at BETWEEN '2024-12-05 00:00:00' AND '2024-12-05 23:59:59';

    SELECT EXTRACT(HOUR FROM created_at) AS hour, COUNT(*)
    FROM backup_barcode
    WHERE created_at BETWEEN '2024-12-05 00:00:00' AND '2024-12-05 23:59:59'
    GROUP BY hour
    ORDER BY hour;

    SELECT EXTRACT(HOUR FROM created_at) AS hour, COUNT(*) AS count
    FROM backup_barcode
    WHERE created_at BETWEEN '2024-12-05 00:00:00' AND '2024-12-05 23:59:59'
    GROUP BY hour
    ORDER BY hour;






