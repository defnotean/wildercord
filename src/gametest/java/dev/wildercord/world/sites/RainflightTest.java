package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static dev.wildercord.world.sites.oathhold.RainLog.*;
import static dev.wildercord.world.sites.oathhold.RainCourse.*;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;
import static java.lang.Math.*;

/** Fly under normal physics with the owner in the saddle. Read back
 * live frames asynchronously so taking a picture cannot stop steering.
 * The frame number on disk is the progress reported by the server. */
public final class RainflightTest extends FirstRainJourneyTest {
    private final AtomicInteger writing=new AtomicInteger();
    private final AtomicReference<Exception> failure=new AtomicReference<>();
    @Override protected int distance(){return 10;}
    @Override protected boolean testing(){return false;}
    @Override protected int fieldOfView(){return 78;}
    @Override protected void prep(){
        x=KOI.x;z=KOI.z;
        place("high_water",x-98,z-93,X+42,Z+42,c->{
            OathholdFortifications.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            FigIsland.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(2170);
        shot("approach",58,46,32,1,21,-6);
        loaded(x-7,2,z+15);
        follow("Rei","pilot",0);
        has(MASTER);
        shot("wheel",6.71,22.31,-2.264,10,21.36,-3);
        client.waitTicks(28);
    }

    private void expose(net.minecraft.client.Minecraft mc,String name,int frame){
        var path=mc.gameDirectory.toPath().resolve(Screenshot.SCREENSHOT_DIR).resolve(
            name+"_"+String.format(Locale.ROOT,"%03d",frame)+".png");
        writing.incrementAndGet();
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(),image->{
            try(image){image.writeToFile(path);}
            catch(Exception e){failure.compareAndSet(null,e);}
            finally{writing.decrementAndGet();}
        });
    }

    private int record(boolean back,int past){
        return client.computeOnClient(mc->{
            if(!(mc.player.getVehicle() instanceof Rainfish ride))return -1;
            int q=ride.progress(),age=back?LENGTH-q:q;
            if(age<=past)return past;
            if(age>1)expose(mc,back?"island_back":"island_out",age);
            int gate=0;
            while(gate<GATES && gate(gate)<=q+2)gate++;
            Vec3 target=!back && gate<GATES?gate(CITY,gate):
                course(CITY,Math.clamp(q+(back?-48:49),0,LENGTH),0);
            var look=target.subtract(ride.position());
            var player=mc.player;
            float yaw=(float)toDegrees(atan2(-look.x,look.z));
            float tilt=(float)toDegrees(atan2((back?5.45:1.71)-look.y,look.horizontalDistance()));
            if(back && age<242){
                // Trace an arc around the real saddle. The tilt looks
                // over the traveller's shoulder on the return leg.
                float orbit=(float)Math.clamp((age-3)/222.,0.,1.);
                orbit=orbit*orbit*(3-2*orbit);
                yaw=bearing(q)+180+151*(1-orbit);
                tilt=14+6*(float)sin(orbit*PI);
            }
            if(!back && q>=321)tilt+=7;
            if(look.horizontalDistance()>.2){
                float dy=Mth.wrapDegrees(yaw-player.getYRot());
                if(back && age<4)player.setYRot(yaw);
                if(back && age<4)dy=0;
                player.setYRot(player.getYRot()+Math.clamp(dy,-6F,6F));
                float dx=Math.clamp(tilt,-52F,39F)-player.getXRot();
                player.setXRot(player.getXRot()+Math.clamp(dx,-4F,4F));
            }
            CameraType type=back?CameraType.THIRD_PERSON_BACK:
                age<335?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK;
            if(mc.options.getCameraType()!=type)mc.options.setCameraType(type);
            return age;
        });
    }
    @Override protected void pass(boolean back){
        aim(back);
        int prev=-1,count=0,maxGap=0;
        for(int frame=0;frame<824;frame++){
            int n=record(back,prev);
            if(n<0)break;
            if(n>prev){
                if(n>1)count++;
                maxGap=max(maxGap,n-prev);
                prev=n;
            }
            client.waitTick();
        }
        client.waitFor(mc->mc.player.getVehicle()==null && writing.get()==0,82);
        check(failure.get()==null,"exposure "+failure.get());
        client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        System.out.println("WIND crossing "+back+" last "+prev+" reads "+count+" longest gap "+maxGap);
        check(prev>LENGTH-20 && count>100,"no trip");
        server(()->{
            var p=user();
            check(p.position().distanceTo(course(CITY,back?0:LENGTH,0))<4.45,"landfall "+p.position());
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitTicks(11);
    }
    @Override protected void showerFilm(){
        roll("island_water",152,(frame,time)->{
            double u=frame/151.;
            double t=clamp((u-.17)/.81,0.,1.);t=t*t*(3-2*t);
            double a=clamp(t*3.,0.,1.);a=a*a*(3-2*a);
            angle(time,X+11.74-5.53*a-1.233*t,DECK+3.29+6.113*a+6.93*t,Z-4.61-2.331*a-31.541*t,
                X+12+1.972*t,DECK+2.428+.362*u+5.721*a+5.913*t,Z-3+4*t);
        });
    }
    @Override protected void adventure(){
        charts();
        prep();
        board(false);pass(false);
        has(LANDED);
        visitKeeper();
        board(true);pass(true);
        has(RETURN);
    }
}
