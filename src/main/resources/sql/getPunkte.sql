SELECT UUID,SUM(
        CASE
            WHEN rank = 1 THEN 15
            WHEN rank = 2 THEN 12
            WHEN rank = 3 THEN 10
            WHEN rank = 4 THEN 8
            WHEN rank = 5 THEN 6
            WHEN rank = 6 THEN 5
            WHEN rank = 7 THEN 4
            WHEN rank = 8 THEN 3
            WHEN rank = 9 THEN 2
            WHEN rank = 10 THEN 1
            ELSE 0 END) AS PUNKTE
FROM rank
GROUP BY UUID