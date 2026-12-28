package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.BellClockwork.*;


import dev.wildercord.world.sites.oathhold.BellMould;
import static dev.wildercord.world.sites.oathhold.BellMould.*;

/** Eccentric pins give the boat its pitch and drive the oars. The
 * figures have separate knees and shoulders. A passenger ends the
 * crossing on the deck of the boat, never back on the same roof. */
final class ClockFigures {
    private ClockFigures(){}
    static void person(FairPaint d,double x,double y,double z,double height,int coat,int skin,int cap,
                       int side,double reach,double pace){
        d.push(x,y,z).scale(side*height,height,height);
        for(int s:SIDE){
            double k=s*pace;
            rod(d,STEEL,.121,.063*s,.381,0,.083*s+.091*k,.19+.061*abs(k),0);
            rod(d,OXIDE,.109,.083*s+.091*k,.19+.061*abs(k),0,.11*s+.128*k,.049+.072*max(k,0),0);
            d.box(.033+.109*s+.131*k,.048+.072*max(k,0),0,.178,.092,.18,DARK);
        }
        d.push(0,.349,0).lean(-.256*reach+.07*pace);
        d.box(0,.131,0,.301,.413,.23,coat);
        d.box(0,.009,.011,.338,.063,.251,RUSSET);
        d.box(.051,.444,0,.342,.307,.293,skin);
        d.box(.006,.586,.006,.394,.137,.33,cap);
        d.box(-.116,.481,.016,.093,.185,.326,cap);
        d.box(.154,.474,.162,.053,.056,.033,LEAD);
        d.box(.224,.408,.029,.069,.066,.164,skin);
        for(int s:SIDE){
            double r=s>0?reach:reach*.17;
            double x0=.126*s;
            double end=x0+.22*r+.075*pace*s;
            double high=.104+.168*r;
            rod(d,coat,.12,x0,.272,.077*s,end,high,.133*s);
            rod(d,skin,.1,end,high,.133*s,end+.05+.208*r,high-.147+.403*r,.159*s);
        }
        d.pop();d.pop();
    }
    private static void boat(FairPaint d,int lod,double t,int trim,double reach){
        d.box(0,.026,0,1.679,.243,.344,CLARET);
        d.box(0,-.095,.013,1.492,.146,.31,OXIDE);
        d.box(0,.148,0,1.714,.05,.381,GOLD);
        d.box(0,-.029,.179,1.641,.037,.028,COPPER);
        for(int s:SIDE){
            d.push(.829*s,.078,0).lean(s*.489);
            d.box(.072*s,0,0,.296,.233,.331,VERMILION);
            d.box(.091*s,.109,0,.343,.063,.373,HONEY);
            d.box(.193*s,.168,.011,.054,.143,.397,GOLD);
            d.pop();
        }
        if(lod>0){
            for(int i=-3;i<=3;i++){
                d.push(i*.227,.049,.205).lean(.785);
                d.box(0,0,0,.069,.069,.033,i%2==0?HONEY:trim);
                d.pop();
            }
        }
        double u=t*.176;
        for(int i=0;i<2;i++){
            double a=-.584+i*.386;
            double lean=.324+.211*sin(u);
            person(d,a,.133+.016*cos(u),0,.414,i==0?CLARET:trim,i==0?0xb56a45:0xffbf7b,
                i==0?COPPER:BellClockwork.FIG,1,lean,0);
            d.push(a+.059,.149,.218).lean(-.524+.338*sin(u));
            d.box(0,-.078,0,.034,.554,.036,OXIDE);
            d.box(0,-.301,0,.08,.192,.046,COPPER);
            d.box(0,.108,0,.036,.297,.039,HONEY);
            d.pop();
        }
        person(d,.454,.129,0,.56,PEACOCK,0xc07951,SILK,1,reach,0);
    }
    private static void cat(FairPaint d,double x,double y,double z,int fur){
        d.box(x,y,z,.136,.091,.081,fur);
        d.box(x+.04,y+.045,z,.087,.081,.082,fur);
        for(int s:SIDE)d.box(x+.043+.032*s,y+.094,z,.033,.042,.054,fur);
        d.box(x-.075,y+.058,z,.025,.109,.034,fur);
        d.box(x+.062,y+.056,z+.047,.017,.018,.012,HONEY);
    }
    static void crossing(FairPaint d,int lod,double t,BellMould b,int book,double age){
        boolean on=age>=0;
        boolean show=on || b.active(book);
        double heave=.022*sin(t*.225),pitch=.029*cos(t*.155);
        double draw=on?step(age,2,46):.52+.23*sin(t*.046);
        double depart=on?step(age,98,146):0;
        double hull=-1.36+1.832*draw-2.183*depart;
        double deck=.519+heave;
        double reach=on?span(age,25,48,97,114):.529+.114*cos(t*.084);
        double stride=on?sin(age*.504)*span(age,14,27,84,96):0;
        double climb=on?step(age,45,74):0;
        double jump=4*climb*(1-climb);
        double late=on?step(age,65,93):0;
        double from=1.902-.472*reach;
        double x=from*(1-climb)+(hull+.186)*climb;
        double z=.261+.236*climb;
        double y=1.222*(1-climb)+(deck+.144)*climb;
        int mark=b.mark(book);
        int blue=mark==1?BLUE:mark==2?CORAL:MOSS;
        if(on && b==HERON){
            double cloth=span(age,32,52,75,93);
            for(int j=0;j<4;j++){
                double a=hull-.039+j*.198;
                d.box(a,.849+.025*abs(j-1.5)*cloth,.541,.212,.076*cloth,.132,cloth>.1?SILK:RIM);
            }
            y+=.5*jump;
        }else y+=.144*jump;
        if(show && b==WREN){
            for(int i=0;i<2;i++){
                double go=i==0?climb:late,air=4*go*(1-go);
                double ax=(from+.427*i)*(1-go)+(hull+.184-.188*i)*go;
                double ay=1.218*(1-go)+(deck+.156)*go+air*.236;
                person(d,ax,ay,.287+.191*go,.477-i*.051,i==0?OXIDE:VERMILION,i==0?0xfca768:0x955332,
                    i==0?HONEY:COPPER,-1,reach*(1-go),stride*(1-go));
                d.box(ax+.141,ay+.158,.523,.147,.11,.084,i==0?COPPER:BellClockwork.FIG);
                if(i==0)d.box(ax+.14,ay+.234,.529,.096,.048,.07,SILK);
                if(lod>0 && go==0){
                    for(int j=0;j<3;j++){
                        double vapour=(.38*j+.036*t)%1;
                        d.box(ax+.071*j,ay+.143*vapour,.337,.041,.066,.021,0x8a8f98);
                    }
                }
            }
        }else if(show && b==MOTH){
            double go=on?step(age,65,94):0;
            double fetch=span(age,23,43,53,74);
            double at=(1.496+.627*fetch)*(1-go)+(hull+.209)*go;
            double foot=1.218*(1-go)+(deck+.158)*go+.216*4*go*(1-go);
            person(d,at,foot,.318+.161*go,.474,blue,0x9c573e,SILK,age<42?1:-1,.593,stride*(1-go));
            if(age<46)cat(d,2.297,1.257,.401,LEAD);
            else cat(d,at-.109,foot+.229,.573,LEAD);
            if(lod>0)for(int j=0;j<4;j++)d.box(1.569+j*.139,1.134,.365,.062,.053,.079,SNOWCAP);
        }else if(show && b==LILY){
            person(d,x,y,z,.472,blue,0xd97d57,DARK,-1,.55*reach,stride*(1-climb));
            person(d,x+.024,y+.39,z-.01,.276,CLARET,0xffad61,GOLD,-1,.489+.471*sin(t*.213),0);
            double bowl=1.946-(on?3.951*step(age,1,138):1.326+.427*sin(t*.077));
            d.push(bowl,.549+.049*sin(t*.198),.721).lean(.188*sin(t*.146));
            turn(d,8,SILK,-.082,.071,.047,.178,.055,.186);
            for(int s:SIDE)d.box(s*.063,.069,0,.064,.109,.076,OXIDE);
            d.pop();
        }else{
            person(d,x,y,z,.459,show?LAPIS:VERMILION,0xf9b373,show?DARK:SILK,-1,reach,stride*(1-climb));
            double go=on && b==HERON?late:0;
            person(d,2.018*(1-go)+(hull-.047)*go,1.222*(1-go)+(deck+.16)*go+1.27*go*(1-go),
                .27+.189*go,.345,blue,0xbf7547,OXIDE,-1,.457+.29*sin(t*.159),stride*(1-go));
            if(show && b==HERON && lod>0)for(int s:SIDE){
                double a=1.711+s*.478+.162*cos(t*.162);
                double h=1.683+.203*s+.043*cos(t*.135);
                for(int k:SIDE)rod(d,SILK,.025,a,h,.224,a+.091*k,h+.064*cos(t*.306+s),.223);
            }
        }
        d.push(hull,deck,.457).lean(pitch);
        boat(d,lod,t,b.house.silk,reach);
        d.pop();
    }
}
