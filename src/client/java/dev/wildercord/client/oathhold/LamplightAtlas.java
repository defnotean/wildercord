package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import dev.wildercord.world.sites.oathhold.GlassRoad;
import net.minecraft.util.LightCoordsUtil;

/** Eight lamp sockets above a relief map. The atlas on the table
 * is in the same order, clockwise from the top, as the lamps. */
final class LamplightAtlas {
    private LamplightAtlas(){}
    private static final int VELLUM=0xffd894, LAKE=0x2699b0,SEA=0x056488,OCEAN=0x133562,WOOD=0x482437;
    private static final String[] ISLE={
        "   :4        :5:      ","  :33:.    .::789:.   "," .234566:.:677898:.   ","  123456667778898::   ",
        " .:23454566787997:.   ","    :234566::6776: .  ",".:     234:  :44: .3. "," .21: .:3:    :7:. 2  ",
        "   443:.   ...  1     ","  .677654: .46:  .:4: ","   .:34:   :56: :667: ","     13:    1:    ::  ","    .3                "};

    static void draw(FairPaint d,double t,boolean fine,boolean night,int lights){
        OwlGlazier.bird(d,t,fine,lights);
        d.push(0,11.152,0);
        int steps=fine?76:32;
        turn(d,steps,OCEAN,-.861,8.715,-.24,8.753,.068,8.27);
        rim(d,-.881,8.856,.186,.114,HONEY,steps);
        rim(d,-.119,8.904,.329,.11,BRASS,steps);
        rim(d,.066,8.566,.112,.087,LIGHT,steps);
        int strips=fine?18:8;
        double dr=PI*.5/strips;
        for(int j=0;j<strips;j++){
            double a=dr*j,b=dr*(j+1);
            for(int k=0;k<steps;k++){
                double u=k*PI*2/steps,v=(k+1)*PI*2/steps;
                int i=(k+steps/9)*ISLE[0].length()*3/steps;
                String row=ISLE[11-11*j/strips];
                char ch=row.charAt(i%row.length());
                int ink=ch==' '?j%3==1?SEA:0x106e90:ch=='.' || ch==':'?0x43b4bb:ch>'6'?0xeeb865:0xdeb073;
                d.panel(point(d,a,u,0),point(d,a,v,0),point(d,b,v,0),point(d,b,u,0),
                    tone(ink,(int)(201+43*cos(u+2*b))));
            }
            for(int k=0;k<12;k++){
                double u=k*PI/6;
                var g=point(d,a,u,.028);
                var h=point(d,b,u,.028);
                d.thread(g,h,k%3==0?.158:.098,BRASS);
                d.thread(point(d,a,u,.139),point(d,b,u,.139),.041,LIGHT);
            }
        }
        for(int i=1;i<4;i++){
            double a=PI*i/9;
            rim(d,sin(a)*5.037,8.237*cos(a)+.123,.112,.088,GOLD,steps);
        }
        rim(d,4.765,3.097,.404,.255,HONEY,24);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4);
            if(i%2==0){
                d.push(0,2.119,7.902).tip(-.563);
                sun(d,2.183,8);
                d.pop();
            }else{
                for(int s:SIDE)for(int k=0;k<4;k++)shard(d,BRASS,HONEY,.288*k*s,.338,8.401,
                    2.414*s,1+k*.277,7.557,.543,.263,fine);
            }
            for(int j=-2;j<=2;j++){
                int x=j;
                double z=sqrt(8.833*8.833-j*j);
                if(fine)stone(d,BRASS,x*1.037,-.571,z,.248,.29);
            }
            d.pop();
        }
        d.pop();

        for(int j=0;j<8;j++){
            var path=GlassRoad.ROUTES.get(j);
            double a=j/2*PI*.5;
            int s=j%2*2-1;
            boolean lit=(path.bit&lights)!=0;
            d.push(0,0,0).yaw(a);
            d.push(s*3,0,7);
            for(int y:new int[]{3,4,9,10})rim(d,y+.492,.849,.29,.138,y==4?GOLD:BRASS,8);
            bend(d,INDIGO,.316,0,7,.35,-s*.25,8.738,.608,-s*1.321,9.867,.619,-s*2.91,10.238,.582);
            bend(d,HONEY,.115,0,7,.467,-s*.25,8.711,.817,-s*1.321,9.708,.817,-s*2.91,10.119,.817);
            d.push(s*.285,10.522,1.239);
            stone(d,path.colour,0,.067,.03,1.492,1.599);
            d.pop();
            d.push(.322*s,9.801,1.013).scale(.724,.865,.724);
            standard(d,0x5611ad,t+j*3,false,fine);
            d.pop();
            lamp(d,-s*1.405,7.971,.021,path.colour,lit,t+j*3.7,night,fine);
            d.pop();
            d.pop();
        }
        if(fine)CraftTable.goods(d,false);
        table(d,t,lights,fine,night);
    }

    private static org.joml.Vector3f point(FairPaint d,double a,double b,double offset){
        double r=(8.237+offset)*cos(a);
        return d.pos(r*sin(b),(5.037+offset)*sin(a),r*cos(b));
    }
    private static void lamp(FairPaint d,double x,double y,double z,int c,boolean lit,double t,boolean night,boolean fine){
        d.push(x,y+2.619,z).lean(sin(t*.073)*.056);
        turn(d,6,BRASS,-1.974,.063,0,.063);
        d.push(0,-2.621,0);
        turn(d,8,WOOD,-.986,0,-.803,.685,-.588,.773,.573,.793,.798,.723,1.026,0);
        if(lit)d.lit(LightCoordsUtil.FULL_BRIGHT);
        turn(d,8,lit?brighten(c,127):tone(c,157),-.602,.808,.602,.808);
        for(int k=0;k<8;k++){
            d.push(0,0,0).yaw(k*PI/4);
            d.box(0,0,.824,.097,1.317,.121,BRASS);
            if(fine)d.box(.264,0,.757,.158,lit?.789:.279,.096,lit?LIGHT:c);
            d.pop();
        }
        d.stallLight(night);
        for(int s:SIDE)rim(d,.661*s,.852,.195,.074,lit?HONEY:BRASS,8);
        tassel(d,c,0,-.882,0,.834,sin(t*.111)*.076);
        d.pop();
        d.pop();
    }

    private static void table(FairPaint d,double t,int lights,boolean fine,boolean night){
        d.push(0,5.23,1.11).tip(-.287);
        d.box(0,0,-.12,4.262,2.874,.261,WOOD);
        d.box(0,0,.026,4.091,2.743,.127,BRASS);
        d.box(0,0,.094,3.858,2.562,.077,0xe5b974);
        d.box(0,0,.127,3.733,2.416,.045,VELLUM);
        if(fine){
            for(int i=-11;i<=11;i++)d.box(i*.154,0,.15,.007,2.388,.004,0xe2aa63);
            for(int i=-7;i<=7;i++)d.box(0,i*.16,.15,3.653,.007,.004,0xe8aa6a);
            for(int side:SIDE){
                d.box(side*1.93,0,.061,.101,2.949,.122,WOOD);
                for(int k=-6;k<=6;k++)d.box(side*1.811,k*.166,.168,k%3==0?.084:.039,.012,.022,WOOD);
                for(int j:SIDE)stone(d,BRASS,1.694*side,1.06*j,.126,.171,.174);
            }
        }
        for(int s:SIDE){
            d.box(s*2.104,0,0,.163,3.117,.279,HONEY);
            for(int j:SIDE)stone(d,SKY,s*2.091,1.416*j,.093,.429,.43);
        }
        for(int j=0;j<ISLE.length;j++){
            int first=-1;
            var row=ISLE[j];
            for(int i=0;i<=row.length();i++){
                if(i==row.length() || row.charAt(i)==' '){
                    if(first>=0){
                        d.box((i+first-21)*.0784,(6-j)*.173,.155,.157*(i-first),.175,.02,0x318674);
                        if(fine)for(int col=first;col<i;col++){
                            int c=row.charAt(col);
                            d.box((col-10)*.156,(6-j)*.173,.163,.156,.165,.016,c=='.'?0x45ab96:c<'4'?0x3a9483:c<'8'?0x74b394:0x277276);
                            if(c=='7' || c=='8')shard(d,WOOD,RIM,(col-10)*.156,(6-j)*.173-.06,.179,
                                (col-10)*.156,(6-j)*.173+.06,.179,.138,.029,false);
                        }
                        first=-1;
                    }
                }else if(first<0)first=i;
            }
        }
        for(var path:GlassRoad.ROUTES){
            double a=path.slot*PI/4,x=1.46*sin(a),y=.924*cos(a);
            boolean lit=(lights&path.bit)!=0;
            rod(d,WOOD,.027,0,0,.198,x,y,.198);
            if(lit)d.lit(LightCoordsUtil.FULL_BRIGHT);
            stone(d,lit?path.colour:tone(path.colour,111),x,y,.178,lit?.379:.279,lit?.379:.279);
            if(lit)shard(d,path.colour,LIGHT,x,y+.117,.26,x,y+.231+.066*sin(t*.114+a),.38,.17,.186,true);
            d.stallLight(night);
        }
        d.push(0,0,.208).lean(t*.012);
        sun(d,.392,8);
        d.pop();
        d.push(0,1.457,0);
        sun(d,.642,8);
        d.pop();
        d.pop();
    }
}
