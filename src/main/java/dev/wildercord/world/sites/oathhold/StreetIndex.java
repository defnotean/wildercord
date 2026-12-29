package dev.wildercord.world.sites.oathhold;

import java.util.*;
import java.util.function.Consumer;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;

/**
 * Bucket the census once per process. A piece can straddle local
 * chunk boundaries. Merge its few intersecting buckets in original
 * authoring order, including for negative and off-grid origins.
 * No world, UUID, entity or mutable life state enters this table.
 */
final class StreetIndex {
    private StreetIndex(){}
    private static final int HALF=OathholdOrigin.HALF_SIZE, W=HALF/8;
    private static final List<PlannedSpawn> ALL=List.copyOf(OathholdPopulation.sampleAllPlannedCitizens());
    private static final int[][] BLOCKS=index();
    private static int cell(int x,int z){return ((x+HALF)>>4)+W*((z+HALF)>>4);}
    private static int[][] index(){
        int[][] result=new int[W*W][];
        int[] n=new int[result.length];
        for(var p:ALL)n[cell(p.lx(),p.lz())]++;
        for(int i=0;i<n.length;i++)if(n[i]>0)result[i]=new int[n[i]];
        for(int k=ALL.size()-1;k>=0;k--){
            var p=ALL.get(k);int i=cell(p.lx(),p.lz());
            result[i][--n[i]]=k;
        }
        return result;
    }
    private static void send(int k,int x0,int x1,int z0,int z1,Consumer<PlannedSpawn> job){
        var p=ALL.get(k);
        if(p.lx()>=x0 && p.lx()<=x1 && p.lz()>=z0 && p.lz()<=z1)job.accept(p);
    }
    static void in(int x0,int x1,int z0,int z1,Consumer<PlannedSpawn> job){
        x0=Math.max(-HALF,x0);x1=Math.min(HALF-1,x1);
        z0=Math.max(-HALF,z0);z1=Math.min(HALF-1,z1);
        if(x0>x1 || z0>z1)return;
        int a=cell(x0,z0),b=cell(x1,z1);
        if(a==b){
            var one=BLOCKS[a];
            if(one!=null)for(int k:one)send(k,x0,x1,z0,z1,job);
            return;
        }
        if(x1-x0>256 || z1-z0>256){
            for(int k=0;k<ALL.size();k++)send(k,x0,x1,z0,z1,job);
            return;
        }
        int[] selected=new int[16];
        int n=0;
        for(int row=a;row<=b;row+=W)for(int i=row;i<=row+b%W-a%W;i++){
            var part=BLOCKS[i];
            if(part==null)continue;
            if(n+part.length>selected.length)selected=Arrays.copyOf(selected,2*(n+part.length));
            System.arraycopy(part,0,selected,n,part.length);n+=part.length;
        }
        Arrays.sort(selected,0,n);
        for(int j=0;j<n;j++)send(selected[j],x0,x1,z0,z1,job);
    }
}
