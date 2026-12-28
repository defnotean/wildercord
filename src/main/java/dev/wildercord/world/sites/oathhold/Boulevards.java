package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.aura.world.AuraWorld;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.world.item.DyeColor;

/** Four decorated stone ribbons. The paving turns at each cross street,
 * the colonnades open to the shops and the back alleys lead to the wards. */
final class Boulevards {
    private Boulevards(){}
    record Livery(Block wall,Block post,Block belt,Block roof,Block seam,Block drape,Block glass,
                  Block stair,Block rail,DyeColor linen){}
    static Livery colors(GateRoad r){
        return switch(r){
            case SOUTH -> new Livery(BOND,QUARTZ_PILLAR,PALE,BLUE,SKY,WOOL.blue(),HONEY,
                QUARTZ_STAIRS,BIRCH_FENCE,DyeColor.BLUE);
            case WEST -> new Livery(STRIPPED_SPRUCE_LOG,DARK_OAK_LOG,NIGHT,DEEPSLATE_TILES,
                POLISHED_BLACKSTONE,WOOL.red(),FIREGLASS,DARK_OAK_STAIRS,DARK_OAK_FENCE,DyeColor.RED);
            case NORTH -> new Livery(CALCITE,SMOOTH_SANDSTONE,PALE,MINT,TEAL,WOOL.green(),
                STAINED_GLASS.lime(),SMOOTH_SANDSTONE_STAIRS,BIRCH_FENCE,DyeColor.GREEN);
            case EAST -> new Livery(DYED_TERRACOTTA.white(),STRIPPED_BIRCH_LOG,MINT,
                COPPER,COPPER_ROSE,WOOL.cyan(),WATERGLASS,QUARTZ_STAIRS,SPRUCE_FENCE,DyeColor.CYAN);
        };
    }

    private static final EnumMap<GateRoad,CivicPlan> AVENUES=make();
    private static EnumMap<GateRoad,CivicPlan> make(){
        var m=new EnumMap<GateRoad,CivicPlan>(GateRoad.class);
        for(var r:GateRoad.values())m.put(r,new CivicPlan(w->{
            var p=w.facade(0,0,0,r.face);
            var f=colors(r);
            strip(p,r,249,r==GateRoad.EAST?499:r==GateRoad.WEST?535:533);
            if(r!=GateRoad.EAST)strip(p,r,r==GateRoad.WEST?689:675,951);
            for(var lot:Frontage.LOTS){
                if(lot.road()!=r)continue;
                var shop=p.facade(26*lot.hand(),0,lot.middle(),lot.hand()<0?EAST:WEST);
                ExchangeRow.draw(shop,lot,f);
            }
            for(int block:new int[]{6,7,8,9,10,15,16,17,18}){
                if(r==GateRoad.EAST && block>9)break;
                var a=p.facade(0,0,48*block+24,SOUTH);
                dress(a,f,block);
            }
            Promenade.square(p.facade(0,0,268,SOUTH),r,f,true);
            SongCrossing.pave(p.facade(0,0,268,SOUTH),f,268);
            FountainGames.draw(p.facade(0,0,268,SOUTH),r);
            if(r==GateRoad.EAST)MirrorPool.draw(w);
            if(r==GateRoad.WEST)SevenLists.draw(w);
            if(r==GateRoad.NORTH)PaperPavilions.draw(w.facade(0,0,-268,SOUTH));
            if(r!=GateRoad.EAST){
                Promenade.square(p.facade(0,0,704,SOUTH),r,f,false);
                Promenade.landing(p.facade(0,0,930,SOUTH),r,f);
                SongCrossing.pave(p.facade(0,0,704,SOUTH),f,704);
                SongCrossing.pave(p.facade(0,0,930,SOUTH),f,930);
                WildBooth.draw(p,r);
            }else Promenade.sea(p.facade(0,0,490,SOUTH));
        },true));
        return m;
    }
    static CivicPlan plan(GateRoad r){return AVENUES.get(r);}

    static void place(OathholdCanvas c){
        if(!c.intersects(-48,-951,48,951) && !c.intersects(-535,-48,499,48)
            && !c.intersects(-951,-48,-688,48))return;
        for(var r:GateRoad.values()){
            plan(r).place(c);
            for(int d:new int[]{396,704,828}){
                if(r==GateRoad.EAST && d>=500)break;
                if(r==GateRoad.SOUTH || r==GateRoad.NORTH)
                    c.spawnMob(r.x(-4,d),1,r.z(-4,d),AuraWorld.OATHBOUND_HALBERDIER,r.yaw(),true);
                else if(d!=704)c.spawnMob(r.x(-4,d),1,r.z(-4,d),AuraWorld.OATHBOUND_BASTION,r.yaw(),true);
            }
            for(var h:Frontage.LOTS){
                if(h.road()!=r)continue;
                CounterSample.set(c,h);
                if(h.court())continue;
                var back=h.hand()>0?r.face.getCounterClockWise():r.face.getClockWise();
                for(int j=1;j<h.floors();j++){
                    int x=h.x(4,-5),z=h.z(4,-5);
                    if(c.intersects(x-1,z-1,x+1,z+1))c.bed(x,j*8+2,z,colors(r).linen(),back);
                }
            }
            c.lecternBook(r.x(17,268),2,r.z(17,268),r.face.getClockWise(),
                r.road,"The street singers",List.of(verse(r),call(r)));
        }
    }

    static String verse(GateRoad r){
        return switch(r){
            case SOUTH -> "Clock on a chain, clock on a string,\n\nWho bought the hour the sun went missing?\n\nA lady with a ribbon and a dress all blue,\nPaid for a day and was given two.";
            case WEST -> "Lion on a buckle, lion at the games,\n\nTell me what the smith did with the seven names.\n\nBeat them in a shield where the fist goes through.\nNobody can see them but they carry you.";
            case NORTH -> "Bell, bell, who pulled the thread?\n\nSix little hours spilled out of bed.\n\nWe mended five with a stitch and a prayer.\n\nLook in the glass for the one still there.";
            case EAST -> "Silver tail darting from a copper cup,\n\nWho had the nerve to wake the abbey up?\n\nThe finch had a lamp and the peach had a leaf.\nWhich was the mirror and which was the thief?";
        };
    }
    static String call(GateRoad r){
        return switch(r){
            case SOUTH -> "The chorus used to be about cake. I know because the baker still holds up two every time we sing it.";
            case WEST -> "We each made up one line about the seven families. The smith heard us at the anvil. Now somebody really has to make that shield.";
            case NORTH -> "We sang under the windows until the girl came down and sang with us. She is very good on the low notes.";
            case EAST -> "There isn't an answer. We used to shout FINCH but the ship's cook can throw an onion the length of this street.";
        };
    }

    private static Block paving(GateRoad r,int u,int v,int d,int fleck){
        int k=Math.abs(u);
        if(k>5 || d<6)return fleck<=1?GRANITE:fleck<=8?POLISHED_GRANITE:BRICKS;
        int n=Math.floorMod(v,48);
        int row=Math.abs(n-24);
        boolean studs=(row==9 || row==17) && k==3;
        if(studs)return BRASS;
        if(k==4)return switch(r){
            case SOUTH->BOND;
            case WEST->SMOOTH_SANDSTONE;
            case NORTH->PALE;
            case EAST->PRISMARINE_BRICKS;
        };
        switch(r){
            case SOUTH->{ // twin wheel ruts and a gilded clock every block
                if(k==2 && row>4)return fleck<9?POLISHED_GRANITE:GRANITE;
                if(row+k==4)return PALE;
                if(row+k==3)return SKY;
                if(row+k<3 && (u==0 && n<=24 || row==0 && u>=0))return GOLD;
                if(row+k<3)return BOND;
                if(k==0 && row%8==0)return BRASS;
                return fleck<5?POLISHED_GRANITE:BRICKS;
            }
            case WEST->{ // coal tracks and diagonal fired-clay ties
                if(row+k==4 || k==0 && row==0)return COPPER;
                if(k==3)return fleck<6?CHISELED_TUFF_BRICKS:LOW;
                if(row+k<4)return k==0 || row==0?BRICKS:LOW;
                if((row-k)%8==0)return POLISHED_GRANITE;
                return fleck<4?POLISHED_TUFF:fleck<11?STONE_BRICKS:TUFF_BRICKS;
            }
            case NORTH->{ // stone and oxidised copper around the bell
                if(k==3)return fleck<8?TEAL:MINT;
                if(row+k==3)return TEAL;
                if(row==0 && k==0 || row==1 && k==1)return GOLD;
                if(k>0 && row%6==0)return CALCITE;
                return fleck<3?DIORITE:fleck<8?POLISHED_ANDESITE:PALE;
            }
            default->{ // curling lines of sea glass and pale foam
                int l=Math.floorMod(n,12);
                int curl=l<6?Math.min(2,l-2):Math.max(-2,8-l);
                if(k==3)return fleck<7?PRISMARINE_BRICKS:TEAL;
                if(u==curl && l%3==0)return MINT;
                if(Math.abs(u-curl)==1 && l%3==1)return WHITE;
                return fleck<6?BOND:fleck<12?SANDSTONE:SMOOTH_SANDSTONE;
            }
        }
    }

    private static void strip(Stonework p,GateRoad r,int first,int last){
        var trim=colors(r);
        for(int v=first;v<=last;v++){
            int d=Math.min(Math.min(v-first,last-v),Math.abs(Math.floorMod(v+24,48)-24));
            for(int u=-46;u<=46;u++){
                int k=Math.abs(u);
                int stones=OathholdOrigin.hash(u,66,v)&31;
                if(k<=5 || d<=3){
                    Block b=paving(r,u,v,d,stones);
                    if(k==5 && d>3 || d==3 && k>5)b=LOW;
                    if(k==4 && d>=3 && d<6 || d==2 && k>=5)b=stones%5==0?BRASS:PALE;
                    if(k==5 && d>3 && v%5==0)b=CHISELED_STONE_BRICKS;
                    if(d==2 && k%6==0)b=BOND;
                    p.put(u,0,v,b);
                }else if(k==6 || k==46 || d==4){
                    p.put(u,0,v,ASHLAR);
                    Direction face=k==6?u<0?WEST:EAST:
                        k==46?u<0?EAST:WEST:v-4<=first?SOUTH:v+4>=last?NORTH:v%48==4?SOUTH:NORTH;
                    p.stair(u,1,v,POLISHED_DIORITE_STAIRS,face);
                }else{
                    Block b=stones<3?SMOOTH_STONE:stones<6?PALE:MID;
                    if(k==7 || k==41 || d==5)b=PALE;
                    if(k==11 || k==43 || d==6)b=k==43?LOW:trim.belt();
                    p.put(u,0,v,ASHLAR);
                    p.put(u,1,v,b);
                }
            }
        }
        for(int v=first;v<=last;v++)
            if(v%48==0 && v+6<=last && v-6>=first)compass(p,v,trim);
    }

    private static void compass(Stonework p,int v,Livery f){
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
            int m=Math.min(Math.abs(x),Math.abs(z)),n=Math.max(Math.abs(x),Math.abs(z));
            if(m+n>7)continue;
            boolean star=m==0 || m==1 && n<=2 || m==2 && n==2;
            Block b=n==5 || n+m==7?PALE:star?x+z>0?GOLD:BRASS:n<3?f.roof():f.belt();
            if(n==0)b=LIT;
            p.put(x,0,v+z,b);
        }
    }

    private static void dress(Stonework p,Livery f,int district){
        for(int k:SIDES){
            var a=p.facade(11*k,1,0,k<0?EAST:WEST);
            a.post(0,1,0,13,f.post());
            a.put(0,1,0,f.belt());
            a.put(0,6,0,GOLD);
            a.across(-2,7,0,2,f.belt());
            a.put(0,14,0,GOLD);
            a.put(0,15,0,LANTERN);
            for(int s:SIDES){
                a.corbel(s,6,0,f.stair(),s<0?EAST:WEST);
                a.lamp(2*s,6,0,1,false);
            }
            a.across(-1,1,-1,1,SPRUCE_PLANKS);
            a.put(0,2,-1,POTTED_RED_TULIP);
        }
        // Every second crossing is open sky. Only hang bunting where
        // there's a real support at each end of the sagging cable.
        if((district&1)!=0)return;
        int y=14;
        for(int x=-10;x<=10;x++){
            int top=11+(int)Math.round(3.0*x*x/110);
            p.post(x,Math.min(y,top),0,Math.max(y,top),SPRUCE_FENCE);
            if(x%4==0){
                p.across(x-1,top-1,0,x+1,x==0?WOOL.white():f.drape());
                p.put(x,top-2,0,x==0?f.drape():GOLD);
            }else if(x%2==0)p.lamp(x,top-1,0,1,false);
            y=top;
        }
    }
}
