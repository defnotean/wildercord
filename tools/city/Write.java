import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;
import static java.lang.Math.*;

/**
 * Trace street and floor routes on the finished plan. The shipped table
 * contains local steps only. It contains no save data or world positions.
 */
class Write extends Berths {
    static final int WELL=1,BAKE=2,PANTRY=3,GREEN=4,STUDY=5,CRAFT=6,BANK=7,
        FRIEND=8,SQUARE=9,ROAD=10,PARTNER=11;
    final int[] feature=new int[MAX],work=new int[MAX];
    final int[] visitors=new int[MAX];
    final Map<String,Integer> tally=new TreeMap<>();
    static int dir(int step){
        for(int i=0;i<4;i++)if(STEP[i]==step)return i;
        throw new IllegalArgumentException("step "+step);
    }
    Write(Path input)throws IOException{super(input);}
    int site(int i){
        if(feature[i]!=0)return feature[i];
        int a=pos[i];
        if(at(a).door || at(a-1).stair || work[i]!=0 || at(a-1).slab)return feature[i]=-1;
        int kinds=0,moves=0;
        for(int d=0;d<4;d++){
            int q=a+STEP[d];
            if(q<1 || q>=world.length-1 || length(q,a)!=1)continue;
            if(at(q).door || at(q-1).stair)return feature[i]=-1;
            int j=adj[4*i+d];
            if(j!=0){
                moves++;
                if(work[j]!=0)kinds|=1<<FRIEND;
            }
            if(at(q-1).name.equals("water") || at(q).name.equals("water"))kinds|=1<<BANK;
            if(at(q-1).name.equals("grass_block") && at(q).room)kinds|=1<<GREEN;
            for(int p=q;p<=q+1;p++){
                String name=at(p).name;
                kinds|=switch(name){
                    case "water_cauldron","cauldron"->1<<WELL;
                    case "campfire","smoker","furnace","cake","hay_block"->1<<BAKE;
                    case "barrel","composter","wheat","melon","pumpkin"->1<<PANTRY;
                    case "bookshelf","chiseled_bookshelf","lectern","cartography_table"->1<<STUDY;
                    case "loom","grindstone","smithing_table","anvil","crafting_table","fletching_table","stonecutter"->1<<CRAFT;
                    default->name.startsWith("potted_") || name.endsWith("_leaves")?1<<GREEN:0;
                };
            }
        }
        if(moves>=3)kinds|=1<<SQUARE;
        if(moves<2 || kinds==0)kinds=-1;
        return feature[i]=kinds;
    }
    static int mix(int x){
        x^=x>>>16;x*=0x7feb352d;x^=x>>>15;x*=0x846ca68b;
        return x^x>>>16;
    }
    int[][] stops(Person who,int start){
        int[][] answer=new int[4][4];
        int[] scores={-5000,-5000,-5000,-5000};
        int seed=mix(who.post);
        int favourite=switch(who.role){
            case "scholar","banker","guild_master"->STUDY;
            case "blacksmith","clothier","artisan"->CRAFT;
            case "alchemist","cleric"->GREEN;
            case "fishmonger","sweeper"->BANK;
            default->GREEN+floorMod(seed,4);
        };
        int reach=who.role.equals("watchman")?74:48;
        int slot=++tag;
        stamps[start]=slot;depth[start]=0;visitor[start]=0;queue[0]=start;
        int read=0,top=1;
        boolean partner=false;
        while(read<top){
            int i=queue[read++],cost=depth[i];
            if(cost>=reach)break;
            for(int d=4*i;d<4*i+4;d++){
                int j=adj[d];
                if(j==0 || stamps[j]==slot)continue;
                stamps[j]=slot;depth[j]=cost+1;visitor[j]=i;queue[top++]=j;
            }
            if(cost<4)continue;
            int kinds=site(i);
            if(kinds<=0)continue;
            int other=0;
            boolean colleague=false;
            if((kinds&(1<<FRIEND))!=0)for(int t=0;t<4;t++){
                int nr=work[adj[i*4+t]];
                if(nr==0 || people[nr-1].stand==who.stand)continue;
                other=people[nr-1].post;
                if(people[nr-1].role.equals(who.role)){colleague=true;break;}
            }
            int interest=(kinds&(1<<favourite))!=0?favourite:
                Integer.numberOfTrailingZeros(kinds & ((1<<GREEN)|(1<<STUDY)|(1<<CRAFT)|(1<<BANK)));
            int source=(kinds&1<<WELL)!=0?WELL:(kinds&1<<BANK)!=0?BANK:0;
            int meal=(kinds&1<<BAKE)!=0?BAKE:(kinds&1<<PANTRY)!=0?PANTRY:0;
            int open=(kinds&1<<SQUARE)!=0 && (kinds&1<<FRIEND)==0?1:0;
            for(int route=0;route<4;route++){
                int rank=switch(route){
                    case 0->source==WELL?114:source==BANK?88:open*17;
                    case 1->meal==BAKE?94:meal==PANTRY?68:open*20;
                    case 2->interest==favourite?106:interest<10?60:open*13;
                    default->other!=0?(colleague?(who.role.equals("watchman")?155:93):59):open*12;
                };
                if(rank==0)continue;
                if(route==3 && colleague && who.role.equals("watchman"))partner=true;
                int type=switch(route){
                    case 0->source;
                    case 1->meal;
                    case 2->interest>10?0:interest;
                    default->other==0?0:colleague?PARTNER:FRIEND;
                };
                int total=rank-abs(cost-(route==2?17:11))+floorMod(mix(seed^(i*11+route)),23)
                        -min(36,visitors[i]*8)-min(21,abs(y(pos[i])-y(who.post))*2);
                if(total>scores[route]){
                    scores[route]=total;
                    int[] pick=answer[route];
                    pick[0]=i;pick[1]=type==0?SQUARE:type;pick[2]=cost;
                    pick[3]=route==3?other:0;
                }
            }
        }
        for(var choice:answer)if(choice[0]!=0)visitors[choice[0]]++;
        if(partner)tally.merge("eligible patrol",1,Integer::sum);
        return answer;
    }
    static int mark(int a,int b){
        int height=y(b)-y(a);
        if(abs(height)>1)throw new IllegalStateException("cliff");
        return dir(b-a-height)+4*(height+1);
    }
    void trace(DataOutputStream out,int start,int node,int cost)throws IOException{
        byte[] path=new byte[cost];
        int here=node;
        for(int j=cost-1;j>=0;j--){
            int from=visitor[here];
            if(from==0)throw new AssertionError("unwalked");
            int move=mark(pos[from],pos[here]);
            // Preserve the lip of a vanishing stair, an actual door
            // and whether a step up requires a deliberate hop.
            int flags=(at(pos[here]).door?16:0) | (at(pos[here]-1).stair?32:0)
                    | (at(pos[here]-1).slab?64:0);
            path[j]=(byte)(move|flags);
            here=from;
        }
        if(here!=start)throw new AssertionError("detached");
        out.writeShort(cost);out.write(path);
    }
    void export()throws IOException{
        build(3);
        var records=Files.readAllLines(root.resolve("rooms.tsv"));
        if(people.length!=records.size())throw new IllegalStateException("coverage");
        for(int i=0;i<people.length;i++){
            int here=cell(people[i].stand);
            if(here==0 || work[here]!=0 || people[i].post!=people[i].stand)throw new IOException("missing post");
            work[here]=i+1;
        }
        var taken=new HashSet<>(privateRooms);
        try(var raw=new DataOutputStream(new BufferedOutputStream(
                new GZIPOutputStream(Files.newOutputStream(root.resolve("ways.bin.gz")))))){
            raw.writeInt(0x57434D31);
            raw.writeInt(people.length);
            for(int i=0;i<people.length;i++){
                var a=people[i];
                int start=cell(a.stand);
                String[] pick=records.get(i).split("\t");
                int which=Integer.parseInt(pick[0]),expected=Integer.parseInt(pick[1]);
                int bed=which<0?reserved.getOrDefault(a.post,0):p[which];
                if(bed==0 || which>=0 && (!taken.add(bed) || reserved.containsKey(a.post)))
                    throw new IllegalStateException("bed for "+a.name);
                raw.writeInt(a.post);raw.writeUTF(a.role);raw.writeInt(bed);
                int mode=which<0?2:ext[which];
                raw.writeByte(dir(at(bed).direction)+4*mode);
                if(mode==2){
                    raw.writeShort(0);
                    tally.merge("lease",1,Integer::sum);
                }else{
                    int goal=beside(bed);
                    int arrival=search(start,360,0,null,i,goal);
                    if(arrival!=expected || arrival<0)throw new IOException(a.name+" route "+arrival+" expected "+expected);
                    trace(raw,start,goal,arrival);
                    tally.merge(mode==1?"additional":"existing",1,Integer::sum);
                }
                int route=0;
                for(var choice:stops(a,start)){
                    raw.writeByte(choice[1]);
                    raw.writeInt(choice[3]);
                    if(choice[0]==0)raw.writeShort(0);
                    else trace(raw,start,choice[0],choice[2]);
                    tally.merge(route+"-"+choice[1],1,Integer::sum);
                    ++route;
                }
            }
        }
        int high=Arrays.stream(visitors).max().orElseThrow();
        System.out.println(tally+" max shared stop "+high+" total bytes "+Files.size(root.resolve("ways.bin.gz")));
    }
    public static void main(String[] args)throws IOException{
        new Write(Path.of(args[0])).export();
    }
}
