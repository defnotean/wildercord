package dev.wildercord.world.sites;

/** Long sightlines outside the inner wall. */
public final class OuterCornersTest extends OpenStreetTest {
    @Override protected void record(){
        corner("arena",-613,1,-13);
        corner("quay",520,2,-125);
        corner("southroad",-38,1,531);
        corner("southward",44,2,709);
        corner("westward",-288,1,45);
        corner("eastbank",283,1,-221);
        corner("outwall",944,1,-226);
    }
}
