package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;

/** Market crossings from a street, a shop floor and an upstairs room.
 * The gallery uses two neighboring blocks so corners span several clips. */
public final class BoulevardWalkTest extends FleetWalk {
    private Direction out;

    private int x(int u,int v){return u*out.getStepZ()+v*out.getStepX();}
    private int z(int u,int v){return -u*out.getStepX()+v*out.getStepZ();}
    private void look(String name,int u,int y,int v,int a,int b,int d){
        view(name,x(u,v),y,z(u,v),x(a,d),b,z(a,d));
    }

    private void draw(OathholdCanvas c){
        OathholdFortifications.build(c);
        OathholdOuterLandmarks.build(c);
        OathholdOuterWards.build(c);
        OathholdPopulation.build(c);
    }

    private void streets(String name,Direction side,int low,int high){
        out=side;
        int minX=Math.min(x(-61,low),x(61,high)),maxX=Math.max(x(-61,low),x(61,high));
        int minZ=Math.min(z(-61,low),z(61,high)),maxZ=Math.max(z(-61,low),z(61,high));
        int start=low<500?249:690;
        int end=high-1;
        place(name,minX,minZ,maxX,maxZ,this::draw);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var walk=new CityFootpath(level,169,minX,minZ,maxX,maxZ).from(x(0,start),0,z(0,start));
            int n=0,upper=0,beds=0;
            for(int v=start;v<=end;v++){
                for(int u=-46;u<=46;u++){
                    int a=x(u,v),b=z(u,v);
                    if(Math.abs(u)<=5 || v%48==0)walk.steps(a,0,b);
                    if(Math.abs(u)!=31)continue;
                    for(int y:new int[]{10,18}){
                        var state=at(a,y,b);
                        if(!(state.getBlock() instanceof BedBlock))continue;
                        check(state.getValue(BedBlock.PART)==BedPart.FOOT,"bed foot");
                        var head=state.getValue(BedBlock.FACING);
                        check(at(a+head.getStepX(),y,b+head.getStepZ()).is(state.getBlock()),"bed head");
                        walk.near(a,y-1,b);
                        beds++;
                    }
                }
            }
            if(start==249){
                book(x(17,268),2,z(17,268),2);
                walk.near(x(17,268),1,z(17,268));
            }
            for(var f:OathholdPopulation.sampleAllPlannedCitizens()){
                int v=f.lx()*out.getStepX()+f.lz()*out.getStepZ();
                int u=f.lx()*out.getStepZ()-f.lz()*out.getStepX();
                if(Math.abs(u)>46 || v<start || v>end)continue;
                walk.steps(f.lx(),f.ly()-1,f.lz());
                n++;
                if(f.ly()>3)upper++;
            }
            var crowd=level.getEntitiesOfClass(OathholdCitizen.class,
                new AABB(pos(minX,0,minZ),pos(maxX,33,maxZ)));
            check(crowd.size()>=n-1 && upper>=5 && beds>=5,"residents "+crowd.size()+"/"+n+" upstairs "+upper+" beds "+beds);
            var samples=level.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
                new AABB(pos(minX,1,minZ),pos(maxX,6,maxZ)),e->e.entityTags().contains("wildercord.sample"));
            int verified=0;
            var wares=new java.util.HashSet<net.minecraft.world.item.Item>();
            for(var sample:samples){
                int v=sample.getBlockX()*out.getStepX()+sample.getBlockZ()*out.getStepZ();
                if(v<start+3 || v>end-3)continue;
                var item=sample.getSlot(0).get();
                check(!item.isEmpty(),"sample on desk");
                var merchant=crowd.stream().filter(npc->npc.archetype().merchant && npc.distanceToSqr(sample)<20)
                    .filter(npc->npc.localOffers(OathholdQuestRules.Rank.F).getFirst().getResult().is(item.getItem()))
                    .findFirst().orElseThrow(()->new AssertionError("no seller for "+item+" "+sample.blockPosition()));
                var first=merchant.localOffers(OathholdQuestRules.Rank.F).getFirst();
                var last=merchant.localOffers(OathholdQuestRules.Rank.S).getFirst();
                check(last.getResult().is(item.getItem()),"same sample at final rank");
                check(last.getCostA().getCount()==Math.max(1,first.getCostA().getCount()-3),"discount "+item);
                wares.add(item.getItem());
                verified++;
            }
            check(verified>=12 && wares.size()==4,"specialists "+verified+" goods "+wares);
            System.out.println("COUNTERS "+name+" "+verified+" "+wares);
            System.out.println("SHOPFRONTS "+name+" "+n+" upstairs "+upper+" beds "+beds);
        });
    }

    private void signs(){
        int count=0;
        for(var f:ShopWindow.ALL){
            if(f.middle()/48!=6 || Direction.fromYRot(f.yaw()-90*f.side())!=out)continue;
            count++;
            int x=f.x(-8,18),z=f.z(-8,18);
            server(()->{
                check(at(x,12,z).is(net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT),"sign hanger "+f.shop());
                check(at(x,13,z).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK),"upper hook "+f.shop());
            });
            view("emblem"+f.shop(),f.x(4,23),4.365,f.z(4,23),x,9.174,z);
            if(f.shop()==2 || f.shop()==8 || f.shop()==13)
                view("reverse"+f.shop(),f.x(-18,23),3.083,f.z(-18,23),x,9.174,z);
            view("counter"+f.shop(),f.x(7,20),4.061,f.z(7,20),f.x(5,16),3.516,f.z(5,16));
        }
        check(count==4,"fronts "+out);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,80);
        System.out.println("EMBLEMS "+out+" verified four sign supports, shopfronts and a live street");
    }

    private void passage(String name,Direction face){
        streets(name,face,202,433);
        look("arrival",-3,5,252,0,12,302);
        loaded(x(0,295),0,z(0,295));
        look("road",3,3,288,0,9,321);
        signs();
        look("shop",-6,4,288,-14,6,302);
        look("awning",6,4,306,18,5,304);
        look("pass",2,5,333,-3,12,285);
        look("desk",-6,4,301,-12,3,296);
        look("facade",7,7,284,-23,9,296);
        look("across",3,13,319,-20,14,307);
        look("crest",0,13,287,0,22,224);
        look("rose",9,5,258,26,5,269);
        look("long",-7,20,364,4,14,310);
        look("skyline",31,49,379,-8,9,309);
        if(face==Direction.SOUTH){
            look("tour",-8,4,329,-16,6,326);
            look("case",-10,4,307,-17,4,307);
            look("bakery",-22,4,324,-33,4,318);
            look("room",-29,12,325,-32,11,317);
            look("bed",-28,12,321,-32,11,318);
            look("balcony",-17,12,321,-6,8,300);
            look("back",-45,6,315,-35,6,327);
            time(17900);
            look("dusk",0,4,304,-5,9,341);
            look("music",-1,7,279,-24,5,266);
            time(2300);
        }
    }

    @Override protected void record(){
        passage("clockroad",Direction.SOUTH);
        passage("lists",Direction.WEST);
        passage("abbeylane",Direction.NORTH);
        passage("fairwind",Direction.EAST);
        streets("paradegate",Direction.SOUTH,660,865);
        look("arch",3,9,748,0,15,704);
        look("stage",-19,5,699,-29,6,704);
        look("gate",2,4,677,0,17,704);
        look("back",0,6,754,3,18,801);
    }
}
