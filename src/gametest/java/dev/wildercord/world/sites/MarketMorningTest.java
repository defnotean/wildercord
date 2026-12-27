package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.BarrowFolk.SALE;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import static java.lang.Math.*;

/** One frame per game tick. The camera is a spectator on four short
 * approaches. Shopkeepers, arrivals and dancers use their own clocks.
 * Use dialogue to invite each company, and verify exchanges during capture. */
public final class MarketMorningTest extends SingerWalkTest {
    @Override protected int fieldOfView(){return 62;}
    @Override protected int distance(){return 10;}
    private static double ease(double j,double from,double to){
        double v=clamp((j-from)/(to-from),0,1);
        return v*v*(3-2*v);
    }
    private void camera(long t,double u,double h,double v,double a,double y,double b){
        angle(t,x(u,v),h,z(u,v),x(a,b),y,z(a,b));
    }
    private void street(int i,int day){
        out=roads[i];
        int low=196,high=393;
        int a=(int)x(-61,low),b=(int)x(61,high),c=(int)z(-61,low),d=(int)z(61,high);
        place("market"+i,min(a,b),min(c,d),max(a,b),max(c,d),canvas->{
            OathholdFortifications.build(canvas);
            OathholdOuterLandmarks.build(canvas);
            OathholdOuterWards.build(canvas);
            OathholdPopulation.build(canvas);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(day);
        eye("high",0,6.53,319,0,10.933,280);
        loaded((int)x(0,308),0,(int)z(0,308));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,160);
    }
    private void sale(int row,String title){
        var f=cart(row);
        // Keep the two partners in range for at least a full approach.
        world.getServer().waitFor(s->{
            long now=level.getGameTime();
            return f.step(now).local()>=f.half()-122 && f.step(now).local()<f.half()-114;
        },f.half()+95);
        world.getServer().waitFor(s->f.step(level.getGameTime()).local()>=f.half()-29,f.half());
        boolean[] seen={false};
        roll(title,97,(i,t)->{
            var step=f.step(t);
            int guest=step.local()>91?3-step.guest():step.guest();
            if(step.local()==SALE+7){
                var shop=find(f);
                var guestActor=find(f.person(guest));
                check(shop.lastCall()==t-7 && guestActor.lastCall()==t-7,"missed "+title);
                check(shop.distanceTo(guestActor)<2.65,"far from cart "+title);
                seen[0]=true;
                System.out.println("MARKET "+f.name()+" rings for "+guestActor.getName().getString());
            }
            double sign=guest==1?1:-1;
            double m=ease(i,-11,121);
            double side=f.hand();
            double v=f.centre()+sign*BarrowFolk.END;
            camera(t,side*(-2.827+2.181*m),3.193-.631*m,v+sign*(3.186+1.296*m),
                side*2.712,2.111,v-sign*.389);
        });
        check(seen[0],"no greeting during "+title);
    }
    private void show(int i){
        eye("entrance",0,3.03,288,.11,5.43,260);
        answer(i);
        roll("parade"+i,187,(k,t)->{
            double a=ease(k,-22,84),v=ease(k,66,172);
            switch(i){
                case 0->camera(t,-.342+.62*a,3.383-.716*v,287.147-a*5.413-v*10.244,
                    .04+v*3.327,5.001-1.809*a,264.5);
                case 1->camera(t,5.028-a*1.207-4.731*v,2.179+.854*a-.701*v,281.332-5.012*a-5.587*v,
                    1.861,3.583-.731*v,262+2.319*v);
                case 2->camera(t,-.12-4.748*a-3.374*v,6.89-3.247*a-v*.671,281.866-13.437*a-4.371*v,
                    1.24-2.21*a,3.283-.912*v,267+3.139*v);
                default->camera(t,1.071+.611*a+.299*v,3.216+1.299*v,282.366-6.713*a-6.317*v,
                    1.268-.79*v,3.034+.66*v,269.836-4.661*v);
            }
        });
    }
    private void sweep(int i){
        roll("shop"+i,108,(j,t)->{
            double a=ease(j,-24,134);
            switch(i){
                case 0->camera(t,-2.165+2.267*a,4.983-2.083*a,346.182-24.66*a,
                    .947,9.409-4.781*a,306-11.137*a);
                case 1->camera(t,2.347+1.613*a,10.865-2.734*a,294+9.872*a,
                    8,8.643,314);
                case 2->camera(t,-2.678-2.074*a,8.826-4.624*a,335-12.469*a,
                    -8,8.325-1.976*a,310);
                default->camera(t,-1.499+1.377*a,2.699+.457*a,307+16.987*a,
                    2.574-5.633*a,6.514+.796*a,338+16.452*a);
            }
        });
    }
    @Override protected void record(){
        int[] time={2354,9256,13281,14910};
        for(int i=0;i<4;i++){
            street(i,time[i]);
            sweep(i);
            sale(i*9,"seller"+i);
            show(i);
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
