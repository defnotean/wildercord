package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import static dev.wildercord.client.oathhold.CoralLamp.*;

/** South-facing kitchens. A split curtain leaves the chopping board,
 * the counter and the cook's hands visible to the people on stools. */
final class ShellHouse {
    private ShellHouse(){}
    static void counter(FairPaint d,boolean first,double t,int k){
        int n=first?7:4;
        double w=n+.19;
        int field=first?JADE:BRICK, panel=first?NAVY:0x83223a;
        glow(d);
        d.box(0,2.481,.541,w-.084,.966,.097,TIMBER);
        d.box(0,2.51,.603,w-.212,.734,.048,field);
        d.box(0,2.988,.121,w,.147,1.292,0x773124);
        d.box(0,3.041,.143,w-.173,.039,1.219,0xc97437);
        d.box(0,3.031,.778,w-.048,.036,.031,BAMBOO);
        for(double y:new double[]{2.148,2.851})d.box(0,y,.641,w-.15,.053,.048,GOLD);
        for(int i=0;i<n;i++){
            double x=i+.5-n*.5;
            if(i%2==0)coral(d,x,2.495,.678,.661,k);
            else if(k>0)crest(d,x,2.491,.679,.522,k);
            if(i<n-1)d.box(x+.5,2.512,.658,.051,.774,.055,panel);
        }
        for(int s:new int[]{-1,1}){
            double post=s*(n-1)*.5;
            d.box(post,4.283,.116,.329,2.484,.347,TIMBER);
            for(double y:new double[]{3.237,4.789,5.061}){
                d.box(post,y,.116,.409,.124,.443,GOLD);
                d.box(post,y+.051,.117,.423,.033,.45,BRICK);
            }
            d.box((n*.5+.034)*s,5.526,-.489,.111,1.041,2.116,panel);
            d.push((n*.5+.096)*s,5.601,-.503).yaw(PI*s*.5);
            coral(d,0,-.061,0,.819,k);d.pop();
            d.push(post,5.345,1.027).scale(.932);
            globe(d,first?3:1,t+s*23,k);
            d.pop();
        }
        double pitch=w/n;
        for(int i=0;i<n;i++){
            double x=(i+.5)*pitch-w*.5;
            d.push(x,6.232,-.204).tip(.244);
            d.box(0,0,0,pitch+.006,.163,2.79,i%2==0?field:panel);
            if(k>0)d.box(-pitch*.5,.069,0,.037,.048,2.789,brighten(field,41));
            d.pop();
            d.box(x,5.708,1.128,pitch+.002,.371,.182,i%2==0?field:panel);
            if(k>0){
                for(int j=-2;j<=2;j++){
                    double a=j*PI/5;
                    d.push(x+.211*sin(a),5.572+.166*cos(a),1.233).lean(-a);
                    d.box(0,0,0,.161,.048,.035,GOLD);
                    d.pop();
                }
            }
            double swing=.053*sin(t*.077+i*.873);
            d.push(x,5.514,.84).tip(.071+swing).lean(.017*cos(t*.112+i));
            double h=i%2==0?.815:.993;
            d.box(0,-.5*h,0,pitch-.068,h,.045,i%2==0?INK:panel);
            d.box(0,-h+.027,.033,pitch-.05,.06,.029,GOLD);
            if(i%2!=0 || !first)crest(d,0,-.464,.04,.421,k);
            if(k==2)for(int a:new int[]{-1,1}){
                d.box(a*.331,-.505*h,.023,.048,h-.147,.028,0x304375);
                d.box(a*.331,-.071,.024,.078,.136,.082,BRICK);
            }
            d.pop();
        }
        d.box(0,5.507,1.18,w+.086,.077,.168,GOLD);
        d.box(0,5.549,.741,w+.135,.097,.144,TIMBER);
        BambooWork.pantry(d,t,k,first);
    }
    private static final int BAMBOO=0xffc377,VASE=0x124481;
    static void drape(FairPaint d,double t,int k){
        d.box(0,7.041,0,1.736,.101,.123,COPPER);
        for(int s:new int[]{-1,1}){
            d.box(s*.839,7.041,0,.13,.174,.211,GOLD);
            d.box(s*.652,7.153,-.398,.099,.3,.793,TIMBER);
        }
        d.push(0,6.984,0).tip(.061*sin(.074*t)).lean(.019*cos(.083*t));
        d.box(0,-.921,0,1.292,1.882,.044,INK);
        for(int s:new int[]{-1,1}){
            d.box(.636*s,-.942,.023,.043,1.893,.064,GOLD);
            d.box(.497*s,0,0,.163,.284,.153,NAVY);
        }
        crest(d,0,-.647,.061,.712,k);
        d.push(0,-1.807,0).tip(.156*cos(.086*t));
        for(int i=-4;i<=4;i++){
            double h=1.069-.135*abs(i);
            d.box(.141*i,-h*.5,0,.148,h+.085,.049,INK);
            d.box(.141*i,-h,.012,.152,.083,.061,GOLD);
        }
        coral(d,0,.006,.11,.941,k);
        d.pop();d.pop();
    }
    static void pot(FairPaint d,double t,int i,int k){
        int count=k==0?8:k==1?12:18;
        d.push(0,2.035,0);
        turn(d,count,VASE,-.012,.61,.169,.721,.692,.762,.976,.684,1.1,.586);
        rim(d,.073,.689,.125,.037,CREAM,count);
        rim(d,1.101,.688,.168,.061,VASE,count);
        band(d,.991,.689,1.059,.697,SNOWCAP,count);
        if(k>0){
            for(int j=0;j<12;j++){
                d.push(0,.522,0).yaw(j*PI/6);
                d.push(0,0,.738).lean(PI/4);
                d.box(0,0,0,.204,.204,.089,CREAM);
                d.box(0,0,.05,.131,.131,.075,JADE);
                d.pop();
                for(int s:new int[]{1,-1})
                    d.box(0,.258*s,0.739,.406,.047,.08,CREAM);
                d.pop();
            }
        }
        for(int j=0;j<(k==0?4:9);j++){
            double u=j*2.399;
            int c=i%2==0?(j%3==0?0xab9efa:0x7585ff):(j%3==0?0xf4728f:0xfa294a);
            double h=1.983+.168*cos(j*1.641)+.036*sin(t*.069+j);
            double r=j==0?.096:.59;
            d.push(0,0,0).yaw(u);
            rod(d,0x2c6a28,.049,.283,1.133,0,r,h,.021);
            if(k>0)plume(d,0x56a753,MOSS,.316,1.288,0,.973,1.612+.271*cos(u),.02,.149,.034,false);
            d.push(r,h,0).lean(u+.117*sin(t*.05+j));
            if(k==0)d.box(0,0,0,.431,.389,.371,c);
            else{
                for(int p=0;p<5;p++){
                    d.push(0,0,0).lean(p*PI*.4);
                    d.box(.149,0,0,.19,.201,.262,p==1?brighten(c,66):c);d.pop();
                }
                d.box(0,0,0,.138,.126,.326,GOLD);
            }
            d.pop();d.pop();
        }
        d.pop();
    }
    static void stool(FairPaint d,int index,double t,int k){
        d.box(0,2.234,0,1.023,.475,1.058,TIMBER);
        d.box(0,2.474,0,1.015,.099,1.16,0x99502b);
        d.box(0,2.531,0,.827,.078,.954,index%2==0?BRICK:NAVY);
        for(int s:new int[]{-1,1}){
            d.box(.389*s,2.161,.514,.104,.281,.102,0x43202b);
            d.box(.389*s,2.341,.567,.091,.091,.033,GOLD);
        }
    }
    static void channel(FairPaint d,boolean pin,int k){
        for(int s:new int[]{-1,1}){
            double z=1.319*s;
            d.patch(0,2.008,z,1.001,.26,INK);
            for(int j=-1;j<=1;j++)d.patch(0,2.011,z+.11*j,1,.039,j==0?COPPER:GOLD);
            if(k>0)for(int j=-2;j<=2;j++)
                d.patch(.21*j,2.012,z,.023,.248,0xc17c3a);
            if(pin){
                d.push(0,2.018,z);
                d.patch(0,0,0,.331,.288,COPPER);
                d.yaw(PI/4);
                d.patch(0,.004,0,.189,.189,GOLD);
                d.patch(0,.007,0,.114,.114,TEAL);
                d.pop();
            }
        }
        if(pin){
            d.patch(0,2.009,0,.999,.999,0x283752);
            d.push(0,2.012,0).yaw(PI/4);
            d.patch(0,0,0,.483,.483,GOLD);
            d.patch(0,.002,0,.408,.408,INK);
            d.patch(0,.005,0,.228,.228,CANDLE);
            d.pop();
        }
    }
    private static final int TEAL=0x096161;
}
