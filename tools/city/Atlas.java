import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPInputStream;

import static java.lang.Math.*;

/** Off-line town survey. Input is the generated room-survey map. No world access. */
class Atlas {
    static final int EDGE=1024,WIDTH=2*EDGE,COLUMNS=WIDTH*WIDTH,STACK=128;
    static final int E=128,S=WIDTH*128;
    static final int[] STEP={E,S,-E,-S};
    static int pack(int x,int y,int z){return (x+EDGE)*E+(z+EDGE)*S+y+12;}
    static int x(int p){return (p/E)%WIDTH-EDGE;}
    static int y(int p){return (p&127)-12;}
    static int z(int p){return p/S-EDGE;}
    static String show(int p){return x(p)+" "+y(p)+" "+z(p);}
    static int length(int p,int q){return abs(x(p)-x(q))+abs(y(p)-y(q))+abs(z(p)-z(q));}
    static int side(String a){
        if(a.contains("facing=east"))return E;
        if(a.contains("facing=west"))return -E;
        if(a.contains("facing=south"))return S;
        if(a.contains("facing=north"))return -S;
        return 0;
    }
    static int cross(int dir){return dir==E?S:dir==-E?-S:dir==S?-E:E;}
    final class Part {
        final String name,state;
        final int direction;
        final boolean support,door,room,stair,foot,head,slab,seat;
        final float high;
        Part(String line){
            String[] w=line.split("\t");
            state=w[1];name=state.substring(state.indexOf(':')+1,state.indexOf('}'));
            direction=side(state);
            high=Float.parseFloat(w[3]);
            boolean dry=w[5].equals("0");
            stair=name.endsWith("_stairs")&&state.contains("half=bottom");
            slab=name.endsWith("_slab")&&high==.5F;
            door=name.endsWith("_door")&&!name.equals("iron_door")&&!name.contains("copper");
            head=state.contains("part=head");
            foot=state.contains("part=foot");
            seat=name.contains("bench") || name.endsWith("_carpet");
            boolean risk=name.contains("campfire") || name.contains("fire") || name.contains("magma") ||
                name.contains("wither") || name.equals("cobweb") || name.contains("sweet_berry");
            support=dry && !risk && (w[4].equals("1") || stair || slab) && !name.endsWith("_leaves")
                && !name.contains("glass") && !name.endsWith("_wall") && !name.endsWith("_fence")
                && !name.contains("cauldron");
            room=dry && !risk && (high<=.09375F || door);
        }
    }
    static class Person {
        final int stand,post,radius;
        final String role,name;
        Person(String line){
            String[] w=line.split("\t");
            post=pack(num(w[0]),num(w[1]),num(w[2]));
            role=w[3];radius=num(w[4]);name=w[5];
            stand=w[7].equals("-")?0:pack(num(w[7]),num(w[8]),num(w[9]));
        }
        static int num(String a){return Integer.parseInt(a);}
    }
    Part[] palette;
    Person[] people;
    short[] world=new short[COLUMNS*STACK];
    List<Integer> pillows=new ArrayList<>();
    Part at(int pos){return palette[world[pos]&65535];}
    Atlas(Path root)throws IOException{
        var rows=Files.readAllLines(root.resolve("palette.tsv"));
        palette=rows.stream().skip(1).map(Part::new).toArray(Part[]::new);
        people=Files.readAllLines(root.resolve("people.tsv")).stream().skip(1).map(Person::new).toArray(Person[]::new);
        try(var f=new GZIPInputStream(Files.newInputStream(root.resolve("stone.bin.gz")),1<<18)){
            byte[] buf=new byte[1<<20];
            while(true){
                int end=f.readNBytes(buf,0,buf.length);
                if(end==0)break;
                if(end%8!=0)throw new EOFException();
                for(int k=0;k<end;k+=8){
                    int x=buf[k]*256+(buf[k+1]&255),z=buf[k+2]*256+(buf[k+3]&255);
                    int y=(buf[k+4]&255)-24,top=min(y+(buf[k+5]&255),116),start=max(-12,y);
                    if(top<=start)continue;
                    int p=pack(x,start,z),id=(buf[k+6]&255)*256+(buf[k+7]&255);
                    Arrays.fill(world,p,p+top-start,(short)id);
                    if(palette[id].head)pillows.add(p);
                }
            }
        }
    }
    static final int MAX=7_000_000;
    final int[] first=new int[COLUMNS],chain=new int[MAX],pos=new int[MAX],parent=new int[MAX];
    int count;
    int[] adj;
    int cell(int p){
        if(p<0 || p>=world.length)return 0;
        int i=first[p>>7];
        while(i!=0 && pos[i]!=p)i=chain[i];
        return i;
    }
    int root(int n){
        if(n==0)return 0;
        int r=n;
        while(parent[r]>=0)r=parent[r];
        while(n!=r){int f=parent[n];parent[n]=r;n=f;}
        return r;
    }
    private void merge(int a,int b){
        a=root(a);b=root(b);
        if(a==b)return;
        if(parent[a]>parent[b]){int n=a;a=b;b=n;}
        parent[a]+=parent[b];
        parent[b]=a;
    }
    boolean rise(int low,int high,int dir){
        if(!at(low+2).room)return false;
        Part upper=at(high-1),lower=at(low-1);
        if(upper.door || at(low).door || at(high).door)return false;
        if(upper.stair)return upper.direction==dir && !lower.slab;
        if(lower.slab && !upper.slab)return false;
        return upper.slab || (upper.support && lower.stair && lower.direction==dir) ||
            y(high)<=3 && (upper.name.contains("stone")||upper.name.contains("andesite")||
                upper.name.contains("tuff")||upper.name.contains("brick")||upper.name.contains("planks"));
    }
    int link(int p,int jump){
        if(jump==E && x(p)==EDGE-1 || jump==S && z(p)==EDGE-1)return 0;
        int q=p+jump;
        for(int j=first[q>>7];j!=0;j=chain[j]){
            int d=pos[j]-q;
            if(at(p).door && abs(at(p).direction)!=jump || at(pos[j]).door && abs(at(pos[j]).direction)!=jump)continue;
            if(d==0 && (at(p-1).stair && at(p-1).direction==-jump ||
                         at(pos[j]-1).stair && at(pos[j]-1).direction==jump))continue;
            if(d==0 || d==1 && rise(p,pos[j],jump) || d==-1 && rise(pos[j],p,-jump))return j;
        }
        return 0;
    }
    void graph(){
        Arrays.fill(first,0);
        count=0;
        for(int i=0;i<COLUMNS;i++){
            int base=i*STACK;
            for(int j=base+1;j<base+STACK-3;j++){
                if(world[j-1]==0 || !at(j-1).support || !at(j).room || !at(j+1).room)continue;
                int n=++count;
                pos[n]=j;chain[n]=first[i];first[i]=n;
                parent[n]=-1;
            }
        }
        adj=new int[(count+1)*4];
        for(int n=1;n<=count;n++)for(int d=0;d<2;d++){
            int other=link(pos[n],STEP[d]);
            if(other==0)continue;
            adj[4*n+d]=other;
            adj[4*other+d+2]=n;
            merge(n,other);
        }
        System.out.println("walk "+count+" nodes. Largest component "+(-Arrays.stream(parent,1,count+1).min().getAsInt()));
    }
    int beside(int p){
        int best=0;
        int h=at(p).direction;
        if(h==0 || !at(p-h).foot || at(p-h).direction!=h || !at(p+1).room || !at(p-h+1).room)return 0;
        for(int v:new int[]{cross(h),-cross(h),h,cross(h)-h,-cross(h)-h,-2*h}){
            int i=cell(p+v);
            if(i>0 && !at(pos[i]).door && (best==0 || parent[root(i)]<parent[root(best)]))best=i;
        }
        return best;
    }
    void census(Path root)throws IOException{
        int good=0,reachable=0,occupied=0;
        Map<Integer,int[]> homes=new HashMap<>();
        StringBuilder missing=new StringBuilder();
        for(int p:pillows){
            int i=beside(p);
            if(i==0)continue;
            good++;
            if(parent[root(i)]<-50000)reachable++;
            homes.computeIfAbsent(root(i),k->new int[2])[1]++;
        }
        for(var a:people){
            int i=cell(a.stand);
            int r=root(i);
            if(r!=0 && parent[r]<-50000)occupied++;
            else missing.append(String.join("\t",show(a.stand),a.role,a.name,""+r,""+(-parent[r]),at(a.stand-1).name,at(a.stand).name)).append('\n');
            homes.computeIfAbsent(r,k->new int[2])[0]++;
        }
        System.out.println("valid beds "+good+" walking into large component "+reachable+" / "+pillows.size()+"; posts in largest areas "+occupied+" / "+people.length);
        homes.entrySet().stream().sorted(Comparator.<Map.Entry<Integer,int[]>>comparingInt(e->e.getValue()[0]).reversed()).limit(15)
            .forEach(e->System.out.println("component "+e.getKey()+" size "+(-parent[e.getKey()])+" people "+Arrays.toString(e.getValue())));
        Files.writeString(root.resolve("outside.tsv"),missing);
    }
    public static void main(String[] args)throws IOException{
        Path root=Path.of(args[0]);
        Atlas a=new Atlas(root);
        a.graph();
        a.census(root);
    }
}
