package dev.wildercord.aura.world;

public final class DrillBannerMarshalTest extends OathGallery {
    public DrillBannerMarshalTest(){super(OathForm.House.MARSHAL);}

    @Override protected void record(){
        attempt(2,0,"solar_aegis_guard",0,3.5);
        attempt(3,0,"radiant_sunblade_cleave",0,3.24);
        attempt(4,0,"sovereign_judgment",0,4.5);
        attempt(6,0,"banner_sweep",0,3.15);
        attempt(7,0,"sunlance_thrust",0,3.62);
        attempt(8,0,"rallying_cry",0,5.54);
        attempt(9,0,"solar_flare",0,4.9);
        attempt(10,0,"banner_charge",0,3.67);
        attempt(11,0,"judgment_beam",0,7.5);
        attempt(12,0,"aegis_bash",0,2.05);
        attempt(13,0,"dawn_uppercut",0,3.03);
        attempt(14,0,"consecrated_ground",0,5.35);
        attempt(15,0,"heavenly_lance",0,5.01);
        attempt(16,0,"sovereign_riposte",0,3.1);
        attempt(17,0,"banner_plant",0,4.9);
        attempt(18,0,"solar_eclipse",2.1,3.64);
        total(16);
    }
}
