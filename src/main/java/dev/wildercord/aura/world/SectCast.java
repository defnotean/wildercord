package dev.wildercord.aura.world;

import java.util.List;
import java.util.Locale;

import static dev.wildercord.aura.world.SectRole.*;

/** A position on the rolls describes an individual, independent of
 * the office they hold. Roles and models have stable, separate names. */
public enum SectCast {
    NOVICE(SectRole.NOVICE,false,.905F,5),
    COPYIST(OUTER,true,.872F,11),
    ORCHARD(SectRole.NOVICE,false,.898F,8),
    SPRINTER(OUTER,true,.965F,6),
    VOTARY(OUTER,false,.988F,9),
    RUNNER(SectRole.NOVICE,true,.902F,0),
    SLEEPER(OUTER,false,.962F,3),
    DANCER(SectRole.NOVICE,true,.891F,14),
    HERBALIST(SectRole.NOVICE,true,.912F,2),
    WANDERER(OUTER,false,.943F,4),
    ANGLER(SectRole.NOVICE,false,.921F,19),
    READER(OUTER,true,.891F,1),
    INTERMEDIATE(SectRole.INTERMEDIATE,false,.989F,13),
    INNER(SectRole.INNER,true,1.0F,12),
    RINGER(SectRole.INTERMEDIATE,true,.954F,7),
    SENTINEL(SectRole.INNER,false,1.045F,16),
    INSTRUCTOR(SectRole.INSTRUCTOR,false,1.058F,15),
    ELDER(SectRole.ELDER,true,1.029F,18),
    ARCHIVIST(SectRole.ARCHIVIST,false,.954F,17),
    SWEEPER(SectRole.SWEEPER,false,.915F,20),
    GARDENER(SectRole.SWEEPER,true,.909F,10);

    public static final List<SectCast> ROLL=List.of(values());
    private static final List<String> SURNAME=List.of(
        "Yu","Ho","Lin","Fu","Li","Zhou","Wen","Ruan","Kong","Lu","Qin","Shi","Mo","Ran","He",
        "Jiang","Luo","Wu","Ren","Xu","Hai","Long","Zhao","Zhang","Ye","Jin","Feng","Zheng",
        "Gao","Xie","Shen","Gu","Fan","Song","Du","Su","Yuan","Qiao","Mu","Cheng","Liu");
    private static final List<String> WOMEN=List.of(
        "Xia","Meilin","Qiu","Lien","Yue","Jia","Lan","Mingxia","Xiaoyun","Xue","Jing","Ying",
        "Qing","Huan","Feiyan","Hua","Miao","Yuying","Xinya","Jingyi","Zixuan","Peizhi","Lian",
        "Lanying","Mei","Ting","Yuyan","Xiulan","Xinyi","Zhen","Rui");
    private static final List<String> MEN=List.of(
        "Zhi","Jun","An","Bo","Hong","Shuo","Kang","Wenbo","Fei","Hai","Tao","Shan","Yong",
        "Lei","Tian","Chun","Jian","Zhen","Yun","Ziming","Jiayi","Jin","Ming","Wei","Bai",
        "Han","Haoran","Kun","Liang","Yang","Feng");

    public final SectRole rank;
    public final boolean woman;
    public final float height;
    private final String rig;
    private final int friend;

    SectCast(SectRole rank,boolean woman,float height,int friend){
        this.rank=rank;
        this.woman=woman;
        this.height=height;
        this.friend=friend;
        this.rig=name().toLowerCase(Locale.ROOT);
    }

    public String rig(){return rig;}
    public SectCast friend(){return ROLL.get(friend);}
    public static SectCast at(int seat){
        return seat>=0 && seat<ROLL.size()?ROLL.get(seat):NOVICE;
    }

    public String nameIn(int campus){
        // Consecutive seats cannot share surnames, even when the first
        // and last names trip the end of the list.
        int start=Math.floorMod(campus,SURNAME.size());
        String family=SURNAME.get((start+ordinal()*17)%SURNAME.size());
        var list=woman?WOMEN:MEN;
        int n=Math.floorMod(Math.floorDiv(campus,41),list.size());
        return family+" "+list.get((n+ordinal()*7)%list.size());
    }
}
