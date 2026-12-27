package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static java.lang.Math.*;

/** The Swan Line keeps a public footway below both rails and
 * crosses the old boulevard above its two winter gardens.
 * Ground level is the existing street datum. The quay is one up. */
final class SwanArcade {
    private SwanArcade(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG,SEA=DYED_TERRACOTTA.cyan(),SHINE=SEA_LANTERN,
        RIB=POLISHED_DEEPSLATE,CREAM=SMOOTH_SANDSTONE,GRIT=POLISHED_TUFF,LOZENGE=CUT_SANDSTONE;
    static final CivicPlan PLAN=new CivicPlan(SwanArcade::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(479,-224,533,224))return;
        PLAN.place(c);
        for(int i=0;i<12;i++){
            var place=stop(i);
            int s=side(i);
            String direction=s<0?"Southbound":"Northbound";
            var next=stop(next(i));
            String nextName=next==place?"Round the bend to the other platform":"Next stop, "+next.name;
            c.lecternBook(platform(i)+s,2,place.z-3,s<0?EAST:WEST,place.name,"Hett of the Line",List.of(
                direction+". "+nextName+". "+place.line,
                "Up the stairs. Touch the blue block with an empty hand for one stop. Gold carries you to the end of the line. If the car has left, stay on the platform for the next one.",
                "Every rider has a seat. Step away to cancel. Six stops and no fare. Your first stamp book is waiting at Ropewalk. Ask for the lead at Soundings, north of the steps."));
        }
    }

    private static void build(Stonework p){
        for(int z=-224;z<=224;z++){
            if(abs(z)>46){
                for(int u=-11;u<=10;u++){
                    int a=abs(u),j=min(abs(abs(z)-120),abs(abs(z)-216));
                    int k=floorMod(z+u*17,19);
                    Block b=switch(a){
                        case 0->z%4==0?PALE:SMOOTH_STONE;
                        case 1,2->k<4?POLISHED_ANDESITE:STONE_BRICKS;
                        case 3->z%6==0?BRASS:LOZENGE;
                        case 4,5->k%3==0?POLISHED_ANDESITE:SMOOTH_STONE;
                        case 6->z%3==0?BOND:PALE;
                        case 7,8->k%5==0?CREAM:LOZENGE;
                        case 9->z%5==0?MINT:GRIT;
                        default->MID;
                    };
                    if(j<=4)b=j==4?TEAL:j==3?CREAM:k%5==0?BOND:PALE;
                    p.put(X+u,0,z,b);
                }
            }
            if(abs(z)<=END){
                for(int s:SIDES){
                    for(int k:SIDES)p.put(X+WIDTH*s+k,GUIDEWAY,z,RIB);
                    if(floorMod(z,6)==0){
                        p.across(X+s*WIDTH-1,GUIDEWAY+1,z,X+s*WIDTH+1,TEAL);
                        p.put(X+s*WIDTH,GUIDEWAY+1,z,COPPER);
                    }
                }
            }
        }
        for(int s:SIDES){
            // Track ends sit on an iron ring. The running face follows
            // the actual bogies around the turn in the client model.
            for(int j=0;j<=5;j++)for(int i=-5;i<=5;i++){
                int radius=(int)round(hypot(i,j));
                if(radius==3 || radius==5)p.put(X+i,GUIDEWAY,(END+j)*s,RIB);
            }
        }
        for(int z:RIBS)arc(p.facade(X,0,z,SOUTH));
        for(int i=0;i<12;i++)station(p,i);
        for(int s:SIDES){
            for(int z:LEMONS)planter(p,X+s*9,z);
            for(int z:LAMPS)lantern(p,X+s*6,z);
        }
        for(int z:CARTS){
            int s=cartSide(z);
            truck(p.facade(X+s*9,0,z,s>0?WEST:EAST),z);
        }
        for(int s:SIDES)passage(p,s);
    }

    private static void arc(Stonework a){
        for(int s:SIDES){
            int u=9*s;
            a.box(u-1,1,-1,u+1,1,1,LOW);
            a.box(u-1,2,-1,u+1,2,1,WHITE);
            a.post(u,3,0,28,TEAL);
            for(int z:SIDES){
                a.post(u,3,z,7,MINT);
                a.put(u,4,z,GOLD);
                a.put(u,7,z,BOND);
                a.put(u,14,z,SHINE);
                a.put(u,23,z,BOND);
                a.put(u,26,z,BRASS);
                a.put(u,28,z,COPPER);
            }
            for(int y:new int[]{3,7,14,22,26}){
                a.across(u-1,y,0,u+1,y==14?GOLD:y==22?MINT:BOND);
            }
            a.put(u,29,0,GOLD);
            a.put(u,30,0,LIGHTNING_ROD.waxed().unaffected());
        }
        for(int i=-9;i<=9;i++){
            int a0=abs(i),base=a0>7?22:a0==7?24:a0>4?25:a0>2?26:27;
            int high=a0<3?30:29;
            a.put(i,base,0,TEAL);
            a.put(i,high,0,MINT);
            if(a0>=7)a.post(i,base,0,high,TEAL);
            else if(a0==4)a.post(i,base+1,0,high-1,BOND);
            if(a0==4){
                a.post(i,GUIDEWAY+1,0,base-1,IRON_BARS);
                a.put(i,GUIDEWAY+1,0,BRASS);
            }
        }
        a.box(-1,27,0,1,30,0,TEAL);
        a.put(0,28,0,SHINE);
        a.put(0,31,0,BRASS);
        a.post(0,32,0,33,DARK_OAK_FENCE);
        a.put(0,34,0,LANTERN);
    }

    private static void station(Stonework p,int i){
        int s=side(i),x=platform(i),z=stop(i).z,zSign=stop(i).stairs();
        int first=x+(s<0?-2:-1),last=first+3;
        // Chamfered stone arcade with an open front and both side aisles.
        // All doors face the track. The old warehouse entrance stays clear.
        p.box(first,Y-1,z-5,last,Y-1,z+5,TEAL);
        p.box(first,Y,z-5,last,Y,z+5,CREAM);
        for(int j=-5;j<=5;j++){
            p.put(board(i),Y,z+j,j%2==0?BRASS:WHITE);
            p.put(x+s*2,Y+1,z+j,DARK_OAK_FENCE);
            p.put(x+s*2,Y+6,z+j,OAK);
            if(abs(j)==4 || j==0){
                p.post(x+s*2,Y+1,z+j,Y+7,TEAL);
                p.put(x+s*2,Y+2,z+j,GOLD);
                p.put(x+s*2,Y+5,z+j,BOND);
                if(j!=0){
                    p.post(board(i),Y+1,z+j,Y+5,OAK);
                    p.put(board(i),Y+2,z+j,BRASS);
                }
            }
            if(abs(j)>2)p.put(board(i),Y+1,z+j,DARK_OAK_FENCE);
        }
        for(int j=-5;j<=5;j++)for(int k=-1;k<=2;k++){
            p.put(x+s*k,Y+(k==-1?5:6),z+j,j%3==0?BOND:k==-1?TEAL:MINT);
            if(k==1 && j%3==0)p.lamp(x+s,Y+5,z+j,1,false);
        }
        for(int j:SIDES){
            int foot=z+4*j;
            for(int xx:new int[]{x-s,x+s*2}){
                p.post(xx,1,foot,13,TEAL);
                p.put(xx,1,foot,LOW);
                p.put(xx,2,foot,WHITE);
                p.put(xx,4,foot,MINT);
                p.put(xx,9,foot,GOLD);
                p.put(xx,12,foot,BOND);
            }
            p.across(first,11,foot,last,WHITE);
            p.lamp(x,10,foot,2,false);
            p.rib(x-s,9,foot,x-s,13,z+j,TEAL);
            if(j!=zSign)p.across(first,Y+1,z+5*j,last,DARK_OAK_FENCE);
        }
        // A straight flight down each platform. The outer stringers are
        // kept outside the walkable treads.
        for(int n=1;n<=14;n++){
            int ht=15-n,w=z+(n+5)*zSign;
            for(int dx:new int[]{0,s}){
                if(ht>1)p.put(x+dx,ht-1,w,ht%3==0?BOND:CREAM);
                p.stair(x+dx,ht,w,dx==0?SMOOTH_QUARTZ_STAIRS:SMOOTH_SANDSTONE_STAIRS,zSign>0?NORTH:SOUTH);
            }
            for(int dx:new int[]{-s,2*s}){
                p.post(x+dx,max(ht-2,1),w,ht,TEAL);
                p.put(x+dx,ht,w,n%4==0?BRASS:PALE);
                p.put(x+dx,ht+1,w,DARK_OAK_FENCE);
                if(n%5==2)p.post(x+dx,1,w,ht-1,MINT);
                if(n==2 || n==7 || n==12)p.put(x+dx,ht+2,w,LANTERN);
            }
        }
        p.put(x,Y,z,SHINE);
        p.put(board(i),Y+1,z+1,SKY);
        p.put(board(i),Y+1,z+2,GOLD);
        p.put(board(i),Y+2,z+2,BELL);
        p.put(x+s,Y+1,z-2,BARREL);
        p.put(x+s,Y+2,z-2,LANTERN);
        // The public clock, reading stand and ticket booth below.
        p.put(x+s,1,z-3,TEAL);
        for(int j=-2;j<=2;j++){
            p.put(board(i),1,z+j,j==0?CHISELED_QUARTZ_BLOCK:OAK);
            p.put(x+s*2,1,z+j,BOND);
            p.put(x+s*2,2,z+j,j%2==0?OAK:BOOKSHELF);
            p.put(x+s*2,3,z+j,j%2==0?CREAM:HONEY);
            for(int k=-1;k<=2;k++)p.put(x+k*s,5+(k==0 || k==1?1:0),z+j,MINT);
            if(abs(j)==2){
                p.post(board(i),2,z+j,5,TEAL);
                p.put(board(i),4,z+j,BRASS);
            }
        }
        p.put(board(i),2,z-1,LANTERN);
        p.put(x,6,z,SHINE);
        p.put(x,7,z,GOLD);
    }

    private static void lantern(Stonework p,int x,int z){
        p.put(x,1,z,NIGHT);
        p.put(x,2,z,TEAL);
        p.post(x,3,z,6,DARK_OAK_FENCE);
        p.put(x,7,z,GOLD);
        p.put(x,8,z,LANTERN);
    }

    private static void planter(Stonework p,int x,int z){
        p.box(x-1,1,z-1,x+1,1,z+1,TEAL);
        p.box(x-1,2,z-1,x+1,2,z+1,WHITE);
        p.put(x,2,z,MOSS_BLOCK);
        p.post(x,3,z,5,STRIPPED_OAK_LOG);
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)for(int y=4;y<=8;y++){
            int r=i*i+j*j+(6-y)*(6-y);
            if(x+i>500 || r>6 || i==0 && j==0 && y<6)continue;
            p.leaf(x+i,y,z+j,floorMod(i*13+7*j+y*5+z,6)==0?FLOWERING_AZALEA_LEAVES:
                (y<6?OAK_LEAVES:AZALEA_LEAVES));
        }
        for(int j:SIDES)for(int i:SIDES){
            p.put(x+i,3,z+j,i==j?POTTED_DANDELION:POTTED_AZURE_BLUET);
        }
    }

    private static void truck(Stonework q,int z){
        q.box(-2,1,-1,2,1,1,SPRUCE_PLANKS);
        for(int s:SIDES)for(int h:SIDES){
            q.post(s*2,1,h,4,OAK);
            q.put(s*2,3,h,BRASS);
        }
        q.put(-1,2,0,BARREL);
        q.put(-1,2,-1,BARREL);
        q.put(1,2,-1,abs(z)==44?LOOM:BARREL);
        q.put(1,2,0,LANTERN);
        for(int i=-2;i<=2;i++)for(int j=-1;j<=1;j++)
            q.put(i,j==0?5:4,j,i%2==0?WOOL.white():z<0?WOOL.cyan():WOOL.orange());
    }

    private static void passage(Stonework p,int s){
        int z=120*s;
        // All four walls remain part of their own warehouse. The
        // picture sits in a shallow frame between their end windows.
        for(int bank:SIDES){
            int wall=bank>0?135:s>0?112:105;
            int front=-s*bank;
            var a=p.facade(518,1,wall*s,front>0?SOUTH:NORTH);
            for(int i:SIDES){
                for(int k:new int[]{5,11}){
                    a.post(i*k,1,1,17,LOW);
                    a.post(i*k,2,1,16,OAK);
                    for(int y:new int[]{2,8,16})a.put(i*k,y,1,y==2?PALE:BRASS);
                }
                for(int level:new int[]{0,9}){
                    var ledge=a.facade(i*8,level,1,SOUTH);
                    ledge.across(-2,2,0,2,BOND);
                    ledge.across(-2,7,0,2,CREAM);
                    for(int w=-2;w<=2;w++){
                        ledge.put(w,7,1,w%2==0?TEAL:WHITE);
                        ledge.put(w,6,2,w%2==0?TEAL:WHITE);
                        ledge.put(w,2,1,SPRUCE_PLANKS);
                        ledge.leaf(w,3,1,w%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                        if(w%2!=0)ledge.put(w,4,1,s>0?POPPY:CORNFLOWER);
                    }
                }
            }
            for(int y:new int[]{2,15})a.across(-5,y,1,5,WHITE);
            a.box(-4,3,1,4,14,1,SEA);
            for(int i=-4;i<=4;i++){
                a.put(i,1,2,LOW);
                a.put(i,15,2,GOLD);
                a.put(i,16,1,abs(i)==4?BRASS:CREAM);
                if(i%3==0)a.put(i,2,2,LANTERN);
            }
            a.put(0,9,1,SHINE);
            a.across(-11,17,1,11,WHITE);
        }
        // Two portals leave twelve clear lanes along the route to the pier.
        for(int xx:new int[]{504,532}){
            var q=p.facade(xx,1,z,WEST);
            for(int f:SIDES){
                int col=f*7;
                q.box(col-1,1,-1,col+1,2,1,LOW);
                q.box(col-1,3,-1,col+1,3,1,BOND);
                q.post(col,4,0,17,TEAL);
                for(int u:SIDES){
                    q.post(col+u,4,0,14,WHITE);
                    q.put(col+u,6,0,COPPER);
                    q.put(col+u,13,0,LIT);
                    q.put(col,4,u,BRASS);
                    q.put(col,14,u,BRASS);
                    q.post(col,5,u,13,MINT);
                    q.put(col,11,u*2,OAK);
                    q.lamp(col,10,u*2,2,false);
                }
                q.put(col,17,0,GOLD);
                q.put(col,18,0,LANTERN);
            }
            for(int i=-7;i<=7;i++){
                int h=16-(int)round(6*(1-sqrt(max(0.,1-i*i/49.))));
                q.put(i,h,0,TEAL);
                q.put(i,h+1,0,BOND);
                q.put(i,h+2,0,COPPER);
                if(abs(i)<=2)q.put(i,h+3,0,abs(i)==2?BRASS:TEAL);
            }
            q.put(0,17,0,SHINE);
            q.put(0,20,0,GOLD);
        }
        for(int x=502;x<=534;x++){
            for(int k=-5;k<=5;k++){
                int y=abs(k);
                p.put(x,1,z+k,y==5?MINT:y==4?LOZENGE:x%6==0?BOND:PALE);
            }
        }
    }
}
