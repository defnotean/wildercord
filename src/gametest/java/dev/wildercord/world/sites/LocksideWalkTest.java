package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCanvas;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class LocksideWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }


    private void channel(int x,int z){
        for(int y=-2;y<=-1;y++)check(at(x,y,z).is(WATER),"blocked canal "+x+","+y+","+z);
        for(int y=0;y<=2;y++)check(at(x,y,z).isAir(),"low bridge "+x+","+y+","+z);
    }

    private void water(){
        for(int u=432;u<=632;u++)for(int v=628;v<=632;v++){
            channel(u,v);
            channel(v,u);
        }
    }

    private void streets(){
        water();
        var walk=new CityFootpath(level,169,432,432,671,671).from(504,0,586);
        int count=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x<432||x>=672||z<432||z>=672)continue;
            walk.steps(x,who.ly()-1,z);
            count++;
        }
        var found=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(430,-3,430),pos(673,60,673)));
        check(count==198 && found.size()==count,"census "+count+" found "+found.size());
        check(found.stream().filter(p->p.delivery()!=null).count()==15,"carriers at the lock");
        check(found.stream().filter(p->p.guildHand()!=null).count()==18,"three workshops");
        for(int[] pt:new int[][]{{456,625},{552,625},{625,456},{635,552}})walk.steps(pt[0],0,pt[1]);
        for(int[] pt:new int[][]{{504,630},{630,504}})walk.steps(pt[0],5,pt[1]);
        int a=new CityFootpath(level,169,503,615,505,645).from(504,0,615).steps(504,0,645);
        int b=new CityFootpath(level,169,615,503,645,505).from(615,0,504).steps(645,0,504);
        check(a==30 && b==30,"bridge lengths "+a+"/"+b);
        book(600,1,600,2);
        book(600,37,600,1);
        walk.near(600,0,600);
        int height=walk.near(600,36,600);
        int way=new CityFootpath(level,169,589,589,611,611).from(600,0,611).near(600,36,600);
        System.out.println("CORNER WALK "+count+" residents, four ferries, two spans, bell book at "+height+" after "+way+" inside, two clear channels");
    }

    @Override protected void record(){
        place("locks",432,432,671,671,c->{
            // Southeast corner, with the same four deep channel and
            // one-block raised embankments as the terrain pass.
            c.fill(432,-5,432,671,-1,671,OathholdCanvas.STONE_BRICKS);
            for(int x=c.clipMinLx();x<=c.clipMaxLx();x++)for(int z=c.clipMinLz();z<=c.clipMaxLz();z++){
                int r=Math.max(x,z);
                if(r==622||r==638)c.set(x,1,z,OathholdCanvas.STONE_BRICKS);
                if(r>=623 && r<=637){
                    c.fill(x,-4,z,x,-1,z,OathholdCanvas.WATER);
                    c.clear(x,0,z,x,1,z);
                }
            }
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(this::streets);
        view("banks",644,56,664,530,5,603);
        loaded(600,36,600);
        view("turn",657,50,659,576,20,573);
        view("roofs",582,52,613,617,20,547);
        view("bells",620,14,632,599,34,600);
        view("face",595,37,624,600,27,604);
        view("first",600,3,616,600,3,600);
        view("book",602,3,602,600,2,600);
        view("rise",595,3,606,600,8,606);
        view("atrium",600,25,600,597,19,606);
        view("belfry",599,39,608,600,43,600);
        view("loose",603,39,600,600,38,600);
        view("under",594,42,602,601,43,600);
        view("horizon",602,42,609,553,11,640);
        view("keeper",604,39,603,601,38,600);
        view("market_turn",612,6,640,614,6,649);
        view("hand",553,3,619,553,3,625);
        view("winch",556,6,630,563,7,638);
        view("hulls",578,13,636,554,5,627);
        view("deck",551,3,624,544,3,625);
        view("docked",562,5,619,546,6,626);
        view("red",529,9,631,504,11,630);
        view("entry",504,4,610,504,10,630);
        view("walk",504,7,636,504,7,614);
        view("canal",526,2,630,504,2,630);
        view("market",483,4,617,521,6,616);
        view("wharf",466,13,636,455,6,625);
        view("sail",631,10,568,633,7,550);
        view("cross",630,10,535,630,9,504);
        view("gable",617,4,504,637,10,504);
        view("doors",614,5,519,604,7,514);
        view("moored",632,9,476,625,6,456);
        time(18000);
        view("honey",630,10,480,631,8,505);
        view("bends",633,8,591,600,23,610);
        view("answer",582,46,622,600,39,600);
        view("torch",523,7,630,498,8,630);
        server(this::water);
    }
}
