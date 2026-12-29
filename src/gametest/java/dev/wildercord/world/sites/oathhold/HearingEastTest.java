package dev.wildercord.world.sites.oathhold;

public class HearingEastTest extends HearingExchangeTest {
    @Override protected int requested(){return 0;}
    @Override protected java.util.List<Petition> roads(){
        return java.util.List.of(Petition.PASS,Petition.FALLS,Petition.DIAL,Petition.CHOIR);
    }
}
