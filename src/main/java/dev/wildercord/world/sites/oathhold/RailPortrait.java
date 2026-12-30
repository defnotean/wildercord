package dev.wildercord.world.sites.oathhold;

import java.util.Arrays;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/**
 * Matthias's pencil rubbing on the vanilla 128 by 128 canvas. A new
 * map number is allocated only after Corin has an empty slot to give
 * it to. Lock the drawing before it goes into a player's hands.
 */
final class RailPortrait {
    private static byte ink(int rgb){
        int best=0;
        long score=Long.MAX_VALUE;
        for(int i=4;i<256;i++){
            int col=MapColor.getColorFromPackedId(i);
            if((col>>>24)==0)continue;
            int r=(rgb>>16)-(col>>16&255),g=(rgb>>8&255)-(col>>8&255),b=(rgb&255)-(col&255);
            long d=r*r*3+g*g*5+b*b*2;
            if(d<score){score=d;best=i;}
        }
        return (byte)best;
    }
    private static final byte P=ink(0xfadca4),LIGHT=ink(0xffebc4),GRAIN=ink(0xd4b27d),
        DARK=ink(0x392021),WALNUT=ink(0x6a321b),WARM=ink(0x94501f),HONEY=ink(0xc77129),
        EDGE=ink(0xf9a94c),SUN=ink(0xffce5b),STEEL=ink(0x626265),SILVER=ink(0xa7a292),
        WATER=ink(0x63788a),SHADOW=ink(0x9a8060);
    private final byte[] page=new byte[128*128];

    private RailPortrait(boolean box){
        Arrays.fill(page,P);
        for(int y=0;y<128;y++)for(int x=0;x<128;x++){
            int n=mix(x,y);
            int d=Math.min(Math.min(127-x,x),Math.min(127-y,y));
            if((n&511)<(d<6?110:21))at(x,y,GRAIN);
            else if((n&255)<28)at(x,y,LIGHT);
        }
        for(int edge:new int[]{2,4,123,125}){
            line(edge,8,edge,119,WARM);
            line(8,edge,119,edge,WARM);
        }
        for(int x:new int[]{4,123})for(int y:new int[]{4,123}){
            for(int k=-3;k<=3;k++){
                int a=3-Math.abs(k);
                line(x-a,y+k,x+a,y+k,HONEY);
                at(x-a,y+k,DARK);at(x+a,y+k,DARK);
            }
            at(x-1,y-1,EDGE);
        }
        post();
        beam();
        boat();
        if(box)chest();else pencil();
    }
    private static int mix(int x,int y){
        int a=(x*112589+y*177187)^0x584c;
        a=(a^(a>>>7))*113593;
        return a^(a>>>13);
    }
    private void at(int x,int y,byte shade){page[y*128+x]=shade;}
    private void line(int x,int y,int endX,int endY,byte col){
        int n=Math.max(1,Math.max(Math.abs(endX-x),Math.abs(endY-y)));
        for(int i=0;i<=n;i++)at(x+Math.round((float)(endX-x)*i/n),y+Math.round((float)(endY-y)*i/n),col);
    }
    private void path(byte c,int... p){
        for(int i=2;i<p.length;i+=2)line(p[i-2],p[i-1],p[i],p[i+1],c);
    }
    private void disc(int x,int y,int r,byte shade){
        for(int j=-r;j<=r;j++)for(int i=-r;i<=r;i++)
            if(i*i+j*j<=r*r+r/2)at(x+i,y+j,shade);
    }
    private void post(){
        for(int x=32;x<=48;x++){
            int top=x<37?17-(x-32)*2:7+(x>=47?x-46:0);
            int bottom=80+(mix(x,11)&7);
            byte col=x<=33 || x>=46?WALNUT:(mix(x,7)&3)==1?EDGE:HONEY;
            line(x,top,x,bottom,col);
            at(x,top,DARK);
            if(x%3==0)line(x,top+2,x,top+9,WARM);
            for(int j=0;j<5;j++)at(x,bottom-(mix(x,j)&7),P);
        }
        path(DARK,31,78,32,16,35,10,39,7,46,6,49,10,49,76);
        path(WARM,36,24,35,45,37,61,35,80);
        path(EDGE,36,17,37,11,44,8);
        line(44,19,45,40,WARM);
        disc(41,16,3,DARK);disc(41,16,2,STEEL);
        line(39,15,41,14,SILVER);at(41,16,LIGHT);at(42,17,DARK);
        for(int y:new int[]{24,30,36}){
            line(38,y+2,44,y+1,LIGHT);
            line(37,y+1,44,y,DARK);line(38,y,45,y-1,WALNUT);
        }
    }
    private void beam(){
        for(int x=5;x<=122;x++){
            int top=44+(x<8||x>119?1:0),y=x<36?59:58;
            line(x,top,x,y,HONEY);
            line(x,top,x,top+1,EDGE);at(x,top-1,WALNUT);
            line(x,y-1,x,y,WARM);at(x,y+1,DARK);
            for(int k=0;k<3;k++)at(x,47+Math.floorMod(mix(x,k),10),(x+k)%3==0?WARM:EDGE);
        }
        path(DARK,5,45,5,59,11,60,33,60,51,59,119,59,122,57,122,45,120,43,84,43);
        path(WARM,6,49,22,48,28,49,52,47,76,46,96,47,115,46);
        path(WALNUT,5,55,27,53,32,53,46,52,59,52,77,48,86,48,91,50,121,48);
        path(EDGE,8,58,42,55,59,55,71,52,75,53,82,55,99,53,116,52);
        path(WALNUT,16,59,30,57,86,56,103,54,115,55,122,53);
        path(WARM,75,51,81,49,85,50,83,52,79,53,75,51);
        line(79,51,82,50,DARK);
        path(DARK,110,46,113,41,113,37,115,37,115,41,112,46,108,46);
        path(SILVER,111,45,114,41,114,39);
        line(111,37,117,38,DARK);line(112,36,116,37,STEEL);
    }
    private void boat(){
        for(int n=0;n<5;n++){
            line(9+n,110+n,56-n,110+n,n<2?SHADOW:GRAIN);
            for(int x=10;x<56;x++)if((mix(x,n)&3)==0)at(x,n+110,P);
        }
        for(int x:new int[]{10,59}){
            path(WATER,x-4,111,x,110,x+4,111,x,112,x-3,112);
            line(x,111,x==10?12:57,104,WALNUT);
        }
        line(26,84,26,106,DARK);line(27,84,27,106,HONEY);
        path(WALNUT,11,105,26,87,40,95,50,98,58,104);
        for(int d:new int[]{29,38,49,53})line(d,100,d,106,DARK);
        for(int x=28;x<=53;x++)line(x,97,x+1,102,((x-28)/3)%2==0?SUN:HONEY);
        path(WALNUT,27,101,29,96,51,96,54,101,54,103,29,103,29,97);
        for(int i=0;i<6;i++)line(11+i,104+i,58-i,104+i,i==0?DARK:i==2?EDGE:WALNUT);
        path(DARK,10,103,16,110,53,110,59,103);
        line(18,107,42,107,HONEY);line(16,103,22,103,EDGE);
    }
    private void pencil(){
        // Corin specifically asked for the box to stay out of this copy.
        for(int k=0;k<5;k++)line(78,101+k,112,77+k,k==0||k==4?WALNUT:k==1?SUN:HONEY);
        path(WALNUT,78,101,72,107,78,105);
        line(73,106,75,105,DARK);
        line(111,77,114,81,DARK);line(109,79,112,82,STEEL);
        path(SHADOW,71,107,67,110,65,110);
    }
    private void chest(){
        for(int y=0;y<9;y++)line(92,105+y/2,119,94+y/2,y%2==0?SHADOW:GRAIN);
        for(int x=68;x<=116;x++){
            int y=x<=95?81+(x-68)/8:84-(x-95)*2/5;
            int top=x<=92?81-(x-68)*3/8:72+(x-92)/6;
            line(x,top,x,y,(mix(x,65)&3)==0?HONEY:EDGE);
            line(x,y+1,x,y+21,x<=95?HONEY:WARM);
            at(x,top,WALNUT);at(x,y,DARK);at(x,y+3,WALNUT);at(x,y+22,DARK);
        }
        path(DARK,67,80,92,71,117,75,117,98,96,107,68,103,67,80,96,84,117,75);
        path(DARK,68,84,96,88,116,80);
        path(EDGE,69,85,95,89,115,81);
        for(int i=0;i<3;i++){
            line(68,89+i*5,94,93+i*5,WARM);
            line(69,90+i*5,93,94+i*5,EDGE);
            line(75+i*6,81+i,96+i*6,73+i,WARM);
        }
        line(95,84,95,106,DARK);
        for(int n=0;n<3;n++)line(99,102-n,114,84-n,n==1?EDGE:WALNUT);
        for(int y:new int[]{89,97}){
            line(96,y,96,y+5,DARK);line(97,y,97,y+4,SUN);line(98,y,98,y+5,DARK);
            line(96,y+3,98,y+3,WALNUT);
        }
        for(int y:new int[]{87,94,100}){at(70,y,DARK);at(92,y+2,WALNUT);}
        line(79,84,83,85,WALNUT);
        for(int y=85;y<=90;y++)line(80,y,82,y,SUN);
        path(DARK,79,84,79,90,81,91,83,90,83,85,79,84);
        at(81,88,DARK);at(80,85,LIGHT);
    }
    static byte[] draw(boolean box){return new RailPortrait(box).page;}
    static int empty(int slots,java.util.function.IntPredicate open){
        for(int i=0;i<Math.min(36,slots);i++)if(open.test(i))return i;
        return -1;
    }
    static boolean give(ServerLevel level,int x,int z,boolean box,Container inventory){
        int slot=empty(inventory.getContainerSize(),i->inventory.getItem(i).isEmpty());
        if(slot<0)return false;
        var sheet=MapItemSavedData.createFresh(x,z,(byte)0,false,false,level.dimension());
        var paint=draw(box);
        System.arraycopy(paint,0,sheet.colors,0,paint.length);
        var id=level.getFreeMapId();
        var item=new ItemStack(Items.FILLED_MAP);
        item.set(DataComponents.MAP_ID,id);
        item.set(DataComponents.CUSTOM_NAME,Component.literal(box?"Corin's Tallest Day":"The Rail of the Stone Loach"));
        level.setMapData(id,sheet.locked());
        inventory.setItem(slot,item);inventory.setChanged();
        return true;
    }
}
