package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** A bearing in open town, a turn-by-turn route along a guild street.
 * Coordinates are relative to Oathhold. The next light can be calculated
 * without loading any of the shops, villagers or even a distant chunk. */
public record LanternRoute(BenchHand contact,double x,double z,boolean atBench) {
    private static double along(GuildLane l,double x,double z){
        return (x-.5)*l.ax()+(z-.5)*l.az();
    }
    private static double across(GuildLane l,double x,double z){
        return (z-l.south(0,0))*l.ax()-(x-l.east(0,0))*l.az();
    }
    private static GuildLane inside(double x,double z){
        for(var l:GuildLane.ALL){
            double a=along(l,x,z);
            if(a>=8 && a<=45 && abs(across(l,x,z))<4.45)return l;
        }
        return null;
    }

    /** Retain the same runner as the two pass each other. If one is
     * already within speaking distance, prefer them over a long chase. */
    private static BenchHand select(GuildBook b,GuildLane l,double x,double z,double t,BenchHand previous){
        var f=GuildOrders.suggest(b,l,x,z);
        if(!f.runner())return f;
        var other=f.neighbour(9-f.seat());
        double a=gap(f,x,z,t),v=gap(other,x,z,t);
        if(previous==f || previous==other){
            boolean stay=previous==f;
            if((stay?a:v)<4.4 || abs(a-v)<2.49)return previous;
        }
        return v<a?other:f;
    }
    private static double gap(BenchHand f,double x,double z,double t){
        var step=f.step(t);
        return hypot(f.post().lx()+.5+step.dx()-x,f.post().lz()+.5+step.dz()-z);
    }
    private static LanternRoute turn(BenchHand f,GuildLane l,double a,double b){
        return new LanternRoute(f,l.east(a,b),l.south(a,b),false);
    }
    public static LanternRoute next(GuildBook b,double x,double z,double t,BenchHand previous){
        var here=inside(x,z);
        // Reward the player who stays for the rest of the story after
        // the ink is dry. Never lead a visitor past an unfinished bench.
        var l=here!=null && (b.choice(here)==0 || b.voices(here)<4)?here:GuildOrders.nearest(b,x,z,-1);
        if(l==null)return null;
        var f=select(b,l,x,z,t,previous);
        if(here!=null && here!=l)return turn(f,here,4,0);
        double a=along(l,x,z),v=across(l,x,z);
        if(abs(v)>3.4 && here==null){
            if(abs(a)>8 && abs(a)<50 && abs(v)<549)return turn(f,l,copySign(4,a),v);
            return turn(f,l,clamp(a,-4.,4.),0);
        }
        var step=f.step(t);
        double u=f.post().lx()+.5+step.dx(),w=f.post().lz()+.5+step.dz();
        double at=along(l,u,w);
        if(abs(a-at)>4.6)return turn(f,l,at,0);
        return new LanternRoute(f,u,w,true);
    }
}
