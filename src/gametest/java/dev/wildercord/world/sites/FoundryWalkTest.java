package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class FoundryWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private int inspect(int x0,int z0,int x1,int z1,int top,Block liquid){
        int n=0;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)for(int y=1;y<=top;y++){
            var p=new BlockPos(x,y+169,z);
            var state=level.getBlockState(p);
            if(!state.is(liquid))continue;
            n++;
            check(state.getFluidState().isSource(),"running at "+p);
            for(var d:Direction.values()){
                if(d==Direction.UP && liquid==WATER)continue;
                var q=p.relative(d);
                var next=level.getBlockState(q);
                check(next.is(liquid)||next.isCollisionShapeFullBlock(level,q),"opening from "+p+" to "+q);
            }
        }
        return n;
    }

    private void spills(){
        int water=inspect(-207,-32,-125,46,19,WATER);
        int lava=inspect(-190,54,-133,118,15,LAVA);
        check(water==484 && lava==90,"pours "+water+"/"+lava);
        System.out.println("FOUNDRY checks "+water+" water, "+lava+" lava after placement at "+level.getGameTime());
    }

    private void crew(){
        var route=new CityFootpath(level,169,-210,-29,-129,128).from(-164,0,114);
        int n=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x< -190||x> -130||z<34||z>126)continue;
            route.steps(x,who.ly()-1,z);
            n++;
        }
        int live=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-191,0,31),pos(-128,13,129))).size();
        check(n==6+29 && live>=n,"posts "+n+" live "+live);
        for(int y=2;y<=17;y++){
            check(at(-173,y,40).is(GLASS) && at(-173,y,41).isAir(),"window "+y);
        }
        check(at(-144,1,60).is(CHEST)&&at(-144,2,60).isAir(),"armory");
        route.near(-144,0,60);
        int gallery=route.near(-164,10,57);
        book(-164,11,57,3);
        route.steps(-181,10,71);
        route.steps(-147,10,88);
        for(int u:new int[]{-174,-154}){
            check(at(u-3,1,68).is(BLAST_FURNACE) && at(u+3,1,68).is(ANVIL),"hearth "+u);
            route.near(u-3,0,68);
            route.near(u+3,0,68);
        }
        for(int u:new int[]{-164,-156,-148}){
            check(at(u,1,44).is(ANVIL) && at(u+2,1,44).is(SMITHING_TABLE),"workbench "+u);
            route.near(u,0,44);
            route.near(u+2,0,44);
        }
        route.near(-152,0,84);
        int gate=route.steps(-209,0,0);
        check(at(-174,53,62).is(CAMPFIRE) && at(-154,46,62).is(CAMPFIRE),"smoke");
        System.out.println("FOUNDRY "+n+" workers and neighbors, "+gallery+" steps to the lampwright, "+gate+" to the west gate");
        spills();
    }

    @Override protected void record(){
        place("foundry",-224,-48,-113,143,c->{
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(this::crew);
        view("smoke",-153,26,131,-164,20,90);
        loaded(-164,9,82);
        view("front",-164,18,128,-164,18,92);
        view("street",-167,4,113,-164,11,94);
        view("pours",-173,10,116,-181,8,95);
        view("steps",-177,17,110,-183,6,99);
        view("drive",-143,11,112,-147,12,95);
        view("jib",-115,15,113,-141,14,97);
        view("hammer",-164,4,99,-164,9,80);
        view("pool",-159,4,88,-165,3,79);
        view("coals",-165,4,71,-174,4,63);
        view("grind",-152,4,76,-156,5,64);
        view("crown",-161,12,63,-165,17,82);
        view("rear",-164,3,46,-164,13,63);
        view("order",-168,13,56,-164,12,57);
        view("loft",-181,14,64,-156,8,80);
        view("stair",-147,3,75,-147,8,85);
        view("stacks",-123,48,31,-166,28,70);
        view("shops",-150,4,49,-155,3,41);
        view("water",-167,12,50,-173,10,39);
        view("shaft",-173,4,49,-173,6,41);
        view("wheel",-204,13,40,-181,10,30);
        view("feed",-185,31,50,-178,13,24);
        view("trough",-155,26,16,-198,18,19);
        view("turn",-210,24,38,-200,17,17);
        view("guard",-183,5,-2,-201,11,0);
        view("bridge",-135,10,-24,-168,13,20);
        view("piers",-167,3,5,-165,9,20);
        view("west",-209,3,1,-187,5,15);
        time(18000);
        view("span",-187,7,-13,-166,12,20);
        view("hearth",-167,5,75,-174,3,64);
        view("night",-161,14,127,-164,18,93);
        view("light",-176,6,111,-181,8,97);
        server(this::spills);
    }
}
