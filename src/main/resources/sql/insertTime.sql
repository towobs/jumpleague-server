INSERT INTO times (uuid,parkour,ticks) VALUES (?::uuid,?,?)
ON CONFLICT (uuid,parkour)
DO UPDATE SET uuid=EXCLUDED.uuid,
parkour=EXCLUDED.parkour,
ticks=EXCLUDED.ticks;