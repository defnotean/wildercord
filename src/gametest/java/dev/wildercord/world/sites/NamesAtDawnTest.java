package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.*;

public class NamesAtDawnTest extends ANewDay {
    protected boolean publicReading(){return true;}
    protected String route(){return publicReading()?"aloud":"boats";}
    @Override protected int distance(){return 9;}

    protected void findProof(){
        harbour(false);
        cloister();
        view("bring",83,3,-568,89,4,-580);
        server(()->{
            sew();
            type(1);type(0);type(2);
            check((recordOfDay()&PROOF)!=0,"a wet register");
        });
    }

    private void streets(){
        var road=new CityFootpath(level,169,-100,533,100,705).from(0,0,693);
        check(at(87,1,578).is(GILDED_BLACKSTONE),"desk");
        check(at(-88,13,578).is(SEA_LANTERN),"workroom");
        for(int s:new int[]{-1,1}){
            road.steps(80*s,0,539);
            road.steps(77*s,0,618);
            for(int z:new int[]{577,s>0?589:590}){
                book(86*s,1,z,s>0?3:2);
                road.near(86*s,0,z);
            }
        }
        int n=0,far=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx())<75 || Math.abs(p.lx())>95 || p.lz()<536 || p.lz()>620)continue;
            far=Math.max(far,road.steps(p.lx(),p.ly()-1,p.lz()));
            n++;
        }
        check(n==32,"wings "+n);
        System.out.println("MINT 32 workers. Longest path from supper "+far+" steps, four new books");
    }

    private void treasury(){
        view("mint",73,4.485,600,85,8.085,578);
        view("bronze",75.183,9.188,583,83,13.221,578);
        view("foundry",85,3.5,618,90,4,604);
        view("chimneys",75,7.919,600,85,10.238,610);
        view("wagons",76,3.032,536,86,4.094,548);
        view("pillars",78.491,3.538,565,83,5.132,577);
        view("face",84.2,3.841,579.84,87,4.534,578);
        server(()->{
            user().setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            touch(87,1,578,WEST);
            check((recordOfDay()&STAMP)==0,"wrong side");
        });
        view("gold",85.3,3.375,578,87,2.623,578);
        view("reverse",89.69,3.563,578,87,2.83,578);
        server(()->touch(87,1,578,EAST));
        client.waitFor(mc->(Daybreak.pages(mc.player)&STAMP)!=0,60);
        view("blow",89.48,3.404,578,87,2.799,578);
        client.waitTicks(25);
        view("turn",90,3.655,578,87,2.923,578);
        client.waitTicks(46);
        view("right",89.71,3.644,578,87,2.72,578);
        server(()->{
            touch(87,1,578,EAST);
            check((recordOfDay()&STAMP)!=0,"corrected");
        });
    }

    private void silk(){
        view("silk",-76.518,3.829,558,-83,7.845,575);
        view("wet",-79.368,3.468,542,-87,4.107,553);
        view("vats",-85.188,4.863,552,-92,1.967,547);
        view("stalls",-75.131,4.318,599,-85,8.331,578);
        view("spindles",-84.427,3.243,567.264,-88,3.15,567);
        view("dresses",-86.174,3.118,584,-88,2.648,584);
        view("sample",-81.443,3.177,603,-88,4.42,610);
        view("chair",-86,3.6,606,-92,4.4,609);
        time(15221);
        view("eaves",-78.52,4.122,595,-81,8.37,575);
        view("rose",-75.126,7.217,581.41,-83,9.447,578);
        view("nightloom",-85.3,4.145,590,-88,3.19,591);
        meet("Lou Marden","lou");
        pick(0);
        picture("coat");
        pick(0);
        pick(2);
        picture("reply");
        leave();
        picture("lou_close");
        server(()->check((recordOfDay()&CONSENT)!=0,"signed lining"));
        view("signed",-84.725,2.968,583.13,-86,2.101,583.81);
    }

    protected void hearing(){
        String tag=route();
        time(13390);
        view("meeting",2.4,2.881,696,0,8.811,671);
        meet("Nessa Plover",tag+"_asked");
        pick(2);
        picture(tag+"_decision");
        if(!publicReading()){
            pick(1);
            picture("without");
            pick(0);
            pick(2);
        }
        pick(publicReading()?1:0);
        picture(tag+"_consider");
        pick(1);
        server(()->check((recordOfDay()&PAID)==0,"no early answer"));
        pick(publicReading()?1:0);
        pick(0);
        picture(tag+"_end");
        leave();
        checkAward();
        client.waitFor(mc->(Daybreak.pages(mc.player)&PAID)!=0,60);
        view(tag+"_steps",0,3.818,687,0,8.705,669);
        view(tag+"_green",5.491,8.57,679,10,11.76,666);
        view(tag+"_hearing",.137,8.953,678,0,9.317,670);
        view(tag+"_boats",1.173,5.458,678,0,6.993,672);
        time(16478);
        view(tag+"_star",0,3.126,695,0,7.343,669);
        view(tag+"_faces",-.653,2.737,690,0,2.143,685);
        view(tag+"_bell",0,10.012,675,0,9.122,670);
        view(tag+"_clock",12,24,699,0,27,599);
        view(tag+"_keeper",1.913,9.179,673,0,8.859,670);
    }

    protected void checkAward(){
        server(()->{
            int b=recordOfDay();
            check((b&PAID)!=0 && ((b&OPEN)!=0)==publicReading(),"verdict "+b);
            check(((b&CONSENT)!=0)==publicReading(),"names "+b);
            var inventory=user().getInventory();
            check(inventory.countItem(dev.wildercord.pet.RuskBell.BELL)==1,"one bell");
            check(inventory.countItem(Items.EMERALD)==6 && inventory.countItem(Items.GOLDEN_APPLE)==2,"pay once");
        });
    }

    @Override protected void record(){
        findProof();
        exchange();
        time(3047);
        view("coming",0,3.157,697,0,9.223,671);
        server(this::streets);
        witness("Nessa Plover",route()+"_claim",2);
        server(()->check((recordOfDay()&CLAIM)!=0,"claim"));
        treasury();
        if(publicReading())silk();
        hearing();
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var first=save.open()){
            world=first;
            client.waitTicks(45);
            world.getServer().runOnServer(h->level=h.overworld());
            checkAward();
            witness("Nessa Plover",route()+"_return",2);
            checkAward();
            view(route()+"_next",0,5.1,692,0,8,669);
            witness("Pip Venn",route()+"_pip",1);
            server(()->System.out.println("MINT "+route()+" remembered, consent "+((recordOfDay()&CONSENT)!=0)+" paid once"));
        }
    }
}
