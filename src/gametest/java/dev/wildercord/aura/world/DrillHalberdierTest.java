package dev.wildercord.aura.world;

public final class DrillHalberdierTest extends OathGallery {
    public DrillHalberdierTest(){super(OathForm.House.FALCON);}

    @Override protected void record(){
        attempt(1,0,"tempest_whirl",0,-3.3);
        attempt(1,0,"tempest_whirl_haft",0,1.38);
        attempt(2,0,"shadowstep_thrust",0,4);
        attempt(3,0,"hook_and_reap",0,4.5);
        attempt(4,0,"sky_vault_crash",4.7,0);
        attempt(6,0,"glaive_sweep",0,3.57);
        attempt(7,0,"pole_vault_kick",0,2.35);
        attempt(8,0,"storm_jab_1",0,3.4);
        attempt(8,0,"storm_jab_1_inside",0,1.25);
        attempt(8,1,"storm_jab_2",0,3.67);
        attempt(8,2,"storm_jab_3",0,4.01);
        attempt(9,0,"cyclone_dance_1",0,3.72);
        attempt(9,1,"cyclone_dance_2",0,4.66);
        attempt(9,2,"cyclone_dance_3",0,5.65);
        attempt(10,0,"lightning_lunge",0,5.81);
        attempt(11,0,"reaping_circle",0,3.32);
        attempt(12,0,"glaive_throw",0,7.81);
        attempt(13,0,"thunder_stomp",3,3);
        attempt(14,0,"rising_glaive",0,3.59);
        attempt(15,0,"shadow_clone_strike_1",0,3.26);
        attempt(15,1,"shadow_clone_strike_2",0,3.48);
        attempt(16,0,"whirlwind_pull_1",0,-3.48);
        attempt(16,1,"whirlwind_pull_2",0,3.76);
        attempt(17,0,"skyfall_cleave",0,4.24);
        attempt(18,0,"stormbreaker",0,4.72);
        total(25);
    }
}
