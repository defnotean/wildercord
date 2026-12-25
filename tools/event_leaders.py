"""Four event silhouettes with independent windups, contacts and recoveries.

The axe cheek is a separate part, read verbatim by the contact solver.
The rival's equipment and profile are still rendered by the game. Keep the
space between the mantle and the visor open for the player's actual kit.
"""

from math import cos, sin, pi, radians
from rig_art import Rig, ZERO, SIDES, arc, offset
from oath_forge import PALETTE, gem
from oath_drill import clip, shift, between


DYES={
    **PALETTE,
    'palm':'572731 90412e cd7550 f69c69 ffd5a3',
    'brow':'1b111d 331824 542b29 855047 c17759',
    'coal':'0b0818 21172a 322230 473245 705264',
    'cloth':'380c1a 661123 952135 ce2d39 f97148',
    'silk':'c42664 f543b5 ffa3df',
    'pit':'050514 13091b 210d2b 401047 631461',
    'basalt':'080919 1a1026 34213d 503056 87516e',
    'rune':'751053 d51289 fc46c8',
    'gaze':'7e0c5d fd3495 fff3f1',
    'blush':'bb239b ff76ed fff9ff',
    'jade':'0f2632 17444b 186e68 38aa91 79e9b3',
    'linen':'62495a a17f73 dfc6a5 fce8c0 fffff1',
    'aureole':'ac5524 ffcb5c fff4cc',
    'aegis':'117668 57dabe d7fff0',
    'violet':'0d0a26 20183f 432572 6e3fbe ae69ef',
    'haze':'251844 563b91 8d6fc7 c2a0ff fbe1ff',
    'mirror':'38378f 7a8fea c2c8ff',
    'andromeda':'853bbe d685ff f5eaff'
}


def regalia(stem):
    return Rig('overhaul/'+stem,DYES,{'sun':'eyes','eye':'eyes','rose':'eyes','gaze':'eyes',
        'blush':'eyes','aqua':'eyes','aegis':'eyes','andromeda':'eyes','silk':'glow',
        'aureole':'glow','rune':'glow','amber':'glow','red':'glow','mirror':'glow'})


def privateer(r):
    # Fist root is in the solver's grip space. Knuckles rotate with the shaft.
    for s,n in SIDES:
        palm=r.root.joint('sword' if s>0 else 'off',*ZERO)
        palm.box('brow',0,0,0,4.1,3.72,4.65)
        for i in range(4):
            palm.box('palm',-.17*s,-1.72,1.28*i-1.92,4.01,1.59,1.18)
            palm.box('palm',-1.71*s,-.41,1.27*i-1.91,1.33,2.16,1.15,rz=s*9)
        palm.box('palm',-s*1.41,1.66,-1.03,2.36,1.8,2.87,ry=-s*21)
        arm=r.root.joint(n+'_arm',*ZERO)
        cuff=r.root.joint(n+'_cuff',*ZERO)
        arm.box('cloth',0,-3.61,0,5.81,8.73,5.75)
        arm.box('garnet',0,-1.97,0,6.94,5.3,6.83)
        arm.box('wine',0,-4.48,0,6.52,1.24,6.48)
        for i in range(3):
            arm.box('gold',s*3.56,-i*1.58,-1.24,.74,.77,.98,rx=45)
        arm.box('linen',0,-6.53,0,6.33,1.9,6.22)
        cuff.box('palm',0,-3.75,0,4.46,8.34,4.63)
        cuff.box('leather',0,-3.83,0,5.37,4.75,5.26)
        cuff.box('coal',0,-3.84,0,5.5,2.93,5.46)
        for i in (-1,1):
            cuff.box('old',0,-3.84+i*2.14,0,5.61,.62,5.42)
            cuff.box('gold',i*1.46,-3.74,-2.77,1.07,1.07,.52,rz=45)
            cuff.box('gold',s*2.76,-3.74,i*1.41,.61,1.03,1.04,rx=45)
    axe=r.joints['sword']
    axe.box('leather',0,0,-3.34,1.78,1.78,25.73)
    axe.box('brow',0,0,4.86,2.05,2.09,4.47)
    for i in (8.62,6.06,-4.63,-9.5,-15.73):
        axe.box('old',0,0,i,2.35,2.35,1.24)
        axe.box('gold',0,0,i-.49,2.47,2.47,.38)
    axe.box('mail',-.51,0,-12.42,4.46,3,4.39)
    axe.box('steel',-2.35,0,-12.42,1.56,2.91,4.67)
    axe.box('gold',-.1,0,-12.42,1.4,3.2,4.18)
    cheek=axe.joint('axe_edge',0,0,-12.4)
    # Dark forge marks and a stepped bright crescent. The beard hangs
    # below the socket, with a pronounced undercut on the inner edge.
    r.texture('edge',3,2,lambda x,y: ('pearl',4 if x==1 else 3))
    r.texture('flat',6,3,lambda x,y: ('steel',2 if x<2 else 3))
    for j,(start,end) in enumerate([(6.3,8.23),(5.6,9.14),(4.4,9.74),(3.7,10.32),
            (2.64,10.72),(1.21,10.97),(.91,11.19),(.89,11.22),(.9,11.09),
            (.93,10.86),(1.84,10.35),(4.39,9.81),(5.34,9.33),(6.51,8.84),(7.34,8.31)]):
        z=-19.11+j*.98
        cheek.box('steel',(start+end)*.5,0,z,end-start,1.78,.98,up='flat',down='flat')
        cheek.box('pearl',end-.22,0,z,1.21,1.94,.98,up='edge',down='edge',east='edge')
        if end-start>3:
            def bevel(x,y,step=j,low=start,high=end):
                depth=low+(high-low)*x/11
                if depth<2.91 or depth>high-1.39:
                    return 'lunar',1
                return 'steel',2 if step+int(depth*.68) in (6,7,8,15) else 1
            stamp=r.texture('cheek'+str(j),12,2,bevel)
            cheek.box('steel',(start+end)*.5-.43,0,z,end-start-1.63,2.12,.98,up=stamp,down=stamp)
    for s in (-1,1):
        y=s*1.13
        cheek.path('pearl',[(2.44,y,-13.61),(6.16,y,-15.46),(8.53,y,-13.86),
                             (6.94,y,-11.58),(5.09,y,-12.21),(5.97,y,-12.92)],.62,.46)
        cheek.box('amber',2.03,y,-12.51,1.09,.62,1.09,ry=45)

def bandit_captain():
    r=regalia('bandit_captain')
    trunk=r.root.joint('breast',0,13.1,0)
    head=trunk.joint('mask',0,24.7,-1.19)
    privateer(r)
    # Splayed riding boots, broad buckled cuffs and frayed surcoat.
    for s,n in SIDES:
        thigh=r.root.joint(n+'_thigh',s*3.91,13.22,0)
        shank=thigh.joint(n+'_greave',s*7.66,7.3,-.4)
        thigh.box('coal',s*5.74,10.01,-.27,6.72,9.33,7.02,rz=s*31)
        thigh.box('mail',s*7.37,8.19,-.44,7.03,2.39,7.26,rz=s*17)
        shank.box('leather',s*8.71,4.88,.11,5.38,6.31,5.71,rz=s*18)
        shank.box('coal',s*9.96,1.96,-1.17,6.11,3.74,8.36,ry=-s*14)
        shank.box('brow',s*10.32,1.56,-3.56,6.33,2.91,5.03,ry=-s*14)
        shank.box('night',s*9.93,.61,-1.43,6.65,1.17,9.36,ry=-s*14)
        shank.box('brow',s*8.49,5.75,-.16,6.28,2.47,6.25,rz=s*16)
        shank.box('gold',s*8.41,5.69,-3.45,2.61,2.54,.68,rz=s*17)
        shank.box('coal',s*8.41,5.69,-3.92,1.6,1.57,.47,rz=s*17)
        fold=trunk.joint(n+'_fold',s*2.33,14.7,1.9)
        fold.box('wine',s*5.59,10.3,3.19,8.48,9.88,4.44,rx=-15,rz=s*27)
        fold.box('cloth',s*6.97,11.62,1.07,3.16,7.62,7.67,rz=s*37)
        fold.box('old',s*9.24,8.37,1.29,3.22,.87,7.76,rz=s*37)
        for j in range(4):
            x=s*(2.1+j*1.34)
            trunk.box('garnet' if j%2 else 'cloth',x,19.06,.04,2.18,10.91,8.37,rz=-s*5)
            trunk.box('wine',s*(1.71+j*1.43),13.05,-3.92,1.72,5.1-.44*j,1.17,rz=s*(13+j*6))
        # Worn black tricorn, bright rolled edge and a clipped corner.
        head.box('brow',s*4.54,28.43,-1.28,2.31,6.37,6.56,rz=-s*6)
        head.box('coal',s*6.17,32.17,-1.65,8.83,2.44,9.91,rz=-s*6)
        head.beam('gold',(s*10.55,32.92,-6.65),(s*5.47,33.68,-6.65),.73,.93)
        head.beam('coal',(s*9.44,31.87,-6.19),(0,36.39,-6.51),3.19,1.87)
        head.beam('old',(s*9.49,33.46,-7.13),(0,37.98,-7.54),.83,.83)
        head.beam('gold',(s*9.46,33.71,-7.47),(0,38.27,-7.82),.44,.52)
    trunk.box('brow',0,18.96,-.15,13.46,12.04,8.36)
    trunk.box('coal',0,15.71,-.15,14.67,3.61,9.44,rz=6)
    trunk.box('leather',0,15.71,-.15,15.51,2.46,9.83,rz=6)
    trunk.box('gold',-.27,15.44,-5.14,5.24,3.96,.87,rz=6)
    trunk.box('brow',-.25,15.46,-5.81,3.82,2.72,.72,rz=6)
    trunk.box('gold',.59,15.57,-6.24,2.54,.77,.62,rz=6)
    trunk.beam('leather',(-6.41,16.31,-4.37),(6.95,23.27,-4.59),3.28,1.51)
    trunk.box('gold',2.73,21.34,-5.68,3.47,3.82,.62,rz=26)
    trunk.box('coal',2.73,21.34,-6.05,2.14,2.39,.5,rz=26)
    trunk.box('gold',2.27,21.09,-6.43,1.86,.64,.44,rz=26)
    # A coin bag at one hip. Little spoons and picks hang off the belt.
    bag=trunk.joint('purse',6.67,16.2,-5.09)
    bag.box('brow',6.89,12.1,-5.17,6.71,5.78,4.57,rz=8)
    bag.box('leather',6.89,11.83,-5.72,5.58,5.81,4.11,rz=8)
    bag.box('leather',6.31,15.89,-5.42,4.65,3.61,2.97,rz=13)
    bag.box('old',6.52,15.62,-5.91,5.31,1.19,3.31,rz=13)
    for j in range(3):
        bag.box('gold',6.94,11.64+j*.72,-7.98,3.02-j*.54,.59,.7)
        x=3.49-j*1.36
        bag.beam('steel',(x,14.53,-6.11),(x+.51,10.63-j*.68,-6.38),.49,.57)
        bag.box('pearl',x+.48,10.39-j*.68,-6.45,1.09,1.71,.57,rz=9)
    # Triangular kerchief with gold fringe.
    trunk.box('old',0,24.61,-.87,14.2,2.94,10.81,rz=-5)
    for j in range(5):
        trunk.box('gold' if j==4 else 'old',-1.54-j*.37,23.91-j*.94,-5.82,
                  12.83-2.34*j,1.34,2.44,rz=11)
    trunk.beam('gold',(4.33,23.61,-7.14),(-3.27,19.96,-7.14),.64,.59)
    knot=trunk.joint('knot',-6,24,3)
    knot.path('old',[(-6,24,3),(-12,26.69,4),(-17.41,25.18,4.3),(-19.18,21,3.18)],3.23,2.01)
    knot.path('gold',[(-6,25.29,1.92),(-12,27.91,2.91),(-17.69,26.39,3.18),(-19.86,21.34,2.16)],.62,.69)
    # Eyes are set well back below a lowered brow. The beard is built in
    # overlapping locks. One earring hangs in silhouette beside the braid.
    head.box('palm',0,28.42,-1.91,9.14,8.44,8.16)
    head.box('brow',0,31.83,-1.02,10.14,3.12,8.65)
    for s,_ in SIDES:
        head.box('coal',s*2.21,29.53,-6.19,3.15,1.28,.59,rz=s*10)
        head.box('pearl',s*2.17,29.47,-6.51,2.42,.92,.4,rz=s*9)
        head.box('eye',s*1.66,29.44,-6.77,.81,.94,.32)
        head.box('brow',s*2.16,30.43,-6.59,4.26,1.06,.92,rz=s*18)
        head.box('brow',s*2.16,26.38,-6.46,4.3,3.23,2.61,rz=s*5)
        head.box('leather',s*2.43,27.31,-7.64,4.72,1.39,1.47,rz=-s*17)
        head.box('brow',s*4.06,28.37,-5.57,1.69,5.09,2.63,rz=-s*4)
        head.box('leather',s*4.19,28.16,-6.68,1.38,3.25,1.07,rz=-s*12)
        head.box('palm',s*5.16,28.44,-4.28,1.86,2.49,1.21,rz=-s*17)
    for j in range(-2,3):
        head.box('coal' if j%2 else 'brow',j*1.28,25.57+abs(j)*.26,-6.51,
                 1.91,4.25-.84*abs(j),2.65,rz=-j*4)
    head.box('palm',0,28.38,-7.13,1.93,2.46,2.44,rx=-9)
    head.box('pearl',.36,26.08,-7.95,2.21,.56,.6,rz=-4)
    head.hoop('gold',5.36,27.04, -4.85,1.29,.49,.51,n=8)
    head.box('coal',0,33.11,-1.48,11.14,5.52,9.35)
    head.box('garnet',0,32.83,-1.56,11.48,1.81,10.11)
    plume=head.joint('plume',-5.38,34.39,0)
    path=[(-5.33,34.51,.22),(-7.41,37.84,.41),(-11.69,40.1,0),
          (-15.01,39.42,-.1),(-18.27,36.85,-.69),(-18.64,33.17,-1.11)]
    plume.path('wine',path,3.41,2.89)
    plume.path('cloth',[(x,y+.89,z-.57) for x,y,z in path],2.96,2.77)
    for i,(x,y,z) in enumerate(path[1:5]):
        plume.beam('garnet',(x,y+1.19,z-1.26),(x-1-i*.31,y-1.64,z-1.81),1.38,.99)
    plume.path('red',[(x,y+1.89,z-.94) for x,y,z in path[1:-1]],.68,1.01)
    gem(head,-6.19,34.33,-2.8,2.37,'red')
    return captain_drill(r)


def captain_drill(r):
    # Angles give the direction of the haft, elevation and twist of
    # the cutting plane. A high guard, a shoulder check, a full finish.
    rest=((13.82,20.31,-8.09,8,78,-4),(-14.71,15.48,-6.63,-24,-51,24),
          (-6,-7,-3),ZERO,0,0)
    for walking in (False,True):
        duration=1.32 if walking else 3.17
        frames={}
        for k in range(17):
            a=pi*k/8
            x,y,z=sin(a),cos(a),sin(2*a)
            if walking:
                pose=shift(rest,(.62*z,.38+1.06*z,2.62*x,7*x,3*y,5*z),
                    (1.22*y,.87*z,-4.51*x,-5*x,7*z,2*y),
                    (-3+1.85*z,7*x,3.27*y),(1.23*y,.54-.74*abs(x),-.73*z),14*x,6+2*z)
            else:
                pose=shift(rest,(.46*x,.5*y,.51*z,1.87*x,1.72*z,1.7*x),
                    (.81*z,.66*y,.61*x,-3*z,3*x,3*y),
                    (1.72*y,2*x,-1.09*z),(.31*x,.36*y,0),1.4*z,3*y)
            frames[k*duration/16]=(pose,x)
        clip(r,'captain','walk' if walking else 'idle',duration,frames,True)

    def attack(name,back,through,exit_pose):
        # Sample palms and elbows frequently enough that the haft never
        # has to spin the long way when a roll crosses the vertical.
        states={0:(rest,0),.33:(between(rest,back,.55),.36),.61:(back,.76),.8:(back,1)}
        for i in range(1,13):
            a=i/6
            here=between(back,through,a) if i<=6 else between(through,exit_pose,a-1)
            states[.8+i/30]=(here,cos(i*pi/12))
        states[1.34]=(exit_pose,-.61)
        states[1.61]=(between(rest,exit_pose,.58),.09)
        states[1.8]=(rest,0)
        clip(r,'captain',name,1.8,states)

    def at(p,q,body,drop=0,step=0,cloth=7):
        return p,q,body,(0,drop,0),step,cloth
    pull=(-11,21,4,15,-33,40)
    jab=(-13,19,-12,11,8,10)
    tuck=(-6,24,-9,-37,46,18)
    chops=[
        (at((-3,26,-8,94,16,-24),jab,(4,48,-11),.81,-8),
         at((1,18,-15,1,-13,-10),pull,(-11,-3,-7),-.81,14,15),
         at((17,15,-4,-111,-16,-17),pull,(-14,-54,6),-1.37,17,31)),
        (at((7,32,1,0,128,-89),tuck,(18,-28,4),.53,-13),
         at((2,17,-16,0,-2,-90),pull,(-13,11,-4),-1,21,24),
         at((1,9,-11,1,-41,-91),pull,(-24,26,-9),-2.2,17,38)),
        (at((16,12,-1,-75,-28,-165),pull,(-14,-54,7),-2.1,8,17),
         at((3,14,-12,4,-9,-183),tuck,(-8,4,2),-1,-16,28),
         at((-1,27,-9,77,21,-211),jab,(6,47,-6),.55,-9,15))]
    for j,stroke in enumerate(chops):
        attack('m'+str(1+j),*stroke)

    signals=[
        ((16,24,-4,-31,57,-9),(-3,13,-8,-41,-61,0),(-8,33,-4),
         (17,19,0,-57,44,4),(-3,24,-16,32,5,0),(-16,-34,4)),
        ((14,28,2,13,97,-7),tuck,(8,23,2),
         (11,21,-6,-21,39,-27),(-14,13,-6,-12,-35,4),(-23,-7,4)),
        ((16,17,-1,-63,-19,-10),tuck,(-15,-33,18),
         (5,31,-7,3,66,-24),(-14,26,-9,-42,25,12),(6,18,1)),
        ((11,17,-4,-45,34,0),(-14,26,-7,-41,31,0),(-5,-34,9),
         (17,22,-8,-32,28,2),(-2,12,-14,66,-53,2),(-17,42,-12)),
        ((10,27,2,32,63,-7),(-12,28,3,-18,21,-11),(15,6,1),
         (14,11,-9,-18,-17,2),(-14,13,-9,-6,-31,-8),(-22,3,-7))]
    for j,(p,q,b,u,v,w) in enumerate(signals):
        pose=at(u,v,w,-.86,7-j*4,23)
        attack('m'+str(j+4),at(p,q,b,0,-5,9),pose,shift(pose,hips=(0,-.66,0),lean=(-5,7,-3)))
    attack('cast',at((16,26,1,13,71,-17),pull,(3,14,6)),rest,shift(rest,step=11))
    hurt=shift(rest,(3,-4,1,-31,-19,8),(2,7,-2,24,0,0),(-16,19,8),(0,-2,0),6,7)
    attack('open',rest,hurt,hurt)
    fallen=at((16,4,-1,-61,-7,9),(-13,6,-4,-36,-14,31),(-62,6,-19),-6,16,14)
    attack('die',hurt,fallen,fallen)
    return r

def riftcaller():
    r=regalia('riftcaller')
    core=r.root.joint('core',0,20,0)
    core.box('basalt',0,21.2,0,8.61,8.7,6.03)
    core.box('pit',0,20.13,0,6.68,10.27,6.44)
    core.box('pit',0,15.42,0,5.67,4.38,5.11)
    core.box('old',0,17.22,0,8.64,1.57,6.59)
    core.box('basalt',0,17.37,0,8.88,.84,6.91)
    gem(core,0,17.22,-3.9,2.54,'rune')
    gem(core,0,20.06,-3.61,2.39,'aegis','old')
    hood=core.joint('hood',0,23.81,0)
    # The entire inside of the cowl is a vertical eye. The cheeks and
    # exposed black background stop the pupil from washing into the rim.
    hood.box('pit',0,27.96,-.23,8.77,9.08,7.91)
    hood.box('night',0,28.61,-4.32,7.26,7.77,1.72,rz=45)
    eye=hood.joint('eye',0,28.76,-5.11)
    for j in range(-4,5):
        width=(.76,2.17,3.71,4.71,5.23)[4-abs(j)]
        eye.box('rune' if abs(j)>2 else 'gaze',0,28.76+j*.91,-5.25,width,.96,.59)
    eye.box('pit',0,28.57,-5.66,1.19,6.76,.38)
    eye.box('blush',.61,29.74,-5.81,.52,1.68,.28)
    gem(hood,0,34.28,-2.77,1.69,'silk','old')
    lower=core.joint('whorl',0,15.64,.18)
    lower.path('basalt',[(0,16,0),(-1.6,10,0),(1.31,8,.5),(3.56,7,.12),
              (3.49,5.11,-.21),(-.1,3.26,0),(-.91,1.81,0)],1.85)
    lower.path('rune',[(1.51,9,.42),(4.1,7,-.1),(4.04,5.01,-.62),(-.31,2.69,.05)],.61)
    lower.path('pit',[(0,14,0),(2.88,11,1),(-1,7,-.37),(-3.31,6,.2),(-4.27,3,.49)],1.07)
    tablets=core.joint('wheel',0,26.72,4.5)
    tablets.hoop('rune',0,26.72,4.54,12.74,1.19,1.27,17,start=-2,stop=182)
    tablets.hoop('silk',0,26.72,3.8,12.05,.56,.87,18,start=6,stop=174)
    for s,n in SIDES:
        # Broken runestones pivot with the wheel. Crooked glyph strokes
        # give each stone its own face, including the two inner fragments.
        for j in range(2):
            angle=24+j*36
            x,y,z=arc(0,26.72,13.52,angle,3.79)
            x*=s
            part=tablets.joint(n+'_stone'+str(j),x,y,z)
            part.box('basalt',x,y,z,4.72,6.11,2.21,rz=-s*(86-angle))
            part.box('pit',x,y,z-1.04,4.05,5.58,1.23,rz=-s*(86-angle))
            shape=[(-.96,-1.96),(.36,-.29),(-1.27,.44),(.6,1.58)] if j else [
                (-1.69,1.18),(-.22,-.61),(1.26,.48),(.63,-1.02)]
            part.path('rune',[(x+s*u,y+v,z-1.81) for u,v in shape],.68,.64)
            for b in range(3):
                part.box('basalt',x+s*(2.15+.83*b),y+2.84-b*1.52,z-1.4,
                         1.38-.28*b,1.88-.31*b,1.17,rz=s*(48-13*b))
        hood.beam('basalt',(0,34.31,-3.06),(s*6.28,27.71,-3.24),2.35,6.89)
        hood.beam('rune',(0,34.4,-5.93),(s*6.21,27.67,-6.07),.62,1.08)
        hood.path('basalt',[(s*5.62,28.77,-4.17),(s*4.81,23.43,-4.02),
                  (s*2.31,20.22,-3.12)],1.97,2.33)
        hood.beam('rune',(s*5.27,27.21,-5.69),(s*4.82,22.51,-5.69),.61,.61)
        hood.path('basalt',[(s*4.18,30.39,.33),(s*6.78,32.07,-.21),(s*7.38,35.21,-.57)],1.31,1.67)
        core.beam('old',(s*5.12,23.42,-3.57),(0,19.06,-3.41),.99,.91)
        core.box('basalt',s*6.68,25.63,0,6.01,2.44,6.48,rz=-s*9)
        core.box('pit',s*6.55,24.58,0,5.1,2.39,5.24,rz=s*9)
        core.box('old',s*6.62,25.11,-3.57,5.91,.68,.71,rz=-s*12)
        gem(core,s*6.93,24.8,-3.41,1.99,'rune','old')
        for j in range(2):
            core.beam('basalt',(s*(6+j*2),25,1),(s*(8+j*3),29-j*1.03,.56),1.52,1.39)
        hem=core.joint(n+'_vest',s*2.26,16.94,0)
        hem.box('basalt',s*3.98,13.05,.27,4.59,9.15,5.81,rz=s*19)
        hem.box('pit',s*3.13,11.51,-1.03,3.68,11.16,5.36,rz=s*11)
        hem.box('rune',s*1.91,11.12,-3.85,.62,10.71,.92,rz=s*9)
        hem.box('pit',s*1.27,10.37,-2.61,2.58,12.76,2.66,rz=s*4)
        hem.path('rune',[(s*.57,15.11,-4.19),(s*.57,12.44,-4.19),(s*2.07,11.05,-4.19),
                         (s*.54,9.77,-4.19),(s*.52,6.01,-4.19)],.74,.62)
        hem.path('rune',[(s*3.81,15.67,-1.11),(s*7.44,10.48,-1.49),
                         (s*11.37,8.14,-.53),(s*11.07,5.71,.4),(s*9.37,4.31,.26)],1.34,1.93)
        hem.beam('gold',(s*2.43,17.14,-3.73),(s*5.78,15.33,-3.65),.87,.87)
        for low in (False,True):
            dx= -1.64 if low else 0
            ref=n+('_lower' if low else '_upper')
            h=17.52 if low else 24.64
            elbow=h-4.09
            wrist=h-5.56 if low else h-3.52
            arm=core.joint(ref,s*(6+dx),h,0)
            fore=arm.joint(ref+'_wrist',s*(10.87+dx),elbow,-.97)
            arm.beam('basalt',(s*(6+dx),h,0),(s*(10.87+dx),elbow,-.97),2.05,2.08)
            arm.box('old',s*(9.06+dx),h-2.44,-.54,.73,2.19,2.33,rz=-s*37)
            fore.box('basalt',s*(10.87+dx),elbow,-.97,2.48,2.27,2.45,rz=45)
            fore.beam('pit',(s*(10.87+dx),elbow,-.97),(s*(16.27+dx),wrist,-3.06),1.83,1.93)
            fore.box('old',s*(14.77+dx),wrist,-2.67,.87,2.17,2.28,rz=s*(3 if not low else -21))
            hand=fore.joint(ref+'_palm',s*(16.67+dx),wrist,-3)
            x=17.49+dx
            hand.box('basalt',s*x,wrist,-3.31,3.19,1.88,2.83,rz=s*13)
            for k in (-1,0,1):
                a=x+1.82*k
                z=-3.22-(1-abs(k))*.93
                hand.path('basalt',[(s*(x+k),wrist,z),(s*a,wrist+1.41,z),
                          (s*(a-.18),wrist+2.47,z),(s*(a-.97*k),wrist+2.98,z)],.83,.88)
            spark=hand.joint(ref+'_ember',s*x,wrist+4.57,-3.42)
            gem(spark,s*x,wrist+4.57,-3.42,1.5 if low else 2.24,'blush','rune')
            if not low:
                for a in range(4):
                    spark.beam('silk',arc(s*x,wrist+4.57,.88,a*90,-3.51),
                               arc(s*x,wrist+4.57,2.57+1.03*(a%2),a*90,-3.51),.49,.61)
    return breach_drill(r)

def breach_drill(r):
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',1.95 if walk else 3.7,True)
        c.sway('core',(1.04 if walk else .34,1.19,.43),.09,move=True)
        c.sway('core',(2.9,4.7,1.24),base=(-9 if walk else 0,0,0))
        c.sway('hood',(1.91,-3,-2.07),.12)
        c.sway('eye',(0,.64,.19),.37,move=True)
        c.sway('whorl',(9,39,14),.08)
        c.sway('wheel',(0,6,8),.18)
        for s,n in SIDES:
            c.sway(n+'_vest',(-7,10*s,4*s),s*.14,base=(-13 if walk else 0,0,s*2))
            for j in (0,1):
                c.sway(n+'_stone'+str(j),(1.07*s,1.57,.59),s*.15+j*.22,move=True)
                c.sway(n+'_stone'+str(j),(11*s,16,10*s),s*.18+j*.14)
                p=n+('_lower' if j else '_upper')
                c.sway(p,(6,8*s,5*s),j*.32+s*.11)
                c.sway(p+'_wrist',(-6,8,8*s),j*.31+.19)
                c.sway(p+'_palm',(11,17,-9*s),j*.5+s*.18)
                c.sway(p+'_ember',(.27,.77,.24),j*.33+.14,cycles=2,move=True)
                c.sway(p+'_ember',(16,0,s*28),.13+j*.5)
    # The caster can wind in different directions with both sets of
    # hands: gathering, reaching, cutting the sky or crushing a wound.
    orders=[
        ((7,19,-11),(-19,-23,4),(-14,9,-32,21),(28,41,77,69),-1,19),
        ((-7,-24,11),(4,29,-13),(39,-34,13,-27),(-19,15,67,-42),3,-37),
        ((4,32,7),(-14,-39,-9),(-21,48,-6,-27),(62,-42,-23,34),-.61,41),
        ((-15,8,-3),(12,-2,0),(8,37,53,31),(-36,-28,-16,-35),4,29),
        ((18,-9,11),(-27,7,-11),(52,51,-23,-26),(2,-12,34,13),-2,-23),
        ((-1,-33,-8),(-18,17,6),(2,48,28,-21),(5,-24,82,-22),1,-33),
        ((10,4,0),(-22,1,-2),(-43,-41,16,15),(32,39,82,72),-2,15),
        ((6,11,-16),(-15,-28,21),(12,-32,24,15),(6,53,-41,75),1,-18),
        ((-3,-6,17),(9,4,-4),(-22,-22,-31,-14),(63,61,16,-25),2,46),
        ((-18,-12,0),(21,13,0),(51,52,-13,-12),(27,1,-31,-34),4,-30)]
    for idx,name in enumerate([f'm{i+1}' for i in range(10)]+['cast','open','die']):
        wind,hit,coil,snap,rise,twirl=orders[idx if idx<10 else [5,2,3][idx-10]]
        c=r.clip(name,1.83)
        die=name=='die'
        c.attack('core',wind,(-58,39,24) if die else hit,(-83,49,27) if die else ZERO)
        c.attack('core',(0,.81,1.43),(0,-11 if die else rise,-1.4),
                 (0,-15,0) if die else ZERO,move=True)
        c.attack('hood',(13,0,-wind[2]),(hit[0]*-.71,hit[1]*-.61,0))
        c.attack('eye',(0,-.71,0),(0,.67,-.89),move=True)
        c.attack('wheel',(9,-11,-twirl),(0,0,twirl),(0,0,twirl*1.31))
        c.attack('whorl',(8,-twirl*1.5,-14),(-19,twirl*2,11))
        for s,n in SIDES:
            c.attack(n+'_vest',(13,-11*s,17*s),(-28,17*s,-4*s))
            for j in (0,1):
                c.attack(n+'_stone'+str(j),(-21,16,31*s),(22,-22*s,-29*s))
                c.attack(n+'_stone'+str(j),(-s*1.58,-1.62,0),(s*2.76,1.8+j*2.1,-3.1),move=True)
                p=n+('_lower' if j else '_upper')
                k=(s+1)//2+2*j
                v,u=coil[k],snap[k]
                c.attack(p,(12,-17*s,v*s),(-10,(28+u*.48)*s,u*s*.82))
                c.attack(p+'_wrist',(8,17*s,-v*s*.5),(-22,s*(17+u*.29),u*s*.35))
                c.attack(p+'_palm',(33,0,-s*v*.43),(-72,s*11,s*u*.17))
                c.attack(p+'_ember',(0,-.96,.26),(0,2.61,-.73),move=True)
                c.attack(p+'_ember',(0,0,-61*s),(0,32*s,88*s))
    return r

def tribulation_herald():
    r=regalia('tribulation_herald')
    torso=r.root.joint('torso',0,17.91,0)
    torso.box('jade',0,19.13,0,8.06,12.82,6.27)
    torso.box('linen',0,22.25,-.52,9.44,6.32,6.31)
    torso.box('old',0,18.82,-.08,9.87,2.48,7.27)
    torso.box('gold',0,18.08,-.04,10.06,.86,7.42)
    gem(torso,0,19.33,-4.27,2.89,'aegis')
    veil=torso.joint('veil',0,24.82,0)
    veil.box('old',0,29.44,0,7.98,8.78,6.23)
    veil.box('jade',0,29.03,-.61,7.67,7.21,6.37)
    veil.box('pearl',0,29.96,-3.68,6.33,5.69,1.94)
    veil.box('pearl',0,27.88,-3.82,4.73,4.68,1.72,rz=45)
    veil.box('linen',0,29.77,-4.72,.76,5.57,.62)
    veil.box('gold',0,26.33,-4.54,.64,3.86,.49)
    veil.box('old',0,33.47,-.21,9.64,1.97,7.72)
    veil.box('gold',0,34.69,-.21,10.67,1.34,7.97)
    veil.box('jade',0,35.39,-2.84,3.51,6.07,3.11)
    veil.box('gold',0,38.64,-2.84,4.34,.89,3.61)
    gem(veil,0,35.54,-4.31,2.61,'aegis')
    apron=torso.joint('apron',0,17.69,-3.41)
    apron.box('jade',0,11.03,-4,6.24,13.31,2.03,rx=5)
    apron.box('jade',0,5.94,-4.92,4.94,4.92,1.84,rz=45)
    apron.box('linen',0,4.32,-4.46,4.17,4.17,1.61,rz=45)
    apron.box('gold',0,2.78,-4.43,1.22,4.31,.88)
    apron.box('gold',0,12.95,-5.16,.94,9.91,.67,rx=5)
    gem(apron,0,9.92,-5.4,2.38,'aegis','gold')
    for s,n in SIDES:
        veil.box('old',s*1.68,29.9,-4.97,1.86,.62,.34,rz=s*25)
        veil.box('aegis',s*1.62,29.86,-5.13,1.29,.44,.37,rz=s*25)
        veil.box('gold',s*3.97,30.58,-2.01,.92,6.19,4.17,rz=s*7)
        veil.box('jade',s*5.54,30.38,.01,2.14,8.76,3.08)
        veil.box('gold',s*5.62,30.74,-1.69,.68,8.28,.68)
        gem(veil,s*5.62,28.81,-1.94,1.74,'aureole')
        torso.box('gold',s*3.61,23.61,-3.75,1.34,6.48,1.27,rz=-s*34)
        torso.box('old',s*5.74,25.31,.47,5.07,2.34,6.12,rz=-s*13)
        torso.box('linen',s*5.69,26.3,.09,6.41,2.08,6.52,rz=-s*17)
        skirt=torso.joint(n+'_skirt',s*2.43,17.5,.9)
        for j in range(4):
            x=s*(4.26+j*1.17)
            y=15.37-3.56*j
            skirt.box('linen',x,y,.1,6.31+j*.34,6.51,7.06+j*.49,rz=-s*18,rx=-6)
            skirt.box('gold',x+.37*s,y-2.06,-.04,6.6+j*.34,.71,7.39+j*.49,rz=-s*18,rx=-6)
            skirt.box('snow',x+1.83*s,y-.11,-4.11-j*.25,2.03,4.77,.95,rz=s*11)
        skirt.box('jade',s*5.88,9.71,3.08,3.38,15.88,5.18,rz=s*16)
        apron.box('gold',s*2.84,11.69,-4.88,.71,11.66,.91,rx=6)
        apron.path('aegis',[(s*.91,14.87,-5.27),(s*1.73,14.11,-5.34),(s*1.77,12.37,-5.48)],.44)
        arm=torso.joint(n+'_bicep',s*6.1,24.12,0)
        arm.beam('jade',(s*6,24.53,0),(s*10.35,19.56,.34),3.44,3.62)
        arm.box('pearl',s*8.21,22.22,.17,4.62,5.32,4.23,rz=s*38)
        elbow=arm.joint(n+'_sleeve',s*10.35,19.56,.34)
        wrist=(s*13.15,20.13 if s>0 else 18.92,-6.73)
        elbow.beam('jade',(s*10.35,19.56,.34),wrist,3.57,3.77)
        elbow.box('linen',s*11.49,15.46,-2.48,5.12,12.79,6.41,rz=-s*9,rx=6)
        elbow.box('gold',s*11.84,15.26,-5.93,4.92,13.14,1.31,rz=-s*9)
        elbow.box('jade',s*11.78,15,-6.67,3.41,11.56,1.1,rz=-s*9)
        elbow.box('aegis',s*11.43,13.18,-7.27,.52,6.44,.48,rz=-s*9)
        gem(elbow,s*11.04,10.64,-7.24,1.62,'aegis')
        elbow.box('gold',s*10.41,8.35,-2.58,5.51,1.19,6.77,rz=-s*9)
        hand=elbow.joint(n+'_palm',*wrist)
        if s<0:
            hand.box('pearl',-14.31,18.93,-6.73,4.44,1.66,3.44,rz=-8)
            for j in range(4):
                tip=-18.82-1.32*sin(pi*j/3)
                hand.beam('linen',(-15.61,19,-8+j*.87),(tip,19.72,-8.33+j*1.08),.73)
                hand.box('gold',tip,19.84,-8.33+j*1.08,.91,.78,.68,rz=-21)
            hand.beam('gold',(-13.51,19,-8.16),(-15.51,20.39,-9.77),.94)
            hand.box('aegis',-17.66,21.37,-7.81,1.83,1.83,1.83,rz=45)
            continue
        hand.box('linen',*wrist,3.91,3.47,3.97)
        for j in range(4):
            hand.box('pearl',13.76,18.81+.91*j,-8.35,3.39,.79,1.41,rz=-7)
        pole=hand.joint('staff',*wrist)
        pole.box('leather',13.61,20.77,-7.32,1.27,37.15,1.26)
        pole.box('gold',13.61,20.77,-7.81,.61,37.53,.53)
        for y in (2.88,6.22,16.89,23.11,26.92,36.98,39.02):
            pole.box('gold',13.61,y,-7.32,2.12,1.21,2.09)
            pole.box('old',13.61,y-.47,-7.32,2.24,.49,2.18)
        wheel=pole.joint('chime',13.61,31.83,-7.32)
        for j in (-1,0,1):
            wheel.hoop('gold',13.61+j*1.91,31.83,-7.04-.78*j,4.74,.78,1.03)
        gem(wheel,13.61,31.83,-8.46,2.7,'aureole')
        for j in (-1,1):
            x=13.61+j*4.49
            clapper=wheel.joint('clapper'+str(1+j),x,29.67,-8.21)
            clapper.box('old',x,26.25,-8.21,.57,6.74,.66)
            clapper.box('jade',x,22.43,-8.21,1.16,5.27,1.14)
            for y in (27.16,24.81):
                gem(clapper,x,y,-8.34,1.24,'aegis','gold',.71)

    dial=torso.joint('dial',0,24.33,5.47)
    dial.hoop('old',0,24.33,5.47,10.56,.74,1.04,16,-18,198)
    for j in range(9):
        a=90+(j-4)*26
        x,y,z=arc(0,24.33,16.67,a,5.46)
        plate=dial.joint('vow'+str(j),x,y,z)
        for material,w,length,d,dz in [('gold',3.46,10.44,1.48,0),('linen',3.02,9.72,1.16,-.53),
                                       ('jade',.84,8.11,.57,-1.38)]:
            plate.box(material,x,y,z+dz,w,length,d,rz=a-90)
        for offset_y in (3.13,-3.13):
            tx,ty,tz=arc(0,24.33,16.67+offset_y,a,z-1.52)
            plate.box('aegis' if offset_y>0 else 'gold',tx,ty,tz,2.38,.69,.61,rz=a-90)
        tx,ty,tz=arc(0,24.33,20.68,a,z-1.62)
        gem(plate,tx,ty,tz,1.55,'aegis','jade',.64)
    return temple_drill(r)


def temple_drill(r):
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',2.21 if walk else 4.2,True)
        c.sway('torso',(.42,.84,.44),move=True)
        c.sway('torso',(1.86,3.42,1.81),base=(-6 if walk else 1,0,0))
        c.sway('veil',(-3,4,-1),.24)
        c.sway('apron',(-5,1,1),.37,base=(-16 if walk else 0,0,0))
        c.sway('staff',(3,3,2),.38,base=(1,0,6))
        c.sway('chime',(4,16,3),.28)
        c.sway('dial',(2,4,3),.14)
        for s,n in SIDES:
            c.sway(n+'_skirt',(-8,4*s,3*s),s*.27,base=(-17 if walk else -2,0,0))
            c.sway(n+'_bicep',(3,4*s,5*s),s*.24)
            c.sway(n+'_sleeve',(-2,1,3*s),s*.24)
            c.sway(n+'_palm',(-4,-4,2*s),s*.19)
            c.sway('clapper'+str(s+1),(5,11,s*15),s*.21)
        for j in range(9):
            c.sway('vow'+str(j),(.42*cos(j*.69),.94,.24),j/9,cycles=2,move=True)
            c.sway('vow'+str(j),(0,8,2.4),j/9+.23)
    # Ring, answer, procession, and the outward and inward staves of
    # the blessing use different poses and orders for the nine tablets.
    calls=[
        ((8,17,-7),(-19,-8,11),(-17,42),(1,-44),-17,0),
        ((-9,-24,3),(3,19,-5),(5,15),(69,19),21,1),
        ((19,-3,0),(-3,1,0),(34,59),(72,69),-9,2),
        ((4,-38,-8),(-7,37,12),(-11,58),(38,-7),37,3),
        ((-6,-8,23),(8,6,-18),(41,-11),(11,44),-28,4),
        ((13,27,5),(-13,-25,-12),(28,-6),(2,48),-17,1),
        ((7,0,-6),(-12,11,1),(34,11),(-21,47),-4,4),
        ((-11,18,-11),(7,-27,5),(21,26),(-14,68),13,3),
        ((19,3,4),(-23,21,-3),(-7,39),(19,-6),24,2),
        ((7,-13,4),(-9,3,-17),(-18,5),(24,5),-6,0)]
    for i,name in enumerate([f'm{i+1}' for i in range(10)]+['cast','open','die']):
        wind,hit,coil,snap,toss,mode=calls[i if i<10 else [5,0,6][i-10]]
        c=r.clip(name,1.87)
        dying=name=='die'
        c.attack('torso',wind,(59,12,-24) if dying else hit,(71,18,-38) if dying else ZERO)
        c.attack('torso',(0,2.88,-.24),(0,-13 if dying else -1.15+mode*.77,-1.1),
                 (0,-14,0) if dying else ZERO,move=True)
        c.attack('veil',(8,-wind[1]*.7,0),(-12,-hit[1]*.71,5))
        c.attack('apron',(-11,3,0),(-22,6,-3))
        c.attack('staff',(-11,6,toss),(13,-33,-toss*1.14))
        c.attack('chime',(7,-44,22),(-12,56,-42))
        c.attack('dial',(4,2,-toss*.51),(-9,-hit[1]*.48,toss*.63))
        for s,n in SIDES:
            k=(s+1)//2
            c.attack(n+'_bicep',(17,-11*s,coil[k]*s),(31,(6+toss*.92)*s,snap[k]*s))
            c.attack(n+'_sleeve',(-11,0,-s*coil[k]*.61),(-26,-toss*.5,-s*snap[k]*.71))
            c.attack(n+'_palm',(0,7,s*14),(-21,s*27,-s*19))
            c.attack(n+'_skirt',(-11,0,s*5),(-24,s*toss,s*16))
            c.attack('clapper'+str(s+1),(1,10,s*22),(-21,0,-s*33))
        for j in range(9):
            # Order is a ripple across the fan, not nine copies of the
            # same bob. Every path meets at the moment the field breaks.
            rank=(abs(4-j)*2,j,8-j,(j*4)%9,8-abs(4-j)*2)[mode]
            b='vow'+str(j)
            before=arc(0,0,2.61+.4*(j%2),90+(j-4)*26,1.81)
            end=arc(0,0,-5.77 if dying else .37*mode-.94,90+(j-4)*26,-2.76)
            at=.11+rank*.036
            c.move(b,{0:ZERO,at:ZERO,at+.117:before,.56:end,.68:offset(end,z=.8),1:ZERO})
            c.rot(b,{0:ZERO,at:(0,5,0),at+.115:(0,68,17),.56:(-7,0,-8),.74:(4,-23,5),1:ZERO})
    return r

def tribulation_shadow():
    r=regalia('tribulation_shadow')
    mantle=r.root.joint('mantle',0,22,0)
    # Keep a ten pixel space above the throat free for the stolen
    # profile. The clasp floats just proud of the player's chestplate.
    gem(mantle,0,22.39,-4.76,2.58,'andromeda','lunar',.77)
    mantle.box('violet',0,22.41,3.74,10.27,3.27,3.67)
    jewel=mantle.joint('crown',0,36.96,.39)
    jewel.hoop('andromeda',0,36.92,.26,2.38,.65,1,4)
    jewel.box('haze',0,36.92,.24,1.88,1.88,1.31,rz=45)
    jewel.box('mirror',0,36.92,-.56,.81,.81,.89,rz=45)
    for s,n in SIDES:
        mantle.beam('haze',(0,22.68,-4.26),(s*7.76,25.04,-2.55),1.83,1.18)
        mantle.beam('mirror',(0,23.12,-4.87),(s*7.72,25.61,-3.14),.58,.74)
        hood=mantle.joint(n+'_hood',s*6.43,24.47,.25)
        v=[(s*6.11,24.36,.54),(s*9.84,26.22,1.04),(s*11.03,29.83,2.78),
           (s*9.71,33.01,3.51),(s*6.72,35.73,4.73)]
        hood.path('violet',v,2.36,3.69)
        hood.path('haze',[offset(p,z=-1.11) for p in v],1.53,2.27)
        hood.path('mirror',[offset(p,x=s*.78,z=-1.89) for p in v],.62,1.42)
        for j in range(3):
            hood.box('haze',s*(6.81+j*.88),23.51-j*1.64,.47,
                     4.53,.98,6.24,rz=-s*(27+7*j))
        scarf=mantle.joint(n+'_veil',s*4.25,23.73,3.19)
        for j in range(6):
            x=s*(5.07+j*1.86)
            y=22.16-j*2.86
            z=4.46+j*.83
            scarf.box('violet',x,y,z,6.74-j*.54,5.22,2.39,rx=-18,rz=s*32)
            scarf.box('haze',x+s*(3.12-j*.27),y,z-.51,1.16,5.24,2.16,rx=-18,rz=s*32)
        stripe=mantle.joint(n+'_ribbon',s*4.21,21.52,4)
        points=[(s*4.44,21.66,4),(s*10.81,20.51,5.21),(s*16.87,21.31,6.31),
                (s*20,19.83+s*1.63,6.89),(s*21.62,15.33+s*3.21,6.77),
                (s*19.52,12.66+s*3.83,6.89)]
        stripe.path('violet',points,1.83,2.16,.81)
        stripe.path('haze',[offset(p,y=.67,z=-.54) for p in points],.73,1.42)
        tail=mantle.joint(n+'_tail',s*3.11,20.09,4.42)
        tail.path('violet',[(s*3.42,21,4.19),(s*6.81,13.04,4.79),(s*10.11,9.08,5.71),
                  (s*10.75,5,6.13),(s*8.71,2.36,6.29)],2.12,2.81,.73)
        for i,(x,y,size,turn) in enumerate([(17.54,35.42,5.11,-38),(19.74,29.49,4.75,-60),
                                           (14.68,26.42,3.12,-28),(12.68,37.47,2.44,32)]):
            z=1.62+i*.64
            wing=mantle.joint(n+'_glass'+str(i),s*x,y,z)
            wing.box('night',s*x,y,z,size*.69,size*1.36,1.37,rz=s*turn)
            wing.box('lunar',s*x,y,z-.57,size*.58,size*1.29,1.12,rz=s*turn)
            wing.box('mirror',s*x,y,z-1.11,size*.43,size*1.11,.57,rz=s*turn)
            wing.box('aqua',s*x-.7,y+.76,z-1.41,.49,size*.63,.61,rz=s*(turn-9))
            wing.box('haze',s*(x+3.56),y-.67,z,1.26,1.57,1.21,rz=s*(33+i))
            wing.box('mirror',s*(x-2.63),y-2.41,z-.22,.82,.81,.96,rz=-s*(17+i))
    # A clasped sash crosses the worn breastplate but leaves its centre exposed.
    for i in range(7):
        gem(mantle,4.78-i*1.67,20.68-i*.91,-4.38,1.26,'haze','lunar',.47)
    for s,n in SIDES:
        flap=mantle.joint(n+'_panel',s*3.07,13.81,1.41)
        for j in range(4):
            flap.box('violet',s*(5.06+j*.61),13.46-j*2.59,.88,3.14+.31*j,3.63,6.67,rz=s*14)
            flap.box('haze',s*(5.96+j*.87),13.46-j*2.59,-2.48,.82,3.82,1.04,rz=s*14)
        gem(flap,s*6.71,5.46,-2.34,1.64,'mirror','lunar',.88)
    return glass_drill(r)

def glass_drill(r):
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',1.38 if walk else 3.13,True)
        c.sway('mantle',(1.13 if walk else .31,.37,.17),move=True)
        c.sway('mantle',(-3.61 if walk else -1.64,4,1.54))
        c.sway('crown',(0,16,7),.17)
        c.sway('crown',(0,.99,0),move=True)
        for s,n in SIDES:
            c.sway(n+'_panel',(-6 if walk else -2,s*4,3*s),s*.2,base=(-8,0,s*4))
            c.sway(n+'_hood',(2.11,-4*s,s*6),s*.12)
            c.sway(n+'_veil',(-9,5*s,7*s),s*.09,base=(-21 if walk else 0,s*5,0))
            c.sway(n+'_ribbon',(-8,11*s,-8*s),s*.14,base=(-13 if walk else -1,0,1))
            c.sway(n+'_tail',(-13,23,6*s),s*.27,base=(-24 if walk else -3,0,0))
            for j in range(4):
                name=n+'_glass'+str(j)
                c.sway(name,(.77*s,1.17,1.63),j*.17)
                c.sway(name,(s*.88,1+j*.18,.61),j*.22+s*.17,move=True)
    # Mirror shards leave their sockets and fold back. Directions
    # follow the crossings in the duel. The stolen blade is display only.
    keyframes=[(-22,16,37,4,.37),(-17,-21,-23,6,1.33),(4,8,71,1,1.1),
                (12,-25,-63,-5,.91),(14,20,12,8,2.21),(-11,13,5,-6,1.6),
                (23,-18,-36,5,.18),(-7,24,17,-1,.75),(13,-13,64,7,1.3),(-8,-21,24,1,.37)]
    for i,label in enumerate([f'm{i+1}' for i in range(10)]+['cast','open','die']):
        bank,tilt,flare,raise_by,scale=keyframes[i if i<10 else [5,0,7][i-10]]
        c=r.clip(label,1.81)
        down=label=='die'
        c.attack('mantle',(-4,bank*.21,tilt*.21),(-78 if down else 6,-bank*.27,-tilt*.24))
        c.attack('mantle',(0,.46,.24),(0,-12 if down else -.46,-.39),move=True)
        c.attack('crown',(0,bank,-18),(0,-tilt,92))
        c.attack('crown',(0,3.31,-.61),(0,1.04,-3.41),move=True)
        for s,n in SIDES:
            c.attack(n+'_panel',(-12,4*s,3*s),(-22,tilt*s,7*s))
            c.attack(n+'_hood',(-7,bank*.37,-s*11),(9,-bank*.33,s*14))
            c.attack(n+'_veil',(3,12*s,-s*11),(-34,bank,-s*13+tilt))
            c.attack(n+'_ribbon',(14,s*8,s*11),(-23,flare*.41,s*23+tilt))
            c.attack(n+'_tail',(-18,11*s,-s*19),(-27,19*s,tilt+s*11))
            for j in range(4):
                b=n+'_glass'+str(j)
                c.attack(b,(-21,tilt*s,bank),(flare,-tilt*1.8,bank*1.46+s*j*17))
                c.attack(b,(s*(.79+j*.63),.41+j,1.83),
                         (s*(2.47+scale*1.64)+tilt*.33,-27 if down else raise_by-2.61*j,-(j+1)*scale*1.91),
                         (s*4.1,-8 if down else j*.81,1.22),move=True)
    return r

def mirror_coat(g):
    """Bare hands, cuffs and the underlayer below the copied chest piece."""
    from PIL import Image, ImageDraw
    from rig_art import tone
    im=Image.new('RGBA',(64,64))
    d=ImageDraw.Draw(im)
    def ink(m,i=2):
        return tone(DYES[m])[i]+(255,)
    def fill(x,y,w,h,mat):
        for v in range(h):
            for u in range(w):
                shade=1 if u%4==3 or v==h-1 else 3 if v%5==0 and u%5<2 else 2
                im.putpixel((x+u,y+v),ink(mat,shade))
    fill(0,0,32,16,'pit')
    fill(0,16,16,16,'night')
    fill(16,16,24,16,'violet')
    fill(40,16,16,16,'violet')
    for x,width in [(0,16),(16,24),(40,16)]:
        for y,mat in [(25,'haze'),(26,'coal'),(27,'mirror'),(28,'pit')]:
            d.line((x,y,x+width-1,y),ink(mat,1 if mat=='mirror' else 2))
    fill(40,29,16,3,'night')
    fill(0,29,16,3,'coal')
    for x in (41,45,49,53):
        d.line((x,22,x,24),ink('haze'))
        d.point((x,23),ink('andromeda',1))
        d.line((x,29,x+1,29),ink('lunar',1))
    for i in range(8):
        d.point((20+i,20+min(i,7-i)),ink('lunar',2))
        d.point((20+i,21+min(i,7-i)),ink('haze'))
    for p in [(23,24),(24,24),(23,27),(24,27),(10,12),(13,12)]:
        d.point(p,ink('andromeda',3))
    g.save(im,g.ASSETS/'textures/entity/overhaul/mirror_coat.png')
