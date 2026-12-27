package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.MakingWingsTest.*;
import static dev.wildercord.world.sites.oathhold.PilotBook.*;
import static java.lang.Math.*;

/** Each exposure follows a simulation tick. Trip the real brake at
 * the top of the shot, then put the observer back over the water. */
public final class LighterFilmTest extends CargoSharesTest {
    @Override protected int fieldOfView(){return 58;}
    private void exposure(long t,double x,double y,double z,double tx,double ty,double tz){
        int s=a.side;
        angle(t,a.x+x*s,y,a.pier+z*s,a.x+tx*s,ty,a.pier+tz*s);
    }
    private void trip(){
        var p=user();
        var side=a.side>0?Direction.NORTH:Direction.SOUTH;
        stepIn(p,key,side);
        check(use(p,key,side)==InteractionResult.SUCCESS_SERVER && a.sent(notes(p)),"release "+a);
        p.setGameMode(GameType.SPECTATOR);
    }
    private int drop;
    private void take(Manifest ship,int n){
        start(ship);
        look("back",4.627,4.627,19.493,0,3.663,11.47);
        look("deck",0,2.713,18.617,0,2.317,12);
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            // Allow for the fraction of an unpaused tick spent handing off
            // to the film loop. Approach from alternating sides.
            double q=a.phase(t+33);
            return n%2==0?q>.982:q>.482 && q<.501;
        },246);
        drop=-1;
        roll("lighter"+n,113,(i,t)->{
            if(i>16 && drop<0 && a.green(t)){
                trip();drop=i;
            }
            double f=i/112.,l=sin(PI*f),p=drop<0?0:min(1,(i-drop)/21.);
            double x=a.boat(t),h=4.394-2.783*p;
            switch(n){
                case 0->exposure(t,-6.723+5.261*f,4.607-l*.757,20.321-1.401*f,.38*x,h+.07,11.09);
                case 1->exposure(t,8.121-2.352*f,3.633-.738*l,15.463+3.437*f,x*.611,h-.733,12.14);
                case 2->exposure(t,-4.381+3.911*f,7.601-4.51*f,19.278-.635*l,x*.541,3.339-p*1.459,11.31);
                case 3->exposure(t,2.43+4.857*f,1.831+.56*f,19.341-1.261*f,.463*x,3.593-p*1.794,11.96);
                case 4->exposure(t,-8.724+3.71*f,3.277-.003*i,15.327+1.725*f,x*.441,3.195-p*1.591,12);
                case 5->exposure(t,8.433-2.248*f,4.388-1.85*f,17.472-.411*f,.493*x,3.437-p*1.867,12);
                case 6->exposure(t,1.99-2.248*f,2.914+.754*f,19.289+2.923*f,x*.451,3.31-p+.99*f*f,11.44);
            }
        });
        check(drop>16 && drop<50,"late drop "+a+" at "+drop);
        System.out.println("WHARF film "+n+" "+a+" released on "+drop);
    }
    @Override protected void record(){
        int n=0,row=-999;
        for(var ship:List.of(Manifest.KITE,Manifest.HART,Manifest.BELLHOUSE,Manifest.SALT,
                Manifest.SCHOOL,Manifest.CROWN,Manifest.TENDER)){
            if(row!=ship.pier){row=ship.pier;pier(row);}
            take(ship,n++);
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
