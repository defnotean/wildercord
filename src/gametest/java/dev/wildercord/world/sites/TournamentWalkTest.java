package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdOuterLandmarks;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class TournamentWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }


    private void streets(){
        int cx=-612;
        CityFootpath route=new CityFootpath(level,169,cx-84,-81,cx+84,81).from(cx+74,0,0);
        check(at(-544,1,-6).is(OathholdContent.GUILD_REQUEST_BOARD),"board");
        route.near(-544,0,-6);
        for(int i=-76;i<=76;i++){
            route.steps(cx+i,0,0);
            route.steps(cx,0,i);
        }
        for(int q:new int[]{-1,1})for(int t:new int[]{-1,1}){
            route.steps(cx+11*q,9,40*t);
            route.steps(cx+40*q,9,11*t);
        }
        int far=0,people=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx()-cx)>72 || Math.abs(p.lz())>72)continue;
            far=Math.max(far,route.steps(p.lx(),p.ly()-1,p.lz()));
            people++;
        }
        check(people==118+16+96,"hosts, fighters and supporters "+people);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(cx-76,0,-80),pos(cx+76,35,80))).size();
        check(n>=people,"residents "+n+" / "+people);
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            for(int h=1;h<=16;h++){
                route.steps(cx+s*9,h,t*(31+h));
                route.steps(cx+t*(31+h),h,s*9);
            }
            for(int h=1;h<=10;h++){
                route.steps(cx+s*(1+h),16+h,t*51);
                route.steps(cx+t*51,16+h,s*(1+h));
            }
        }
        check(at(cx+37,15,0).is(CHEST),"armory chest");
        book(cx+37,15,-3,2);
        book(cx-38,15,2,2);
        route.near(cx+37,14,-3);
        route.near(cx+37,14,0);
        route.near(cx-38,14,2);
        System.out.println("TOURNAMENT 16 stair flights, two judges' accounts and armory. "+
            n+" residents. Furthest post from main gate "+far);
    }

    private void ring(String id,double x,double y,double z,double a,double b,double c){
        view(id,-612+x,y,z,-612+a,b,c);
    }

    @Override protected void record(){
        place("tourney",-696,-82,-528,82,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(this::streets);
        ring("camp",73,24,72,42,6,38);
        loaded(-612,0,0);
        ring("old",66,50,64,0,10,0);
        ring("arena",91,86,81,0,13,0);
        ring("silk",54,68,72,0,9,0);
        ring("street",83,9,54,52,16,15);
        ring("east",107,13,2,60,23,0);
        ring("sun",93,6,-6,60,23,0);
        ring("parade",71,3,1,45,5,0);
        ring("watch",78,5,22,64,9,12);
        ring("forge",77,4,24,66,3,24);
        ring("campfire",72,4,46,58,7,56);
        ring("tent",55,4,46,56,3,58);
        ring("practice",48,5,32,55,3,36);
        ring("gallery",47,5,7,43,5,23);
        ring("work",49,4,26,42,3,23);
        ring("gold",56,3,0,30,3,0);
        ring("into",39,3,-1,-6,4,0);
        ring("fight",25,3,9,-22,7,-3);
        ring("field",8,4,16,-32,13,2);
        ring("court",-2,6,3,-35,16,0);
        ring("middle",-13,13,22,0,17,-38);
        ring("roof",-7,67,0,0,0,0);
        ring("flight",29,3,9,42,14,9);
        ring("fans",45,19,2,34,15,0);
        ring("aisle",39,12,15,33,6,15);
        ring("row",-26,13,-27,-16,11,-38);
        ring("stepside",26,3,0,35,12,21);
        ring("box",41,17,1,36,15,-2);
        ring("crest",41,17,0,-36,14,0);
        ring("upper",48,19,1,52,24,10);
        ring("steps",51,19,-1,51,26,-11);
        ring("rig",47,29,20,33,27,-8);
        ring("dizzy",48,29,-19,-21,10,13);
        ring("judges",-42,17,0,-35,16,0);
        ring("red",-88,7,48,-45,18,29);
        time(18000);
        ring("stars",-10,6,7,39,13,1);
        ring("below",6,4,18,-20,12,-27);
        ring("coals",42,4,29,46,5,5);
        ring("night",94,10,3,58,18,0);
        ring("sky",88,72,-78,0,8,0);
    }
}
