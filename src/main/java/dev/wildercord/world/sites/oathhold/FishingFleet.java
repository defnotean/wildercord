package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.world.sites.oathhold.FisherRegister.Dory;
import java.util.List;

/** Small day boats in the lee of the tall ships. The long gangways leave
 * the broad two-way passage between the ends of the piers and the bows. */
final class FishingFleet {
    private FishingFleet(){}
    static final CivicPlan PLAN=new CivicPlan(FishingFleet::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(564,-209,798,209))return;
        PLAN.place(c);
        for(var d:FisherRegister.DOCKS){
            c.lecternBook(d.X(4),2,d.Z(10),d.sign()>0?EAST:WEST,d.name(),"Morning sale",List.of(catchNote(d)));
        }
    }

    private static String catchNote(Dory d){
        return switch(d.name()){
            case "Pennyweight" -> "One bream. The clerk in Herring Hall put a copper penny under the scale again. I gave the fish to the woman who sets the fires at the baths.";
            case "Three Jars" -> "First jar of roe to the Marlin, second to my brother in the net tower. The third is for whoever brings back my good gloves. Both gloves.";
            case "Minnow" -> "Caught nothing but a length of chain. Three links, rubbed bright in the middle. I left it with the woman who tends the lamp at the sea gate.";
            case "Tiller" -> "Twelve flatfish under the ice. I count eleven now. You can tell the cook to stop feeding that grey cat.";
            case "Painted Ear" -> "My little boy drew the fish on the door at the hall. They made it in gold and gave him the paper back. He takes it everywhere.";
            case "Smoky Hut" -> "No herring until the wind turns. Sent my two lads to the yard for work. They came back proud as kings with a pair of calluses each.";
            case "Spare Boot" -> "My father's old boot came up with the cod. He left it on the quay the morning the bell rang. Still got half a heel on it.";
            case "The Richer Sister" -> "Four baskets for the north bank. Half the price to my sister for mending the sail. She charged me two fish for the thread, too.";
            case "One Eye" -> "A rope with a blue strand means the people in the yard twisted it. They promised me it would outlive the boat. I am trying to prove them wrong.";
            case "Ruby's Breakfast" -> "Ruby is five today. Tomorrow I sell again. Today we have trout and look out from the top floor of the sail loft and count roofs.";
            default -> throw new IllegalArgumentException(d.name());
        };
    }

    private static void build(Stonework world){
        for(var d:FisherRegister.DOCKS){
            var p=world.facade(d.x(),0,d.z(),d.sign()>0?SOUTH:NORTH);
            Block paint=switch(d.cut()){
                case 0 -> WOOL.red();
                case 1 -> WOOL.orange();
                case 2 -> WOOL.cyan();
                case 3 -> WOOL.blue();
                default -> WOOL.yellow();
            };
            Block hull=d.cut()==2?MANGROVE_PLANKS:d.cut()==3?OAK_PLANKS:SPRUCE_PLANKS;
            berth(p,d,paint);
            ShipColours.fishLine(p,209-Math.abs(d.z()),paint);
            hull(p,d,hull,paint);
            sail(p,d,paint);
        }
    }

    private static void berth(Stonework p,Dory d,Block color){
        int end=209-Math.abs(d.z());
        for(int v=-2;v<=end;v++){
            p.across(4,0,v,7,DARK_OAK_WOOD);
            p.across(4,1,v,7,v%5==0?STRIPPED_OAK_WOOD:SPRUCE_PLANKS);
            for(int u:new int[]{4,7}){
                if(v%7==0 || v==-2){
                    p.post(u,-7,v,2,STRIPPED_SPRUCE_LOG);
                    p.put(u,3,v,v%14==0?LANTERN:OAK_FENCE);
                }else if(u==7 || v<0 || v>3 && v<9)p.put(u,2,v,DARK_OAK_FENCE);
            }
        }
        p.put(4,2,0,AIR);
        p.put(4,3,0,AIR);
        p.box(7,0,7,10,1,14,OAK_PLANKS);
        for(int v:new int[]{7,14}){
            for(int u:new int[]{7,10}){
                p.post(u,-7,v,6,STRIPPED_DARK_OAK_WOOD);
                p.put(u,3,v,BRASS);
            }
            p.across(7,6,v,10,DARK_OAK_WOOD);
            for(int u=7;u<=10;u++)p.put(u,6,v+Integer.signum(v-10),u%2==0?color:WOOL.white());
        }
        for(int u=7;u<=10;u++)p.along(u,7,7,14,u%2==0?color:WOOL.white());
        for(int u:new int[]{6,11}){
            p.along(u,6,7,14,DARK_OAK_PLANKS);
            p.along(u,7,7,14,u==6?color:WOOL.white());
        }
        p.post(9,2,8,3,BARREL);
        p.put(9,4,8,LANTERN);
        p.along(9,2,9,12,d.cut()%2>0?SMOKER:BARREL);
        p.put(9,3,10,d.cut()%2>0?FLOWER_POT:PACKED_ICE);
        p.put(9,3,12,d.cut()%2>0?POTTED_BROWN_MUSHROOM:DRIED_KELP_BLOCK);
        p.put(9,2,13,CRAFTING_TABLE);
        p.lamp(8,6,11,2,false);
        p.put(4,2,9,BARREL);
        p.put(4,3,9,LANTERN);
        for(int v=16;v<end;v+=7){
            p.put(4,2,v,BARREL);
            p.put(4,3,v,v%2==0?HAY_BLOCK:DRIED_KELP_BLOCK);
        }
    }

    private static void hull(Stonework p,Dory d,Block wood,Block paint){
        // The gunwales meet at the high stem. Seats and the landing are
        // level with the dock, leaving a clear way down the starboard side.
        for(int v=-11;v<=9;v++){
            int r=v< -5?3-(-5-v)/2:v>6?2:3;
            int lip=v< -7 || v>=8?2:1;
            p.across(-r,-1,v,r,DARK_OAK_PLANKS);
            int b=Math.max(0,r-1);
            p.across(-b,-2,v,b,wood);
            p.across(-r,0,v,r,wood);
            p.across(-r,1,v,r,v%3==0?STRIPPED_OAK_LOG:OAK_PLANKS);
            for(int s:SIDES){
                p.put(r*s,0,v,v%7==0?BRASS:paint);
                p.post(r*s,1,v,lip,DARK_OAK_WOOD);
                if(v< -7 || v>=8)p.put(r*s,lip+1,v,paint);
                else if(v<-1 || v>=3 || s<0)p.ledge(r*s,2,v,SPRUCE_SLAB);
            }
        }
        p.post(0,-1,-11,4,STRIPPED_DARK_OAK_WOOD);
        p.rib(0,3,-11,0,5,-15,STRIPPED_SPRUCE_WOOD);
        p.put(0,6,-15,LANTERN);
        p.post(0,-2,10,3,MANGROVE_WOOD);
        p.along(0,3,7,10,DARK_OAK_FENCE);
        p.across(-2,2,7,2,SPRUCE_PLANKS);
        for(int s:SIDES){
            p.put(2*s,3,7,LANTERN);
            p.stair(s,2,6,SPRUCE_STAIRS,SOUTH);
            p.put(2*s,2,4,BARREL);
            p.put(2*s,3,4,s<0?HAY_BLOCK:DRIED_KELP_BLOCK);
        }
        if(d.cut()==1 || d.cut()==4){
            for(int u:new int[]{-2,2}){
                p.post(u,2,3,5,SPRUCE_FENCE);
                p.post(u,2,6,5,SPRUCE_FENCE);
            }
            p.box(-2,6,3,2,6,6,WHITE);
            for(int i=-2;i<=2;i+=2)p.along(i,6,3,6,paint);
        }else{
            p.put(-1,2,3,COMPOSTER);
            p.put(-2,2,2,CRAFTING_TABLE);
        }
        p.put(-2,2,-6,BARREL);
        p.put(-2,2,-5,PACKED_ICE);
        p.put(0,2,-8,BARREL);
        p.along(-3,3,-4,1,OAK_FENCE);
        for(int u:new int[]{-3,-4}){
            for(int v=-4;v<=0;v++){
                if(v%2==0)p.put(u,u==-3?3:2,v,WOOL.white());
                if(u==-4)p.put(u,1,v,v%2==0?COBWEB:OAK_FENCE);
            }
        }
        p.across(-4,2,0,-3,wood);
        p.across(-4,2,-4,-3,wood);
        p.put(-4,3,0,LANTERN);
        p.rib(-3,3,4,-5,1,7,STRIPPED_OAK_WOOD);
    }

    private static void sail(Stonework p,Dory d,Block paint){
        int h=d.spar();
        p.post(0,1,-3,h,STRIPPED_SPRUCE_LOG);
        p.put(0,h+1,-3,LIT);
        p.across(1,h,-3,4,paint);
        p.across(1,h-1,-3,3,paint);
        int breadth=h/3+1;
        int hem=6;
        if(d.cut()==2){
            // A furled mainsail and a single narrow jib.
            p.across(-6,h-4,-3,6,STRIPPED_OAK_WOOD);
            for(int x=-5;x<=5;x++){
                int r=Math.abs(x);
                p.post(x,h-6-r%2,-3,h-5,x%3==0?paint:WOOL.white());
                if(r%3==1)p.along(x,h-6,-4,-2,BRASS);
            }
            for(int s:SIDES)p.rib(s*5,h-7,-3,s*2,3,-3,SPRUCE_FENCE);
        }else{
            // Wind pushes the belly out between foot and peak. Stitch
            // each successive panel back to the one before it.
            int last=-3;
            for(int y=h-2;y>=hem;y--){
                double t=(h-2-y)/(double)(h-2-hem);
                int w=1+(int)Math.round((breadth-1)*Math.pow(t,d.cut()==3?.67:.91));
                int v=-3-(int)Math.round(2.1*Math.sin(Math.PI*t));
                for(int i=1;i<=w;i++){
                    boolean stripe=switch(d.cut()){
                        case 0 -> i==1 || i==w;
                        case 1 -> i%4>=2;
                        case 3 -> (y+2*i)%7>=4;
                        default -> y<hem+2 || i%4<2;
                    };
                    p.along(-i,y,Math.min(last,v),Math.max(last,v),stripe?WOOL.white():paint);
                }
                p.along(-1,y,v,-3,WOOL.white());
                last=v;
            }
            p.across(-breadth-1,hem-1,-3,0,STRIPPED_OAK_WOOD);
            p.rib(-breadth,hem-1,-3,-3,3,3,SPRUCE_FENCE);
        }
        if(d.cut()==0 || d.cut()==3)return;
        for(int v=-13;v<-4;v++){
            int top=6+(h-9)*(v+13)/9;
            int u=v< -11 || v> -7?0:1;
            p.post(u,6,v,top,(v+13)%5==2?paint:WOOL.white());
            if(v==-11 || v==-6)p.post(1-u,6,v,top,WOOL.white());
        }
        p.rib(0,h-2,-3,0,6,-14,SPRUCE_FENCE);
    }
}
