package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdOuterLandmarks;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import dev.wildercord.world.sites.oathhold.OathholdCanvas;
import dev.wildercord.world.sites.oathhold.OathholdTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

abstract class FleetWalk extends OathholdWalk {
    protected void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    protected void basin(OathholdCanvas c){
        for(int x=c.clipMinLx();x<=c.clipMaxLx();x++)for(int z=c.clipMinLz();z<=c.clipMaxLz();z++){
            if(!OathholdTerrain.isHarborBasinWater(x,z))continue;
            c.set(x,-8,z,OathholdCanvas.STONE_BRICKS);
            c.fill(x,-7,z,x,-1,z,OathholdCanvas.WATER);
            c.set(x,0,z,OathholdCanvas.AIR);
        }
        OathholdOuterLandmarks.build(c);
        OathholdOuterWards.build(c);
        dev.wildercord.world.sites.oathhold.OathholdSectorPiece.homes(c);
        OathholdPopulation.build(c);
    }

    protected void channel(int middle){
        for(int z=-8;z<=8;z++)for(int x=middle-5;x<=middle+5;x++){
            for(int h=0;h<=3;h++)check(at(x,h,z).isAir(),"low headroom "+x+" "+h+" "+z);
            for(int h=-2;h<0;h++)check(at(x,h,z).is(WATER),"shallow "+x+" "+h+" "+z);
        }
    }

    protected void vessel(CityFootpath route,int x,int z,int dir,int depth,int deck,int aft,int fore){
        int side=(Math.abs(z)>120?1:-1)*Integer.signum(z);
        int end=Math.abs(z)>120?60:52;
        check(at(x-14,2,z).is(CHEST) && at(x-14,3,z).isAir(),"cargo hold "+x+" "+z);
        route.near(x-14,1,z);
        book(x-12*dir,deck+1,z+2*dir,2);
        route.near(x-12*dir,deck,z+2*dir);
        book(x+16*dir,2,z-2*dir,1);
        route.near(x+16*dir,1,z-2*dir);
        for(int i=depth-3;i<=end;i++){
            int h=Math.min(deck,Math.max(1,deck+6+depth-i));
            route.steps(x+6*dir,h,z+side*i);
        }
        int center=end==60?49:x==760?31:40;
        check(at(x+6*dir,1,z+side*center).is(OCHRE_FROGLIGHT),"colours "+x+" "+z);
        for(int k=center-3;k<=center+3;k++)for(int u=4;u<=8;u++){
            route.steps(x+u*dir,1,z+k*side);
            for(int h=2;h<=5;h++)check(at(x+u*dir,h,z+k*side).isAir(),"under the colours "+u+" "+k+" "+h);
        }
        for(int y=1;y<=deck;y++)route.steps(x+y*dir,y,z);
        for(int s:new int[]{-1,1}){
            for(int y=deck;y<=aft;y++)route.steps(x+dir*(-17+aft-y),y,z+6*s);
            for(int y=deck;y<=fore;y++)route.steps(x+dir*(18-fore+y),y,z+6*s);
            for(int i=-16;i<=-4;i+=4){
                int bed=x+dir*i;
                check(at(bed,2,z+4*s).is(net.minecraft.tags.BlockTags.BEDS) &&
                    at(bed,2,z+5*s).is(net.minecraft.tags.BlockTags.BEDS),"bunk "+bed+" "+z);
                route.near(bed,1,z+4*s);
            }
        }
        int n=0,far=0;
        for(var person:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(person.lx()-x)>26 || Math.abs(person.lz()-z)>48)continue;
            far=Math.max(far,route.steps(person.lx(),person.ly()-1,person.lz()));
            n++;
        }
        int expected=deck>=7?13:11;
        check(n==expected,"posts at "+x+" "+z+" "+n);
        int crew=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(x-37,0,z-51),pos(x+37,32,z+51))).size();
        check(crew>=expected,"crew at "+x+" "+z+" "+crew);
        System.out.println("FLEET "+x+" "+z+" crew "+n+" far "+far+" steps, two books, hold, 8 beds");
    }

    protected void ship(String name,int x,int z,int dir,
                        double u,double y,double v,double a,double b,double c){
        view(name,x+dir*u,y,z+dir*v,x+dir*a,b,z+dir*c);
    }
}
