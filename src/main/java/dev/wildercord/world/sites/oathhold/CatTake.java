package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Short-lived observations only. A switch, sleep, dimension change or
 * disconnect discards the attempt. Scores are vanilla deltas measured
 * while this particular passenger could watch the action. */
final class CatTake {
    final CatInTheBasket cat;
    final long day;
    int score;
    private int n;
    private long when=-1;
    private int actor=-1;
    private Vec3 at;
    private BlockPos where;
    private int previous=-1;
    private boolean turned;
    private int distance;
    CatTake(CatInTheBasket cat,long day,int score){this.cat=cat;this.day=day;this.score=score;}
    record Finish(BlockPos place,int detail){}
    private int delta(int count){
        int result=Math.max(0,count-score);
        score=count;
        return result;
    }
    int bells(long now,int count){
        if(delta(count)==0)return 0;
        if(when<0 || now-when>60)n=0;
        if(when>=0 && now-when<4)return 0;
        when=now;
        return ++n;
    }
    boolean sip(int drinks){return delta(drinks)>0;}
    // A real walk, followed by three still seconds. Being moved on a
    // vehicle or teleported during the rest doesn't count as sitting.
    int feet(long now,int steps,Vec3 pos,boolean grounded){
        int cm=delta(steps);
        distance=Math.min(32767,distance+cm);
        if(!grounded || cm>0 || at==null || at.distanceToSqr(pos)>.16){
            at=pos;when=now;
        }
        return grounded && distance>=2000 && now-when>=60?distance:0;
    }
    BlockPos anchor(){return where;}
    Finish board(long now,BlockPos here,boolean held,boolean released){
        if(held){
            if(!here.equals(where)){where=here;when=now;}
            return null;
        }
        if(where==null)return null;
        double away=where.distSqr(here);
        if(away>25 || now-when>180){where=null;return null;}
        if(!released || away<1)return null;
        return new Finish(where,0);
    }
    int read(long now,int menu,int page){
        if(menu<0 || page<0 || actor!=menu){
            actor=menu;previous=page;turned=false;
            return 0;
        }
        if(previous!=page){
            previous=page;when=now;turned=true;
        }
        return turned && now-when>=40?page+1:0;
    }
    boolean dropped(int drops){return delta(drops)>0;}
    void feather(long now,int id,Vec3 start){actor=id;when=now;at=start;}
    int feather(){return actor;}
    boolean landed(long now,int id,Vec3 end,boolean onGround){
        if(id!=actor || at==null || now-when>80){actor=-1;return false;}
        return onGround && end.y()<at.y()-.4 && now>when && end.distanceToSqr(at)<=81;
    }
    int dock(long now,int cm,int boat,Vec3 pos,boolean water,boolean feet){
        int sailed=delta(cm);
        if(boat>=0){
            // A boat can coast the last block onto a beach. Give the
            // rider the same short dismount window there as in water.
            if(boat!=actor || at==null || at.distanceToSqr(pos)>64 || now-when>100){
                actor=-1;distance=0;
            }else if(water)distance=Math.min(32767,distance+sailed);
            if(water){actor=boat;at=pos;when=now;}
        }else if(actor>=0){
            if(now-when>100 || at.distanceToSqr(pos)>64){actor=-1;distance=0;}
            else if(feet && !water && distance>=1800)return distance;
        }
        return 0;
    }
    void seed(long now,BlockPos place,int used){
        where=place.immutable();when=now;score=used;
    }
    boolean sprouted(long now,int used,boolean wheat){
        if(where==null)return false;
        boolean done=now-when<=8 && delta(used)>0 && wheat;
        if(done || now-when>=8)where=null;
        return done;
    }
}
