package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.oathhold.LostMail.Loft;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.LostMail.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class RoofPostTest extends FleetWalk {
    private ServerPlayer reader(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private static final int[] REPLY={2,0,3,1};
    @Override protected int delay(boolean first){return first?114:21;}
    @Override protected int distance(){return 10;}
    private static final InteractionHand HAND=InteractionHand.MAIN_HAND;

    private void send(Loft h,boolean reply,boolean ride){
        var p=reader();
        int x=h.boxX(),y=h.boxY(),z=h.boxZ(),s=h.turn();
        p.teleportTo(level,x+.5,169+y-1,z+.5-s,Set.of(),s==1?0:180,0,false);
        p.setShiftKeyDown(reply);
        var inv=p.getInventory();
        if(ride){
            int slot=-1;
            for(int i=0;i<9;i++)if(inv.getItem(i).is(Items.FEATHER))slot=i;
            check(slot>=0,"no feather");
            inv.setSelectedSlot(slot);
        }
        var box=new BlockPos(x,169+y,z);
        var hit=new BlockHitResult(Vec3.atCenterOf(box),s==1?Direction.NORTH:Direction.SOUTH,box,false);
        var result=UseBlockCallback.EVENT.invoker().interact(p,level,HAND,hit);
        p.setShiftKeyDown(false);
        check(result==InteractionResult.SUCCESS,h.bird()+" "+result);
    }

    private void puzzle(int ward){
        var p=reader();
        p.setGameMode(GameType.SURVIVAL);
        var inv=p.getInventory();
        inv.setSelectedSlot(8);
        check(p.getMainHandItem().isEmpty(),"occupied hand "+p.getMainHandItem());
        int before=p.totalExperience;
        int base=ward*4;
        var right=OFFICES.get(base+REPLY[ward]);
        send(right,true,false);
        check(HighLetters.read(HighLetters.letters(p),ward)==0,"early answer");
        for(int i=0;i<4;i++){
            var h=OFFICES.get(base+i);
            send(h,false,false);
            send(h,false,false);
            check(HighLetters.read(HighLetters.letters(p),ward)==i+1,"read "+i);
        }
        send(OFFICES.get(base+(REPLY[ward]+1)%4),true,false);
        check(!HighLetters.delivered(HighLetters.letters(p),ward),"wrong address");
        send(right,true,false);
        send(right,true,false);
        check(HighLetters.delivered(HighLetters.letters(p),ward),"missing reply");
        check(p.totalExperience-before==118+(ward==3?140:0),"experience "+(p.totalExperience-before));
        p.setGameMode(GameType.SPECTATOR);
        System.out.println("POST "+ward+" "+right.bird()+" 4/4 returned. XP "+p.totalExperience);
    }

    private void street(int ward,int x0,int z0,int x1,int z1){
        var first=OFFICES.get(4*ward);
        var street=new CityFootpath(level,169,x0,z0,x1,z1).from(first.x(),1,first.z());
        int n=0;
        for(var h:OFFICES.subList(4*ward,4*ward+4)){
            street.steps(h.x(),h.top()+1,h.z());
            street.steps(h.boxX(),h.top()+1,h.z());
            int u=Math.floorDiv(h.x(),48)*48+24,v=h.z()-2*h.turn();
            for(int j=-6;j<=6;j++)street.steps(u+j,6,v);
            check(at(h.boxX(),h.boxY(),h.boxZ()).is(DARK_OAK_SLAB),"perch "+h.bird());
            check(at(h.boxX(),h.boxY()-1,h.boxZ()).is(GILDED_BLACKSTONE),"base "+h.bird());
            book(h.boxX()-h.turn(),h.boxY()-1,h.boxZ(),3);
            check(at(h.boxX()-h.turn(),h.boxY(),h.boxZ()).isAir(),"blocked book "+h.sign());
            for(int j=5;j<=8;j++)for(int y=1;y<=2;y++)
                check(at(h.x()+h.turn()*j,h.boxY()+y,h.boxZ()).isAir(),"exit "+h.bird());
            check(at(h.x()-4*h.turn(),8,h.z()+h.turn()*(h.depth()+2)).is(WOOL.red()),"stamp");
            n++;
        }
        System.out.println("POST "+ward+" checked "+n+" upper rooms, letters, flights and links");
    }

    private void district(int ward,int x0,int z0,int x1,int z1){
        place("post"+ward,x0,z0,x1,z1,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            if(ward==0)OathholdLaw.registerCityNow(level,0,169,0);
            street(ward,x0,z0,x1,z1);
        });
        var first=OFFICES.get(4*ward);
        view("crowns",first.x()+14,56,first.z()+46,first.x(),11,first.z());
        for(int i=0;i<4;i++){
            var h=OFFICES.get(4*ward+i);
            int x=h.x(),z=h.z(),s=h.turn(),y=h.top()+1;
            view(i+"_top",x-11*s,y+19,z+s*17,x,y+7,z);
            loaded(h.boxX(),h.boxY()-1,h.boxZ());
            view(i+"_face",x+8*s,y+18,z+16*s,x,y+9,z);
            view(i+"_lane",x-2*s,6,z+(h.depth()+7)*s,x-2*s,9.1,z+s*(h.depth()+2));
            view(i+"_desk",x-.75*s,y+2.78,z-2.16*s,x+4*s,y+2.4,z+s);
            view(i+"_bird",h.boxX()-1.02*s,h.boxY()+1.182,h.boxZ()-1.02*s,
                h.boxX(),h.boxY()+.907,h.boxZ());
            view(i+"_low",h.boxX()-.33*s,h.boxY()+.927,h.boxZ()-1.33*s,
                h.boxX(),h.boxY()+.912,h.boxZ());
            if(i==1 || i==3){
                int u=Math.floorDiv(x,48)*48+24,k=z-2*s;
                view(i+"_join",u,4,k+s*11,u,8,k);
                view(i+"_pass",u-4.5,8,k,u+5,8,k);
            }
        }
        world.getServer().runCommand("execute as @p run adventurer post");
        server(()->puzzle(ward));
    }

    private void ride(){
        var p=reader();
        p.setGameMode(GameType.SURVIVAL);
        var inv=p.getInventory();
        check(inv.countItem(Items.FEATHER)==16,"feathers");
        check(inv.countItem(Items.DIAMOND_BOOTS)==1,"shoes");
        check(inv.countItem(Items.NAUTILUS_SHELL)==8,"shells");
        var source=OFFICES.get(13);
        var target=OFFICES.get(9);
        send(source,false,true);
        check(p.getBlockX()==source.boxX(),"ride without consent");
        var blocked=BlockPos.containing(pos(target.x(),target.boxY()-1,target.z()));
        check(level.getBlockState(blocked).isAir(),"landing was never free");
        level.setBlock(blocked,STONE.defaultBlockState(),2);
        send(source,true,true);
        check(p.getBlockX()==source.boxX(),"unsafe arrival");
        level.setBlock(blocked,AIR.defaultBlockState(),2);
        int[] route={13,9,1,5,13};
        for(int k=0;k<4;k++){
            send(OFFICES.get(route[k]),true,true);
            var h=OFFICES.get(route[k+1]);
            var stop=BlockPos.containing(pos(h.x(),h.boxY()-1,h.z()));
            check(p.blockPosition().equals(stop),"ride to "+h.bird()+" "+p.blockPosition()+" expected "+stop);
        }
        check(inv.countItem(Items.FEATHER)==16,"lost ticket");
        System.out.println("POST Four journeys returned home. Two refusals. Boots and sixteen feathers.");
    }

    @Override protected void record(){
        district(0,-410,-494,-277,-257);
        district(1,237,-451,431,-250);
        district(2,-540,230,-257,380);
        district(3,244,202,463,407);
        server(this::ride);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitTicks(35);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                var p=reader();
                check(HighLetters.complete(HighLetters.letters(p)),"lost mail");
                check(p.totalExperience==612 && p.getInventory().countItem(Items.DIAMOND_BOOTS)==1,"lost rewards");
                System.out.println("POST All letters, replies and boots survived reopening");
            });
        }
    }
}
