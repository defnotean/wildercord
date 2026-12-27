package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;
import static java.lang.Math.*;

/** Eight people under the ram. A pair from each order on the lane.
 * A post, voice and number stay with each resident for life. */
public record RamHand(int id,String name,String job,Trade gesture,PlannedSpawn post,
                      int dx,int dz,String memory,String reply) implements Procession {
    public static int bay(int i){return -91+8*i;}
    private static RamHand work(int id,String name,String job,Trade hand,Archetype role,
            int x,int z,int dx,int dz,int yaw,String line,String reply){
        return new RamHand(id,name,job,hand,
            new PlannedSpawn(x,17,z,role,3+max(abs(dx),abs(dz)),yaw),dx,dz,line,reply);
    }
    public static final List<RamHand> ALL=List.of(
        work(1,"Liss Carraway","West oven",Trade.HOST,BAKER_COOK,-96,-56,4,0,0,
            "Will you take a shift? Sixteen rolls in the oven and a hungry lad asking where the other fifteen are.",
            "See these rings on my wrists? I lean in too far. Tam says if I take one more burn he's putting hinges on my elbows."),
        work(2,"Tam Barley","East oven",Trade.CUTTER,BAKER_COOK,-52,-56,-4,0,0,
            "The ram has a crack in his nose. Listen, you can hear my sister singing at the other oven.",
            "We used to take turns at a single fire. Now I'll catch her finishing my tune a street away."),
        work(3,"Jin Myrtle","Apples",Trade.SPOOL,ALCHEMIST_HERBALIST,-98,-51,7,0,180,
            "I pressed a thumb in the first one and filled it with apple butter. The shield men asked what the hole was for.",
            "A pinch of salt on the apple. That was my father's last piece of advice before I opened my stall."),
        work(4,"Bora Pike","Salt runner",Trade.BEARER,FISHMONGER_SAILOR,-50,-51,-7,0,180,
            "My little brother wrote home asking for the sea. I sent him a bag of salt. He got his own back this morning.",
            "A letter with crumbs inside. He'd sent me the smell of the bakery."),
        work(5,"Perrin Dal","The page in red",Trade.LACER,TOWNSFOLK,-79,-50,10,0,180,
            "I did turn his shield. He put his weight on the wrong foot. Then he offered one roll in front of fifteen hungry friends.",
            "You put away sixteen rolls? You haven't seen the size of the little ones when they get going."),
        work(6,"Dove Dal","The last boat",Trade.PATCH,CARPENTER_MASON,-79,-60,10,0,0,
            "I taught Perrin to turn an oar in a tight space. His teacher here says he'll have me up in front of the whole order.",
            "They wanted a lesson. They set me up with a tub of water and a spoon. The marshal fell right in."),
        work(7,"Haran Mott","Shield master",Trade.CUTTER,NOBLE_PATRON,-80,-56,0,4,-90,
            "A page took my shield off me in front of the class. How much did he say I owe him?",
            "I knew his mother when she ran the ferry. She took the same shield off me and used it to push us off a rock."),
        work(8,"Lini Frost","Keeper of the clock",Trade.LEDGER,SCHOLAR_SCRIBE,-68,-53,0,-5,90,
            "I gave the ram a dial with sixteen marks. He looks like he's keeping time. Only I know what he's really counting.",
            "On the day of the flood I had sixteen names in this book and nowhere dry to put them. Look up under the ram."),
        work(9,"Genn Finch","Bastions",Trade.LACER,CITY_WATCHMAN,-104,bay(0)-2,0,4,-90,
            "We lent our shields to the children for sleds. Somebody used mine as a baking tray.",
            "Those circles on the crust are the bosses on my shield. Leave me one with the star."),
        work(10,"Palla Reed","Shield stitcher",Trade.SPOOL,CLOTHIER_TAILOR,-100,bay(0)+1,4,0,90,
            "I'm putting a second loop on the back of this shield. Two children can hold on to the same one.",
            "The first four have a secret sign. When they see a roll with a star, all four salute."),
        work(11,"Hemi Vale","Blade champions",Trade.CUTTER,BLACKSMITH,-104,bay(1)+2,0,-4,-90,
            "You need a sharp knife to share a loaf fairly. I teach the blade class. They still ask me to turn my back when they choose.",
            "Perrin takes the heel. Says the rest is too soft for the long walk. I put two aside for him."),
        work(12,"Valeen Hope","Scabbard maker",Trade.PATCH,CARPENTER_MASON,-96,bay(1)-1,-4,0,90,
            "Someone brought me a practice sword wrapped in an apron. When I took it out, there was a note asking for a new handle.",
            "It came back to me in the same apron. This time I found butter in the pocket."),
        work(13,"Kari Lark","Halberdiers",Trade.BEARER,CITY_WATCHMAN,-104,bay(2)-2,0,4,-90,
            "The halberds got the last basket over the flood. The shaft still smells of warm bread after the rain.",
            "Four to a basket. Give the one with the burnt edge to my brother. He likes a bit of crunch."),
        work(14,"Emm Lark","Pole turner",Trade.CUTTER,CARPENTER_MASON,-100,bay(2)+1,4,0,90,
            "Kari likes to tell people I love burnt bread. I took the black one so she could have the good half.",
            "It had little scorch marks in the shape of a boat. She kept the drawing I did of it."),
        work(15,"Mahri Rill","Banner marshals",Trade.FOLDER,CLOTHIER_TAILOR,-104,bay(3)+2,0,-4,-90,
            "The children still sleep under our banners. I keep hoping the captain won't notice we've been carrying the tablecloths.",
            "He said nothing about the little flowers on the hem. He did ask if I'd got the jam out."),
        work(16,"Flint Noon","Flag runner",Trade.BEARER,ARENA_PROMOTER,-96,bay(3)-1,-4,0,90,
            "I ran the whole ring with a clean white flag on my first day. Half the stands thought we'd surrendered.",
            "A little girl in the front row gave me her red scarf. Look at the next flag I carry."));
    private static final Map<Long,RamHand> POSTS=ALL.stream().collect(Collectors.toUnmodifiableMap(
        f->BlockPos.asLong(f.post.lx(),17,f.post.lz()),Function.identity()));
    public static RamHand get(int id){return id>=1 && id<=ALL.size()?ALL.get(id-1):null;}
    public int order(){return id<9?-1:(id-9)/2;}
    static RamHand at(int x,int y,int z,Archetype role){
        if(y!=17 || x< -108 || x> -45 || z< -98 || z> -47)return null;
        var f=POSTS.get(BlockPos.asLong(x,y,z));
        return f!=null && f.post.archetype()==role?f:null;
    }
    static RamHand read(int id,Archetype role){
        var f=get(id);
        return f!=null && f.post.archetype()==role?f:null;
    }
    @Override public double local(double time){
        double q=(time+id*149.13)/(233+id*71%117+12*hypot(dx,dz));
        return q-floor(q);
    }
    @Override public Step step(double time){
        double u=local(time),v=u*2%1;
        double t=ease(v,.184,.82);
        double d=u<.5?t:1-t;
        double rest=1-ease(v,.093,.25)+ease(v,.765,.93);
        float angle=(float)toDegrees(atan2(-dx,dz))+(u<.5?0:180);
        float aim=net.minecraft.util.Mth.rotLerp((float)rest,angle,post.yaw());
        double lean=(id<5?.12:.19)*sin(t*PI);
        return new Step(d*dx+(dx==0?lean:0),d*dz+(dz==0?lean:0),aim,rest);
    }
}
