package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Short plays on the handcarts. The wheels slow, two players
 * trade lines across the street, then the little stage rolls on.
 * The drum walks the far end of the run. */
public record PennyPlayer(int id,ShowStreet street,Role role,PlannedSpawn post,String name) implements Procession {
    public enum Role {
        CART("Puppeteer",CARPENTER_MASON,-2,2), TOSS("Juggler",TOWNSFOLK,-8,-3),
        FAN("Paper dancer",CLOTHIER_TAILOR,6,-2), DRUM("Drummer",TOWNSFOLK,18,2);
        public final String office;
        final Archetype trade;
        final int u,v;
        Role(String office,Archetype trade,int u,int v){
            this.office=office; this.trade=trade; this.u=u; this.v=v;
        }
    }
    public static final int PERIOD=880;
    public static final List<PennyPlayer> ALL=cast();
    private static final Map<Integer,PennyPlayer> POSTS=posts();
    private static List<PennyPlayer> cast(){
        var out=new ArrayList<PennyPlayer>();
        for(var s:ShowStreet.ALL)for(var k:Role.values()){
            int u=(int)round(k.u*s.scale()),v=k.v;
            float yaw=s.road().yaw()+switch(k){case CART->-90;case DRUM->138;default->0;};
            var p=new PlannedSpawn(s.x(u,v),s.floor(),s.z(u,v),k.trade,29,yaw);
            out.add(new PennyPlayer(out.size()+1,s,k,p,s.company().get(k.ordinal())+" "+s.house()));
        }
        return List.copyOf(out);
    }
    private static int address(int x,int z){return (x+1024)*2048+z+1024;}
    private static Map<Integer,PennyPlayer> posts(){
        var map=new HashMap<Integer,PennyPlayer>();
        for(var f:ALL){
            var p=f.post;
            if(map.put(address(p.lx(),p.lz()),f)!=null)throw new IllegalStateException("Second company at "+p);
        }
        return Map.copyOf(map);
    }
    public static PennyPlayer get(int n){return n>0 && n<=ALL.size()?ALL.get(n-1):null;}
    static PennyPlayer read(int n,Archetype a){var f=get(n);return f!=null && f.role.trade==a?f:null;}
    static PennyPlayer at(int x,int y,int z,Archetype a){
        if(y<1 || y>2 || abs(x)>600 || abs(z)>750)return null;
        var f=POSTS.get(address(x,z));
        return f!=null && f.post.ly()==y && f.role.trade==a?f:null;
    }
    public PennyPlayer player(Role part){return ALL.get(street.index()*4+part.ordinal());}
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    public int play(){return street.play();}
    // The players have a job and a separate costume for the part they
    // play. Portraits, the body and the hands all use the same cut.
    private static final Archetype[] COATS={
        CLOTHIER_TAILOR,CITY_WATCHMAN,SCHOLAR_SCRIBE,TOWNSFOLK,
        FISHMONGER_SAILOR,CARPENTER_MASON,PRIEST_CLERIC,NOBLE_PATRON,
        BAKER_COOK,STREET_SWEEPER,ALCHEMIST_HERBALIST,GUILD_RECEPTIONIST,
        BLACKSMITH,ARENA_PROMOTER,JEWELER_BANKER,GUILD_MASTER
    };
    public Archetype coat(){
        return COATS[(play()+role.ordinal()*5+street.colour()*3+7+(street.ring()?0:6))&15];
    }
    public double moment(double time){
        double v=time+street.phase();
        return v-PERIOD*floor(v/PERIOD);
    }
    @Override public double local(double t){return moment(t)/PERIOD;}
    public double call(double t){
        double u=moment(t);
        int start=switch(role){case CART->134;case FAN->193;case TOSS->627;case DRUM->413;};
        return span(u,start,start+6,start+50,start+58);
    }
    public double show(double t){
        double u=moment(t)%440;
        return span(u,125,158,255,278);
    }
    public double roll(double t){
        double u=moment(t);
        return street.scale()*(-16+14*span(u,0,153,704,868)+12*span(u,260,405,449,596));
    }
    public double travel(double t){return clamp((roll(t+.5)-roll(t-.5))*7,-1.,1.);}
    public double flick(double t){
        double u=moment(t);
        return span(u,189,199,238,256)+span(u,616,626,665,684);
    }
    @Override public LoftFolk.Step step(double t){
        double q=local(t)*2*PI,k=street.scale(),x,yaw,w=show(t),v=role.v;
        double a=street.road().yaw(),b=moment(t);
        switch(role){
            case CART -> {
                x=roll(t);
                yaw=-90;
            }
            case TOSS -> {
                x=k*(-1-16.44*cos(q+.149));
                yaw=-61*sin(q)+12*sin(6*q);
                v-=.065*cos(q*9);
            }
            case FAN -> {
                x=k*(1.41+14.993*cos(q-.102));
                yaw=54*sin(q)+23*cos(9*q)+360*(span(b,135,231,569,673));
                v+=.137+.068*sin(14*q);
            }
            default -> {
                x=k*(17.965+1.575*cos(3*q));
                yaw=128+24*cos(5*q)+35*call(t);
                v+=.08+.193*sin(4*q);
            }
        }
        var r=street.road();
        double u=x-round(role.u*k),z=v-role.v;
        return new LoftFolk.Step(u*r.x(1,0)+z*r.x(0,1),u*r.z(1,0)+z*r.z(0,1),
            (float)(a+yaw),.73+.27*w);
    }
}
