"""Measurements for the sixteen working travellers in RoadHand order.

The chest frame is shared with the Oathhold houses. Hip, shoulder,
elbow and heel bearings remain constant while the cut, hand size, gait,
dominant hand and the objects actually carried vary by profession.
"""
from carving import ring as R, cut, bands, strip, bevel
from rig_art import SIDES
from folk_art import Person,SWATCH,SKINS
from folk_window_cut import H,A,F,K,E,B,U,D,G,S,X,PALM,frame
from folk_portraits import DYES

(MILLER,NETWEAVER,BOATWRIGHT,TUTOR,DELVER,FACTOR,RUNESMITH,COURIER,
 PAPERMAKER,BEEKEEPER,SHEPHERD,HERBALIST,LIGHTKEEPER,ASSAYER,SURVEYOR,LOOKOUT)=range(16)
ROLES=('miller','netweaver','boatwright','tutor','delver','factor','runesmith','courier',
       'papermaker','beekeeper','shepherd','herbalist','lightkeeper','assayer','surveyor','lookout')
SHOULDERS=(5.93,4.26,5.42,3.86,5.18,3.92,5.02,4.11,4.31,4.54,5.26,3.94,6.93,4.63,4.39,4.66)
# Chest, waist, hips, depths of chest and waist, band height, neck, sleeve and palm.
MEASURES=(
    (11.23,11.64,12.27,7.562,7.627,16.81,3.877,3.363,1.294),
    (7.698,5.967,7.696,4.693,4.147,18.72,2.114,2.237,.932),
    (10.06,8.652,9.452,6.727,5.911,17.81,3.311,3.184,1.243),
    (6.927,5.271,6.717,4.621,3.812,17.51,2.063,1.899,.906),
    (9.617,8.634,9.632,6.353,5.97,17.42,3.236,3.182,1.216),
    (7.127,5.446,7.116,4.657,3.797,17.91,2.161,2.031,.968),
    (9.131,8.103,8.992,5.937,5.746,16.89,2.971,2.769,1.157),
    (7.338,5.694,6.721,4.665,3.801,17.26,2.097,1.956,.94),
    (7.801,6.396,7.646,4.877,4.584,16.62,2.639,2.331,1.062),
    (8.211,6.712,8.127,5.563,4.476,17.02,2.383,2.266,1.037),
    (9.763,8.864,9.473,6.171,5.919,16.22,3.021,2.794,1.221),
    (7.201,5.639,7.183,4.778,3.911,16.93,2.164,1.971,.954),
    (12.97,12.32,13.22,8.04,7.64,16.53,3.754,3.717,1.397),
    (8.411,7.182,8.171,5.467,4.986,17.05,2.566,2.435,1.073),
    (7.892,6.383,7.813,5.117,4.866,16.68,2.423,2.179,1.048),
    (8.372,6.611,7.934,5.317,4.682,16.79,2.481,2.284,1.072),
)
FABRIC={
    **DYES,
    'sift':'875850 afa081 d4c3b6 e9dacf fff8ec',
    'smock':'473133 64463e 895747 b37054 c89162',
    'seine':'16182c 26243a 373652 51557b 727ca0',
    'cornflower':'253249 465979 667fa0 91a8ad bdc9c9',
    'tartan':'451727 712123 9a3023 c4462e de673d',
    'nori':'120e1b 211a27 2f2432 403140 564359',
    'pewter':'50455a 938499 c0adb8 e2d3d5 fff0e6',
    'spire':'18213e 213667 325392 4271c0 79a7d8',
    'moraine':'2d241f 494027 625737 847552 a19360',
    'clove':'3e1628 622038 862d49 b44664 e77477',
    'reed':'443124 7a5433 a3774b d7a15e f1c888',
    'trefoil':'141b1b 263020 3a4224 535e30 7f9140',
    'arbor':'2d371b 525527 757732 a5a343 d3d166',
    'ambercomb':'7f4212 b8711a e69923 ffc039 ffe778',
    'bunting':'39131c 671c21 882727 b3332b dc5743',
    'blackstone':'130e14 291f27 402e33 5b4145 805452',
    'mariner':'11121b 242033 373550 55516a 746983',
    'bast':'6f4c35 a48055 cba477 e9c797 f6e1b3',
    'violetquartz':'3c1866 7121a3 a03cda d579fb f8d1ff',
    'shimmer':'3db7cd 69dae8 8af9f8 bcffff edfffc',
    'mallard':'0c252d 144049 28646e 499097 83b3ac',
    'reddish':'341513 65231c 9e3820 c6512a f5703c',
    'misty':'473e49 635c6f 867d8a b1a3a1 cdc4b3',
    'canvas':'754c34 a87753 d3aa7d edcc9a fff1b9',
}
# First swatch at each station. Skin, hair, outer cloth, second cloth and iris.
CUTS=(
    (0,'misty','smock','sift','chestnut'),
    (2,'raven','seine','moraine','chestnut'),
    (0,'reddish','tartan','sift','blue'),
    (3,'pewter','nori','spire','lap'),
    (6,'haircoal','moraine','blackstone','chestnut'),
    (3,'reddish','clove','ambercomb','chestnut'),
    (7,'haircoal','indigo','sift','chestnut'),
    (0,'raven','breadcloth','mallard','chestnut'),
    (6,'sift','oilskin','cream','chestnut'),
    (5,'raven','ambercomb','nori','hazel'),
    (0,'bark','sift','lapis','chestnut'),
    (3,'reddish','trefoil','arbor','sage'),
    (7,'sift','mariner','cornflower','chestnut'),
    (0,'bark','blackstone','sift','chestnut'),
    (5,'raven','seine','cornflower','chestnut'),
    (0,'haircoal','bunting','tartan','chestnut'),
)
# Shirt, sleeve, turned hem, sleeve length (short, normal, wide), trousers and boot span.
DRESS=(
    (F,F,F,0,'blackstone',3.318),(F,F,F,0,B,2.757),(F,F,F,0,'cream',3.19),
    (A,A,A,1,'nori',2.648),(A,A,A,0,F,3.267),('cream','cream','cream',2,'cream',2.524),
    (F,F,F,0,'cream',3.09),(A,A,'cream',0,B,2.641),(A,F,F,2,A,2.946),
    (F,A,'ambercomb',0,F,2.976),('canvas','canvas','cream',1,B,3.128),
    (A,A,'cream',2,'trefoil',2.782),(A,A,'canvas',2,'gear',3.588),
    (F,F,F,0,A,3.312),(A,'cream','cream',2,B,2.76),(A,A,F,0,B,2.676),
)


class Cut:
    def __init__(self,j):
        self.job=j
        self.shoulder=SHOULDERS[j]
        self.senior=j in (MILLER,PAPERMAKER,LIGHTKEEPER)
        self.stocky=j in (MILLER,BOATWRIGHT,DELVER,SHEPHERD,LIGHTKEEPER)
        self.girl=j in (NETWEAVER,TUTOR,FACTOR,COURIER,BEEKEEPER,HERBALIST,ASSAYER,LOOKOUT)
        (self.chest,self.waist,self.hip,self.deep,self.depth,self.band,self.neck,
         self.sleeve,self.palm)=MEASURES[j]


def person(j):
    f=Cut(j)
    palette={**SWATCH,**FABRIC}
    def options(*keys):
        shades=tuple(dict.fromkeys(palette[k] for k in keys))[:4]
        assert len(shades)==4,keys
        return shades
    shade,mane,cloth,cuff,eye=CUTS[j]
    hues=tuple(dict.fromkeys(SKINS[k] for k in (shade,7,0,1,5)))[:4]
    sw={H:(0,hues),
        K:(2,options(mane,*(['grey','cloud','silver','misty'] if f.senior else
                            ['raven','grey','chestnut','copper']))),
        A:(4,options(cloth,'sea','indigo','mulberry','moss')),
        F:(6,options(cuff,'paper','blue','carmine','sage')),
        E:(8,options(eye,'sea','blue','jade','hazel'))}
    p=Person('road_'+ROLES[j],shade,K,A,U,D,bald=True,eye=E,
             dyes={**FABRIC,**{mat:v[0] for mat,(_,v) in sw.items()}})
    p.swatches=sw
    p.fit=f
    frame(p,f)
    # The hand is the wrist's final rotation. It remains visible in bed
    # when the renderer stows the gear on the two grip branches.
    for s,side in SIDES:
        hand=p.fore[s].joint('hand_'+side,s*f.shoulder,PALM,-.24)
        for prefix in ('grip_','static_fingers_'):
            key=prefix+side
            branch=p.rig.joints.pop(key)
            branch.data['parent']=hand.name
            p.rig.joints[key]=branch
    torso(p,f)
    for s,side in SIDES:
        limbs(p,f,s,side)
        sleeve(p,f,s,side)
        fingers(p,f,s,side)
    return p


def torso(p,f):
    b=p.body
    j=f.job
    main=DRESS[j][0]
    def r(y,w,d,z=0):
        return R(y,w,d,.22*min(w,d),0,z)
    bands(b,main,r(13.413,f.hip,f.depth+.279),
          r(f.band,f.waist,f.depth),r(f.band+.741,f.waist+.232,f.depth+.196,-.072),
          r(21.597,f.chest,f.deep,-.207),r(23.411,f.chest+.248,f.deep*.969,-.021),
          r(24.379,f.chest*.868,f.deep*.833),r(25.171,f.neck+.576,f.neck+.59))
    cut(b,H,R(23.836,f.neck+.541,f.neck+.476,.634),R(26.48,f.neck,f.neck,.549,0,.143))
    if j in (MILLER,BOATWRIGHT,NETWEAVER,HERBALIST,COURIER,ASSAYER,RUNESMITH):
        cut(b,H,R(22.349,.549,.482,.053,0,-f.deep*.5-.243),
            R(25.537,f.neck*1.084,.73,.087,0,-f.neck*.531),north='shell_light')
        for s in S:
            strip(b,'sift' if j not in (HERBALIST,NETWEAVER) else 'bast',
                  (s*.094,22.267,-f.deep*.5-.473),(s*f.neck*.781,24.943,-f.neck*.525),.571,.562)


def limbs(p,f,s,side):
    j=f.job
    x=X*s
    thigh=p.legs[s]
    calf=p.rig.joints['shin_'+side]
    shoe=p.rig.joints['foot_'+side]
    trouser,width=DRESS[j][-2:]
    boot='nori' if j in (TUTOR,BEEKEEPER,LOOKOUT) else 'blackstone' if j in (DELVER,COURIER) else B
    if j==PAPERMAKER:boot='sift'
    def r(y,w,z=.091):return R(y,w,w*1.117,.218*w,x,z)
    wide=min(4.087,width*1.271)
    bands(thigh,trouser,r(6.693,wide*.93),r(8.946,wide),r(12.72,wide*.953),r(15.021,wide*.909))
    bands(calf,'gear',r(1.29,width*.76),r(3.919,width*.841),r(5.362,width*.951),r(7.697,width*1.017))
    hem=(4.21,5.69,5.57,4.16,6.81,2.97,4.86,6.41,3.367,5.71,6.41,3.98,3.42,4.16,5.3,4.77)[j]
    bands(calf,trouser,r(hem,width*1.094),r(hem+.431,wide*1.046),r(7.548,wide*.946))
    if j in (BOATWRIGHT,DELVER,COURIER,BEEKEEPER,SHEPHERD,SURVEYOR):
        trim=A if j==BEEKEEPER else 'cream'
        bevel(calf,trim,x,hem+.294,0,wide+.173,.983,wide*1.168,.201,rz=s*6)
        if j not in (DELVER,BEEKEEPER):
            for k in (0,1):
                bevel(calf,'moraine' if j==BOATWRIGHT else 'canvas',x,hem-1.09+.903*k,0,
                      width*1.08,.637,width*1.201,.236,rz=s*(8-14*k))
    toe=width*1.147
    tip=width*1.521+.477
    ankle=min(4.28,hem+.083)
    cut(calf,boot,r(1.076,width*.907),r(ankle,width*.937))
    bevel(calf,D if boot!=B else 'gear',x,ankle-.147,.038,width*1.099,.598,width*1.194,.193,rz=s*4)
    bevel(shoe,'stout',x,.342,-.761,toe+.137,.681,tip,.148)
    cut(shoe,boot,R(.479,toe,tip-.061,.667,x,-.771),
        R(1.517,toe*.962,tip*.913,.592,x,-.689,0,.056))
    cut(shoe,boot,R(1.169,toe*.91,tip*.793,.523,x,-.416),
        R(2.303,width*.936,width*1.093,.489,x,-.054))
    bevel(shoe,D if j not in (PAPERMAKER,TUTOR) else G,x,.718,-tip*.449-.764,
          toe*.799,.211,.403,.146)
    if j in (PAPERMAKER,TUTOR,MILLER,BOATWRIGHT,RUNESMITH,LIGHTKEEPER):
        bevel(shoe,'cream' if j==PAPERMAKER else D,x,1.728,-1.919,width,.669,1.081,.222,rx=17)


def sleeve(p,f,s,side):
    j=f.job
    x=s*f.shoulder
    a=p.arms[s]
    b=p.fore[s]
    _,cloth,edge,length,_,_=DRESS[j]
    d,q=f.sleeve,f.palm
    w=d+(1.23 if length==0 else 1.681)
    def r(y,width,offset=0,z=.042,slope=0):
        return R(y,width,width*1.096,.214*width,x-s*offset,z,s*slope)
    bands(a,H,r(17.658,d*.886),r(21.089,d*1.031),r(24.016,d,.42))
    bands(b,H,r(13.417,q*1.549,.0,-.211),r(15.261,q*1.698,0,-.133),r(17.689,d*.982),
          r(19.029,d*.819),north='shell_light')
    low=19.487 if length==0 else 17.881
    if j in (BEEKEEPER,COURIER,LOOKOUT,ASSAYER):low=18.661
    bands(a,cloth,r(low,w*.873),r(low+.913,w),r(22.681,w*1.06,.366),r(24.213,w*.919,.613),
          r(24.768,w*.676,.87,.097,-.207))
    if length==0:
        bevel(a,edge,x,low+.316,.019,w*1.127,1.251,w*1.246,.19,rz=s*7)
        bevel(a,cloth,x,low+.866,.019,w*1.167,.462,w*1.277,.215,rz=s*8)
        if j in (MILLER,BOATWRIGHT,NETWEAVER,DELVER,RUNESMITH,ASSAYER):
            bevel(a,edge,x,low-.401,.012,w*1.144,.754,w*1.245,.187,rz=-s*4)
    else:
        cuff=w*(1.287 if length==2 else 1.088)
        low=14.767 if j not in (TUTOR,HERBALIST,SURVEYOR) else 15.976
        if j==PAPERMAKER and s<0:low,cuff=16.637,3.341
        bands(b,cloth,r(low,cuff),r(low+.923,cuff*.981),r(18.897,w*.852))
        bevel(b,edge,x,low+.179,-.084,cuff+.179,.664,cuff*1.102+.211,.219,rz=-s*4)
        if j in (PAPERMAKER,HERBALIST,SURVEYOR,FACTOR):
            bevel(b,edge,x,low+.873,-.084,cuff+.211,.349,cuff*1.102+.222,.215,rz=-s*4)
    if j in (COURIER,TUTOR,DELVER,BEEKEEPER,LOOKOUT,SURVEYOR,RUNESMITH):
        hide='nori' if j in (BEEKEEPER,LOOKOUT,TUTOR) else B
        high=17.55 if j in (BEEKEEPER,LOOKOUT) else 16.217
        bands(b,hide,r(13.817,q*1.829,0,-.154),r(14.567,q*2.021),r(high,d*1.162))
        bevel(b,'gear',x,high-.151,-.035,d*1.249,.487,d*1.366,.221,rz=s*6)
        if j==TUTOR:
            for k in range(3):bevel(b,G,x,14.186+.671*k,0,q*2.442,.251,2.661*q,.208)
    if j==RUNESMITH and s>0:
        bands(b,'iron',r(13.691,3.464),r(16.48,4.373),r(18.776,4.171))
        for i in (0,1):
            y=14.089+i*4.211
            w=4.225+i*.64
            bevel(b,'silver',x,y,0,w,.889,w*1.086,.199,rz=s*(2-5*i))
        bevel(b,'iron',x,16.297,-2.146,1.985,2.143,.649,.22,rz=45)
        core=b.joint('lit_cuff',x,16.297,-2.583)
        bevel(core,'wisp',x,16.297,-2.593,1.279,1.358,.416,.207,rz=45)
        core.box('shimmer',x+.21,16.591,-2.819,.436,.861,.216,rz=36)


# A separate wrist bears the fingers and the tool together. Resting a bowl
# on the flat of the hand differs from clamping it around a shaft.
OPEN={(RUNESMITH,-1),(HERBALIST,1),(ASSAYER,-1)}
SHADE={(DELVER,-1),(LIGHTKEEPER,-1)}
RELAX={(FACTOR,1),(BEEKEEPER,1),(SHEPHERD,-1),(COURIER,1)}


def fingers(p,f,s,side):
    j=f.job
    x=s*f.shoulder
    y=PALM
    hand=p.rig.joints['hand_'+side]
    a=p.rig.joints['static_fingers_'+side]
    metal=j==RUNESMITH and s>0
    glove=j in (DELVER,BEEKEEPER) or j==RUNESMITH
    ink='iron' if metal else 'gear' if glove else H
    q=f.palm*(1.18 if metal else 1.09 if glove else 1)
    if (j,s) in OPEN or (j,s) in SHADE:
        # Palm up under the mortar, down across the brow.
        upper=(j,s) in OPEN
        bevel(hand,ink,x,y,-.617,2.347*q,1.479*q,2.098*q,.291)
        for i in range(4):
            u=x+s*(i-1.5)*.559*q
            length=(.764,.994,.947,.722)[i]*q
            bend=(.733 if j in (ASSAYER,RUNESMITH) else .147)*q if upper else -.281*q
            strip(a,ink,(u,y,-1.316*q),(u,y+bend*.269,-1.438*q-length),
                  .567*q,.732*q)
            strip(a,ink,(u,y+bend*.269,-1.396*q-length),
                  (u+s*.096,y+bend,-1.427*q-1.682*length),.546*q,.691*q,end=(.444*q,.513*q))
        strip(a,ink,(x-s*.775*q,y,-.369),(x-s*1.313*q,y+.116,-1.117),.787*q,.852*q)
        strip(a,ink,(x-s*1.31*q,y+.121,-1.139),
              (x-s*1.253*q,y+(.832 if upper else -.561)*q,-1.794),.667*q,.771*q)
        return
    if (j,s) in RELAX:
        bevel(hand,ink,x,y,-.131,1.863*q,1.923*q,1.522*q,.23)
        for i in range(4):
            u=x+s*(i-1.452)*.472*q
            length=(.889,1.033,.979,.716)[i]*q
            strip(a,ink,(u,y-.422*q,-.48),(u,y-.527*q-length,-.647),.485*q,.727*q)
            strip(a,ink,(u,y-.514*q-length,-.641),
                  (u-s*.102,y-.682*q-1.36*length,-.094),.456*q,.623*q)
        strip(a,ink,(x-s*.843*q,y+.44,-.241),(x-s*1.017*q,y-.416,-.856),.619*q,.641*q)
        return
    bevel(hand,ink,x,y,-.109,2.029*q,2.072*q,1.861*q,.24)
    if metal:bevel(hand,'silver',x,y+.874*q,-.131,2.31*q,.594*q,2.147*q,.254)
    z=-.963-.472*q
    for i in range(4):
        h=y+(1.43-i)*.485*q
        v=x+s*(.031+i*.037)*q
        strip(a,ink,(v+s*.721*q,h,-.423),(v+s*.919*q,h,z+.199),.561*q,.731*q)
        bevel(a,'silver' if metal else ink,v+s*.226*q,h,z,1.783*q,.497*q,.72*q,.211,
              ry=-s*8)
        strip(a,ink,(v-s*.41*q,h,z-.074),(v-s*.807*q,h,z+.447),.456*q,.674*q)
    strip(a,ink,(x-s*.829*q,y+.656*q,-.211),(x-s*1.046*q,y+.356*q,z+.464),
          .676*q,.839*q)
    strip(a,ink,(x-s*1.056*q,y+.361*q,z+.449),(x-s*.677*q,y-.076*q,z-.029),
          .655*q,.748*q)
