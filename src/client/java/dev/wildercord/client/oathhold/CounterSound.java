package dev.wildercord.client.oathhold;

import dev.wildercord.folk.RoadHand;
import dev.wildercord.world.sites.oathhold.SillFolk;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** Contacts of AtTheWindow's left and right tools. Sample one selected
 * stroke per cycle, in game time shared with the hand solver. No late
 * catch-up after a conversation, a missed stroke or an inaudible visit. */
final class CounterSound {
    private CounterSound(){}
    static int cooldown(String name){
        // A continuous scrape carries much farther than a short click.
        return switch(name){
            case "house_gull"->673;
            case "house_lapping"->181;
            case "house_graphite"->35;
            case "house_copper_low","house_copper_high"->15;
            case "house_crease"->80;
            case "house_shutter","house_hull"->236;
            case "house_wake","house_leaf","house_rig","house_silk"->128;
            case "house_cart","house_windlass","house_bellows","house_knock"->107;
            case "house_write","house_file","house_rasp","house_flue"->91;
            case "house_drop","house_cloth","house_broom"->73;
            case "house_chip","house_roll","house_spring"->63;
            default->34;
        };
    }

    static boolean working(Archetype job,int ticks,int network,int wave){
        if(job==Archetype.CARPENTER_MASON && wave>0)return wave==10;
        double duration=CityDress.seconds(job);
        // The work sequence ends in a 2.9-second idle. Compare the
        // interval containing the contact instead of rounding the length
        // of the cycle. Fractional durations otherwise drift every repeat.
        double age=(ticks+Math.floorMod(network*71,239))/20.;
        double seconds=age%(duration+2.9F);
        double mark=duration*switch(job){
            case GUILD_RECEPTIONIST->.41;
            case ALCHEMIST_HERBALIST->.61;
            case CLOTHIER_TAILOR->.62;
            case JEWELER_BANKER->.68;
            case STREET_SWEEPER->.36;
            case SCHOLAR_SCRIBE->.47;
            default->.52;
        };
        return seconds>=mark && seconds<mark+.05;
    }

    /** One real work accent per clip. Times come from folk_road_work
     * and the hand-driven tools in folk_road_motion. A commission uses
     * the server's one-shot start instead of the looping idle clock. */
    static String road(RoadHand role,long making,long now,int ticks,int network){
        double time=(ticks+Math.floorMod(network*71,239))/20.;
        float span=role.duration+2.9F;
        double sec=making>=0?(now-making)/20.:time%span;
        if(sec<0 || sec>=role.duration)return null;
        int choice=Math.floorMod(network+(making>=0?making:(long)(time/span)),3);
        double at=role.duration*switch(role){
            case MILLER->.47;               // sheaf against the scoop
            case NETWEAVER->.746;           // snap taut
            case BOATWRIGHT->choice==0?.318:choice==1?.52:.71;
            case TUTOR->.604;               // blade released
            case DELVER->.462;              // weight onto lead foot
            case FACTOR->.389;              // loaded balance dips
            case RUNESMITH->.635;
            case COURIER->.564;
            case PAPERMAKER->.539;
            case BEEKEEPER->choice==0?.443:.57;
            case SHEPHERD->.547;
            case HERBALIST->(1+2*choice)/6.;
            case LIGHTKEEPER->.317;
            case ASSAYER->.421;
            case SURVEYOR->.29;
            case LOOKOUT->.27;              // first knock of the phrase
        };
        if(sec<at || sec>=at+.05)return null;
        return switch(role){
            case MILLER->"leaf";
            case NETWEAVER->"cloth";
            case BOATWRIGHT,LOOKOUT->"knock";
            case TUTOR->"yard_swing";
            case DELVER->"yard_pivot";
            case FACTOR->"count";
            case RUNESMITH->"yard_turn";
            case COURIER,SURVEYOR->"turn";
            case PAPERMAKER->"drop";
            case BEEKEEPER->"bellows";
            case SHEPHERD->"chit";
            case HERBALIST->"pestle";
            case LIGHTKEEPER,ASSAYER->"yard_grip";
        };
    }

    static String at(SillFolk f,long t){
        int p=f.workPeriod(), k=Math.floorMod(t+f.id()*21,p);
        // Once the customer gets their attention they put down the tool.
        if(f.attention(t)>.26 || f.step(t).work()<.55)return null;
        return switch(f.job()){
            case BREAD->k==0?"roll":null;             // forward pass
            case CLOTH->k==0?"bolt":null;             // work stretched
            case TEA->k==(p+4)/8?"pestle":null;        // cos(4c) bottom
            case IRON->k==(p+3)/6?"file":null;        // cos(3c) bottom
            case HORSE->k==(p+4)/8?"chip":null;       // sin(2c) end of cut
            case INK->k==p/2?"brush":null;            // return across paper
            case FISH->k==0?"drop":null;              // fish held high
            case CASH->k==p/2?"count":null;           // coin back on table
            case MUSIC->k==p/4?"spring":null;         // thumb winds box
            case DANCER->k==(p+4)/8?"fan":null;
            case READER->k==0?"turn":null;
            case PORTER->k==p/2?"purse":null;
            case LUNCH->k==p/4?"wipe":null;
            case ROWER->k==p/4?"rig":null;
            case BLOOMS->k==0?"leaf":null;
        };
    }
}
