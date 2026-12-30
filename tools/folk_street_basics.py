"""The silhouette under the costume, articulated shoes, sleeves and gloves."""
from carving import ring as R, cut, bands, bevel, strip
from rig_art import SIDES
from folk_window_cut import H,A,F,G,B,D,L,S,U,X,PALM,panel
from folk_window_tailor import hand
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE)

# Trouser hem, shaft of boot, ankle width, toe depth and trouser cloth.
BOOT=(
    (4.31,4.77,2.81,4.579,'deep'),(4.8,5.527,3.616,5.94,'deep'),
    (5.141,5.736,3.919,5.753,'gear'),(4.1,4.533,2.689,4.383,'gear'),
    (4.214,4.733,3.151,4.663,'saddle'),(3.279,3.416,2.261,4.274,'cocoa'),
    (6.03,5.908,3.721,5.993,'gear'),(3.818,4.323,2.547,4.261,'seam'),
    (4.251,4.532,2.796,4.487,'gear'),(7.257,4.347,2.734,4.541,'cream'),
    (6.187,4.397,2.426,4.457,'lap'),(4.394,4.631,2.617,4.433,'asea'),
    (7.378,6.091,2.971,4.877,'iron'),(6.861,4.327,2.531,4.526,'gear'),
    (4.041,4.387,2.996,4.629,'indigo'),(4.031,4.423,2.583,4.487,'seam'),
)


def body(p,f):
    a=p.body
    j=f.job
    shirt=(U,A,U,U,U,A,U,U,A,U,U,A,'gear',U,A,'seam')[j]
    if j==SAILOR and f.v:shirt=A
    neck=f.neck
    def level(y,w,d,z=0):
        return R(y,w,d,min(w,d)*.216,0,z)
    bands(a,shirt,
          level(13.317,f.hip,f.depth+.312),
          level(f.band,f.waist,f.depth),
          level(f.band+1.361,f.waist+.453,f.depth+.183,-.029),
          level(21.197,f.chest,f.deep,-.137),
          level(23.501,f.chest+.461,f.deep*.971,-.087),
          level(24.434,f.chest*.886,f.deep*.882),
          level(25.067,neck+.761,neck+.717),
          north='loft' if shirt==U else None)
    if j in (DESK,SMITH,BAKER,HERB,MASON,MARKET,SWEEP,SAILOR):
        cut(a,H,R(22.256,.453,.343,.04,0,-f.deep*.52-.221),
            R(25.663,neck*1.157,.513,.074,0,-neck*.501),north='shell_light')
        for s in S:
            strip(a,U,(s*.163,22.281,-f.deep*.5-.43),(s*neck*.731,24.878,-neck*.512),.646,.561)
    for s,suffix in SIDES:
        sleeve(p,f,s,suffix)
        boot(p,f,s,suffix)


def boot(p,f,s,side):
    j=f.job
    hem,shaft,width,tip,trouser=BOOT[j]
    if j==SAILOR and f.v:
        hem,shaft,width,tip,trouser=6.382,3.91,2.344,4.294,'deep'
    cutname=getattr(f,'workshop',None)
    if cutname in ('chime','striker'):
        hem,shaft,width,tip,trouser=4.641,4.427,2.338,3.967,'saddle'
    if cutname=='satchel':trouser='sable_ink'
    if j==NOBLE and f.first:
        # The charcoal line of the breeches continues over the knees.
        trouser='mallet'
        shaft=3.177
    x=s*X
    upper=p.legs[s]
    lower=p.rig.joints['shin_'+side]
    shoe=p.rig.joints['foot_'+side]
    wide=min(4.011,width*1.192)
    bare=j==SAILOR and f.girl
    hose=H if j in (SWEEP,HERALD) or bare else trouser if j==TAILOR else 'gear'
    if cutname in ('chime','striker'):hose='saddle'
    if j==NOBLE and f.first:hose=trouser
    def r(h,w,z=0):return R(h,w,w*1.144,.195*w,x,z)
    if cutname=='chime':wide=1.908
    bands(upper,trouser,r(6.473,wide*.887),r(9.411,wide),r(13.724,wide*1.051),
          r(15.174,wide*.911))
    bands(lower,hose,r(1.18,width*.833),r(3.019,width*.804),r(5.834,width*.971),
          r(7.513,wide*.891))
    if hem<6.41:
        bands(lower,trouser,r(hem,width*1.073),r(hem+.544,width*1.126),r(7.563,wide*.937))
    if j in (WATCH,SMITH,SWEEP,MASON,SAILOR,HERALD):
        b=upper if hem>7 else lower
        band='links' if j==WATCH else 'saddle' if j in (SMITH,SWEEP) else 'wash'
        bevel(b,band,x,hem+.227,0,wide+.348,.821,wide*1.177,.221,rz=s*5)
    if bare:
        sandal=F if f.v==3 else 'ruby'
        cut(shoe,L,R(0.001,3.539,4.863,.532,x,-.563),R(.879,3.542,4.879,.59,x,-.563))
        bevel(shoe,H,x,1.297,-.751,2.826,.876,4.298,.252,north='shell_light')
        for k in S:
            strip(shoe,sandal,(x,1.981,-2.533),(x+k*1.364,1.181,-1.636),.589,.974)
        return
    leather='links' if j==WATCH else 'suede' if j in (NOBLE,TAILOR,BANKER,MASTER) else 'cocoa'
    if j==NOBLE and f.first:leather='stout'
    toe=width*1.12
    bevel(shoe,'stout',x,.318,-.714,toe+.157,.623,tip,.171)
    cut(shoe,leather,R(.417,toe+.118,tip-.037,.567,x,-.737),
        R(1.547,toe,tip*.916,.593,x,-.619,0,.078))
    cut(shoe,leather,R(1.129,toe*.934,tip*.8,.533,x,-.376),
        R(2.347,width*.965,width*1.074,.447,x,-.14))
    strip(shoe,'links' if j==WATCH else B,(x-.444*toe,1.088,-tip*.468-.727),
          (x+.444*toe,1.088,-tip*.468-.727),.267,.207)
    cut(lower,leather,r(1.373,width*.913),r(shaft,width*1.039))
    bevel(lower,'gear' if j==WATCH else D,x,shaft-.121,-.042,width*1.163,.714,width*1.297,.203,rz=-s*6)
    if j in (NOBLE,TAILOR,BANKER,HERALD,SWEEP) or j==SAILOR and f.v==2:
        at=3.118 if j==SWEEP else 2.617
        bevel(lower,G,x,at,-width*.571,1.428,1.209,.567,.104,rx=-9)
        lower.box(D,x,at+.011,-width*.58-.288,.873,.679,.198,rx=-9)
    if j==WATCH:
        panel(lower,'links',(x,2.369,-1.747,2.428),(x,6.827,-2.067,2.928),d=.683)
        bevel(lower,'silver',x,2.46,-1.179,3.694,.687,2.233,.195)
        bevel(upper,'links',x,7.717,-1.022,3.843,2.31,3.312,.226,rz=-s*4)
        bevel(upper,'iron',x,7.629,-2.522,2.348,2.181,.961,.201,rz=45)
        upper.box('silver',x,7.892,-3.064,1.681,.268,.291,rz=s*24)


def sleeve(p,f,s,side):
    x=s*f.shoulder
    d=f.sleeve
    j=f.job
    b=p.arms[s]
    wrist=p.fore[s]
    def r(y,w,z=.033,off=0,fall=0):return R(y,w,w*1.066,.195*w,x-s*off,z,s*fall)
    bands(b,H,r(17.751,d*.803),r(20.507,d),r(22.996,d*1.094),r(24.282,d*.869,.096,.454))
    hand(p,f,s,side,d)
    if j in (SMITH,WATCH):
        glove='gear' if j==SMITH else 'saddle'
        a=p.rig.joints['static_fingers_'+side]
        # Both fists are leather. The watch's dominant glove is articulated
        # with the halberd rather than baked into its collision hull.
        a.boxes.clear()
        if j==WATCH and s==1:
            a=p.grip[1].joint('gauntlet_hold',x,PALM,-1.36)
            for n in range(4):
                # The leather curls from the heel of the palm around
                # the shaft. Let the two middle knuckles stand proud,
                # with room for the thumb to close over the index.
                y=PALM+(n-1.5)*.697
                edge=1.348+(.147 if n in (1,2) else 0)
                strip(a,glove,(x+1.058,y,-.534),(x+edge,y,-1.811),.951,.836)
                strip(a,glove,(x+edge,y,-1.811),(x+.592,y+.046,-2.496),.803,.918)
                strip(a,glove,(x+.592,y+.046,-2.496),(x-.871,y+.059,-2.157),
                      .695,.951,end=(.587,.713))
                bevel(a,'lock',x+.473,y-.257,-2.788,1.263,.148,.241,.166,rz=-2)
                bevel(a,D,x+edge-.114,y+.094,-2.194,.739,.462,.516,.157,ry=32)
            strip(a,glove,(x-1.239,PALM+.827,-.713),(x-1.211,PALM+.814,-1.977),1.174,1.083)
            strip(a,glove,(x-1.211,PALM+.814,-1.977),(x-.614,PALM+.231,-2.374),1.031,.923,
                  end=(.744,.844))
        palm=f.palm*(1.169 if j==WATCH and s==1 else 1.064 if j==WATCH else 1.)
        bevel(wrist,glove,x,PALM,-.158,2.144*palm,2.129*palm,2.193*palm,.248)
        if j!=WATCH or s!=1:
            for n in range(4):
                y=PALM+(n-1.5)*palm*.48
                bevel(a,glove,x+s*.117,y,-1.822,1.857*palm,.499*palm,.913*palm,.232,ry=-s*12)
                a.box('lock',x+s*.373,y,-2.296,1.363*palm,.218*palm,.219,ry=-s*12)
            strip(a,glove,(x-s*1.18,PALM+.817,-.422),(x-s*.923,PALM-.024,-1.816),.855,.941)
        bevel(wrist,D,x,14.887,-.121,2.657*palm,.913,2.766*palm,.181)
    if j==WATCH:
        bands(b,'gear',r(17.836,3.21),r(20.833,3.683),r(24.347,4.223,.09,.617))
        bands(wrist,'gear',r(14.492,2.701),r(17.789,3.017),r(18.617,3.117))
        return
    if j==BAKER:
        # Gather each sleeve above the elbow. The two turned edges
        # slope across one another under the weight of the basket.
        q=d+1.382
        bands(b,'pique',r(18.954,q*.834),r(19.721,q*.907,.046,.043,-.139),
              r(20.347,q*1.179,.081,-.109,-.181),r(21.154,q*1.122,.038,-.091,-.117),
              r(22.637,q*1.211,.021,.117,.084),r(24.124,q,.071,.438),
              r(24.884,q*.684,.097,.683),north='loft')
        bands(b,['wash','pique','cream'],
              r(18.091,q*.847,.076,.016,.234),r(18.461,q*1.039,.043,.011,.169),
              r(19.296,q*1.033,.073,-.033,.107),r(19.693,q*.917,.014,-.059,-.049))
        bands(b,'pique',r(19.173,q*1.084,.058,-.029,-.117),
              r(19.747,q*1.136,.093,-.023,-.16),r(20.239,q*.939,.063,.041,-.119))
        strip(b,'cream',(x+s*2.121,21.187,-1.144),(x+s*1.173,21.694,-2.262),
              .558,.721,end=(.278,.364))
        return
    if j in (DESK,SMITH,HERB,MASON,MARKET) or j==SAILOR and not f.v:
        hue=A if j==MARKET else U
        y=20.121 if j in (SMITH,MASON,SAILOR) else 18.794
        q=d+(1.109 if j==SMITH else 1.437)
        if getattr(f,'workshop','')=='striker':
            # Two layers of a turned cuff roll across one another. The
            # inside fold ends early so the elbow can bend freely.
            bands(b,A,r(19.035,2.711),r(19.919,3.106,.079,-.091,.19),
                  r(20.436,2.781,-.063,.162,-.16),r(22.634,3.219,.059,.247),
                  r(23.914,2.99,.142,.394),r(24.793,1.762,.13,.731,-.14))
            bands(b,['wash','cream','pique'],
                  r(18.331,2.916,-.061,-.09,-.092),r(18.719,3.386,.038,-.083,.101),
                  r(19.331,3.473,.044,.011,.189),r(19.58,3.093,.013,.026,.146))
            bands(b,['cream','wash'],r(19.067,3.396,-.033,.021,-.193),
                  r(19.531,3.62,-.081,.099,-.227),r(19.869,3.175,.01,.034,-.124))
            strip(b,'olive',(x+.948*s,22.828,-1.187),(x-.916*s,21.066,-1.182),
                  .389,.56,end=(.223,.444))
            return
        if hasattr(f,'workshop'):
            q=d+(.943 if f.girl else .752)
        bands(b,hue,r(y-.262,q*.984),r(y+.614,q*1.066,.094,.182),
              r(22.623,q*1.083,.09,.367),r(24.124,q,.134,.561),r(24.898,q*.649,.147,.866,-.14),
              north='loft' if hue==U else None)
        if hasattr(f,'workshop'):
            # A rolled turnback below the upper sleeve, above the moving elbow.
            bevel(b,'wash',x,y+.277,.023,q*1.037,1.171,q*1.186,.245,rz=s*10)
            bevel(b,'cream',x,y+.193,-.069,q*1.102,.72,q*1.157,.232,rz=s*9)
            return
        bevel(b,'wash',x,y+.183,0,q*1.138,1.414,q*1.258,.189,rz=s*8)
        bevel(b,U,x,y+.172,-.069,q*1.171,.883,q*1.259,.191,rz=s*8)
        bevel(b,U,x,y-.482,-.074,q*1.134,.571,q*1.246,.21,rz=-s*4)
        if j==DESK and f.first and s<0:
            # A turned linen sleeve hangs from the quill arm. Its
            # lining falls independently when the elbow lifts to write.
            veil=wrist.joint('drape_left',x,17.574,-.12)
            bands(veil,'cream',
                  R(14.416,2.856,2.861,.519,x-.419,.208,.466),
                  R(14.977,3.167,3.031,.681,x-.337,.156,.387),
                  R(17.876,2.71,2.627,.537,x,.023,.066))
            strip(veil,U,(x-.941,17.622,-.741),(x-1.211,14.344,-.645),
                  .915,1.166,end=(1.251,1.589))
            strip(veil,'wash',(x+.357,17.361,-.824),(x+.233,14.879,-1.208),
                  .244,.396,end=(.692,.78))
        if j==HERB and s<0:
            # A turned-back, hanging linen cuff. The hem drops at the
            # elbow, leaving the inner forearm and fingers in the clear.
            bands(b,U,r(17.743,q*.937,.217,-.293,-.171),
                  r(18.419,q*1.08,.191,-.246,-.119),r(19.546,q*1.04,.144,-.109))
            bevel(b,'wash',x-.413,17.899,.661,q*.914,.549,q*1.115,.158,rz=13)
            strip(b,U,(x-1.736,19.787,-1.796),(x-1.891,17.962,-1.427),
                  .583,.461,end=(.747,.552))
        if j==MASON:
            # Turn the end of the cuff back again to leave the elbow bare.
            bevel(b,'wash',x,20.228,-.023,q*1.227,.811,q*1.279,.178,rz=s*6)
            bevel(b,'pique',x,20.427,-.041,q*1.242,.396,q*1.296,.183,rz=s*6)
            bevel(wrist,'gear',x,14.588,-.064,2.663,1.119,2.817,.231)
            bevel(wrist,D,x,14.647,-.063,2.736,.854,2.937,.237)
        if j==SMITH:
            for n in range(3):
                bevel(wrist,'gear',x,14.887+.874*n,-.027,3.26+n*.274,.942,
                      3.523+n*.291,.191,rz=s*(n*3-1))
        return
    if j==CLERIC:
        bands(b,A,r(17.86,3.811),r(21.682,3.993,.084,.179),
              r(24.736,3.518,.061,.534))
        bevel(wrist,F,x,16.486,-.069,2.977,3.582,3.268,.19)
        return
    hue=A
    q=d+(1.673 if j in (MASTER,BANKER,HERALD,SCHOLAR) else 1.052)
    bands(b,hue,r(17.81,q*.789),r(19.281,q*.974),r(22.119,q*1.088,.081,.18),
          r(24.241,q,.101,.567),r(24.663,q*.741,.14,.681,-.151))
    low=14.69 if j!=SWEEP else 16.141
    cuff=q*(1.284 if j in (SCHOLAR,NOBLE) else .881 if j==MASTER else 1.036)
    if j==MASTER:low=15.687
    if j==TAILOR:low,cuff=15.327,q*.952
    if j==SCHOLAR:low,cuff=15.862,q*.914
    if j==BANKER:
        low,cuff=15.816,q*.771
        for n in range(6):
            bevel(wrist,U,x+(n-2.5)*.429,15.316,-.899,.664,1.218,1.066,
                  .197,rz=s*(n-2.5)*8)
    bands(wrist,hue,r(low,cuff),r(low+.819,cuff*.994),r(18.861,q*.834))
    if j==TAILOR:
        bevel(wrist,'wash',x,14.806,.013,cuff*.983,1.117,cuff*1.031,.202,rz=s*4)
        bevel(wrist,'pique',x,14.713,.013,cuff*1.011,.786,cuff*1.066,.219,rz=s*4)
    trim=U if j in (BANKER,HERALD,SWEEP) else G
    bevel(wrist,trim,x,low+.19,-.083,cuff+.191,.682,cuff*1.067+.226,.207,rz=-s*8)
    bevel(wrist,'wash' if trim==U else 'marigold',x,low+.557,-.042,
          cuff+.171,.198,cuff*1.067+.207,.202,rz=-s*8)
