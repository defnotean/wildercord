package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static net.minecraft.world.level.block.Blocks.*;

public class WindPeopleTest extends ANewDay {
    protected void town(int sign){
        int z=257*sign;
        place(sign<0?"tackle":"silk",874,z-49,969,z+49,c->{
            OathholdFortifications.build(c);
            basin(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        if(sign<0){
            view("bay",921,5.22,-269,932,5,-273);
            loaded(932,12,-273);
        }else{
            view("alcove",920,3.366,244,932,4,242);
            loaded(929,22,242);
        }
        client.waitFor(mc->Playbill.watching(mc.player)!=null,63);
    }

    private void recount(String n,int choice){
        witness(n,n.toLowerCase(java.util.Locale.ROOT),choice);
        server(()->check(FolkTalk.book(user()).find("dawn/"+n.toUpperCase(java.util.Locale.ROOT))==(1<<choice),n));
    }

    @Override protected void record(){
        town(-1);
        view("hull",923.22,3.514,-272,932,5,-273);
        view("tools",925.8,2.683,-269.3,929,2.131,-268);
        view("slate",927.9,2.231,-271,931,1.785,-272);
        recount("Ren",0);
        recount("Miri",1);
        town(1);
        view("paint",930.217,2.534,241.057,933,2.322,242);
        view("diamond",930,3.27,243.922,933,2.5,242);
        recount("Yun",0);
        view("reel",927,18.9,240.517,928,18,244);
        view("sky",908,35,244,923,33,244);
        view("thread",918.7,3.125,231,925,14,244);
        view("fish",900.49,40.31,234.387,922,33,243);
        view("wind",918.18,16.182,231,928,21,244);
        view("carp",907.343,35.9,239.12,922,33,244);
        view("high",927.325,18.865,246.977,928,18.37,244);
        recount("Nim",1);
        witness("Nim","visit",0);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(29);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                var memory=FolkTalk.book(user());
                check(memory.find("dawn/REN")==1 && memory.find("dawn/MIRI")==2 &&
                    memory.find("dawn/YUN")==1 && memory.find("dawn/NIM")==3,"return visits");
                System.out.println("WIND the four makers and both of Nim's memories saved");
            });
        }
    }
}
