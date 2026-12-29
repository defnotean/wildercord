package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;

/** The short streets off each avenue. From the avenue, a increases
 * into the ward and b increases to the right. Each street has two
 * pairs of shops, with the existing public stairs between them. */
public record GuildLane(int id,int road,int stripe,int hand,int style) {
    public static final int FIRST=10,LAST=42;
    public static final List<GuildLane> ALL=layOut();
    private static List<GuildLane> layOut(){
        var lanes=new ArrayList<GuildLane>();
        for(int r=0;r<4;r++){
            int row=0;
            for(int n:new int[]{7,8,9,10,16,17,18}){
                if(r==3 && n>9)break; // the sea market starts here
                for(int h:new int[]{1,-1}){
                    lanes.add(new GuildLane(lanes.size(),r,n,h,row++));
                }
            }
        }
        return List.copyOf(lanes);
    }
    public int ax(){return switch(road){case 0->hand;case 2->-hand;default->0;};}
    public int az(){return switch(road){case 1->hand;case 3->-hand;default->0;};}
    public int x(int a,int b){return ax()*a-az()*(48*stripe*hand+b);}
    public int z(int a,int b){return az()*a+ax()*(48*stripe*hand+b);}
    public double east(double a,double b){return x(0,0)+.5+ax()*a-az()*b;}
    public double south(double a,double b){return z(0,0)+.5+az()*a+ax()*b;}
    public int crest(){return style%3==2?31:21;}
    public static int upright(int row){return 11+10*row;}
    public static int bench(int i){return i<2?17:35;}
    public static int side(int i){return (i&1)==0?-1:1;}
    public int trade(int i){return (i+style+(style/4)*2)&3;}
    public int light(){return 10+style%2;}
    /** Work in pairs. Each side has a runner, who can reach the second
     * bench half a round after handing the first worker a parcel. */
    public double clock(double tick){return tick+67.*id;}
    public static double work(int i,double clock){
        double t=clock+(i%2)*117+(i/2)*192;
        return t-384*Math.floor(t/384);
    }
    public static double blow(double t){
        if(t>=216)return -1;
        double u=t%72;
        return u<54?u%18:-1;
    }
    public String avenue(){return GateRoad.values()[road].road;}
}
