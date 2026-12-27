package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.aura.world.AuraWorld;
import net.minecraft.core.Direction;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Tournament of the Unfinished Round. The four gates, all eight flights,
 * the galleries and fighting floor can be crossed without a jump. */
final class TournamentGround {
    static final int CENTER_X=-612;
    static final Block CRIMSON=WOOL.red(), SHADOW=RED_NETHER_BRICKS;
    static final CivicPlan PLAN=new CivicPlan(TournamentGround::build);
    private TournamentGround(){}

    static void place(OathholdCanvas c){
        if(!c.intersects(CENTER_X-77,-82,CENTER_X+77,82))return;
        PLAN.place(c,CENTER_X,0,0);
        c.chest(CENTER_X+37,15,0,WEST,OathholdSites.LOOT_ARMORY,501L);
        c.lecternBook(CENTER_X+37,15,-3,WEST,"The Last Round","Halden, keeper of sand",List.of(
            "The prize was a year in the King's Guard. Red was two touches ahead. Blue had lost a tooth. When the bell went, Blue put his sword down. Red turned to me. I told her to finish it.",
            "She used her sword to cut the awnings down. Ask at the harbor who came ashore that night wrapped in red. I still owe her a year's wages."));
        c.lecternBook(CENTER_X-38,15,2,EAST,"A Red Thread","Nessa, second to Blue",List.of(
            "Whoever sawed the top off my blue pole, thank you. It makes a better crutch than a standard. Meet me under the judges' box. I found the purse.",
            "Shall we split it? Half to the girl who rang early and half to the boy who lost his tooth. The two fools will probably try to give it to each other."));
        c.spawnMob(CENTER_X-46,1,3,AuraWorld.OATHBOUND_BLADE_CHAMPION,-90.0F,true);
        c.spawnMob(CENTER_X+46,1,-3,AuraWorld.OATHBOUND_BASTION,90.0F,true);
        c.spawnMob(CENTER_X-3,1,-46,AuraWorld.OATHBOUND_HALBERDIER,0.0F,true);
    }

    private static void build(Stonework p){
        for(int z=-77;z<=77;z++)for(int x=-77;x<=77;x++){
            double r=Math.hypot(x,z);
            if(r<34){sand(p,x,z,r);continue;}
            if(r>=77)continue;
            double arc=Math.atan2(z,x)*16/Math.PI;
            double w=Math.abs(arc-Math.rint(arc))*11;
            int bay=(int)Math.rint(arc);
            int course=(int)r;
            Block k=course==54 || course==61 || course==74?DARK:
                course==38 || course==46 || course==60 || course==73?PALE:
                w>5 && course%3==0?BRASS:(x+z)%6==0?MID:ASHLAR;
            p.put(x,0,z,k);
            if(r<48)stands(p,x,z,course,w,bay);
            if(r>=47 && r<58)upper(p,x,z,course,w);
            if(r>=54 && r<61)arcades(p,x,z,course,w);
            if(r>=43 && r<61)awning(p,x,z,r,w,bay);
        }
        for(int k=0;k<32;k++)bay(p,k);
        for(Direction d:FACES){
            var gate=p.facade(0,0,0,d);
            TournamentGate.draw(gate,d);
            TournamentYard.vendors(gate,d);
        }
        TournamentYard.camp(p);
    }

    private static void sand(Stonework p,int x,int z,double r){
        int a=Math.abs(x),b=Math.abs(z);
        double bearing=Math.atan2(z,x);
        double spoke=Math.abs(Math.cos(bearing*4));
        boolean ray=r<6+spoke*13 && Math.abs(Math.sin(bearing*4))*r<3;
        Block btm=r<2?GOLD:r<4?MID:r<5?BRASS:
            r>=32?CUT_SANDSTONE:r>=31?SMOOTH_SANDSTONE:
            r>25 && r<26?DYED_TERRACOTTA.yellow():r>22 && r<25 && spoke>.98?BRASS:
            ray && r<13?spoke>.96?TERRACOTTA:DYED_TERRACOTTA.yellow():SAND;
        // Eight lamps flush with each court. The circles must also
        // light a player's challenge once the painted fish withdraw.
        int row=Math.min(b,Math.abs(b-15));
        if((a==2 && row==2) || (a+row==5 && Math.min(a,row)==0))btm=LIT;
        else if((a==2 && (row==1 || row==3)) || (row==2 && (a==1 || a==3)))btm=BRASS;
        else if((a+row==5 && Math.min(a,row)==1) || (a+row==6 && Math.min(a,row)==0))
            btm=SMOOTH_SANDSTONE;
        if(a<=1 && b<=1)btm=GOLD;
        p.put(x,0,z,btm);
    }

    private static void stands(Stonework p,int x,int z,int n,double w,int bay){
        Direction back=Math.abs(x)>Math.abs(z)?(x<0?WEST:EAST):(z<0?NORTH:SOUTH);
        if(n>=40 && n<=42 && Math.min(Math.abs(x),Math.abs(z))>10){
            p.post(x,7,z,8,LOW);
            // Carry the chalk aisles over the last riser into the
            // middle gallery, where the eight public flights meet.
            if(n==40 && (w>4.13 || w<1.08))p.stair(x,9,z,QUARTZ_STAIRS,back);
            else p.put(x,9,z,n==40?(w<1.85?LIT:BRASS):n==41?MID:PALE);
            return;
        }
        int y=n-31;
        if(n<36){
            p.post(x,1,z,3,n==34?LOW:MID);
            p.put(x,2,z,w<.6 && n==34?LIT:w>4.6?BOND:ASHLAR);
            p.put(x,3,z,w>4.6?GOLD:BOND);
            return;
        }
        // Split tiers of dark wood between chalk steps. Leave the
        // passage under the benches open from one gate to the next.
        if(y<8 || w>=4.6 && n<=40)p.post(x,1,z,y-2,ASHLAR);
        p.put(x,y-2,z,LOW);
        p.put(x,y-1,z,w>=4?BOND:y%4==0?SHADOW:DARK_OAK_PLANKS);
        if(w<.85 || w>4.5)
            p.stair(x,y,z,w>4.5?QUARTZ_STAIRS:POLISHED_DIORITE_STAIRS,back);
        else
            p.stair(x,y,z,bay%2==0?MANGROVE_STAIRS:CHERRY_STAIRS,back);
    }

    private static void upper(Stonework p,int x,int z,int n,double w){
        if(n>=48 && n<=57){
            p.put(x,15,z,n==48 || n==57?BOND:LOW);
            p.put(x,16,z,n==48 || n==56?PALE:n==52?BRASS:MID);
        }
        if(n>47 && n<=57){
            p.put(x,25,z,w>4.3?DARK_OAK_LOG:DARK_OAK_PLANKS);
            p.put(x,26,z,n==48?BOND:n==56?GOLD:BIRCH_PLANKS);
        }
        if(n==47){
            p.put(x,25,z,SHADOW);
            p.put(x,26,z,BRASS);
            p.put(x,27,z,w<.8?CHISELED_QUARTZ_BLOCK:BIRCH_FENCE);
        }
        if(n==57)p.put(x,27,z,w>4?GOLD:BOND);
        if(w<.54 && n==51){
            p.put(x,15,z,LIT);
            p.put(x,25,z,LIT);
        }
    }

    private static void arcades(Stonework p,int x,int z,int n,double w){
        boolean shaft=w>=4.1, open=w<3.15;
        if(n==55 || n==56 || n==57){
            int lift=(int)Math.round(Math.sqrt(Math.max(0,1-w*w/19))*5);
            int y=shaft?1:9+lift;
            p.post(x,y,z,14,n==56?ASHLAR:MID);
            if(n==57){
                p.put(x,y,z,w<.65?GOLD:WHITE);
                if(y+1<15)p.put(x,y+1,z,BOND);
            }
            if(shaft)p.post(x,1,z,9,n==57?QUARTZ_PILLAR:PALE);
            p.put(x,15,z,PALE);
            p.put(x,16,z,BOND);
            p.put(x,17,z,open?POLISHED_DIORITE:LOW);
            int high=shaft?18:21+(int)Math.round(.78*lift);
            p.post(x,high,z,25,shaft?QUARTZ_PILLAR:PALE);
            if(n==57)p.put(x,high,z,w<.65?GOLD:WHITE);
            p.put(x,26,z,BOND);
        }
        if(n==58){
            if(shaft){
                p.post(x,1,z,26,BOND);
                for(int j:new int[]{1,2,8,9,14,16,21,24,25,26})
                    p.put(x,j,z,j==8 || j==24?GOLD:j==1?LOW:PALE);
            }
            for(int j:new int[]{14,15,16,25,26})p.put(x,j,z,j==15 || j==25?MID:BOND);
            if(!shaft)p.put(x,18,z,IRON_BARS);
        }
        if(n==59 && shaft){
            p.post(x,1,z,3,LOW);
            p.put(x,4,z,CHISELED_STONE_BRICKS);
            p.put(x,8,z,BOND);
            p.put(x,15,z,WHITE);
            p.put(x,25,z,WHITE);
        }
        if(n==54 && w>4.65)p.post(x,1,z,25,BOND);
    }

    // Hang each strip independently. A high seam carries the paired ropes,
    // and the cloth falls nearly a block toward the centre of each bay.
    private static void awning(Stonework p,int x,int z,double r,double w,int bay){
        if(Math.min(Math.abs(x),Math.abs(z))<7)return;
        double fold=Math.abs(r-54);
        int y=(int)Math.round(35+1.5*w/5.5-.29*fold+(r>54?.13*fold:0));
        boolean inner=r<44,outer=r>60,join=w>=4.9;
        Block color=w>4.1?SHADOW:bay%2==0?CRIMSON:CONCRETE.red();
        p.put(x,y,z,join?BRASS:inner || outer?CRIMSON:color);
        p.put(x,y-1,z,join?DARK_OAK_LOG:SHADOW);
        if(inner || outer){
            int low=y-(int)Math.round(4-w*.36);
            p.post(x,low,z,y-2,color);
            p.put(x,low,z,join?GOLD:BRASS);
        }
    }

    private static void bay(Stonework p,int k){
        double a=(k+.5)*Math.PI/16,centre=k*Math.PI/16;
        int x=(int)Math.round(Math.cos(a)*58);
        int z=(int)Math.round(Math.sin(a)*58);
        if(k%8!=0){
            int lx=(int)Math.round(Math.cos(centre)*52),lz=(int)Math.round(Math.sin(centre)*52);
            if(Math.min(Math.abs(lx),Math.abs(lz))>15){
                panier(p,lx,14,lz,6);
                p.lamp(lx,24,lz,4,false);
                p.lamp(lx,34,lz,5,false);
            }
        }
        if(Math.min(Math.abs(x),Math.abs(z))<10)return;
        Direction d=Math.abs(x)>Math.abs(z)?(x<0?WEST:EAST):(z<0?NORTH:SOUTH);
        int q=x+d.getStepX()*2,t=z+d.getStepZ()*2;
        if(k%2==0)banner(p.facade(q,0,t,d),0,24,1,2,17,BLUE);
        else flambeau(p,q,1,t);
        p.post(x,27,z,35,STRIPPED_DARK_OAK_LOG);
        p.put(x,31,z,GOLD);
        mast(p,x,36,z,4,false);
        int xx=(int)Math.round(Math.cos(a)*47),zz=(int)Math.round(Math.sin(a)*47);
        p.post(xx,17,zz,34,DARK_OAK_LOG);
        for(int y:new int[]{17,23,25,27,32})p.put(xx,y,zz,y==27 || y==32?GOLD:BOND);
        p.rib(x,35,z,xx,33,zz,DARK_OAK_LOG);
        p.rib(xx,31,zz,(int)Math.round(43*Math.cos(a)),33,(int)Math.round(43*Math.sin(a)),GOLD);
        int u=(int)Math.round(34*Math.cos(a)),v=(int)Math.round(34*Math.sin(a));
        if(k%2==0)flambeau(p,u,3,v);
        else p.post(u,4,v,5,DIORITE_WALL);
    }
}
