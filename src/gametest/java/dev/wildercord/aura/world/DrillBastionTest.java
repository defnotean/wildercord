package dev.wildercord.aura.world;

public final class DrillBastionTest extends OathGallery {
    public DrillBastionTest(){super(OathForm.House.BASTION);}

    @Override protected void record(){
        attempt(2,0,"shield_ram",0,5.75);
        attempt(3,0,"anvil_slam",0,4.2);
        attempt(4,0,"shield_bash",0,2.5);
        attempt(5,0,"mace_cleave",0,2.52);
        attempt(7,0,"aegis_toss",0,6.21);
        attempt(8,0,"earthsplit_stomp",0,3.8);
        attempt(9,0,"mace_overhead",0,2.55);
        attempt(10,0,"shield_wall_slide",0,3.65);
        attempt(11,0,"whirling_bulwark",0,-2.1);
        attempt(12,0,"gauntlet_uppercut",0,1.99);
        attempt(13,0,"anvil_drop",0,3.2);
        attempt(14,0,"cross_guard_counter_1",0,2.21);
        attempt(14,1,"cross_guard_counter_2",0,3.14);
        attempt(15,0,"shield_ricochet_1",1.6,4.32);
        attempt(15,1,"shield_ricochet_2",0.2,5.8);
        attempt(15,2,"shield_ricochet_3",-1.8,3.45);
        attempt(16,0,"mace_sweep_low",0,2.58);
        attempt(17,0,"bulwark_roar",0,5.8);
        attempt(18,0,"seismic_line",0,7.14);
        attempt(19,0,"sun_anvil_judgment",0,5.2);
        total(20);
    }
}
