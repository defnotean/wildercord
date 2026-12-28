package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.FairDay;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class FairEvening {
    private FairEvening(){}
    private static final Identifier MAT=Wildercord.id("textures/entity/aura/haze.png");
    private static final FairDay[] SHOWS=FairDay.values();

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || mc.player==null)return;
        PocketPlayer.submit(context,mc,MAT);
        BasketCat.pack(context,mc,MAT);
        ShoulderDragon.submit(context,mc,MAT);
        LittleHull.submit(context,mc,MAT);
        WatchFleet.submit(context,mc,MAT);
        RaceSilk.submit(context,mc,MAT);
        ApplePress.throwsInFlight(context,mc,MAT);
        GardenView.shade(context,mc,MAT);
        RiverWatch.school(context,mc,MAT);
        if(level.dimension()!=Level.OVERWORLD)return;
        PocketStalls.submit(context,mc,MAT);
        SlackWater.submit(context,mc,MAT);
        KoiPool.line(context,mc,MAT);
        GuardLight.submit(context,mc,MAT);
        MusterStalls.sail(context,mc,MAT);
        FeatherShow.bells(context,mc,MAT);
        CraneFlight.takeoff(context,mc,MAT);
        TravellingWings.submit(context,mc,MAT);
        SailBench.submit(context,mc,MAT);
        Firelight.submit(context,mc);
        Swallow.submit(context,mc,MAT,level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        var gate=Playbill.gateView(mc.player);
        if(gate!=null){
            HighDrapes.submit(context,mc,gate,MAT);
            PostalCounter.submit(context,mc,gate,MAT);
            GuardRooms.submit(context,mc,gate,MAT);
            BellStriker.submit(context,mc,gate,MAT);
        }
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        var home=play.origin();
        FoundryView.submit(context,mc,home,MAT);
        MusterStalls.submit(context,mc,home,MAT);
        FeatherShow.submit(context,mc,home,MAT);
        CraneFlight.submit(context,mc,home,MAT);
        CopperLine.submit(context,mc,home,MAT);
        ApplePress.submit(context,mc,home,MAT);
        LetterLights.submit(context,mc,home,MAT);
        IslandWind.submit(context,mc,home,MAT);
        var tide=TideShow.of(mc.player);
        int weather=dev.wildercord.world.sites.oathhold.FirstRain.pages(mc.player);
        RainArches.submit(context,mc,home,MAT);
        SandWatch.submit(context,mc,home,MAT);
        ChampionsShow.submit(context,mc,home,MAT);
        GlassCourtyard.submit(context,mc,home,MAT);
        FourTides.submit(context,mc,home,MAT);
        SixKeelsView.submit(context,mc,home,MAT);
        WatchLoft.submit(context,mc,home,MAT);
        SailLoft.submit(context,mc,home,MAT);
        HerringLight.submit(context,mc,home,MAT);
        StreetKitchen.submit(context,mc,home,MAT);
        PaintedSwallows.submit(context,mc,home,MAT);
        ToyTheatre.submit(context,mc,home,MAT);
        SongSilk.submit(context,mc,home,MAT);
        ShopSigns.submit(context,mc,home,MAT);
        DryingLines.submit(context,mc,home,MAT);
        FogFlight.submit(context,mc,home,MAT);
        HighWaterMarks.submit(context,mc,home,MAT);
        KoiPool.submit(context,mc,home,MAT);
        Quintain.submit(context,mc,home,MAT);
        GardenView.submit(context,mc,home,MAT);
        LoftLights.submit(context,mc,home,MAT);
        RiverWatch.submit(context,mc,home,MAT);
        PostVista.submit(context,mc,home,MAT);
        BirdsongWalk.submit(context,mc,home,MAT);
        LaundryMorning.submit(context,mc,home,MAT);
        LoadingDay.submit(context,mc,home,MAT);
        MasqueStreetView.submit(context,mc,home,MAT);
        SwanPage.submit(context,mc,home,MAT);
        for(var fair:SHOWS){
            double x=home.getX()+fair.x+.5,y=home.getY(),z=home.getZ()+fair.z+.5;
            double dist=eye.distanceToSqr(x,y+20,z);
            if(dist>195*195 || !camera.cullFrustum.isVisible(new AABB(x-26,y,z-25,x+(fair==FairDay.ORGAN?57:26),y+88,z+25)))continue;
            var marker=home.offset(fair.x,fair.markerHeight(),fair.z+fair.markerSouth());
            if(!level.hasChunkAt(marker) || !level.getBlockState(marker).is(fair.markerBlock()))continue;
            boolean dark=Playbill.night(level.getOverworldClockTime());
            double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            double wash=t-dev.wildercord.world.sites.oathhold.PennyPost.washed(mc.player);
            double trip=t-dev.wildercord.world.sites.oathhold.LetterRun.start(mc.player);
            var desk=home.offset(fair.x-8,3,fair.z+15);
            boolean sign=level.hasChunkAt(desk) && level.getBlockState(desk).is(net.minecraft.world.level.block.Blocks.LANTERN);
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            int wedding=dev.wildercord.world.sites.oathhold.BlueThread.pages(mc.player);
            var vows=fair==FairDay.ORCHARD && dist<60*60?Procession.begin(context,mc.player,t,wedding):null;
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(MAT),(pose,buffer)->{
                var d=new FairPaint(pose,buffer);
                d.stallLight(dark);
                if(sign)WingedSeal.draw(d,t,trip,dist<65*65,dark);
                if(fair==FairDay.WHEEL)ShowWheel.draw(d,t,dist<80*80,dark);
                else if(fair==FairDay.ROOKERY)BlackBirds.post(d,t,dist<80*80,wash);
                else if(fair==FairDay.KETTLE)CopperMoth.boil(d,t,dist<80*80,dark);
                else if(fair==FairDay.KILNS)TeaSmoke.pots(d,t,dist<80*80,dark);
                else if(fair==FairDay.ORRERY)SunWorks.day(d,t,dist<93*93,dark);
                else if(fair==FairDay.STACKS)ShoreBones.archive(d,t,dist<94*94,dark);
                else if(fair==FairDay.LILY)LilyBloom.house(d,t,dist<90*90,dark);
                else if(fair==FairDay.ORGAN)PipeGallery.play(d,t,dist<100*100,dark);
                else if(fair==FairDay.LOOM)GoldenShuttle.draw(d,t,dist<88*88,dark);
                else if(fair==FairDay.SPICE)Empress.draw(d,t,dist<98*98,dark,wedding);
                else if(fair==FairDay.CAKE)WeddingSwans.draw(d,t,dist<95*95,dark);
                else if(fair==FairDay.ORCHARD)HangingFruit.draw(d,t,dist<89*89,dark);
                else if(fair==FairDay.SHELL)Nautilus.draw(d,t,dist<98*98,dark);
                else if(fair==FairDay.REEF)SunReef.draw(d,t,dist<92*92,dark);
                else if(fair==FairDay.BELL)DeepBrass.draw(d,t,dist<86*86,dark);
                else if(fair==FairDay.KOI)SilkComet.draw(d,t,dist<105*105,dark);
                if(dist<58*58)RainSigns.draw(fair,d,t,weather);
                tide.draw(fair,d,t,dist<89*89);
                if(dist<45*45)Procession.story(fair,d,t,wedding);
                if(vows!=null)vows.ribbons(d);
            });
            stack.popPose();
        }
    }
}
