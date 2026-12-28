package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Six berths on each gallery. The pair under a particular sail take
 * opposite watches. Both are awake when the lamps change hands. */
public record RailWatch(int id,String name,String duty,Trade gesture,PlannedSpawn post,
                        int boat,String memory,String answer) implements RailShift.Tenant {
    public static final int X=-132,Z=-142;
    public static final List<RailWatch> ALL=cast();
    public static int bunk(int i){return X-28+8*i;}
    public boolean loft(){return id>=7 && id<=12;}
    public boolean berth(){return id<=12;}
    public boolean late(){return ((boat&1)==1)!=loft();}
    public boolean asleep(long clock){
        if(!berth())return false;
        int h=floorMod(clock-(late()?12000:0)-boat*63,24000);
        return h>=13300 && h<22100;
    }
    public String ship(){return boat<0?"":CanalCrew.values()[boat].name;}
    public net.minecraft.core.Direction head(){return net.minecraft.core.Direction.NORTH;}
    public BlockPos pillow(BlockPos home){return home.north(5);}
    public static RailWatch get(int n){return n<1 || n>ALL.size()?null:ALL.get(n-1);}
    static RailWatch read(int n,Archetype job){
        var a=get(n);
        return a==null || a.post.archetype()!=job?null:a;
    }
    static RailWatch at(int x,int y,int z,Archetype job){
        if(y!=17 && y!=26 || x<X-29 || x>X+29 || z<Z-26 || z>Z+10)return null;
        for(var a:ALL){
            var p=a.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==job)return a;
        }
        return null;
    }

    private static List<RailWatch> cast(){
        List<RailWatch> a=new ArrayList<>();
        watch(a,"Fia Kite","lamp tender",Trade.TAPER,ALCHEMIST_HERBALIST,
            "My shade blew off. I held the lamp out on a fish hook. You could see every little fish keeping up with us in that circle of light.",
            "We came home with a hook nobody wanted to put in a fish again. It's holding up the lamp over my pillow.");
        watch(a,"Walt Crease","copyist",Trade.READER,SCHOLAR_SCRIBE,
            "There's a brown line across the tide book. The clerk has me copy the whole page twice a year. He won't let me leave the line out.",
            "At midnight he wrote that the stairs were dry. By one the book was floating. He wants his next clerk to ask how.");
        watch(a,"Nami Pax","field nurse",Trade.PATCH,ALCHEMIST_HERBALIST,
            "Nine rolls of linen. I can tell you what I did with eight. I've been buying the ninth back a finger's width at a time.",
            "A girl stole it to wrap the rope. Six boats' worth of people went home without a single blister. Except her.");
        watch(a,"Gerrit Split","keeper of the lists",Trade.CUTTER,CARPENTER_MASON,
            "The knight wanted my best tilt rail. I stood there arguing over timber till a little face came up between the boards.",
            "He broke it over his knee. One half holds a boat together. The other half is here under the orange cloth. We measure the boy every year against it.");
        watch(a,"Ina Plum","button maker",Trade.LACER,CLOTHIER_TAILOR,
            "If a child's coat has five buttons, sew six. That's what I tell my girls. One of ours went out in a fruit crate.",
            "She traded the spare to a man on a roof for a hat. He keeps the button in his purse for luck.");
        watch(a,"Bert Tin","pan scourer",Trade.BEARER,BAKER_COOK,
            "We lost the bread before we could get it to the inn. I rang the side of the pot with my ladle and waited to be jeered at.",
            "An onion came out of a window. Then six carrots and a sack of oats. You'll hear me ring the pot before every supper.");

        watch(a,"Sola Reed","bell striker",Trade.HOST,PRIEST_CLERIC,
            "I thought the sun had come up under the bridge. I rang the cathedral bell three hours early. My brothers still call me Noon.",
            "The boat turned. I saw the hook, the little lamp and the people on the roofs waving back. I kept ringing.");
        watch(a,"Tomo Plait","map binder",Trade.FOLDER,SCHOLAR_SCRIBE,
            "My mother wrote down six names in pencil on a wet page. One name every time the rope went taut.",
            "The copyist binds in a little strip of her old apron. Hold the page to a lamp. You can count the boats through the cloth.");
        watch(a,"Mika Vale","rope hand",Trade.SPOOL,TOWNSFOLK,
            "That twist on my palm? I used to tell the new hands it was the mark of a sea monster. Would you like to hear the truth?",
            "One linen strip on the rope so it wouldn't cut the next hand. I wish I'd thought to put one on my own.");
        watch(a,"Pavel Tall","stave cutter",Trade.CUTTER,BLACKSMITH,
            "I was small enough to go through the gap the knight made. Gerrit kept the broken rail. The notch nearest the floor is mine.",
            "He says to come back next year for another notch. I'm twenty-six. I think he wants to be sure I'm still here.");
        watch(a,"Alis Pip","tailor",Trade.LACER,CLOTHIER_TAILOR,
            "They have my old coat up at the inn. Last time I looked they had sewn on a sixth button. I took it off on the way out.",
            "It's the story I mind. It sounds as if somebody gave me the hat. I bargained very hard for it.");
        watch(a,"Yeli Noon","mess clerk",Trade.LEDGER,JEWELER_BANKER,
            "I found our first account on the back of a flour sack. Under contributions, it says one onion. Under debts, a picture of a pot.",
            "The family on the hill still send an onion at the first frost. I draw a new pot each year.");

        hand(a,"Tara Vane","steward",Trade.HOST,BAKER_COOK,-5,-13,
            "The west table eats first. They get up before the sun. The east table can wait till I get the lumps out.",
            "Carry a lamp for somebody in the north bunks. You can hear their half of the story before or after you read the log.");
        hand(a,"Bay Silt","soup runner",Trade.BEARER,TOWNSFOLK,5,-13,
            "I can get a bowl of hot soup from this door to the back stair without losing a drop. Nobody ever asks for the trick.",
            "Fill it halfway. Make two trips. You get to sit and talk twice.");
        hand(a,"Otis Blue","quartermaster",Trade.LEDGER,NOBLE_PATRON,-5,10,
            "I count the spoons before supper. A spoon short means somebody's gone down to feed the watch at the gate.",
            "Go past the tables. The paired colours are the same on both floors. At dawn you can catch both watches changing over.");
        hand(a,"Jel Poppy","washer",Trade.FOLDER,STREET_SWEEPER,5,10,
            "I slip the odd stockings in with the flags. For half the morning the whole guard salutes my laundry.",
            "One red stocking has made it all the way to the high bell. Tomo's bound to tell on me.");
        hand(a,"Lin Crook","shipwright",Trade.CUTTER,CARPENTER_MASON,21,-24,
            "That's half a tilt rail under the orange cloth. My father fitted the other half into the Stone Loach when the water went down.",
            "Look for a little boat with an orange sail on the east bank of the canal. The book is still aboard.");
        hand(a,"Cass Wick","signal keeper",Trade.TAPER,CITY_WATCHMAN,26,-24,
            "My brother can tell which boat it is by looking at the colour in the water. When he was little I made him six lamps.",
            "You'll see your lamps when you take the oars. Hold a compass after you've lit all six. The white guide goes ahead of you.");
        return List.copyOf(a);
    }
    private static void watch(List<RailWatch> a,String name,String duty,Trade g,Archetype job,String memory,String answer){
        int n=a.size(),i=n%6;
        a.add(new RailWatch(n+1,name,duty,g,new PlannedSpawn(bunk(i),n>=6?26:17,Z-26,job,9,0),i,memory,answer));
    }
    private static void hand(List<RailWatch> a,String name,String duty,Trade g,Archetype job,int x,int z,
                             String memory,String answer){
        a.add(new RailWatch(a.size()+1,name,duty,g,new PlannedSpawn(X+x,17,Z+z,job,12,z==-24?180:x<0?90:-90),
            -1,memory,answer));
    }
    private static double ease(double v){
        v=max(0,min(1,v));
        return v*v*(3-2*v);
    }
    @Override public double local(double t){
        int beats=berth()?396+32*(boat/2):id>16?337:517;
        double day=t+(berth()?73*(boat/2)+(loft()?121:0):id>16?47:post.lz()<Z?0:167);
        return day/beats-floor(day/beats);
    }
    public boolean speaking(double t){
        double q=local(t);
        boolean left=berth()?(boat&1)==0:id>16?id==17:post.lx()<X;
        return left?q>.658 && q<.731:q>.741 && q<.826;
    }
    @Override public Step step(double t){
        double u=local(t);
        double move=ease((u-.12)/.174)-ease((u-.418)/.161);
        double meet=ease((u-.569)/.086)-ease((u-.83)/.104);
        double job=ease((u-.292)/.041)-ease((u-.389)/.032);
        if(berth()){
            int s=(boat&1)==0?1:-1;
            return new Step(-.68*move+s*2.96*meet,4.87*move,
                (float)(-s*90*meet+18*move),job);
        }
        if(id>16){
            int s=id==17?1:-1;
            return new Step(s*1.47*meet,-1.92*move,(float)(180+s*90*meet),job);
        }
        int s=post.lx()<X?-1:1;
        return new Step(-s*3.736*meet,post.lz()<Z?7.93*move:-7.93*move,
            (float)(s*90*(1-2*meet)),job);
    }
}
