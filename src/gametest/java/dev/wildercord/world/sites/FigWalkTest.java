package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;

public class FigWalkTest extends FairWalk {
    @Override protected int fieldOfView(){return 63;}
    protected void garden(){
        x=X;z=Z;
        place("garden",X-43,Z-47,X+42,Z+37,c->{
            FigIsland.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        frame("sail",12,28,62,-4,11,0);
        loaded(MOOR_X,DECK,MOOR_Z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,80);
        client.waitFor(mc->mc.level.getBlockState(new BlockPos(TREE_X,169+DECK+1,TREE_Z))
            .is(net.minecraft.world.level.block.Blocks.LODESTONE),100);
        time(2340);
    }
    protected void frame(String name,double a,double b,double c,double u,double v,double w){
        shot(name,-a,DECK+b,-c,-u,DECK+v,-w);
    }
    protected void visit(){
        frame("face",5,18,76,-3,10,2);
        frame("upwind",-26,27,71,-5,9,4);
        frame("islet",31,25,74,-4,10,0);
        frame("fig",4,14,36,-10,12,1);
        frame("flag",14,10,38,16,9,27);
        frame("deck",5,2.61,34,0,11,0);
        frame("ashore",5,2.61,18,0,5,2);
        frame("arches",-3,4,19,-15,7,0);
        client.waitTicks(13);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,30);
        frame("giants",-12,3.13,5,-13,11,-1);
        frame("seeds",-24,14,20,-21,16,10);
        frame("roots",-20,2.61,-5,-12,4,0);
        frame("heart",-12,2.61,6,-12,3,1);
        frame("keeper",4,3.183,11.46,4,3.166,9);
        frame("seeds_close",4.686,3.321,10.942,4,3.291,9);
        frame("hat",2.843,3.417,10.837,4,3.135,9);
        time(6280);
        world.getServer().waitFor(s->level.getEntitiesOfClass(OathholdCitizen.class,
            new net.minecraft.world.phys.AABB(pos(X-10,DECK,Z-9),pos(X-8,DECK+4,Z-7)),
            member->member.portrait()==DawnWitness.TAM).size()==1,236);
        frame("field",6.21,3.06,5.83,9,2.253,8);
        frame("tend",8.47,2.74,5.507,9,2.26,8);
        frame("wall",27,20,24,15,10,-6);
        frame("mill",19,20,12,25,20,-7);
        frame("flowers",12,3,15,15,5,-5);
        frame("porch",12,2.61,4,13,3,-5);
        frame("meal",13,2.61,-4,16,3,-8);
        frame("bed",12,8.61,-7,18,9,-10);
        frame("canopy",15,8.61,-9.481,19,9,-11);
        frame("messages",16,8.61,-8,11,9,-13);
        frame("light",17,8.61,-11,15,10,-3);
        frame("pond",-5,3.61,8,3,3,0);
        frame("bank",4,3.61,10,-9,5,-4);
        frame("book",-4,2.61,8,-4,2,6);
        frame("boughs",-12,-8,39,-14,2,0);
        frame("sprays",-13,1,39,-11,-3,18);
        frame("gate",10,6,46,3,6,3);
        frame("main",18,19,54,1,8,4);
        frame("garden",-17,15,51,-4,7,0);
        time(12987);
        frame("honey",-13,22,54,-3,9,1);
        time(15444);
        frame("night",14,13,60,-3,12,3);
        frame("moon",1,4,12,-16,14,0);
        time(2350);
        frame("welcome",4,2.61,12,4,3,9);
        witness("Tam Vale","tam",0);
        witness("Tam Vale","tam_again",1);
    }
    @Override protected void record(){
        garden();
        server(()->{
            var paths=new CityFootpath(level,169,X-40,Z-43,X+41,Z+32).from(MOOR_X,DECK,MOOR_Z);
            int count=0,far=0;
            for(int[] q:new int[][]{{4,0,9},{-4,0,7},{-12,0,5},{-12,0,-1},{-13,0,-13},{-7,0,1},
                    {2,2,1},{10,0,1},{13,0,-3},{13,0,-7},{10,0,-12},{17,6,-12},{16,6,-8},{9,0,4},{9,0,8}}){
                far=Math.max(far,paths.steps(X-q[0],DECK+q[1],Z-q[2]));count++;
            }
            book(X+4,DECK+1,Z-6,4);
            System.out.println("GARDEN "+count+" walks from the pier, longest "+far);
        });
        visit();
    }
}
