package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Oathhold's processional axis. A high clerestory over the council nave,
 * a two-storey walk at the sides, and an open-backed sword in the glass. */
public final class OathholdGreatHall {
    private OathholdGreatHall(){}
    private static final int AY=OathholdOrigin.ACROPOLIS_Y;

    private static class Hall {
        static final CivicPlan PLAN=new CivicPlan(OathholdGreatHall::draw);
    }

    static CivicPlan plan(){return Hall.PLAN;}

    public static void build(OathholdCanvas c){
        if(!c.intersects(-47,-211,47,-49))return;
        plan().place(c,0,AY,0);
        int daisY=AY+8;
        c.chest(-8, daisY + 1, -191, Direction.EAST, OathholdSites.LOOT_TREASURY, 111L);
        c.chest(8, daisY + 1, -191, Direction.WEST, OathholdSites.LOOT_TREASURY, 113L);
        c.lecternBook(0, AY + 1, -110, Direction.SOUTH,
            "Sovereign Charter of Oathhold", "First Banner-Marshal",
            List.of(
                "Here stands Oathhold, Bulwark of the Realms, raised across two thousand paces of stone and oath.",
                "May every traveler pass the South Gate under the Sovereign Sunburst and find honor in the Hall."
            ));

        // Keep the honour guard's aisle and the marshal's station on the dais.
        c.spawnMob(-5, AY + 1, -118, AuraWorld.OATHBOUND_BASTION, -90.0F, true);
        c.spawnMob(5, AY + 1, -118, AuraWorld.OATHBOUND_BASTION, 90.0F, true);
        c.spawnMob(-5, AY + 1, -132, AuraWorld.OATHBOUND_HALBERDIER, -90.0F, true);
        c.spawnMob(5, AY + 1, -132, AuraWorld.OATHBOUND_HALBERDIER, 90.0F, true);
        c.spawnMob(-5, AY + 1, -146, AuraWorld.OATHBOUND_BLADE_CHAMPION, -90.0F, true);
        c.spawnMob(5, AY + 1, -146, AuraWorld.OATHBOUND_BLADE_CHAMPION, 90.0F, true);
        c.spawnMob(-5, AY + 1, -160, AuraWorld.OATHBOUND_BASTION, -90.0F, true);
        c.spawnMob(5, AY + 1, -160, AuraWorld.OATHBOUND_BASTION, 90.0F, true);
        c.spawnMob(0, daisY + 1, -183, AuraWorld.OATHBOUND_BANNER_MARSHAL, 0.0F, true);
    }

    private static void draw(Stonework p){
        paving(p);
        hall(p);
        RoyalFront.raise(p);
        galleries(p);
        highTable(p);
        AudienceHall.court(p);
        SwallowWall.build(p);
    }

    private static void paving(Stonework p){
        for(int z=-204;z<=-90;z++)for(int x=-29;x<=29;x++){
            int u=Math.abs(x);
            int cross=Math.abs(Math.floorMod(z+4,12)-6);
            // Inlaid central carpet in stone. Keep the route walkable and
            // use light sources flush with the paving beside the guard.
            int d=Math.abs(Math.floorMod(z+10,16)-8);
            Block b;
            if(u<=3)b=u==3?BLUE:SKY;
            else if(u==4)b=BRASS;
            else if(u==6 || u==13 || u==19 || u==25)b=MID;
            else if(u>=16)b=(cross==0 || cross==6)?LOW:PALE;
            else b=cross==0 || cross==6?BOND:CALCITE;
            if(u==4 && d%4==0)b=GOLD;
            if((u==6 || u==18 || u==24 || u==11) && d%4==0)b=LIT;
            if(u+d==3 && z>=-167)b=PALE;
            if(u+d<=1 && z>=-167)b=GOLD;
            if(u==0 && d==0)b=LIT;
            p.put(x,0,z,b);
        }
    }

    private static void hall(Stonework p){
        // The rear and front gables step down to each standing aisle.
        for(int x=-28;x<=28;x++){
            int w=Math.abs(x);
            int high=w<=17?63-w:46-(w-17)*2;
            for(int z:new int[]{-204,-93}){
                p.box(x,1,z,x,high,z+1,w<=15?PALE:ASHLAR);
            }
        }
        for(int s:SIDES){
            var side=p.facade(s*28,0,-148,s==1?EAST:WEST);
            side.box(-55,1,-1,55,26,0,ASHLAR);
            for(int y:new int[]{2,13,14,24,25}){
                side.box(-54,y,-1,54,y,1,y%2==0?PALE:MID);
            }
            side.box(-53,23,-12,53,46,-11,BOND);
            side.box(-53,23,-13,53,24,-13,LOW);
            for(int i=-42;i<=42;i+=12){
                // Two rows of visible glass and an upper wall that admits sky.
                for(int u=-3;u<=3;u++)side.post(i+u,3,-1,7+profile(u,4,4),AIR);
                lancet(side,i,3,0,4,5,4,HONEY,FIREGLASS);
                for(int u=-3;u<=3;u++)side.post(i+u,16,-1,20+profile(u,4,4),AIR);
                lancet(side,i,16,0,4,5,4,WATERGLASS,PEARL);
                for(int u=-3;u<=3;u++)side.post(i+u,29,-11,38+profile(u,4,4),AIR);
                lancet(side,i,29,-12,4,10,4,PEARL,HONEY);
                mould(side,i,29,-13,5,10,5,PALE);
            }
            for(int i=-48;i<=48;i+=12){
                side.box(i-1,0,1,i+1,19,4,MID);
                side.box(i-1,1,4,i+1,20,4,PALE);
                side.post(i,2,5,17,QUARTZ_PILLAR);
                side.put(i,18,5,GOLD);
                side.post(i,17,3,28,PALE);
                for(int k=0;k<3;k++)side.rib(i,24+k,2,i,38+k,-11,k==0?MID:PALE);
                needle(side,i,26,3,2,8,BLUE,SKY);
                if(i%24==0)banner(side,i,17,6,2,12,BLUE);
                else side.lamp(i,15,6,4,false);
            }
            for(int u=16;u<=30;u++){
                int height=37-(u-16);
                int x=u*s;
                p.box(x,height-1,-204,x,height,-92,u==30?MID:INDIGO);
                p.box(x,height,-204,x,height+1,-92,u==30?PALE:BLUE);
                for(int z=-196;z<=-100;z+=12)p.put(x,height+2,z,MID);
            }
        }
        pitch(p,0,45,-90,-205,18,19,BLUE,SKY);
        // Below the slate ridge the intersecting ribs pick out each bay.
        for(int z=-196;z<=-100;z+=12){
            for(int s:SIDES){
                shaft(p,s*15,1,z,13,true);
                shaft(p,s*15,15,z,12,false);
                p.post(s*16,22,z,43,WHITE);
                p.post(s*16,40,z,44,PEARL);
            }
            mould(p,0,26,z,15,3,17,MID);
            mould(p,0,27,z,14,3,17,PALE);
            for(int x=-13;x<=13;x++){
                int y=31+profile(x,14,17);
                p.post(x,y,z,59-Math.abs(x),INDIGO);
                p.put(x,y-1,z,BOND);
            }
            p.put(0,46,z,GOLD);
            if(z==-196)continue;
            for(int s:SIDES){
                for(int dx=0;dx<=14;dx++){
                    int y=31+profile(dx,14,17);
                    int shift=Math.round(6*dx/14F);
                    for(int sign:SIDES)
                        p.post(dx*s,y,z+6+shift*sign,y+1,dx==0?GOLD:PALE);
                }
            }
            chandelier(p,z+6);
        }
        // Clear both skins of the apse before the wheel is leaded.
        for(int x=-12;x<=12;x++)for(int y=18;y<=42;y++){
            if(Math.hypot(x,y-30)<12.34)p.box(x,y,-204,x,y,-203,AIR);
        }
        wheel(p,0,30,-203,12,16,false);
        for(int i:SIDES){
            p.post(13*i,12,-202,42,BOND);
            p.post(14*i,12,-202,44,GOLD);
            for(int u=-2;u<=2;u++)p.post(i*9+u,10,-204,15+profile(u,3,4),AIR);
            lancet(p,i*9,10,-203,3,6,4,HONEY,PEARL);
        }
        p.post(0,12,-201,42,GOLD);
        p.across(-7,30,-201,7,GOLD);
        for(int s:SIDES){
            p.rib(0,13,-201,s,15,-201,WHITE);
            p.post(s,15,-201,28,BOND);
            p.put(7*s,29,-201,BRASS);
        }
        p.put(0,30,-201,LIT);
        ring(p,0,30,-201,4,GOLD);
        for(int z:new int[]{-197,-179})for(int x:new int[]{-18,18})
            StoneVigil.guardian(p,x,15,z,SOUTH);
    }

    private static void chandelier(Stonework p,int z){
        int low=23;
        p.post(0,low,z,62,IRON_CHAIN);
        p.post(0,low-1,z,low+3,GOLD);
        p.put(0,low-2,z,LIT);
        for(Direction d:FACES){
            var a=p.facade(0,low,z,d);
            a.rib(0,4,0,0,1,4,IRON_BARS);
            a.post(0,0,4,2,GOLD);
            a.across(-2,0,4,2,BRASS);
            a.put(0,-1,4,LIT);
            a.put(0,-2,4,OathholdCanvas.HANGING_LANTERN);
            a.rib(2,0,4,4,0,2,GOLD);
            a.put(3,1,3,END_ROD);
            a.put(3,-1,3,OathholdCanvas.HANGING_LANTERN);
        }
    }

    private static void galleries(Stonework p){
        for(int s:SIDES){
            int lo=s>0?15:-26;
            p.box(lo,14,-202,lo+11,14,-94,PALE);
            // Staff passage and observation gallery on both sides.
            p.along(s*19,14,-202,-94,BLUE);
            p.along(s*20,14,-202,-94,BRASS);
            for(int z=-201;z<=-95;z++){
                if(Math.floorMod(z+4,12)<=1 || Math.floorMod(z+4,12)==11)continue;
                int u=14*s;
                p.put(u,14,z,MID);
                p.put(u,15,z,z%3==0?CHISELED_QUARTZ_BLOCK:DIORITE_WALL);
                slab(p,u,16,z,QUARTZ_SLAB);
                if(z%6==0)p.put(u,14,z,LIT);
            }
            for(int z=-190;z<=-106;z+=12){
                var face=p.facade(s*15,0,z,s<0?EAST:WEST);
                mould(face,0,2,0,6,6,5,PALE);
                mould(face,0,2,1,5,6,5,BOND);
                mould(face,0,16,0,6,5,5,MID);
                mould(face,0,16,1,5,5,5,PALE);
                face.put(0,13,2,GOLD);
                face.lamp(0,12,1,3,false);
                face.lamp(0,25,1,3,false);
                if(z%24==-10)banner(face,6,24,3,2,11,BLUE);
            }
            // Fourteen stair blocks. The foot of each flight is just
            // inside the main entrance, never in the aisle by a Knight.
            for(int w=20;w<=23;w++){
                p.box(w*s,1,-99,w*s,6,-97,AIR);
                p.along(w*s,0,-99,-97,PALE);
            }
            for(int n=0;n<14;n++){
                int z=-100-n;
                for(int w=20;w<=23;w++){
                    int x=w*s;
                    p.post(x,n+1,z,18,AIR);
                    if(n>0)p.post(x,1,z,n,LOW);
                    p.stair(x,n+1,z,QUARTZ_STAIRS,NORTH);
                }
                for(int w:new int[]{19,24}){
                    int x=s*w;
                    p.post(x,1,z,n+1,MID);
                    p.stair(x,n+2,z,POLISHED_DIORITE_STAIRS,NORTH);
                    if(n%5==0)p.put(x,n+1,z,LIT);
                }
            }
            for(int z:new int[]{-118,-142,-166,-190}){
                var hearth=p.facade(25*s,0,z,s>0?WEST:EAST);
                hearth.box(-3,1,-1,3,8,0,ASHLAR);
                hearth.box(-2,9,-1,2,13,0,MID);
                hearth.box(-2,1,0,2,5,1,NIGHT);
                hearth.box(-1,1,1,1,4,1,AIR);
                hearth.across(-1,1,1,1,CAMPFIRE);
                hearth.across(-1,2,0,1,LIT);
                hearth.across(-2,1,2,2,IRON_BARS);
                hearth.box(-3,6,1,3,6,2,PALE);
                for(int j:SIDES){
                    hearth.post(j*3,1,1,5,QUARTZ_PILLAR);
                    hearth.put(j*3,7,1,LANTERN);
                }
                hearth.put(0,6,2,CHISELED_QUARTZ_BLOCK);
                for(int j:SIDES)hearth.box(4*j,1,-1,4*j,6,0,BOOKSHELF);
            }
            for(int z:new int[]{-118,-142,-166}){
                var t=p.facade(9*s,0,z,EAST);
                t.box(-5,1,-1,5,1,1,DARK_OAK_PLANKS);
                for(int j=-4;j<=4;j+=2){
                    t.put(j,2,0,CARPET.blue());
                    for(int side:SIDES){
                        t.stair(j,1,side*2,DARK_OAK_STAIRS,side>0?SOUTH:NORTH);
                        t.put(j,2,side,HEAVY_WEIGHTED_PRESSURE_PLATE);
                        if(j%4!=0)t.put(j,2,side*3,BLUE);
                        t.put(j,1,side*3,DARK_OAK_PLANKS);
                    }
                }
                t.put(0,2,0,FLOWER_POT);
                for(int j:SIDES){
                    t.put(5*j,2,0,GOLD);
                    t.put(5*j,3,0,LANTERN);
                }
            }
        }
    }

    private static void highTable(Stonework p){
        for(int i=0;i<8;i++){
            int z=-168-i;
            for(int x=-7;x<=7;x++){
                p.post(x,1,z,i,PALE);
                int u=Math.abs(x);
                if(u==7){
                    p.put(x,i+1,z,BRASS);
                    if(i==0 || i==7)p.put(x,i+2,z,LANTERN);
                }else p.stair(x,i+1,z,u<3?DEEPSLATE_TILE_STAIRS:QUARTZ_STAIRS,NORTH);
            }
        }
        p.box(-12,1,-202,12,8,-176,LOW);
        p.box(-12,8,-202,12,8,-176,PALE);
        for(int u:new int[]{0,1,2,3}){
            for(int s:SIDES)p.along(s*u,8,-190,-176,u==3?GOLD:SKY);
        }
        for(int s:SIDES){
            p.post(11*s,9,-190,12,QUARTZ_PILLAR);
            p.put(11*s,13,-190,LIT);
            p.put(11*s,14,-190,END_ROD);
            p.post(5*s,9,-194,19,BOND);
            needle(p,5*s,19,-194,2,8,BLUE,GOLD);
            p.post(4*s,9,-193,18,GOLD);
            flambeau(p,s*9,9,-180);
            p.across(s<0?-10:7,8,-191,s<0?-7:10,SKY);
        }
        mould(p,0,9,-194,4,8,6,GOLD);
        p.box(-3,9,-194,3,9,-189,GOLD);
        p.box(-2,10,-193,2,12,-193,GOLD);
        p.box(-1,10,-192,1,16,-192,BLUE);
        for(int s:SIDES){
            p.post(2*s,10,-192,15,BOND);
            p.put(2*s,16,-192,GOLD);
            p.along(2*s,10,-191,-190,BRASS);
            p.put(s,10,-191,GOLD);
        }
        p.put(0,10,-191,WOOL.red());
        p.put(0,15,-191,LIT);
        for(int j=0;j<9;j++)
            ray(p,0,16,-192,j*Math.PI/8,1,3,j%2==0?GOLD:BRASS);
    }
}
