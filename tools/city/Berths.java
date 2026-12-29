import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;

class Berths extends Atlas {
    final Map<Integer,Integer> reserved=new LinkedHashMap<>();
    final Set<Integer> privateRooms=new HashSet<>(), posts=new HashSet<>();
    final List<Integer> newBeds=new ArrayList<>();
    final int[] stamps=new int[MAX],visitor=new int[MAX],depth=new int[MAX],bread=new int[MAX];
    final int[] queue=new int[1<<21];
    int tag;
    final Path root;
    Berths(Path root)throws IOException{
        super(root);this.root=root;
        for(var a:people)posts.add(a.post);
        for(var line:Files.readAllLines(root.resolve("leases.tsv"))){
            var v=line.split("\t");
            var k=Arrays.stream(v,0,6).mapToInt(Integer::parseInt).toArray();
            int p=pack(k[0],k[1],k[2]),q=pack(k[3],k[4],k[5]);
            if(!at(q).head || !posts.contains(p))throw new IOException("missing lease "+line);
            reserved.put(p,q);
            privateRooms.add(q);
        }
    }
    boolean bedroom(int p){
        return !privateRooms.contains(p) && (y(p)==7 || y(p)==12 || y(p)==17 || y(p)==6 || y(p)==11 || y(p)==16)
            && at(p-1).name.endsWith("_planks") && at(p-2*at(p).direction).name.equals("crafting_table");
    }
    boolean free(int p){
        return world[p]==0 && world[p+1]==0 && at(p-1).support && at(p-1).name.endsWith("_planks") && !posts.contains(p);
    }
    boolean fit(int old,int a,int b){
        int d=at(old).direction;
        int q=old+a*d+b*cross(d);
        if(!free(q) || !free(q-d))return false;
        for(int p:new int[]{q,q-d}){
            for(int s:STEP){
                if(at(p+s).door || at(p+s-1).stair || at(p+s).stair || posts.contains(p+s))return false;
            }
        }
        world[q]=world[old];world[q-d]=world[old-d];
        newBeds.add(q);
        return true;
    }
    void extras(int many){
        if(many==0)return;
        var waves=new int[5];
        for(int p:pillows)if(bedroom(p)){
            waves[0]++;
            if(fit(p,0,2))waves[1]++;
            if(many>=2 && fit(p,-5,0))waves[2]++;
            if(many>=3 && fit(p,0,6))waves[3]++;
            if(many>=4 && fit(p,-6,6))waves[4]++;
        }
        System.out.println("tried in finished rooms "+Arrays.toString(waves));
    }
    int[] p,ext;
    void build(int many)throws IOException{
        extras(many);
        graph();
        census(root);
        Map<Integer,Integer> count=new TreeMap<>();
        int loaded=0;
        Arrays.fill(stamps,0);
        var list=new ArrayList<Integer>();
        var mode=new ArrayList<Integer>();
        for(int k=0;k<2;k++){
            for(int bed:k==0?pillows:newBeds){
                if(privateRooms.contains(bed))continue;
                int who=beside(bed);
                if(who==0)continue;
                list.add(bed);mode.add(k);
                // Each approach at the side of a pillow can serve several
                // beds. Chain these entries after allocating the lists.
                count.merge(y(bed),1,Integer::sum);
                if(k==0)loaded++;
            }
        }
        System.out.println("valid "+loaded+" to "+list.size()+" unclaimed. "+reserved.size()+" reserved "+count);
        p=list.stream().mapToInt(i->i).toArray();
        ext=mode.stream().mapToInt(i->i).toArray();
        bySide=new int[p.length+1];
        for(int i=0;i<p.length;i++){
            int target=beside(p[i]);
            bySide[i+1]=bread[target];
            bread[target]=i+1;
        }
        try(PrintWriter out=new PrintWriter(Files.newBufferedWriter(root.resolve("bunks.tsv")))){
            for(int i=0;i<p.length;i++)out.println(show(p[i])+" "+at(p[i]).direction+" "+ext[i]+" "+show(pos[beside(p[i])]));
        }
    }
    int[] bySide;
    int search(int start,int max,int limit,DataOutputStream out,int ident,int point)throws IOException{
        ++tag;
        stamps[start]=tag;depth[start]=0;
        visitor[start]=0;queue[0]=start;
        int n=0,top=1,read=0;
        while(read<top){
            int i=queue[read++],cost=depth[i];
            if(point!=0 && i==point)return cost;
            if(cost>=max)break;
            if(out!=null && bread[i]!=0){
                for(int entry=bread[i];entry!=0;entry=bySide[entry]){
                    out.writeInt(ident);out.writeInt(entry-1);out.writeInt(cost);
                    if(++n==limit)return n;
                }
            }
            for(int d=4*i,end=d+4;d<end;d++){
                int m=adj[d];
                if(m==0 || stamps[m]==tag)continue;
                stamps[m]=tag;depth[m]=cost+1;visitor[m]=i;queue[top++]=m;
            }
        }
        return point!=0?-1:n;
    }
    void matrix(int range,int limit)throws IOException{
        long count=0;
        int empty=0,signed=0;
        try(var edges=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(root.resolve("choices.bin")),65536))){
            for(int n=0;n<people.length;n++){
                var a=people[n];
                if(reserved.containsKey(a.post)){signed++;continue;}
                int options=search(cell(a.stand),range,limit,edges,n,0);
                if(options==0)empty++;
                count+=options;
            }
        }
        if(signed!=reserved.size())throw new AssertionError("existing residents");
        System.out.println("options "+count+" empty "+empty+" searches "+tag);
    }
    public static void main(String[] args)throws IOException{
        Berths t=new Berths(Path.of(args[0]));
        t.build(Integer.parseInt(args[1]));
        if(args.length>2)t.matrix(Integer.parseInt(args[2]),Integer.parseInt(args[3]));
    }
}
