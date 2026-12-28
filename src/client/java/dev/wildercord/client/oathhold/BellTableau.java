package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.BellClockwork.*;


import dev.wildercord.world.sites.oathhold.BellMould;
import dev.wildercord.world.sites.oathhold.FifthBell;

/** Four clockwork rescues. The backcloth, the roofs, the boat, the
 * foreground waves and the proscenium ride on separate depth planes. */
final class BellTableau {
    private BellTableau(){}
    private static final int SEA=0x08627e,INK=0x122855,RED=0xa12c38;
    private static double arch(double x){
        double a=abs(x);
        return 2.321-.038*a*a-.24*pow(a/3.467,12);
    }
    private static void front(FairPaint d,int ink,double x,double y,double x1,double y1,double z,double h){
        d.panel(d.pos(x,y-h,z),d.pos(x1,y1-h,z),d.pos(x1,y1,z),d.pos(x,y,z),ink);
    }
    private static void frame(FairPaint d,int lod,int n){
        int count=lod==2?28:14;
        for(int i=0;i<count;i++){
            double x=(i*2.-count)*3.467/count,u=(2*i+2.-count)*3.467/count;
            double y=arch(x),v=arch(u);
            int copper=i%2==0?COPPER:GOLD;
            front(d,copper,x,y,u,v,.861,.074);
            front(d,LIGHT,x,y+.012,u,v+.012,.865,.023);
            front(d,RIM,x,y-.071,u,v-.071,.857,.048);
            d.panel(d.pos(x,y,-.053),d.pos(x,.1,-.053),d.pos(u,.1,-.053),d.pos(u,v,-.053),
                i%3==0?0x14507b:0x144471);
            d.panel(d.pos(x,y-.12,-.067),d.pos(x,y-.12,.853),d.pos(u,v-.12,.853),d.pos(u,v-.12,-.067),DARK);
            d.panel(d.pos(x,y,.854),d.pos(x,y,-.056),d.pos(u,v,-.056),d.pos(u,v,.854),OXIDE);
        }
        d.box(0,.138,.352,7.161,.247,1.021,OXIDE);
        d.box(0,.026,.857,7.173,.049,.109,BRASS);
        d.box(0,.232,.861,7.137,.071,.086,GOLD);
        if(lod>0)for(int i=-7;i<=7;i++){
            double x=i*.494;
            d.box(x,.128,.866,.036,.194,.046,BRASS);
            for(int side:SIDE){
                if(side<0 && i==-7 || side>0 && i==7)continue;
                front(d,GOLD,x,.112,x+.09*side,.199,.912,.027);
                front(d,HONEY,x,arch(x)-.21,x+.143*side,arch(x+.143*side)-.1,.898,.037);
                if(lod==2)front(d,GOLD,x+.137*side,arch(x+.137*side)-.103,x+.251*side,
                    arch(x+.251*side)-.069,.891,.033);
            }
            d.box(x,arch(x)-.19,.879,.071,.082,.077,HONEY);
        }
        for(int s:SIDE){
            d.box(s*3.478,.883,.372,.163,1.591,1.073,RIM);
            d.box(s*3.462,.869,.89,.088,1.455,.116,GOLD);
            for(int j=0;j<3;j++)
                d.box(s*3.464,.319+j*.543,.876,.195,.07,.182,j==0?HONEY:COPPER);
            if(lod>0)for(int j=0;j<2;j++){
                double x=(3.21-j*.485)*s;
                d.push(x,arch(x)-.073,.623).scale(.254);
                SoundBow.light(d,BellMould.LILY.house,0,0);
                d.pop();
            }
        }
        for(int i=0;i<4;i++){
            double theta=i*PI*.5;
            d.push(.112*sin(theta),2.176+.112*cos(theta),.921);
            BellClockwork.hoop(d,GOLD,.018,.087,.026,8);
            BellClockwork.plate(d,BellMould.ALL.get(i).active(n)?CANDLE:INK,0,.077,.019,8);
            d.pop();
        }
        if(FifthBell.open(n))glint(d,0,2.179,.96,.132,SNOWCAP);
    }

    private static void house(FairPaint d,int roof,int wall,double x,double y,double z,double w,double h,int lod){
        d.push(x,y,z).scale(w,h,w);
        d.box(0,-.534,-.126,.963,1.065,.331,wall);
        d.box(0,-.19,.042,1,.067,.068,OXIDE);
        for(int s:SIDE){
            d.box(s*.417,-.493,.047,.067,.91,.082,RUSSET);
            d.box(s*.211,-.417,.065,.191,.314,.071,DARK);
            d.box(s*.211,-.417,.106,.131,.226,.031,CANDLE);
            if(lod>0){
                d.box(s*.211,-.417,.134,.137,.021,.02,COPPER);
                d.box(s*.211,-.417,.134,.018,.246,.02,COPPER);
            }
        }
        for(int k=0;k<4;k++){
            int ink=k<1?tone(roof,164):k%2==0?roof:brighten(roof,26);
            d.box(0,.069*k,.042,1.146-k*.107,.091,.462-k*.052,ink);
        }
        if(lod>0){
            d.box(.224,.284,-.007,.105,.334,.141,OXIDE);
            d.box(.224,.444,-.007,.133,.083,.155,COPPER);
            for(int k=-2;k<=2;k++)d.box(k*.198,.082,.264,.024,.073,.019,tone(roof,139));
        }
        d.pop();
    }
    private static void tower(FairPaint d,int n,int lod,double age,double t){
        double open=FifthBell.open(n)?span(t%188,10,33,135,161):0;
        d.push(-.674,0,.068);
        d.box(0,.83,-.073,.402,1.185,.156,SILK);
        d.box(0,.743,.011,.268,.536,.066,NIGHT);
        d.push(-.133,.763,.057).yaw(-1.312*open);
        d.box(.132,0,0,.265,.534,.043,FIG);
        d.box(.219,0,.037,.064,.052,.048,GOLD);
        d.pop();
        for(int side:SIDE)d.box(.173*side,1.527,0,.057,.352,.062,OXIDE);
        for(int k=0;k<5;k++)d.box(0,1.71+k*.056,-.018,.495-.097*k,.079,.208-.025*k,k%2==0?INDIGO:FIG);
        d.box(0,2.018,-.011,.023,.19,.024,GOLD);
        d.box(.075,2.084,-.016,.142,.072,.028,VERMILION);
        d.push(0,1.667,.042).lean((age>0?.327:.068)*sin(t*.36));
        turn(d,8,GOLD,-.17,.091,-.118,.062,-.046,.044,-.028,.001);
        d.box(0,-.182,0,.047,.067,.049,BRASS);
        d.pop();
        d.box(0,1.379,.022,.5,.065,.164,COPPER);
        d.box(0,1.086,.038,.143,.235,.028,OXIDE);
        d.box(0,1.086,.058,.082,.201,.035,HONEY);
        if(open>.41 && lod>0)
            ClockFigures.person(d,-.003,.523,.124,.359,CLARET,COPPER,SILK,1,open,0);
        d.pop();
    }
    private static void back(FairPaint d,int n,int lod,double t,double age){
        if(lod>0)for(int i=0;i<20;i++){
            double x=i*.326-3.084;
            double h=.912+.258*sin(i*.788)+.114*cos(i*1.223);
            d.box(x,h*.5,-.038,.34,h,.079,i%3==0?LAPIS:0x193559);
            d.box(x,h,-.037,.211,.148,.067,INK);
            d.box(x+.061,h-.164,.005,.068,.081,.011,HONEY);
            if(lod==2 && i%3==1){
                double y=arch(x)-.419;
                for(int j=-1;j<=1;j++)d.box(x+.111*j,y+.077*cos(j*1.324),-.019,.184,.067,.035,0x7598a8);
            }
        }
        for(int i=0;i<5;i++){
            double x=-2.748+.473*i;
            if(i!=4)house(d,i%2==0?RED:INDIGO,i==1?SILK:0xd5853a,x,.895+.091*sin(1.461*i),.084,.423,.524,0);
        }
        tower(d,n,lod,age,t);
        house(d,RED,SILK,-2.623,.913,.187,.834,.559,lod);
        house(d,LAPIS,0xc78859,2.888,.874,.087,.634,.582,0);
        house(d,RED,0xffcd81,1.983,1.02,.156,1.211,.732,lod);
        house(d,INDIGO,0xd5ac96,1.253,.809,.099,.503,.447,0);
    }

    private static void waves(FairPaint d,double t,int row,int lod){
        double z=row==0?.258:.749;
        double floor=row==0?.223:.247;
        double h=row==0?.57:.423;
        double x0=-3.448,y0=h;
        int count=lod==2?104:lod==1?52:24;
        for(int i=1;i<=count;i++){
            double x=6.896*i/count-3.448;
            double phase=x*(4.731+row*.83)+t*.061*(1-2*row);
            double y=h+.093*sin(phase)+.033*sin(phase*2+.53)+.043*cos(7.79*x+t*.063);
            int blue=row==0?0x0f5a76:SEA;
            d.panel(d.pos(x0,floor,z),d.pos(x,floor,z),d.pos(x,y,z),d.pos(x0,y0,z),
                tone(blue,216+(int)(39*cos(phase))));
            front(d,row==0?0x1a9399:0x1097a2,x0,y0,x,y,z+.012,.081);
            front(d,row==0?0x7bd6cd:0xd0f3dc,x0,y0+.012,x,y+.012,z+.021,.027);
            if(lod>0 && sin(phase)>.66)front(d,SNOWCAP,x0,y0+.038,x,y+.038,z+.026,.043);
            x0=x;y0=y;
        }
    }
    static void play(FairPaint d,int lod,double t,int n,BellMould b,double age){
        d.push(0,-3.467,0);
        back(d,n,lod,t,age);
        waves(d,t,0,lod);
        ClockFigures.crossing(d,lod,t,b,n,age);
        waves(d,t,1,lod);
        frame(d,lod,n);
        d.pop();
    }
}
