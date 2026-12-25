package dev.wildercord.aura.world;

public final class DrillBladeChampionTest extends OathGallery {
    public DrillBladeChampionTest(){super(OathForm.House.CHAMPION);}

    @Override protected void record(){
        attempt(1,0,"wrathful_riposte",0,3.1);
        attempt(2,0,"crescent_cleave",0,3.42);
        attempt(3,0,"pommel_break",0,4);
        attempt(4,0,"guillotine_slam",0,4.7);
        attempt(6,0,"lunge_thrust",0,5.62);
        attempt(7,0,"rising_slash",0,3.33);
        attempt(8,0,"cross_cut_1",0,3.6);
        attempt(8,1,"cross_cut_2",0,2.9);
        attempt(9,0,"blade_flurry_1",0,2.96);
        attempt(9,1,"blade_flurry_2",0,2.83);
        attempt(9,2,"blade_flurry_3",0,3.36);
        attempt(9,3,"blade_flurry_4",0,3.41);
        attempt(10,0,"spin_slash",0,-3.64);
        attempt(11,0,"backstep_slash",0,3.22);
        attempt(12,0,"mirror_stance",0,3.3);
        attempt(13,0,"severing_arc",0,3.35);
        attempt(14,0,"piercing_rain",0,4.92);
        attempt(15,0,"blade_bind",0,2.19);
        attempt(16,0,"crimson_tempest_1",0,-2.87);
        attempt(16,1,"crimson_tempest_2",0,3.21);
        attempt(16,2,"crimson_tempest_3",0,-3.14);
        attempt(16,3,"crimson_tempest_4",0,3.66);
        attempt(16,4,"crimson_tempest_5",0,3.07);
        attempt(17,0,"executioner_drop",0,4.2);
        attempt(18,0,"phantom_strike_1",0,4.15);
        attempt(18,1,"phantom_strike_2",0,-0.92);
        attempt(6,0,"behind_a_wall",0,4.81);
        total(27);
    }
}
