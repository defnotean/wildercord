package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

abstract class FairWalk extends ANewDay {
    protected int x,z;
    private FairDay lot;

    protected void square(FairDay f){
        x=f.x;z=f.z;
        lot=f;
        place(f.name().toLowerCase(java.util.Locale.ROOT),x-57,z-57,x+57,z+57,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        shot("arrive",0,32,43,0,16,0);
        loaded(x-7,2,z+15);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,60);
        var sign=new net.minecraft.core.BlockPos(x,169+f.markerHeight(),z+f.markerSouth());
        server(()->check(level.getBlockState(sign).is(f.markerBlock()),"Missing "+f+" sign at "+sign+" "+level.getBlockState(sign)));
        client.waitFor(mc->mc.level.getBlockState(sign).is(f.markerBlock()),60);
        time(2350);
    }
    protected void shot(String name,double a,double h,double b,double u,double v,double w){
        view(name,x+a,h,z+b,x+u,v,z+w);
    }
    protected CityFootpath walk(){
        var path=new CityFootpath(level,169,x-24,z-24,x+24,z+24).from(x,0,z+24);
        int far=0;
        for(int u:new int[]{-4,4})for(int w:new int[]{-6,6})far=Math.max(far,path.steps(x+u,1,z+w));
        book(x-7,2,z+15,3);
        path.steps(x-7,1,z+16);
        path.steps(x,0,z-24);
        path.steps(x+24,0,z);
        path.steps(x-24,0,z);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(x-21,1,z-21),pos(x+21,11,z+21))).size();
        check(n>=4,"staff at "+lot+" "+n);
        System.out.println("OUTING "+lot+" reached four desks, "+n+" working, a ledger and four exits. Longest walk to work "+far);
        return path;
    }
}
