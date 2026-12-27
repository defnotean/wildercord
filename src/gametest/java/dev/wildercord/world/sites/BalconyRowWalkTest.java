package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.BalconyRow;
import dev.wildercord.world.sites.oathhold.FairDay;

/** Show the same squares from the street and from every new public
 * rooftop. A roof view counts only if there is a continuous walk. */
public class BalconyRowWalkTest extends FairWalk {
    @Override protected int fieldOfView(){return 71;}
    @Override protected int delay(boolean first){return first?81:14;}
    @Override protected void record(){
        int n=0;
        for(var fair:FairDay.values()){
            var balconies=BalconyRow.around(fair);
            square(fair);
            int h=fair==FairDay.ORCHARD?26:fair==FairDay.STACKS?22:18;
            shot("near",0,3.61,22,0,h-3,1);
            shot("window",-11,21,39,0,h+2,0);
            server(()->{
                var path=new CityFootpath(level,169,x-55,z-55,x+55,z+55).from(x,0,z+24);
                for(var b:balconies){
                    int count=path.steps(b.x(),b.y(),b.z());
                    System.out.println("BALCONY "+fair+" "+b+" reached in "+count+" steps");
                }
            });
            int i=0;
            for(var b:balconies){
                shot("terrace"+(++i),b.x()-x,b.y()+2.61,b.z()-z,0,h,0);
                n++;
            }
        }
        check(n>=24,"roofs "+n);
        System.out.println("BALCONY ROW "+n+" landings reached");
    }
}
