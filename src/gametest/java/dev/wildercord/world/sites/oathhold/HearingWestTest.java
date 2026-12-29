package dev.wildercord.world.sites.oathhold;

public class HearingWestTest extends HearingExchangeTest {
    @Override protected int requested(){return 0;}
    @Override protected java.util.List<Petition> roads(){
        return java.util.List.of(Petition.KILN,Petition.QUARRY,Petition.ROOTS,Petition.SKY);
    }
}
