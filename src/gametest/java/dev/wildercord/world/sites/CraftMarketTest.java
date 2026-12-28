package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.GuildSquare;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import java.util.Locale;
import static net.minecraft.world.level.block.Blocks.*;

/** Walk one of each trade. Use the actual island, stairs and population
 * in their nine 16-block clips. The roads beyond the curb are omitted. */
public final class CraftMarketTest extends OathholdWalk {
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?42:11;}
    @Override protected int fieldOfView(){return 77;}

    @Override protected void record(){
        time(4250);
        for(var trade:GuildSquare.Trade.values()){
            var a=GuildSquare.ALL.stream().filter(q->q.trade()==trade && q.trim()==1).findFirst().orElseThrow();
            int x=a.x(),z=a.z();
            String label="guild_"+trade.name().toLowerCase(Locale.ROOT);
            place(label,x-24,z-24,x+23,z+23,c->{
                OathholdOuterWards.build(c);
                OathholdPopulation.build(c);
            });
            loaded(x,1,z+20);
            server(()->{
                var walk=new CityFootpath(level,169,x-20,z-20,x+20,z+20).from(x,1,z+20);
                for(int dir:new int[]{-1,1}){
                    walk.steps(x,1,z+dir*20);
                    walk.steps(x+dir*20,1,z);
                    check(at(x,2,z+dir*17).is(CHISELED_QUARTZ_BLOCK),a.name()+" pale stone");
                    for(int side:new int[]{-1,1}){
                        walk.steps(x+4*side,1,z+6*dir);
                        walk.steps(x+5*side,1,z+15*dir);
                        walk.steps(x+3*side,1,z+19*dir);
                    }
                }
            });
            view("face",x+4,14.2,z+23,x,14,z);
            view("ground",x-5,3.62,z+14,x,9,z+1);
            view("back",x-15,25,z-22,x,12,z);
            System.out.println("GUILD SQUARE "+a+" open");
        }
    }
}
