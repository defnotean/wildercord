package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.Carving.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;


/** Two ways of reading the heavens. Both schools have a working stair
 * behind the trial hall, leading to the observation deck and side galleries. */
final class SkyPalace extends GreatCourt {
    private static final Block GOLD=GOLD_BLOCK;
    private static final Block COBALT=LAPIS_BLOCK;
    private static final Block INLAY=SMOOTH_QUARTZ;
    private static final Block GLINT=SEA_LANTERN;
    private static final Block MIDNIGHT=DYED_TERRACOTTA.blue();
    private static final Block SKY=STAINED_GLASS.lightBlue();
    private static final Block SUN=STAINED_GLASS.orange();
    private final boolean dawn;

    private SkyPalace(SchoolPlan.Drawing plan, boolean firstLight) {
        super(plan, firstLight?
            new SchoolPlan.Stone(TUFF,STONE_BRICKS,CALCITE,SMOOTH_QUARTZ,QUARTZ_STAIRS,GLOW,GOLD):
            new SchoolPlan.Stone(DEEPSLATE,POLISHED_ANDESITE,POLISHED_DIORITE,QUARTZ_BRICKS,QUARTZ_STAIRS,GLINT,COBALT));
        dawn=firstLight;
    }

    static void raise(SchoolPlan.Drawing plan,boolean dawn){
        var court=new SkyPalace(plan,dawn);
        court.court(32,52,10);
        if(dawn) court.day();
        else court.night();
        court.undercroft();
        court.climb();
        for(int s:SIDES)court.stairLights(s);
        court.readingRoom();
    }

    private void night(){
        // The central dome rests over the stairs. The moon climbs through
        // the east bridge, leaving its tips clear of the outer minarets.
        for(int s:SIDES){
            crag(42*s,7,21,33,8,DIORITE);
            crag(36*s,-25,24,26,0,DIORITE);
            arcade(s,false);
            for(int i=0;i<3;i++){
                int x=s*(20+i*15),y=48-i*7,z=-9-i*9;
                int r=i==0?7:5;
                plinth(x,z,r+2,r+2,4,3,WHITE);
                rotunda(x,z,4,y,r);
                for(int k:SIDES)needle(x+k*(r-1),y-8,z-r,y+14-i*2,2);
            }
            plinth(s*49,28,12,13,7,3,WHITE);
            rotunda(s*49,28,7,44,10);
            needle(s*52,33,33,78,4);
            for(int i=0;i<3;i++)needle(s*(21+i*7),0,35+i*5,76-i*6,3);
            pier(p,s*13,0,-15,3,35,MIDNIGHT,INLAY,GLINT);
            needle(s*13,33,-15,61,3);
            pennant(p,s*13,31,-19,21,WOOL.blue(),INLAY);
            spark(p,s*13,23,-20,8,3,GLINT,GOLD);
            arch(p,s*21,1,-20,6,17,23,4,MIDNIGHT,INLAY,COBALT);
            for(int j=0;j<3;j++){
                int x=s*(18+j*10),z=-30-j*4;
                crag(x,z,7,10,4,CALCITE);
                blossom(x,4,z,j+s,false);
            }
        }
        rotunda(0,3,27,44,16);
        for(int s:SIDES)rotunda(s*18,21,26,52,9);
        arch(p,0,0,-15,11,17,27,5,POLISHED_DIORITE,INLAY,COBALT);
        arch(p,0,1,-17,10,15,25,2,MIDNIGHT,COBALT,WHITE);
        p.post(0,21,-15,30,IRON_CHAIN);
        spark(p,0,21,-16,8,5,GLINT,GOLD);
        NightSky.raise(p);
    }

    private void needle(int x,int y,int z,int h,int r){
        pier(p,x,y,z,r,h-18,MIDNIGHT,COBALT,WHITE);
        for(int k:SIDES) {
            p.post(x+r*k,y,z,h-14,INLAY);
            p.post(x,y,z+r*k,h-14,INLAY);
        }
        course(p,x,h-18,z,r+1,0,COBALT,GLINT);
        spike(p,x,h-16,z,0,16,0,r,MIDNIGHT,INLAY,GLINT);
    }

    private void rotunda(int x,int z,int y,int h,int r){
        course(p,x,y,z,r+1,0,MIDNIGHT,INLAY);
        for(int i=0;i<16;i++){
            double a=Math.PI*i/8;
            int u=x+(int)Math.round(r*Math.cos(a)),v=z+(int)Math.round(r*Math.sin(a));
            p.post(u,y,v,h,i%2==0?INLAY:COBALT);
            p.put(u,y+2,v,GLINT);
            p.put(u,h-3,v,GLINT);
            if(r>=9 && i%2==0){
                p.post(u-1,y,v,h,WHITE);
                p.post(u+1,y,v,h,WHITE);
            }
        }
        for(int j=y+7;j<h-3;j+=9){
            course(p,x,j,z,r+1,r-1,MIDNIGHT,WHITE);
            course(p,x,j+1,z,r+1,r,COBALT,SKY);
        }
        course(p,x,h-1,z,r+1,r-1,COBALT,GLINT);
        NightSky.dome(p,x,h,z,r+1);
    }

    private void day(){
        Daybreak.sun(p);
        for(int s:SIDES){
            crag(45*s,3,19,34,10,SMOOTH_QUARTZ);
            crag(35*s,-24,25,30,3,CALCITE);
            arcade(s,true);
            // The cliff towers retain a clear strip of sky between them
            // and the nine great blades.
            for(int i=0;i<3;i++){
                int h=44-i*9,x=s*(48-i*9),z=-12-i*9;
                plinth(x,z,8,8,6,2,WHITE);
                pier(p,x,6,z,5,h,SMOOTH_QUARTZ,CALCITE,SCALE);
                TempleTiers.tier(p,x,h-7,z,6,6,9,3,5,SCALE,SUN,GOLD,NIGHT);
                TempleTiers.tier(p,x,h+5,z,4,4,6,3,5,RED,SUN,GOLD,SLATE);
                spike(p,x,h+15,z,0,10,0,1,SCALE,GOLD,GLOW);
                p.panel(x-3,h-11,z-6,new Block[]{RED,GOLD,GLOW,INLAY},
                        "1111111","1002001","1012101","1122211","1012101","1002001","1111111");
            }
            for(int j=0;j<5;j++){
                int x=s*(17+j*9),z=-29-(j%2)*11;
                int y=5+j*2%5;
                crag(x,z,9,11,y,CALCITE);
                blossom(x,y,z,j+s,true);
            }
            for(int i=0;i<3;i++){
                int x=s*(13+6*i),z=-13+i*5;
                pier(p,x,0,z,3,31-i*2,WHITE,SCALE,GOLD);
            }
            pennant(p,s*13,25,-19,20,WOOL.red(),GOLD);
            bezel(p,s*13,18,-20,3,1,0,AMBER,GOLD);
            spark(p,s*13,18,-21,8,3,GLOW,GOLD);
        }
        arch(p,0,0,-15,11,14,23,6,WHITE,SCALE,GOLD);
        arch(p,0,2,-17,10,13,20,2,SCALE,GOLD,SCALE);
        TempleTiers.roof(p,0,27,4,32,23,10,SLATE,SCALE,GOLD);
        TempleTiers.gable(p,0,24,-19,13,7,9,SCALE,NIGHT,GOLD);
        TempleTiers.tier(p,0,30,5,22,14,9,4,6,SCALE,SUN,GOLD,NIGHT);
        TempleTiers.tier(p,0,42,6,15,10,7,4,6,SCALE,SUN,GOLD,SLATE);
        TempleTiers.tier(p,0,52,6,9,7,7,4,6,RED,SUN,GOLD,NIGHT);
        TempleTiers.gable(p,0,47,-7,9,5,6,SCALE,SLATE,GOLD);
        spike(p,0,62,6,0,11,0,2,SCALE,GOLD,GLOW);
        bezel(p,0,27,-21,3,0,1,GLOW,GOLD);
        for(int s:SIDES)for(int j=0;j<3;j++){
            int x=s*(13+6*j);
            p.lamp(x,22,-17,4+j*2,false);
            p.post(x,16-j*2,-17,17-j*2,GLOW);
        }
    }

    private void arcade(int side,boolean warm) {
        Block frame=warm?SCALE:COBALT;
        Block trim=warm?GOLD:GLINT;
        // Three linked viaduct spans, and a covered walk beneath the tower.
        for(int j=0;j<3;j++){
            int x=side*(24+14*j);
            arch(p,x,0,14,7,14,21,6,INLAY,frame,trim);
            p.box(x-7,24,13,x+7,26,20,CALCITE);
            for(int z:new int[]{12,21}){
                p.across(x-7,25,z,x+7,frame);
                p.across(x-7,27,z,x+7,WHITE);
                for(int i=-7;i<7;i+=4){
                    p.post(x+i,26,z,29,frame);
                    p.put(x+i,30,z,trim);
                }
            }
            if(j==2){
                int u=side*(24+14*j+6);
                pier(p,u,0,17,4,26,WHITE,frame,trim);
                spike(p,u,28,17,0,18,0,3,frame,WHITE,trim);
            }
        }
    }

    private void blossom(int x,int y,int z,int n,boolean pink){
        int s=n%2==0?-1:1;
        int h=y+9+Math.floorMod(n,4);
        p.box(x-1,y,z,x+1,y+3,z+1,CHERRY_LOG);
        p.rib(x,y+3,z,x+2*s,h,z,CHERRY_LOG);
        for(int j=-2;j<=2;j++){
            int u=x+j*3,v=z+(j%2==0?-1:2),a=h-j*j+j%2;
            p.rib(x+s,y+5,z,u,a,v,CHERRY_LOG);
            for(int i=-4;i<=4;i++)for(int b=-3;b<=3;b++)for(int k=-2;k<=2;k++){
                int g=grain(u+i,a+k,v+b);
                if(i*i+2*b*b+4*k*k>17+g%7 || g<8)continue;
                if(pink && g<72)p.leaf(u+i,a+k,v+b,CHERRY_LEAVES);
                else p.put(u+i,a+k,v+b,pink?(g<87?WOOL.pink():WOOL.white()):
                    g<60?AMETHYST_BLOCK:g<84?CONCRETE.lightBlue():CALCITE);
            }
            if(j%2==0)p.lamp(u,a-2,v,1,!pink);
        }
    }

    /** Leave the original telescope and star lesson open. A continuous
     * switchback two flights high starts on either side behind the dome. */
    private void climb(){
        for(int s:SIDES){
            Stonework flight=p.at(s*9,0,13,NORTH);
            for(int i=1;i<=13;i++){
                int z=4+i;
                for(int u=-3;u<=3;u++){
                    flight.post(u,0,z,i-1,CALCITE);
                    flight.stair(u,i,z,QUARTZ_STAIRS,NORTH);
                }
            }
            // In the upper flight, the steps lie outward of the first
            // so both landings have headroom and a common balustrade.
            int far=s*17;
            p.box(Math.min(s*5,s*21),12,31,Math.max(s*5,s*21),13,36,INLAY);
            p.across(Math.min(s*5,s*21),14,36,Math.max(s*5,s*21),dawn?SCALE:COBALT);
            for(int i=1;i<=13;i++){
                int z=31-i;
                for(int u=-3;u<=3;u++){
                    int x=far+u;
                    p.post(x,0,z,12+i,WHITE);
                    p.stair(x,13+i,z,QUARTZ_STAIRS,SOUTH);
                    p.post(x,14+i,z,31,AIR);
                }
                p.post(13*s,0,z,14+i,POLISHED_DIORITE);
                p.post(21*s,0,z,14+i,dawn?SCALE:COBALT);
                if(i%4==0){
                    p.put(13*s,15+i,z,stone.lamp());
                    p.put(21*s,15+i,z,stone.lamp());
                }
            }
            p.box(Math.min(s*6,s*12),1,11,Math.max(s*6,s*12),6,17,AIR);
            for(int i=1;i<=13;i++)
                p.box(Math.min(s*6,s*12),i+1,17+i,Math.max(s*6,s*12),i+5,17+i,AIR);
            p.box(Math.min(s*6,s*20),14,31,Math.max(s*6,s*20),18,35,AIR);
            p.box(Math.min(s*14,s*20),26,13,Math.max(s*14,s*20),26,17,INLAY);
            p.box(Math.min(s*14,s*20),27,13,Math.max(s*14,s*20),31,17,AIR);
        }
    }


    /** The telescope looks up through a convex star chart. Its glass is
     * backed by lights beneath the library floor, visible at both ends. */
    private void undercroft(){
        Block sky=dawn?SCALE:MIDNIGHT, glow=dawn?GLOW:GLINT, trim=dawn?GOLD:WHITE;
        for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++){
            double r=Math.hypot(x,z);
            if(r>16.4)continue;
            int h=25-(int)Math.round(3*r*r/269);
            double theta=Math.atan2(x,z);
            double spoke=Math.abs(Math.sin(theta*(dawn?9:6)));
            boolean ring=Math.abs(r-5)<.45||Math.abs(r-10)<.55||Math.abs(r-15)<.6;
            boolean rib=spoke<.16;
            Block face=r<2.7?glow:ring&&rib?glow:rib?trim:ring?GOLD:sky;
            if(!ring && !rib && r>4 && grain(x,12,z)<5)face=glow;
            p.post(x,h,3+z,25,face);
            if(ring && rib || r<2.4)p.put(x,h-1,3+z,dawn?SUN:SKY);
            else if(ring)p.put(x,h-1,3+z,trim);
        }
        for(int x:new int[]{-9,9})for(int z:new int[]{-6,12}){
            p.post(x,19,z,24,IRON_CHAIN);
            globe(p,x,18,z,1,glow,glow,glow);
            p.put(x,16,z,trim);
            for(int s:SIDES){
                p.post(x+s,17,z,19,dawn?SUN:SKY);
                p.post(x,17,z+s,19,dawn?SUN:SKY);
            }
        }
    }

    private void stairLights(int side){
        Block cap=dawn?GOLD:COBALT, moulding=dawn?SCALE:POLISHED_DIORITE;
        for(int i=1;i<=13;i++){
            int z=17+i;
            p.post(5*side,0,z,i,moulding);
            p.put(5*side,i+1,z,cap);
            p.put(13*side,i+1,z,cap);
            if(i%4==1) {
                p.post(5*side,i+2,z,i+3,moulding);
                p.put(5*side,i+4,z,stone.lamp());
                p.put(5*side,i+5,z,cap);
                p.put(13*side,i+2,z,stone.lamp());
                p.put(13*side,i+3,z,moulding);
            }
        }
        for(int x=5;x<=21;x++){
            p.put(x*side,14,36,cap);
            if(x%4==1){
                p.post(x*side,15,36,17,moulding);
                p.put(x*side,18,36,stone.lamp());
                p.put(x*side,19,36,cap);
            }
        }
    }

    private void readingRoom(){
        Block wall=dawn?SCALE:COBALT, light=dawn?GLOW:GLINT;
        // The library is usable at walking height. The long slit is the
        // observational axis to the sky, directly over the master.
        p.box(-8,28,-9,8,31,15,AIR);
        p.box(-3,32,-4,3,36,7,AIR);
        course(p,0,26,3,17,0,INLAY,wall);
        course(p,0,27,3,16,0,WHITE,wall);
        for(int s:SIDES){
            for(int u=0;u<7;u++){
                int x=s*(8+u);
                p.along(x,26,10,16,WHITE);
                p.along(x,27,10,16,u%3==0?wall:INLAY);
                p.box(x,28,8,x,32,16,AIR);
            }
            p.box(7*s,28,3,7*s,30,9,BOOKSHELF);
            p.along(s*7,31,3,9,wall);
            p.post(7*s,28,2,32,wall);
            p.post(7*s,28,10,32,wall);
            p.put(7*s,31,2,light);
            p.put(7*s,31,10,light);
            p.box(Math.min(s*3,s*5),28,4,Math.max(s*3,s*5),28,7,SPRUCE_PLANKS);
            for(int z=4;z<=7;z+=3)p.stair(6*s,28,z,SPRUCE_STAIRS,s>0?EAST:WEST);
        }
        course(p,0,27,-4,6,5,wall,GOLD);
        for(int i=0;i<8;i++){
            double a=i*Math.PI/4;
            int x=(int)Math.round(5*Math.cos(a)),z=-4+(int)Math.round(5*Math.sin(a));
            p.put(x,27,z,light);
            p.rib(x,27,z,0,27,-4,i%2==0?GOLD:wall);
        }
        p.put(0,27,-4,light);
        for(int s:SIDES) {
            p.post(5*s,28,-7,33,wall);
            p.post(5*s,28,12,32,wall);
            p.put(5*s,31,12,light);
            p.put(5*s,30,-7,light);
        }
    }
}
