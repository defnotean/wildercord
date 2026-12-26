package dev.wildercord.world.sites.oathhold;

/** The two curtain walls. Recess the ordinary parapet under the
 * gatehouses and bastions before opening their through passages. */
public final class OathholdFortifications {
    private OathholdFortifications(){}

    public static void build(OathholdCanvas c){
        for(boolean outer:new boolean[]{false,true}){
            Curtain.place(c,outer);
            CityGates.place(c,outer);
            BeaconTower.place(c,outer);
        }
        SovereignSteps.place(c);
        PalaceFalls.place(c);
        SeaGates.place(c);
    }
}
