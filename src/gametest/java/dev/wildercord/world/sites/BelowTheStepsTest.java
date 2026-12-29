package dev.wildercord.world.sites;

import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import static net.minecraft.world.level.block.Blocks.*;

/** Check real doorways at both elevations, the two stair landings
 * and an unobstructed harbour crossing. No bed or room is inserted
 * by the fixture. The public stair always leads down into the gallery. */
public final class BelowTheStepsTest extends FourTradesTest {
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?76:21;}
    private void heads(int x0,int z0,int x1,int z1,int y,int n){
        server(()->{
            int seen=0;
            for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
                var b=at(x,y,z);
                if(!(b.getBlock() instanceof BedBlock) || b.getValue(BedBlock.PART)!=BedPart.HEAD)continue;
                var d=b.getValue(BedBlock.FACING);
                check(at(x-d.getStepX(),y,z-d.getStepZ())==b.setValue(BedBlock.PART,BedPart.FOOT),"half bed "+x+" "+z);
                check(at(x,y+1,z).isAir() && !at(x,y-1,z).isAir(),"unsupported bed "+x+" "+z);
                seen++;
            }
            System.out.println("SLEEPING PLACES "+x0+" "+z0+" floor "+y+" paired "+seen);
            check(seen==n,"expected "+n+" got "+seen);
        });
    }
    @Override protected void record(){
        street("gallery",-129,-147,-27,-48,true);
        view("inside",-94.6,10.52,-97.71,-58,10.46,-98.54);
        heads(-109,-110,-39,-86,9,52);
        view("steps",-74,18.59,-82.84,-74,14,-90);
        view("vault",-74,12.08,-92.2,-74.1,10,-99);
        view("home",-63.87,10.63,-94,-64.4,10.27,-88.3);
        view("parade",-83.25,18.61,-83.11,-70,18.95,-91.64);
        street("understand",-670,-80,-550,19,true);
        view("north",-633,2.59,-62.6,-633,-1,-57);
        heads(-647,-60,-577,-36,-7,48);
        view("red_team",-596.23,-5.48,-47.91,-635,-5.5,-47.77);
        view("room",-602,-5.46,-44,-602.6,-5.25,-38);
        view("ring",-645.7,3.11,-59.4,-610,9,-5);
        street("moorings",753,-64,958,79,true);
        view("dusk",876.24,10.11,42.5,899.4,8,7);
        heads(892,10,916,37,2,16);
        heads(892,10,916,37,7,16);
        heads(892,10,916,37,12,16);
        server(()->{
            for(int u=-1;u<=1;u++){
                for(int j=0;j<5;j++)for(int k=1;k<=3;k++){
                    check(at(904+u,2+j+k,17+j).isAir(),"first landing");
                    check(at(904+u,7+j+k,26+j).isAir(),"roof landing");
                }
                for(int z=9;z<56;z++){
                    int x=879+(int)(14*Math.clamp((z-19)/65.,0,1))+u;
                    check(at(x,-1,z).is(WATER) && at(x,0,z).isAir(),"boat lane "+x+" "+z);
                }
            }
        });
        view("coats",899,3.62,4.87,904,6,23);
        view("pier",904.1,3.61,11,904,5.2,22);
        view("quilt",907.72,13.59,18.62,913,13.32,19.79);
        view("signal",786,10,20,774,8,8);
        time(13529);
        view("stilt",868,7.51,13.7,844,7,22.3);
        view("channel",879,2.27,-6,905,8.4,24);
        view("night",907.8,8.61,28.43,913,8.17,29.54);
    }
}