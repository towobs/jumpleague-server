package de.tobs.jumpleague.data.enums;

import org.bukkit.util.Vector;

public enum PvPArena {
    Dust2(new Vector(1200015.5, 62, -31.5), new Vector[]{
            new Vector(1200045, 53, 20),
            new Vector( 1200049, 54, -10),
            new Vector(1200025, 53, -33),
            new Vector(1200028, 57, -51),
            new Vector(1200005, 53, -56),
            new Vector(1199972, 53, -49),
            new Vector(1200009, 53, -32),
            new Vector( 1200010, 50, -4),
            new Vector(1200026, 54, -12),
            new Vector(1199995, 53, -4),
            new Vector( 1199980, 56, 17),
            new Vector(1199964, 56, 30),
            new Vector(1199954, 57, 37),
            new Vector( 1199948, 53, 14),
            new Vector( 1199982, 50, 23),
            new Vector( 1199948,53,-5),
            new Vector(1199957,53,-28),
            new Vector(1199972,53,-15)}),
    Mystic(new Vector(1300007, 61, 1), new Vector[]{
            new Vector(1300017, 47, 81),
            new Vector( 1300028, 52, 54),
            new Vector(1300043, 51, 30),
            new Vector(1300062, 50, -6),
            new Vector(1300049, 51, -33),
            new Vector(1300023, 56, -41),
            new Vector(1300000, 50, -56),
            new Vector(1299971, 50, -70),
            new Vector(1299952,50, -51),
            new Vector(1299939, 51, -23),
            new Vector(1299928, 51, 11),
            new Vector(1299950, 49, 40),
            new Vector(1299990, 50, 43),
            new Vector(1300013, 51, 31),
            new Vector(1299994, 50, 17),
            new Vector(1299962, 50, 16),
            new Vector(1299951, 57, -5),
            new Vector(1299964, 50, -27),
            new Vector( 1299989, 50, -18),
            new Vector( 1300005, 50, 1),
            new Vector(1300024, 54, -22 )}),
    Raid(new Vector(1400000, 52, 12), new Vector[]{
            new Vector(1400067, 49, -6),
            new Vector( 1400046, 49, 18),
            new Vector(1400051, 49, 9),
            new Vector(1400035, 50, 32 ),
            new Vector(1400020, 51, 29),
            new Vector(1400001, 51, 56),
            new Vector(1400006, 51, 23),
            new Vector(1399954, 53, 42),
            new Vector(1399939, 53, 15),
            new Vector( 1399927, 51, -5),
            new Vector(1399951, 51, 3),
            new Vector(1399965, 47, -33),
            new Vector(1399943, 47, -44 ),
            new Vector( 1400007, 47, -37 ),
            new Vector( 1400049, 49, -31),
            new Vector(1400031, 51, -5),
            new Vector(1400022, 51, 13),
            new Vector(1400014, 51, -8),
            new Vector(1400008, 51, 8 ),
            new Vector( 1399985, 51, 6),
            new Vector(1399978, 51, -6 ),
            new Vector( 1399965, 51, 3 )});

    private final Vector specSpawn;
    private final Vector[] spawns;

    PvPArena(Vector specSpawn,Vector[] spawns) {
        this.specSpawn=specSpawn;
        this.spawns=spawns;
    }

    public Vector getSpecSpawn() {
        return specSpawn;
    }

    public Vector[] getSpawns() {
        return spawns;
    }
}
