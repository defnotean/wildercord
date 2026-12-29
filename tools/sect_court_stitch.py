"""Embroidered silk, fitted coats and furniture for the school courtyard.

Every chart is made of stitches in the resident's own texture atlas.
Position, number of stitches and UV placement stay fixed between houses.
"""
from math import cos, sin, radians
from rig_art import Skin, SIDES
from carving import strip, bevel, cut, ring as R, bands
from sect_art import C, F, M, U, K, HOUSES, robes, sword
from sect_anatomy import frame, yarn, swatch, HIP, KNEE, SHOULDER, ELBOW, PALM
from sect_tailor import PHOENIX
from folk_art import SKINS


SHADE='wine'
RIM='gold_edge'
LINEN='flax'
DARK='lacquer'

# The intermediate student is in training clothes. His belt and collar
# are substantially darker than the ceremonial silk worn by the inner.
COURT={
    12: ('intermediate',0,K,'73392e ba6848 e89765 ffbf8c ffd3ab'),
    13: ('inner',3,K,'b75747 e58269 f5b587 ffd3ac ffe7c3'),
    14: ('ringer',2,'copper',SKINS[2]),
    15: ('sentinel',5,'grey',SKINS[5]),
    16: ('instructor',0,K,'662f24 a8482e d87651 f5a778 ffc497'),
    17: ('elder',3,'cloud','a85a47 d88067 f9ac8f ffcab0 ffdfc7'),
    18: ('archivist',0,'chestnut','86372b b66243 e39067 fab689 ffd1a7'),
    19: ('sweeper',0,K,'893729 c36344 e99169 fdb786 ffd6b1'),
    20: ('gardener',5,'copper',SKINS[5]),
}
BASICS={
    LINEN:'936143 c99273 edc69c ffe3be fff3d9',
    DARK:'170f18 261922 382531 4b313a 674439',
    'brogue':'140d14 22151b 35212a 493136 63483e',
    'felt':'150f19 241923 332530 473039 634345',
    'locks_light':'23141f 392532 4b3140 63424b 865649',
    'boot':'1a1118 2b1b21 3d2829 57383a 754f47',
    'leather':'30191b 512723 7c412e ac6940 dca36c',
    'pale':'b57b5c d7a27d e7bc99 fbd6ac ffe6be',
    'steel':'544253 857383 b8b0b9 d8d9e4 f1f3fb',
    'lash':'100c14 160e17 21151c 301923 45222e',
    'ember_eye':'2e111a 59181f 8e2821 cc4524 fe9862',
    'sun':'c48961 e9b07f ffdab1 fff2cf fffbe4',
    'grout':'271314 592722 834127 b66a34 e5914b',
}


def dye(ramp,indices):
    return ' '.join(bytes(ramp[k]).hex() for k in indices)


class Brocade(Skin):
    """Broad folds take the midtones. Ivory and skin strokes narrower
    than a pixel should not acquire a hard dark outline on all sides."""
    def sample(self,mat,x,y,w,h):
        if mat in ('skin','sun','blush'):
            return mat,3 if y<h-1 or h<5 else 2
        if mat in ('lash','raven_trim','ember_eye','lip'):return mat,1
        if mat=='steel':return mat,3 if x<w/2 else 2
        if mat in ('white','pale',LINEN):
            return mat,3 if y<h*.81 or h<=3 else 2
        if mat not in ('locks','strand',C,M,F,RIM,SHADE,DARK,'boot','brogue','leather','shadowgold','felt','iron'):
            return super().sample(mat,x,y,w,h)
        light=mat in (M,F,RIM,'shadowgold')
        base=3 if light else 2
        if y==h-1 and h>3:base-=1
        if (x==0 and w>4 or y==0 and h>4) and mat!='iron':base+=1
        if (x*5+y//3+self.order[mat])%13==0 and w>3 and h>3:base-=1
        return mat,max(1,min(4,base))


def figure(i,school):
    role,colour,hair,ember=COURT[i]
    region=list(HOUSES).index(school)
    if region and i<16:
        colour=(0,1,2,6,3,7,5)[(i*3+region)%7]
        if i<15:
            hair=(K,'copper','chestnut','coal','grey','blond')[(region*3+i+region//3)%6]
    p=robes(role,school,colour,hair,C,U,'ink')
    # Retain the logical joints used by travel, sparring and work, and
    # paint a fresh atlas. No part of the old coarse body survives.
    p.bend_knees()
    j=p.rig.joints
    for b in j.values():b.boxes.clear()
    if 'still_eyes' not in j:p.head.joint('still_eyes',0,25.19,0)
    p.rig.skin=Brocade({k:dye(v,range(5)) for k,v in p.rig.skin.color.items()},{},p.rig.paint)
    frame(p)
    if i<=15:sword(p,2+(i&1))
    yarn(p,BASICS)
    if school=='ember':
        yarn(p,{'skin':ember,M:'804021 b76932 e09b45 f9c96e fff0a9',
                C:'451623 711a25 a6242a ce372e f05938' if i!=12 else '401520 681e20 922f1e bc4628 e06d3e',
                F:'5c2219 8a351c b95b29 e48035 f7a654'})
        if hair==K:
            yarn(p,{'locks':'1f1119 301b25 402733 593443 78494b' if i!=13 else
                            '27141c 381a25 502833 733b42 985753'})
    bank=p.rig.skin.color
    yarn(p,{SHADE:dye(bank[C],(0,0,1,2,3)),RIM:dye(bank[M],(0,2,3,3,4)),
            'shadowgold':dye(bank[M],(0,0,1,2,3)),
            'raven_trim':dye(bank['locks'],(0,0,1,2,3)),
            'strand':dye(bank['locks'],(1,2,2,3,4))})
    # Ringer's moss eyes and the sentinel's smoky steel eyes are part of
    # their established likenesses across schools.
    if i in (14,15,20):
        yarn(p,{'freckles':dye(bank['skin'],(0,0,0,1,2)),
                'ember_eye':{14:'132421 1b3927 325021 78a646 ddeb81',
                             15:'13101f 211c2b 3d4251 596477 96aaba',
                             20:'1a1121 291323 3a1a29 703128 c46144'}[i]})
    patterns(p)
    return p


def patterns(p):
    swatch(p,'warm_cheeks','skin',(
        '1111122222222211','2222233333332222','2222333333333222',
        '2333333333333332','2333333333333332','2333333333333332',
        '3333333333333333','3333333333333333','3333333333333333',
        '3333333333333333','3333333333333333','3333333333333333',
        '3333333333333333','3333333333333333','2333333333333332',
        '2333333333333332','2233333333333322','2223333333333222'))
    swatch(p,'curls','locks',(
        '233333322233','222332222223','222322122222','221222122222','221222122232',
        '221222122232','221211122222','221211122122','221111122122','211111121122'))
    swatch(p,'eye_fire','ember_eye',(
        '0111100','1111111','1111111','1211122','2211122','2322232','3333343'))
    swatch(p,'flame',RIM,('334443','434443','433433','223333','222323','122221'))
    swatch(p,'wraps',LINEN,('23333232','23333232','23333232','23233232','22232222','12222112'))
    swatch(p,'scuff','felt',('2221221222','2321221223','2321221223','2321221223',
                            '2321221223','2321221223','2321221223','2221121222','1221121221'))
    swatch(p,'sidefold',C,('12211222112232121','12211222112232122','12211222122232122',
                          '12211222122232222','22211222122232222','22211222122232222',
                          '22211222122232222','22112222122232222','22112222122232222',
                          '22112222122232222','22112222122232222','21112222122222222'))
    def bird(x,y):
        k=PHOENIX[y][x]
        if k!=' ':return (M,int(k))
        if x and y and PHOENIX[y-1][x-1]!=' ':return 'shadowgold',1
        return C,1 if x in (0,1,18) else 3 if x in (14,15,16) else 2
    p.rig.texture('bird',19,24,bird)
    def evening(x,y):
        ink,value=bird(x,y)
        return (DARK,value) if ink==C else (ink,value)
    p.rig.texture('duskbird',19,24,evening)
    def cloud(x,y):
        if x<2 or x==27:return 'shadowgold',2
        if y<2 or y>16:return M,3
        if (x<8 and y>13) or (x>=21 and y<5):return M,2
        if abs(y-9+((x//3)%2)*3-x%3)<2:return M,3
        if (x+y*3)%29==0:return C,3
        return SHADE,2
    p.rig.texture('meander',28,19,cloud)
    def hem(x,y):
        d=min(x,24-x)
        if d<2 or y==4:return 'shadowgold',2
        if y in (0,1):return M,4 if x%4==1 else 3
        if y==3 and d<6:return M,2
        return M,3
    p.rig.texture('braid',25,5,hem)


def lozenge(a,x,y,z,w,tone=C):
    a.box('shadowgold',x,y,z,w*1.04,w*1.04,.42,rz=45)
    a.box(RIM,x,y,z-.15,w,w,.27,rz=45,north='flame')
    a.box(tone,x,y,z-.29,w*.59,w*.59,.15,rz=45)
    a.box('sun',x+w*.18,y+w*.176,z-.39,w*.19,w*.13,.09,rz=45)


def drop(p,a,name,x,y,z,h=4,cloth=C,sway=1):
    b=a.joint(name,x,y,z)
    w=h*.19
    strip(b,M,(x,y,z),(x,y-.21*h,z),.42*w,.39*w)
    lozenge(b,x,y-.27*h,z,w*.76)
    bevel(b,cloth,x,y-.418*h,z,w*.75,.18*h,w*.77)
    bevel(b,M,x,y-.41*h,z,w*.83,.066*h,w*.85)
    cut(b,cloth,R(y-h,1.19*w,w,.19*w,x,z),R(y-.46*h,w*.72,w*.7,.16*w,x,z))
    b.box(SHADE,x+w*.17,y-.744*h,z-.468*w,.23*w,.46*h,.12*w)
    p.motion.append((name,(3.14*sway,4.3,4.01*sway),.082+len(p.motion)*.093))
    return b


def plume(a,p,q,w,metal=M,front=-1):
    """Folded feather. Its centre rib sits proud of the dark underside."""
    t=tuple(.45*r+.55*s for r,s in zip(p,q))
    strip(a,metal,p,t,.92*w,.53*w,end=(w,.46*w),lap=.15*w)
    strip(a,metal,t,q,w,.46*w,end=(.08*w,.17*w),lap=.12*w)
    a.beam(RIM,(p[0],p[1]+.07*w,p[2]+.29*w*front),
           (q[0]*.89+p[0]*.11,q[1]*.89+p[1]*.11,q[2]+.16*w*front),
           .186*w,.19*w)


def boots(p,s,size=1,ink='boot',tall=True):
    a=p.rig.joints['foot_'+('right' if s>0 else 'left')]
    x=HIP*s
    bands(a,['brogue',ink],R(0,3.61*size,4.65,.51,x,-.61),R(.57,3.68*size,4.66,.51,x,-.61),
          R(1.31,3.39*size,4.41,.52,x,-.61,0,.09))
    bevel(a,'brogue',x,.65,-.61,3.71*size,.17,4.7,.157)
    cut(a,ink,R(1,3.27*size,3.88,.53,x,-.52),R(1.91,2.56*size,2.46,.39,x,.02))
    # Leather sabatons have a raised welt. Keep the metal clasp up
    # on the instep rather than painting the toe solid yellow.
    bevel(a,'leather' if p.role=='sweeper' else ink,x,1.357,-1.776,2.192*size,.436,1.291,.166,rx=-23)
    bevel(a,'leather' if p.role=='sweeper' else 'shadowgold',x,1.673,-1.239,1.074*size,.307,.541,.161,rx=-14)
    a=p.rig.joints['shin_'+('right' if s>0 else 'left')]
    cut(a,ink,R(1.45,2.33*size,2.42,.47,x),R(7.81,3.19*size,3.28,.636,x))
    bevel(a,'brogue',x,1.97,0,2.62*size,.38,2.76)
    if tall:
        bevel(a,'leather',x,5.08,0,3.27*size,.88,3.44)
        bevel(a,'shadowgold',x,5.12,0,3.31*size,.41,3.48)
        bevel(a,M,x,5.37,0,3.39*size,.18,3.53)
        a.beam(M,(x,2.01,-1.25),(x,5.62,-1.77),.43,.25)
        lozenge(a,x,5.21,-1.81,1.15,ink)
        a.box(RIM,x,1.99,-1.31,.86,.33,.31)
    else:
        bevel(a,'leather',x,3.9,0,3.11*size,.77,3.11)
        bevel(a,M,x,3.62,0,3.15*size,.29,3.15)


def trousers(p,s,large=1,ink='felt',flared=False):
    x=HIP*s
    a=p.legs[s]
    def r(y,w,d):return R(y,w*large,d*large,.61*large,x+s*(.12+(14-y)*.036),-.11)
    if flared:
        bands(a,ink,r(3.97,5.48,5.09),r(8.81,4.72,4.74),r(15.23,3.47,4.31),north='scuff')
        return
    bands(a,ink,r(5.75,3.11,3.52),r(6.95,5.06,5.17),r(9.07,5.37,5.56),r(15.3,3.53,4.61),north='scuff')
    cut(a,ink,r(6.63,5.16,5.39),r(7.76,5.68,5.81))
    cut(a,'brogue',r(6.48,4.71,4.92),r(6.79,5.11,5.46))


def doublet(p,colour=C,width=1,high=17.92,inner=False):
    a=p.body
    def r(y,w,d):return R(y,w*width,d*width,.723*width)
    bands(a,colour,r(13.48,7.71,4.83),r(high,5.85,3.81),r(21.59,6.91,4.64),r(23.63,7.73,4.31),
          r(24.47,5.14,3.41))
    cut(a,'skin',R(23.85,2.83,2.87,.58),R(26.85,2.14,2.38,.47))
    a=p.trim
    # Two diagonals woven one across the other. The undercollar
    # continues towards the back of the neck above the shoulder.
    for s in (-1,1):
        lower=19.14 if s<0 else 21.09
        top=(s*1.44,24.69,-1.18)
        mid=(s*2.023,23.59,-1.94*width)
        foot=(-s*(1.82 if s<0 else .64),lower,-2.16*width)
        strip(a,LINEN,top,mid,1.18,.88,lap=.28)
        strip(a,LINEN,mid,foot,1.34,.58,lap=.34,north='wraps')
        strip(a,colour,(s*2.71,23.94,-1.85*width),(foot[0]+s*.92,lower-.42,-2.41*width),
              1.17,.59,lap=.17)
        strip(a,M,(s*2.41,23.89,-2.21*width),(foot[0]+s*.53,lower-.23,-2.7*width),
              .21,.23,lap=.19)
    cut(a,DARK,r(high-1.01,6.36,4.22),r(high+1.33,6.61,4.43))
    for j in (-1,1):
        bevel(a,C if inner else M,0,high+.69*j,0,6.92*width,.42,4.66*width,rz=4*j)
        a.box(M if inner else 'shadowgold',0,high+.69*j+.16,-2.34*width,5.75*width,.163,.133,rz=4*j)
    lozenge(a,-.39 if inner else .58,high,-2.56*width,1.22 if inner else 1.42,C)
    for s in (-1,1):
        a.box(M,s*1.91*width,high,-2.28*width,.48,.98,.31)
        a.box('shadowgold',s*2.61*width,high,-1.97*width,.48,.76,.41)


def bare_arm(p,s,size=1):
    x=SHOULDER*s
    a=p.fore[s]
    bands(a,DARK,R(PALM+.17,1.74*size,1.84*size,.37,x,-.23),R(17.44,2.18*size,2.33*size,.42,x),
          R(18.86,2.17*size,2.33*size,.48,x,.06))
    for k in range(3):
        w=size*(1.93+.167*k)
        bevel(a,'brogue',x,PALM+.93+k*.88,-.1,w,.2,w+.13,rz=(k-1)*5)


def fist(p,s,size=1):
    x=SHOULDER*s
    a=p.rig.joints['hand_'+('right' if s>0 else 'left')]
    bevel(a,'skin',x,PALM,-.18,1.68*size,2.11*size,1.51*size)
    for k in range(4):
        y=PALM+(.73-.465*k)*size
        a.box('skin',x+s*.11*size,y,-.919*size,1.42*size,.428*size,.796*size,rz=-s*6)
    strip(a,'skin',(x-.73*s*size,PALM+.82*size,-.34*size),(x-.66*s*size,PALM+.18*size,-1.15*size),
          .62*size,.59*size)
    a.box('skin',x-.533*s*size,PALM+.051*size,-1.13*size,.59*size,.6*size,.56*size,rz=s*19)
