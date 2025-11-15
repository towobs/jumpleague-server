INSERT INTO times (uuid,parkour,ticks)
VALUES (?::uuid,?,?)
ON CONFLICT (uuid,parkour)
DO UPDATE SET ticks=EXCLUDED.ticks;