package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.NightRoll;
import net.minecraft.core.BlockPos;

/** The calendar advances between the evening, night and next shift.
 * Each walk and each wait is in real time. The district uses its normal
 * population and the measurements follow the same UUIDs throughout. */
public final class LightsOutTest extends FourTradesTest {
    private NightRoll roll;
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean init){return init?49:7;}
    @Override protected int fieldOfView(){return 68;}
    private void report(String phase,boolean details,boolean morning){
        server(()->roll.update(level,phase,details,morning));
    }
    private void minute(int blocks,boolean morning){
        for(int i=1;i<=blocks;i++){
            client.waitTicks(23);
            report((morning?"morning":"evening")+i,false,morning);
        }
    }
    @Override protected void record(){
        street("lamplit",111,111,239,239,true);
        view("end_shift",175.91,2.789,161.9,162,2.1,156);
        server(()->roll=new NightRoll(level,new BlockPos(0,169,0),172,172,36,19723));
        check(roll.total()>=22,"eligible day workers "+roll.total());
        report("before",false,false);
        time(19723);
        minute(2,false);
        view("walk",151.053,2.584,152.8,151,2.458,141);
        minute(3,false);
        view("cross",174.245,2.643,174.121,160,1.946,175);
        minute(3,false);
        view("door",166.12,2.661,146.29,165,1.922,140);
        minute(3,false);
        view("upper",165.561,7.417,133.6,168.11,6.82,139);
        minute(4,false);
        view("loft",167.79,12.72,146.514,166,11.931,149);
        minute(11,false);
        view("room",166.071,7.449,135.914,169,6.689,139);
        view("curfew",170.231,7.418,135.413,165.16,6.62,139);
        view("earlier",151.3,7.22,167.131,149.21,6.64,171);
        report("night",true,false);
        time(3103);
        minute(3,true);
        view("first",166.071,7.449,135.914,169,6.689,139);
        minute(8,true);
        view("bottom",159.42,2.638,157.12,168.4,2.234,160.567);
        minute(14,true);
        view("open",172.173,2.58,156.63,178,2.26,160);
        report("day",true,true);
        check(roll.asleep()==roll.total(),"asleep "+roll.asleep()+"/"+roll.total());
        check(roll.doors()>3,"went through doors");
        check(roll.back()==roll.total(),"returned "+roll.back()+"/"+roll.total());
    }
}
