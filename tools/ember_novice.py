"""Ember's new pupil. Placement is measured from the soles, in sixteenths.
The knot has two flying ends. Neither the scabbard nor a second blade
belongs on this pupil. The wood is put away when practice starts.
"""
from folk_art import HAND
from folk_motion import facing
from sect_art import C,F,M,U,Y,HOUSES,robes,sword
from sect_anatomy import (frame,yarn,swatch,shin,hand,SHOULDER,HIP,CHIN,
                          arm,set_pose,stand)
from carving import ring as R, bands,cut,bevel,strip
from rig_art import SIDES
from sect_tailor import stitching


LEATHERS={
    'clog':'1a151d 332430 493438 5a3d37 865948',
    'welt':'654433 956441 b78053 d29d68 e0b677',
    'laces':'765343 b69683 d9bfa7 f0dac7 ffeebf',
    'sole':'251923 543730 935f44 b97b51 dbb083',
    'trouser':'1b131b 33242b 463338 553d41 735148',
    'pleat':'140f18 261e25 34252c 473336 533a3b',
    'lapel':'795039 b08d76 e2bea1 f7d9b5 fff4df',
    'cream':'87634b b99179 e8c7b0 fde4c9 fff8e9',
    'cord':'3f2028 6d3023 975332 baa159 f9b641',
    'recess':'491c27 7e352a b86340 de8957 f1ad78',
    'root':'100e16 1d1920 2a2027 362831 52363b',
    'mouth_lit':'8f5036 b69480 ffbda1 ffe8d3 fff8f0',
    'cherry':'66221f 913a2c b36145 d58e5a f1b76c',
}


def chart(p):
    yarn(p,LEATHERS)
    swatch(p,'canvas','cream',[
        '122222233333333322','222223333333333332','222333333344333333',
        '223333333444433333','233333333434333333','233333334433333332',
        '233333334433333332','233333333333333332','223333333333333322',
        '222333333333332322','222333333333322322','222333333333223322',
        '122233333332233332','122223333333333322','122233333333333322',
        '122223333333333222','112222333332222222','112222222222222211'])
    swatch(p,'crease','trouser',[
        '121122221211222111','121122221221222112','121222221221222112',
        '221222221221222112','221222221221223112','221222221222223112',
        '221222221222223112','221222221222223112','221222221222223112',
        '221222221222223112','221222221222223112','221322221222223112',
        '221332221222223112','221332221222223112','221332221222223112',
        '221332221222223112','121222221222222112','111222211222221111'])
    swatch(p,'iris_amber','chestnut',[
        '011110','010001','111111','211112','321122','332223','333334'])
    swatch(p,'skinlight','skin',[
        '211111111112','222112222222','222222222222','222222222222',
        '233333333333','233333333333','333333333333','333333333333',
        '333333333333','333333333333','333433333333','233333333332',
        '233333333332','223333333332','222333333322'])
    swatch(p,'chin','skin',['333333333333','333333333333','233333333332','222222222222'])
    swatch(p,'throat','skin',['1111111','1222222','2222332','2333333'])
    swatch(p,'lock','locks',[
        '122223332','222222232','222222222','222221222','222211221',
        '222211221','222111221','222111221','221111121','121111121','111111111'])
    swatch(p,'bright','mouth_lit',['4444','4433'])
    def firebird(x,y):
        from sect_tailor import PHOENIX
        k=PHOENIX[y][x]
        if k!=' ':return M,3 if k=='4' else 2 if k=='3' else 1
        return 'cream',3
    p.rig.texture('bird',19,24,firebird)


def head(p):
    h=p.head
    f=p.face
    k=p.hair
    # Short chin, broad temples and a nearly planar cheek below the eyes.
    cut(h,'skin',R(CHIN+.04,3.77,4.64,.65,0,-.747),R(26.44,5.54,5.54,.79,0,-.49),north='chin')
    cut(h,'skin',R(26.44,5.54,5.54,.79,0,-.49),R(27.22,6.34,5.99,.74,0,-.29),north='chin')
    cut(h,'skin',R(27.22,6.34,5.99,.74,0,-.29),R(31.91,6.76,6.32,.68,0,-.14),north='skinlight')
    cut(p.body,'skin',R(23.67,2.53,2.65,.59,0,-.16),R(26.84,2.07,2.28,.51,0,.07))
    for s,_ in SIDES:
        x=s*1.482
        a=p.rig.joints['still_eyes']
        a.box('white',x,28.38,-3.343,1.55,.989,.132,rz=s*3,north='bright')
        a.box('chestnut',x-.087,28.36,-3.426,1.128,1.056,.131,north='iris_amber')
        a.box('pupil',x-.114,28.469,-3.508,.563,.784,.074)
        a.box('mouth_lit',x+.117,28.641,-3.574,.29,.29,.084,north='bright')
        f.box('root',x+s*.027,28.875,-3.549,1.806,.213,.146,rz=s*6)
        f.box('pupil',x+s*.819,28.859,-3.523,.382,.289,.109,rz=s*17)
        f.box('pupil',x+.031,29.479,-3.479,2.018,.32,.296,rz=s*18)
        f.box('root',x+s*.832,29.754,-3.511,.57,.281,.248,rz=s*9)
        f.box('blush',x+s*.39,27.754,-3.311,.643,.126,.118)
        p.lids.box('skin',x,29.717,-2.617,1.96,1.27,.165)
        p.lids.box('root',x,29.195,-2.713,1.78,.182,.122)
        # The lower ear hangs beyond the temple under the band.
        bevel(h,'skin',3.393*s,27.93,-1.491,1.274,1.61,1.44,rz=-s*7)
        h.box('recess',3.555*s,27.956,-2.21,.619,.795,.117)
        h.box('skin',3.47*s,27.748,-2.271,.437,.492,.11)
    f.box('skin',.098,27.867,-3.364,.328,.224,.222,rz=11)
    f.box('paper',2.54,27.393,-3.251,.811,.418,.133,ry=29,rz=14)
    f.box('cream',2.44,27.355,-3.371,.301,.414,.124,ry=24,rz=14)
    p.mouth.box('lip',-.046,27.04,-3.327,1.69,.276,.194,rz=-9)
    p.mouth.box('mouth_lit',-.046,27.137,-3.436,1.467,.202,.087,rz=-9,north='bright')
    f.box('lip',-.909,27.22,-3.346,.325,.155,.141,rz=-31)
    # The nape stops behind the jaw. Graduated side locks leave an ear
    # free and cover the upper, far corner of the headband.
    bands(h,'locks',R(26.93,4.26,2.64,.66,0,1.73),R(28.17,7.3,4.61,.97,0,1.4),
          R(31.63,8.49,6.03,1.07,0,.84))
    bands(h,'locks',R(30.22,7.94,7.38,1.29),R(32.39,8.45,7.47,1.17),R(33.91,6.1,5.86,1.21,-.33,.29))
    for s in (-1,1):
        cut(h,'locks',R(28.03,1,2.31,.19,s*3.27,-2.7),R(31.41,1.72,3.85,.31,s*3.31,-1.81))
        k.box('locks',s*3.35,27.15,2.083,.93,2.55,1.44,rz=s*8)
        k.box('locks',s*4.12,29.1,1.338,1.01,3.36,1.64,rz=-s*11)
    bands(h,[C,C],R(30.08,8.54,7.84,1.59,0,-.18,.043),R(30.46,8.65,7.96,1.58,0,-.18,.043),
          R(31.39,8.69,7.93,1.64,0,-.13,-.039))
    for i,(x,y,z,w,length,angle) in enumerate((
           (-4.27,30.77,-1.43,1.14,3.6,-34),(-4.54,31.33,.29,1.31,3.42,-58),
           (-4.34,32.27,-.37,1.19,2.81,-63),(-3.79,33.16,.3,.83,2.67,-52),
           (-3.55,33.9,.5,.67,1.88,-21),(-2.05,33.69,-1.73,1.23,2.95,48),
           (-.57,34.22,-1.18,.91,3.19,63),(1.04,33.91,-2.04,1.01,3.54,74),
           (2.96,33.01,-1.54,1.21,3.77,82),(3.99,31.84,-1.71,1.42,4.12,54),
           (4.78,30.77,-1.94,1.21,3.19,65),(4.42,29.63,-1.97,1.04,3.51,48),
           (-3.49,30.26,-3.35,.87,2.9,-19),(3.17,30.06,-3.92,1.23,4.08,-7),
           (2.64,31.31,-4.17,1.33,3.36,-22),(1.79,32.33,-3.89,1.03,2.54,-47),
           (.44,32.914,-3.66,1.04,2.83,71),(-1.31,32.53,-3.246,1.17,2.79,46),
           (3.87,31.47,-3.32,.72,3.43,30),(4.38,29,-2.28,.81,2.29,21))):
        if i in (10,11,18,19):z+=1.36
        if i in (11,13,14,19):x+=.17
        if i==19:y+=.82
        if i==13:y+=.65
        if i in (3,5,6,7,8,9,13,14,15,16,17,18):
            w*=.88
            length*=.92
        k.box('locks',x,y,z,w,length,.88 if i>=12 else 1.84,rx=(i%3-1)*6,rz=angle,north='lock')
    # Individual, square-ended tufts around the profile of the cranium.
    for i,(x,y,z,w,h0,twist) in enumerate((
           (-5.12,30.3,-1,.95,.82,3),(-4.99,31.59,.2,1.08,.71,6),(-4.15,33.74,1,.62,1.77,7),
           (-.26,34.99,-.51,1.92,.58,-9),(1.96,34.45,-.33,1.43,.44,7),
           (4.43,33.03,-1.2,1.89,.61,3),(5.31,31.08,-.8,2.44,.56,4),(5.6,29.78,-.17,1.38,.51,12))):
        k.box('locks',x,y+.43,z-.47,w,h0,1.29,rz=twist)
    for x,y,w in [(1.1,34.65,1.14),(-1.08,34.21,1.38),(3.72,33.76,1.86),
                  (5.26,32.93,1.47),(5.89,31.42,1.72),(4.47,29.29,1.08)]:
        k.box('locks',x+.17,y+.21,-1.63,w,.48,1.42,rz=-3)
    for x,y,z,w,tilt in [(2.27,34.74,-1.5,2.53,8),(1.2,35.31,-.69,1.51,-8),
                         (5.56,32.83,-2.39,2.24,2),(-3.44,34.17,-.7,.57,26),
                         (-4.88,32.34,-2.29,1.93,-13),(-4.24,33.13,-.44,.71,18)]:
        k.box('locks',x,y,z,w,1.39 if w<1 else .58,1.09,rz=tilt)
    for x,y,z,a in [(2.21,33.49,1.7,37),(1.81,31.48,3.19,25),(-1.48,31.86,3.46,-32),
                    (-2.96,30.29,3.03,-21),(.4,29.01,3.481,-4),(2.88,28.98,2.92,23)]:
        k.box('locks',x,y,z,1.85,3.15,1.41,rz=a,south='lock')
    # The shorter tie kicks up, the longer one curls back toward the arm.
    h.box(C,3.24,29.7,2.92,1.59,1.64,1.77,rz=29)
    for name,path in (
        ('knot_tail',[(3.1,29.81,3),(6.02,28.31,3.5),(9.41,28.29,3.92),(10.73,27.15,3.48),(10.98,25.46,3.52)]),
        ('knot_tip',[(3.4,29.92,3.28),(5.74,26.46,3.89),(7.68,25.77,4.25),(8.03,23.74,4.39),
                     (10.28,22.81,4.07),(11.14,20.66,3.41)])):
        a=h.joint(name,*path[0])
        for at,(q,t) in enumerate(zip(path,path[1:])):
            strip(a,C,q,t,1.155,.58,end=(.844 if at==len(path)-2 else 1.189,.562))
            a.beam('cherry' if at%2 else C,(*q[:2],q[2]-.37),(*t[:2],t[2]-.37),.43,.19,lap=.07)
        p.motion.append((name,(5.34,6.6,4.2),.1 if name=='knot_tail' else .29))


def coat(p):
    b=p.body
    # The V opens to the skin, then folds across a dark under-robe. The
    # embroidered lapel is carried on the high side of the chest.
    bands(b,'cream',R(17.87,5.32,3.71,.72),R(19.16,5.57,3.84,.74),
          R(22.21,6.98,4.46,.87),R(23.89,7.47,4.22,.93),R(24.67,4.03,3.48,.78),north='canvas')
    cut(b,'clog',R(20.02,1.01,.21,.04,.39,-2.15),R(24.53,3.94,.47,.08,-.07,-2))
    cut(b,'skin',R(21.36,.37,.23,.069,.769,-2.416),R(24.93,2.194,2.27,.163,-.124,-1.421),north='throat')
    strip(b,'clog',(1.266,20.67,-2.413),(1.127,24.77,-2.395),.45,.33)
    strip(b,'lapel',(1.889,20.73,-2.39),(1.626,24.89,-2.298),.77,.37)
    strip(b,'lapel',(2.67,18.98,-2.07),(-1.34,24.79,-2.27),1.21,.39)
    strip(b,'cream',(1.92,19.09,-2.55),(-1.41,24.78,-2.67),1.10,.35,north='canvas')
    strip(b,'lapel',(2.56,19.17,-2.79),(-1.16,24.79,-2.88),.133,.105)
    cut(b,'cream',R(19.67,3.12,.423,.075,-1.206,-2.37,-.042),
        R(23.85,3.019,.39,.06,-1.93,-2.23,.039),north='bird')
    for s in (-1,1):
        strip(b,'lapel',(s*2.69,19.44,-.98),(s*3.61,23.31,-.68),.16,.22)
        strip(b,'cream',(s*2.88,19.71,-1.24),(s*3.17,21.37,-1.31),.32,.42)
        strip(b,'lapel',(s*2.3,20.77,2),(s*3.29,23.73,1.69),.16,.14)
    b.box('cream',0,22.67,2.18,3.28,3.64,.29,north='crest',south='crest')
    # Two panels fall independently of the thigh, the dark split remains open.
    a=p.skirt
    cut(a,'cream',R(11.59,2.79,.64,.11,-1.24,-2.62,.043),R(17.66,2.6,.71,.13,-.81,-1.95),north='canvas')
    cut(a,'cream',R(12.12,1.66,.59,.12,1.62,-2.56,-.12),R(17.67,2.47,.68,.1,1.09,-1.92),north='canvas')
    for s,y in [(-1,12.01),(1,12.52)]:
        strip(a,'lapel',(s*2.46,y,-2.92),(s*.64,y+.05,-2.92),.158,.19)
        strip(a,'cream',(s*3.36,12.83,-1.19),(s*2.11,17.74,-1.08),1.49,3.08)
    cut(a,'cream',R(12.23,6.78,.64,.13,0,2.3,-.056),R(17.57,4.71,.71,.13,0,1.84),south='canvas')
    # Short waist sash, braided ties, hollow jade ring and flask on the left.
    a=p.trim
    bands(a,['cord','clog','clog'],R(16.93,6.33,4.4,.79),R(17.34,6.1,4.5,.82),
          R(18.74,5.96,4.32,.62),R(19.61,6.02,4.31,.66,0,0,.061))
    bevel(a,C,0,18.28,0,6.21,.83,4.68,rz=-3)
    bevel(a,'clog',0,19.19,0,6.28,.75,4.43,rz=2)
    strip(a,'cord',(-2.91,17.39,-1.94),(2.78,18.24,-2.22),.45,.45)
    strip(a,C,(-2.96,18.12,-2.34),(2.84,17.23,-2.12),.37,.44)
    for k in range(6):
        a.box('cord',-1.81+k*.64,17.79+.112*k,-2.587,.154,.28,.14,rz=16)
    a.box(C,-1.53,17.93,-2.71,.91,1.04,.71,rz=27)
    a.box('cord',-1.67,17.86,-3.094,.39,.83,.27,rz=-18)
    t=p.skirt.joint('tie',-1.68,18.23,-2.43)
    strip(t,C,(-2.86,9.24,-3.17),(-1.6,17.91,-2.72),1.09,.52)
    strip(t,'cherry',(-2.67,9.35,-3.451),(-1.42,17.51,-2.974),.19,.11)
    strip(t,C,(5.52,10.9,-2.61),(2.29,17.71,-1.59),1.15,.63)
    strip(t,'cherry',(5.75,11.08,-2.91),(2.47,17.72,-1.89),.23,.12)
    t.beam('cord',(-1.52,18.11,-3.17),(-2.17,15.25,-3.26),.29,.29)
    t.hoop('jade',-2.12,14.94,-3.11,.544,.24,.26,n=8)
    t.box(M,-2.18,14.23,-3.11,.36,.48,.36)
    p.motion.append(('tie',(3.63,3.22,3.45),.12))
    flask=a.joint('lantern',-2.63,17.69,-1.8)
    strip(flask,'cord',(-3.86,14.04,-2.2),(-2.63,17.77,-2.17),.32,.38)
    shell=(-3.93,12.61,-2.18)
    def r(y,d):return R(y,d,d,d*.275,shell[0],shell[2])
    bands(flask,['cord','wood','cherry','cord','wood'],r(10.88,1.94),r(11.31,2.54),r(12.96,2.71),
          r(13.56,2.21),r(13.98,2.49),r(14.08,1.27),rz=-12,pivot=shell)
    for y,w,tone in ((11.38,2.61,'welt'),(13.05,2.73,'welt'),(14.23,1.49,'cord')):
        bevel(flask,tone,shell[0],y,shell[2],w,.29,w,.279,rz=-12,pivot=shell)
    p.motion.append(('lantern',(4.31,1.25,4.72),.21))


def limbs(p):
    for s,name in SIDES:
        x=SHOULDER*s
        a=p.arms[s]
        cut(a,'skin',R(17.67,1.57,1.74,.41,x),R(21.66,1.89,2.17,.48,x))
        # Cream sleeve, red turned lining and a darker rolled cuff. Keeping
        # the wrist under half the width of the roll is key to the silhouette.
        bands(a,'cream',R(20.01,3.58,3.77,.59,x),R(21.3,3.28,3.67,.73,x),
              R(23.34,2.83,3.33,.73,x-s*.21),R(24.36,1.92,2.64,.47,x-s*.81,0,-s*.234),
              north='canvas')
        bevel(a,'lapel',x,21.08,.01,3.49,.33,3.78,.194,rz=s*3)
        bands(a,[C,C],R(18.94,3.32,3.53,.67,x),R(19.37,3.97,4.03,.79,x,-.04),
              R(20.78,3.75,3.94,.84,x,0,.087*s))
        bevel(a,C,x,19.41,0,4.21,.77,4.23,.203,rz=-s*6)
        bevel(a,C,x,20.58,.02,3.66,.41,3.93,.21,rz=s*7)
        hand(p,s,'clog','clog',.922)
        a=p.legs[s]
        x=HIP*s
        # Splay grows towards the lower pleats, then gathers sharply below
        # the knee. The two legs retain independent space at their inner edges.
        bands(a,['pleat','trouser','trouser','trouser','trouser'],
              R(5.91,3.53,3.68,.64,x),R(6.71,4.94,4.24,.77,x),
              R(7.21,5.99,4.72,.89,x+s*.061),R(8.48,5.92,4.96,.81,x+s*.072,-.08),
              R(13.82,4.06,4.21,.68,x,-.06),R(15.83,3.26,3.58,.52,x*.87),
              north='crease',south='crease')
        bevel(a,'pleat',x,6.23,.02,4.08,.48,3.99,.23,rz=3*s)
        bevel(a,'trouser',x+s*.092,7.47,-.034,6.03,1.17,4.86,.17,rz=s*3,north='crease')
        strip(a,'trouser',(x+s*2.23,7.42,-1.62),(x+s*1.24,12.05,-1.62),.51,.83)
        shin(p,s)
    cut(p.body,'trouser',R(13.33,5.79,4.01,.87),R(17.55,5.72,3.68,.83))


def make(i,school):
    from sect_class import TAILOR
    skin=6 if school=='ember' else (0,1,2,6,3,7,5)[list(HOUSES).index(school)%7]
    k=list(HOUSES).index(school)
    hair='raven' if not k else ('raven','copper','chestnut','coal','grey','blond')[(k*3+k//3)%6]
    p=robes(TAILOR[i][0],school,skin,hair,U,U,'ink')
    p.bend_knees()
    for bone in p.rig.joints.values():bone.boxes.clear()
    atlas=p.rig.skin
    atlas.tiles.clear()
    atlas.shelves.clear()
    for im in atlas.textures.values():im.paste((0,0,0,0),(0,0,*im.size))
    frame(p)
    if 'still_eyes' not in p.rig.joints:p.head.joint('still_eyes',0,25.19,0)
    chart(p)
    if school=='ember':
        yarn(p,{'skin':'9e482d c86b40 e89560 ffb77f ffd394',
                'locks':'17111a 251c22 34292c 493638 573f3c',
                C:'541525 84212a b43431 d44b33 f7764f',
                M:'68301a 974c17 c57524 df993a f7d792'})
    def woven(mat,x,y,w,h):
        return mat,3 if y==0 or (x//2+y//2*7)%13==1 else 2
    for material in ('locks','cream','clog','trouser','laces',C,'cord','wood'):
        atlas.brushes[material]=woven
    stitching(p)
    head(p)
    coat(p)
    limbs(p)
    sword(p,0)
    return p


def finish(p,i):
    a=p.rig.joints['kit_waster']
    a.boxes.clear()
    x,y=HAND,Y
    bevel(a,'clog',x,y-.31,-.24,.97,4.62,.94)
    bevel(a,'cord',x,y-2.39,-.24,1.11,.52,1.17)
    bevel(a,'cord',x,y+1.64,-.24,3.2,.61,1.34)
    bevel(a,M,x,y+1.96,-.24,3.36,.33,1.48)
    def r(h,w,d):return R(y+h,w,d,min(d,w)*.26,x,-.24)
    bands(a,'wood',r(2.02,1.34,.89),r(12.96,1.21,.81),r(14,.23,.37))
    strip(a,'cherry',(x+.38,y+2.1,-.697),(x+.333,y+12.934,-.668),.196,.112)


def pose(p,i):
    clip=p.rig.clips['animation.novice.at_ease']
    stand(clip,16.17,27.6,4.13)
    set_pose(clip,'body',(.13,-4.76,3.03),(1.02,1.34,.72),.17)
    set_pose(clip,'head',(1.4,-14.51,-8.13),(1.43,-3.21,.87),.21)
    for s,side in SIDES:
        right=arm((6,0,19),(9,0,23),(-177,0,27))
        left=arm((-24,0,52),(31,0,-49),(13,-15,-31))
        for k,rot in zip(('arm','fore','grip'),facing(s,right if s>0 else left)):
            set_pose(clip,k+'_'+side,rot)
