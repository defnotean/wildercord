package dev.wildercord.client.oathhold;

import static java.lang.Math.*;

/** The two sheets cover the same 2048 blocks. Rows increase south.
 * Keep the world point under the cursor steady up to one texel at
 * the new scale. Round once, at the sampling boundary. */
record ChartView(int power,int u,int v) {
    static final ChartView CITY=new ChartView(0,0,0);
    static final int MAX=4;
    static final int W=256;
    static final int R=1024;
    ChartView {
        power=clamp(power,0,MAX);
        int edge=power==0?0:512-(512>>power);
        u=clamp(u,0,edge);
        v=clamp(v,0,edge);
    }
    int size(){return power==0?256:512>>power;}
    int scale(){return 1<<power;}
    int texel(){return power==0?8:4;}
    double x(double a){return (a+R-u*texel())*scale()/8.;}
    double z(double b){return (b+R-v*texel())*scale()/8.;}
    double blockX(double x){return u*texel()+x*8/scale()-R;}
    double blockZ(double z){return v*texel()+z*8/scale()-R;}
    static boolean within(double x,double y){return x>=0 && x<W && y>=0 && y<W;}
    private static int pixel(double n){return (int)round(n/4.);}
    ChartView zoom(int change,double x,double z){
        int n=clamp(power+change,0,MAX);
        if(n==power)return this;
        if(n==0)return CITY;
        return new ChartView(n,pixel(blockX(x)+R-x*8/(1<<n)),pixel(blockZ(z)+R-z*8/(1<<n)));
    }
    ChartView centre(double x,double z){
        double radius=R/(double)scale();
        return new ChartView(power,pixel(R+x-radius),pixel(R+z-radius));
    }
    ChartView drag(double dx,double dy){
        return new ChartView(power,u-pixel(dx*8/scale()),v-pixel(dy*8/scale()));
    }
}
