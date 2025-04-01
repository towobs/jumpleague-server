package de.tobs.jumpleague.data;

import de.tobs.jumpleague.JumpLeagueModule;

public class ModulLobbyData {
    // spielerid / GesamtZeit Easy,M,H,U,insgesanmt
    public int[] times;
    public int played;
    public int[] ranks;
    public int[] points;
    public int[] records;
    public int[] recordsSingle;
    public int punkte;

    public ModulLobbyData() {
        this.times = new int[5];
        this.ranks = new int[JumpLeagueModule.modulAnzahl];
        this.points = new int[JumpLeagueModule.modulAnzahl];
        this.records = new int[5];
        this.recordsSingle = new int[5];
    }
}
