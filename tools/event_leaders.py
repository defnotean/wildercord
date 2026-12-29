"""Four event silhouettes with independent windups, contacts and recoveries.

The axe cheek is a separate part, read verbatim by the contact solver.
The player’s captured equipment appears on an animated mirror shard.
The old glove skin remains available to custom equipment layers.
"""

from math import cos, sin, pi, radians
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, arc, offset
from oath_forge import PALETTE, gem
from oath_drill import clip, shift, between
from regalia_steps import board, captain_dyes, looking_glass, midnight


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
    'porcelain':'9e8181 c9ae9e ead5bd fce9cc fff8ed',
    'linen':'62495a a17f73 dfc6a5 fce8c0 fffff1',
    'aureole':'ac5524 ffcb5c fff4cc',
    'aegis':'117668 57dabe d7fff0',
    'violet':'0d0a26 20183f 432572 6e3fbe ae69ef',
    'haze':'251844 563b91 8d6fc7 c2a0ff fbe1ff',
    'mirror':'38378f 7a8fea c2c8ff',
    'andromeda':'853bbe d685ff f5eaff',
    'twilight':'0c0b1c 1c1631 2d2048 473970 7965ad',
    'wisp':'18112f 382865 624397 8765be b391ec',
    'lace':'4d3861 715b83 a48eb1 cebcd1 ffeaf1',
    'hair':'070714 161128 281e44 412e65 664a86',
    'fringe':'0e0a1d 221739 362458 563c7b 786299',
    'shade_skin':'6c3740 ab6763 e49778 fdb799 ffd3b4',
    'lilac':'322457 534582 7768a6 a994dc d8bfff',
    'veil':'38296a 6545a1 9762cd b688f7 e0b5ff'
}


def regalia(stem):
    return Rig('overhaul/'+stem,DYES,{'sun':'eyes','eye':'eyes','rose':'eyes','gaze':'eyes',
        'blush':'eyes','aqua':'eyes','aegis':'eyes','andromeda':'eyes','silk':'glow',
        'aureole':'glow','rune':'glow','amber':'glow','red':'glow','mirror':'glow'})


def privateer(r):
    # Fist root is in the solver's grip space. Knuckles rotate with the shaft.
    for s,n in SIDES:
        palm=r.root.joint('sword' if s>0 else 'off',*ZERO)
        # The knuckles emerge from the palm in an arc. A thumb crosses the
        # first curled finger on the front of the shaft, leaving a notch.
        bevel(palm,'brow',0,.52,.04,4.59,3.68,5.11,.31)
        for i in range(4):
            z=1.27*i-1.93
            x=(1.81,2.1,2.03,1.68)[i]*s
            curl=(.22,.05,0,.19)[i]
            taper(palm,'palm',(x,.71,z,1.47,1.24),(x,-1.23+curl,z,1.36,1.26),
                  (.86*x,-1.89+curl,z,1.39,1.23),(-1.19*s,-1.94+curl,z,1.36,1.22),
                  (-1.64*s,-1.16+curl,z,1.31,1.13))
            bevel(palm,'palm',x*.82,-2.12+curl,z,1.32,.87,1.19,rz=s*16)
        taper(palm,'palm',(-s*2.01,.79,-.11,1.99,2.25),
              (-s*2.39,-.94,-1.27,1.81,1.91),(-s*1.86,-2.32,-1.69,1.81,1.72),
              (-s*.97,-2.47,-1.73,1.33,1.41))
        arm=r.root.joint(n+'_arm',*ZERO)
        cuff=r.root.joint(n+'_cuff',*ZERO)
        bands(arm,('linen','wine','cloth','garnet'),R(-7.98,5.22,5.18,1.17),
              R(-6.29,6.16,6.13,1.28),R(-5.21,6.74,6.52,1.31),
              R(-1.51,7.36,7.24,1.74),R(.67,5.84,5.86,1.31))
        for i in range(3):
            bevel(arm,'gold',s*3.21,-.89-i*1.58,-1.24,1.05,.79,1.04,rx=45)
            bevel(arm,'cloth',s*(2.41-i*.53),-.67-i,-2.46,1.36,3.19,1.89,rz=s*9)
        bands(cuff,('palm','leather','coal','linen'),R(-7.98,4.13,4.38,.98),
              R(-6.61,4.83,4.91,1.16),R(-5.88,5.44,5.46,1.26),
              R(-1.21,5.97,6.01,1.47),R(.31,6.36,6.34,1.52))
        for i in (-1,1):
            bevel(cuff,'old',0,-3.84+i*2.14,0,5.97,.62,5.94,.26)
            bevel(cuff,'gold',i*1.46,-3.74,-2.81,1.07,1.07,.52,rz=45)
            bevel(cuff,'gold',s*2.81,-3.74,i*1.41,.61,1.03,1.04,rx=45)
    axe=r.joints['sword']
    bevel(axe,'leather',0,0,-3.34,1.78,25.73,1.78,.29,rx=-90)
    bevel(axe,'brow',0,0,4.86,2.05,4.47,2.09,.26,rx=-90)
    bevel(axe,'leather',0,0,10.17,1.83,4.44,1.84,.28,rx=-90)
    bevel(axe,'steel',0,0,12.07,2.71,1.68,2.69,.28,rx=-90)
    for i in (10.84,5.74,-5.61,-9.5,-15.73):
        bevel(axe,'old',0,0,i,2.35,1.24,2.35,.25,rx=-90)
        bevel(axe,'gold',0,0,i-.49,2.47,.38,2.47,.25,rx=-90)
    axe.box('mail',-.51,0,-12.42,4.46,3,4.39)
    axe.box('steel',-2.35,0,-12.42,1.56,2.91,4.67)
    axe.box('gold',-.1,0,-12.42,1.4,3.2,4.18)
    for y in (-1.52,1.52):
        bevel(axe,'old',-.43,y,-12.41,1.86,.97,4.64,.16)
        bevel(axe,'gold',-.41,y*1.27,-12.49,1.31,.43,4.51,.16)
        for z in (-13.4,-11.6):
            bevel(axe,'old',-.42,y*1.46,z,.72,.27,.72,.16,ry=45)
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
            def forge(x,y,step=j,low=start,high=end):
                depth=low+(high-low)*x/11
                if depth<2.91 or depth>high-1.39:
                    return 'lunar',1
                return 'steel',2 if step+int(depth*.68) in (6,7,8,15) else 1
            stamp=r.texture('cheek'+str(j),12,2,forge)
            cheek.box('steel',(start+end)*.5-.43,0,z,end-start-1.63,2.12,.98,up=stamp,down=stamp)
    for s in (-1,1):
        y=s*1.13
        cheek.path('pearl',[(2.44,y,-13.61),(6.16,y,-15.46),(8.53,y,-13.86),
                             (6.94,y,-11.58),(5.09,y,-12.21),(5.97,y,-12.92)],.62,.46)
        cheek.box('amber',2.03,y,-12.51,1.09,.62,1.09,ry=45)

def bandit_captain():
    r=regalia('bandit_captain')
    captain_dyes(r)
    trunk=r.root.joint('breast',0,13.1,0)
    head=trunk.joint('mask',0,24.7,-1.19)
    privateer(r)
    # Splayed riding boots, broad buckled cuffs and frayed surcoat.
    for s,n in SIDES:
        thigh=r.root.joint(n+'_thigh',s*3.91,13.22,0)
        shank=thigh.joint(n+'_greave',s*7.66,7.3,-.4)
        boot=shank.joint(n+'_boot',s*9.84,1.73,.06)
        bands(thigh,('mail','coal','coal'),R(5.98,5.66,5.41,1.27,s*7.48,-.39),
              R(8.44,7.07,7.35,2.03,s*7.21,-.55),R(11.71,7.38,7.69,2.13,s*5.58,-.16),
              R(14.13,5.67,6.32,1.54,s*4.02,.19))
        bands(shank,('leather','coal','brow'),R(2.04,5.04,5.17,1.23,s*9.84,.06),
              R(4.19,4.83,5.19,1.33,s*9.29,.11),R(6.21,5.77,5.69,1.32,s*8.51,.16),
              R(7.59,6.36,6.28,1.51,s*8.17,.08))
        bands(boot,('night','leather','brow'),R(.08,5.53,8.71,1.31,s*9.91,-1.58),
              R(.86,5.74,8.92,1.38,s*9.91,-1.58),R(2.01,5.47,8.13,1.51,s*9.84,-1.3),
              R(3.27,4.91,5.88,1.43,s*9.68,-.51),ry=-s*11,pivot=(s*9.84,1.73,.06))
        keel(boot,'brow',(-1.31,s*9.74,2.14,5.13,3.07,.22),(-4.46,s*10.51,1.97,5.41,2.29,.24),
             (-6.13,s*10.96,1.72,4.01,1.81,.22))
        bevel(boot,'leather',s*9.88,2.96,-2.24,5.21,1.31,1.43,.27,ry=-s*19)
        bevel(shank,'brow',s*8.49,5.75,-.16,6.28,2.47,6.25,.24,rz=s*16)
        bevel(shank,'leather',s*8.84,4.43,-.14,5.81,.88,5.92,.24,rz=s*16)
        shank.box('gold',s*8.41,5.69,-3.45,2.61,2.54,.68,rz=s*17)
        shank.box('coal',s*8.41,5.69,-3.92,1.6,1.57,.47,rz=s*17)
        shank.box('gold',s*8.91,5.79,-4.16,.96,.31,.31,rz=s*17)
        fold=trunk.joint(n+'_fold',s*2.33,14.7,1.9)
        cut(fold,'wine',R(6.71,6.11,3.36,1,s*4.54,5.31,s*.54),R(15.82,8.26,4.39,1.36,s*3.73,3.11))
        cut(fold,'cloth',R(8.51,5.53,8.21,1.43,s*8.19,1.57,s*.47),
            R(15.32,4.31,7.63,1.14,s*5.73,.95))
        bevel(fold,'old',s*9.24,9.11,1.29,3.22,.87,7.76,.17,rz=s*29)
        if s>0:
            # Split burgundy cape picked up by the axe's shoulder.
            bands(fold,('cloth','wine'),R(5.43,9.28,1.74,.41,15.91,6.34,.34),
                  R(12.77,10.03,2.14,.49,12.48,6.67,.15),R(22.89,5.91,1.86,.47,6.69,4.54))
            for j in range(3):
                bevel(fold,'gold',15.01+j*1.39,6.47+j*.72,5.47,.74,1.94,.51,rz=34)
                taper(fold,'garnet',(5.46+j,21,4.57,1.23),(13.19+j*1.61,10.51,5.71,1.41),
                      (14.64+2.47*j,5.41+j*.71,5.47,.67))
        for j in range(4):
            x=s*(1.56+j*1.29)
            bevel(trunk,'garnet' if j%2 else 'cloth',x,19.33,-.14,2.31,10.46,8.08,
                  rz=-s*7)
            cut(trunk,'wine' if j%2 else 'cloth',R(9.12+.71*j,2.41,1.37,.32,
                s*(2.14+j*1.94),-3.86,s*.28),R(15.14,1.71,1.49,.27,x,-3.92))
        # A high crushed peak, curved sides and rolled brass binding.
        cross(head,'coal',s,(-.01,35.04,-6.43,5.66,2.39,.14),(2.03,34.86,-6.62,5.21,2.71,.19),
              (5.81,32.63,-5.52,3.84,3.71,.16),(10.63,32.84,-3.35,2.36,4.71,.19))
        cross(head,'coal',s,(1.1,33,-1.67,2.83,8.41,.16),(7.46,31.59,-.86,2.57,9.11,.17),
              (10.86,32.67,-2.18,2.19,5.77,.17))
        for j in range(2):
            dz=-7.61-.31*j
            taper(head,'old' if j==0 else 'gold',(0,37.86+.21*j,dz,.66-.31*j),
                  (s*1.77,37.46+.21*j,dz-.27,.81-.36*j),(s*5.93,34.22+.21*j,dz+.11,.81-.36*j),
                  (s*10.63,33.76+.21*j,dz+1.91,.81-.36*j))
        bevel(head,'gold',s*10.61,33.68,-2.91,.79,.74,4.73,ry=-s*11)
    bands(trunk,('garnet','wine','cloth'),R(11.86,13.12,8.17,1.76),
          R(15.97,13.91,8.66,2.24),R(22.64,15.91,9.47,2.71),R(25.06,12.14,7.74,2.04))
    bevel(trunk,'coal',0,15.71,-.15,14.67,3.61,9.44,.2,rz=6)
    bevel(trunk,'leather',0,15.71,-.15,15.51,2.46,9.83,.22,rz=6)
    trunk.box('gold',-1.06,15.44,-5.14,4.41,3.97,.87,rz=6)
    trunk.box('brow',-1.04,15.46,-5.81,3.36,2.87,.72,rz=6)
    trunk.box('gold',-.21,15.57,-6.24,1.92,.71,.62,rz=6)
    for x in (-5.34,4.27,6.71):
        bevel(trunk,'brow',x,15.53+x*.085,-4.64,.84,3.29,.96,.17,rz=6)
    strip(trunk,'leather',(6.89,16.37,-4.21),(-6.71,23.37,-4.46),3.11,1.52)
    bevel(trunk,'gold',3.28,18.27,-5.68,3.37,3.39,.62,rz=-26)
    trunk.box('coal',3.28,18.27,-6.05,2.11,2.27,.5,rz=-26)
    trunk.box('gold',2.89,18.47,-6.43,1.68,.61,.44,rz=-26)
    for j in range(4):
        bevel(trunk,'gold',-5.68+j*3.1,15.09+j*.33,-5.04,.65,.61,.46)
    # A coin bag at one hip. Little spoons and picks hang off the belt.
    bag=trunk.joint('purse',6.67,16.2,-5.09)
    bands(bag,('brow','leather','leather','old','brow'),R(8.68,3.82,3.66,.87,6.74,-5.17),
          R(9.87,6.62,5.36,1.42,6.91,-5.27),R(12.63,7.11,5.69,1.77,6.98,-5.33),
          R(14.91,3.31,3.13,.91,6.56,-5.42),R(15.59,4.11,3.87,1.04,6.51,-5.63),
          R(16.97,5.71,4.73,1.14,6.62,-5.38))
    for j in range(3):
        bevel(bag,'gold',6.94+j*.16,10.73+j*.69,-7.97,3.02-j*.54,.71,1.92,.28)
        x=3.83-j*1.52
        bevel(bag,'gold',x,14.43,-6.61,.83,.89,.63,.28,rx=-90)
        strip(bag,'pearl',(x,14.36,-6.51),(x+.04,10.83-j*.54,-7.81),.29,.35,end=(.39,.41))
        bevel(bag,'pearl',x+.04,10.23-j*.56,-8.18,1.43,.57,2.22,.27,rx=-82,rz=3)
        bevel(bag,'steel',x+.04,10.26-j*.56,-8.48,.88,.23,1.69,.29,rx=-82,rz=3)
    bag.translate(1.17,-.21,-.47)
    # Folded kerchief with a madder check and gold fringe.
    def check(x,y):
        if x in (0,1,21,22) or y>=14:return 'gold',3
        if (x-y)%6==0 or (x+y)%6==1:return 'gold',2
        return 'old',2+((x+y)//6+(x-y)//6)%2
    r.texture('check',23,16,check)
    bevel(trunk,'old',0,24.61,-.87,14.2,2.94,10.81,.27,rz=-5)
    cut(trunk,'gold',R(18.24,.61,1.14,.17,-3.91,-6.58),
        R(23.73,11.41,1.76,.33,-1.36,-5.94,-.02),north='check')
    strip(trunk,'gold',(4.33,23.61,-7.02),(-3.88,18.29,-7.23),.52,.56,end=(.19,.26))
    knot=trunk.joint('knot',-6,24,3)
    taper(knot,'old',(-6,24,3,3.42,2.41),(-12,26.69,4,3.77,2.17),
          (-17.41,25.18,4.3,4.43,2.39),(-19.18,21,3.18,.77,1.1),north='check')
    taper(knot,'gold',(-6,25.29,1.92,.68),(-12,27.91,2.91,.63),
          (-17.69,26.39,3.18,.63),(-19.86,21.34,2.16,.26))
    # Eyes are set well back below a lowered brow. The beard is built in
    # overlapping locks. One earring hangs in silhouette beside the braid.
    bands(head,'palm',R(24.61,6.71,6.04,1.37,0,-1.91),R(27.83,9.48,8.23,2.17,0,-1.91),
          R(30.49,9.39,8.26,2.19,0,-1.77),R(32.61,7.21,7.72,2.11,0,-1.08))
    bevel(head,'brow',0,31.83,-1.02,10.14,3.12,8.65,.27)
    for s,_ in SIDES:
        bevel(head,'coal',s*2.01,29.44,-6.21,3.12,1.67,.53,rz=s*13)
        bevel(head,'pearl',s*2.01,29.37,-6.56,2.58,1.11,.39,rz=s*11)
        bevel(head,'eye',s*1.72,29.39,-6.89,1.01,1.07,.29,rz=s*9)
        bevel(head,'coal',s*1.68,29.53,-7.09,.53,.77,.21)
        head.box('pearl',s*1.97,29.78,-7.21,.24,.26,.13)
        strip(head,'brow',(s*.53,29.88,-7.06),(s*4.47,31.37,-5.91),1.01,1.11,end=(.71,.92))
        taper(head,'brow',(s*3.82,28.49,-5.69,2.34,2.33),
              (s*3.72,26.36,-6.43,2.47,2.87),(s*4.67,24.01,-6.17,.39,.84))
        taper(head,'brow',(s*1.63,25.73,-6.11,3.41,3.53),
              (s*2.03,24.41,-6.51,3.01,3.22),(s*2.93,23.36,-6.31,.56,.67))
        taper(head,'leather',(s*.46,27.69,-7.73,1.31,1.38),
              (s*3.21,27.57,-7.84,1.29,1.12),(s*4.41,26.03,-7.62,.56,.79))
        bevel(head,'palm',s*5.16,28.44,-4.28,1.86,2.49,1.21,rz=-s*17)
        for i in range(3):
            x=s*(2.61+i*1.16)
            taper(head,'brow' if i%2 else 'coal',(x,31.44,-4.71+.64*i,2.94,3.04),
                  (x+s*1.56,28.53,-3.34+.87*i,2.19,3.47),
                  (x+s*2.04,26.82-.61*i,-3.11+.84*i,.43,1.41))
    taper(head,'coal',(0,25.96,-6.73,3.24,2.84),(0,24.51,-7.46,3.26,2.44),(0,22.74,-7.51,1.42,1.23))
    for j in (-1,1):
        strip(head,'brow',(j*.84,25.66,-7.89),(j*.91,22.81,-7.77),1.21,1.47,end=(.57,.74))
        taper(head,'brow',(j*1.13,25.49,-7.04,2.36),
              (j*1.91,24.81,-7.67,1.91),(j*2.43,23.41,-7.08,.88))
    keel(head,'palm',(-5.24,0,28.65,1.62,2.43,.18),(-7.51,0,28.41,1.86,1.91,.18),
         (-8.29,0,28.17,1.47,1.43,.13))
    bevel(head,'night',-.17,26.48,-7.82,3.67,1.37,.51,rz=-4)
    for i in range(5):
        bevel(head,'pearl',-1.38+.61*i,26.56-.046*i,-8.16,.57,.81,.34,rz=-4)
    head.hoop('gold',5.76,27.22,-5.52,1.06,.47,.54,n=10)
    bevel(head,'gold',5.73,28.39,-5.41,.73,.66,.93,.21)
    taper(head,'brow',(2.31,31.91,-5.82,2.41),(3.01,30.51,-6.94,2.18),
          (4.04,28.78,-6.51,2.26),(5.01,28.39,-6.16,.46))
    # Side sweep across the scarred brow, under the tricorn.
    for j in range(3):
        x=.54+j*1.17
        taper(head,'brow' if j%2==0 else 'coal',(x,32.23,-6.31,2.43,1.77),
              (x+1.07,30.76,-7.1,1.81,1.34),(x+2.57,29.89-j*.57,-6.79,.39,.52))
    strip(head,'wine',(-4.17,31.75,-6.08),(-.71,29.98,-6.61),.34,.37,end=(.14,.19))
    strip(head,'cloth',(-4.27,31.59,-6.32),(-1.39,30.67,-6.91),.39,.47,end=(.21,.31))
    bevel(head,'coal',0,33.11,-1.48,11.14,5.52,9.35,.26)
    bevel(head,'garnet',0,32.21,-1.56,11.48,1.83,10.11,.26)
    plume=head.joint('plume',-5.38,34.39,0)
    path=[(-5.33,34.51,.22),(-7.21,37.84,.41),(-10.71,40.1,0),
          (-14.28,39.12,-.1),(-17.19,36.27,-.69),(-17.43,32.46,-1.11)]
    taper(plume,'wine',*((x,y,z,3.14+1.01*sin(i*.7),2.93) for i,(x,y,z) in enumerate(path)))
    for i,(x,y,z) in enumerate(path[1:]):
        dx,dy=path[i][0]-x,path[i][1]-y
        taper(plume,'cloth',(x+dx,y+dy+1.14,z-.97,2.61,2.41),(x,y+1.24,z-1.14,3.06,2.34),
              (x-1.21,y-1.68,z-1.71,.43,1.01))
        strip(plume,'garnet',(x+dx,y+dy-.28,z-1.16),(x-.76,y-2.47,z-1.61),
              2.64,1.67,end=(.46,.79))
    taper(plume,'red',*((x,y+1.96,z-1.94,.39,.46) for x,y,z in path[1:-1]))
    taper(plume,'garnet',*((x,y-.37,z+.54,4.41,2.41) for x,y,z in path[:-1]))
    taper(plume,'cloth',(-7.19,35.13,-1.74,1.63),(-9.1,37.71,-2.27,1.82),
          (-12.77,38.47,-2.71,1.84),(-16.39,35.99,-2.54,1.52),(-17.66,32.36,-2.41,.51))
    gem(head,-6.19,34.33,-2.8,2.37,'red')
    return captain_drill(r)


def captain_drill(r):
    # Angles give the direction of the haft, elevation and twist of
    # the cutting plane. A high guard, a shoulder check, a full finish.
    rest=((15.31,22.76,-9.04,67,79,68),(-14.34,14.47,-7.67,-41,43,-24),
          (-3.41,6.29,5.91),ZERO,0,0)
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
        if name=='m2':
            # The crescent bites just below the surface on the fourth
            # active tick. Arrest the extended hand as the feet slide
            # under it, then spring the handle out of the shallow notch.
            stop=between(through,exit_pose,2/6)[0]
            for i in range(8,13):
                f=(i-8)/4
                pose,flutter=states[.8+i/30]
                palm=tuple(a+b*f for a,b in zip(stop,(.62,.81,5.74,3.1,2.31,-2.71)))
                states[.8+i/30]=((palm,*pose[1:]),flutter)
            exit_pose=palm,*exit_pose[1:]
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
    fallen=at((16,4.91,-1,-61,-7,9),(-13,6,-4,-36,-14,31),(-59,6,-19),-5.39,16,14)
    attack('die',hurt,fallen,fallen)
    board(r)
    return r

def riftcaller():
    r=regalia('riftcaller')
    core=r.root.joint('core',0,20,0)
    bands(core,('pit','basalt','pit','basalt','pit'),R(14.93,3.24,4.27,1.06),
          R(18.91,4.64,4.41,1.21),R(20.47,3.47,3.73,.99),
          R(22.79,5.39,4.22,1.16),R(24.96,8.13,5.77,1.62),
          R(26.39,6.58,4.88,1.39))
    bevel(core,'old',0,19.11,0,7.13,1.53,5.21,.27)
    bevel(core,'basalt',0,19.17,0,7.49,.91,5.44,.27)
    gem(core,0,19.16,-3.72,2.11,'pit','gold')
    gem(core,0,19.16,-4.19,1.12,'rune','pit',.61)
    gem(core,0,23.09,-3.61,1.92,'aegis','old')
    hood=core.joint('hood',0,25.31,0)
    # The brow is well forward of its tapered back. A black, empty
    # recess separates the little hot vertical pupil from the hood.
    bands(hood,('pit','basalt','pit'),R(24.81,5.87,4.01,1.01,0,-.31),
          R(28.36,8.12,7.17,1.97,0,-.24),R(31.36,4.61,6.11,1.41,0,-.41),
          R(33.46,1.87,3.73,.81,0,-.56))
    bevel(hood,'night',0,28.53,-3.42,5.98,5.97,1.49,.22,rz=45)
    eye=hood.joint('eye',0,28.59,-4.41)
    def storm(x,y):
        d=abs(x-8)+abs(y-10)*.68
        if d<4.26:return 'gaze',2 if abs(x-8)>1 else 3
        if d<6.47:return 'rune',3
        if d<8.51:return 'rune',2
        return 'pit',1
    r.texture('storm',17,21,storm)
    keel(eye,'rune',(-3.71,0,28.61,3.98,4.34,.43),(-4.34,0,28.61,3.54,3.94,.41),
         (-4.59,0,28.61,3.21,3.72,.4),north='storm')
    bands(eye,'pit',R(26.74,.09,.21,.03,0,-4.71),R(28.61,.74,.46,.13,0,-4.77),
          R(30.46,.09,.21,.03,0,-4.71))
    bevel(eye,'blush',.44,29.36,-4.83,.16,.63,.19,.21)
    bevel(hood,'gold',0,33.29,-4.77,2.41,.89,1.19,.24)
    bevel(hood,'basalt',0,33.87,-4.71,2.59,.64,2.21,.17)
    # The curse repeats on the hanging panels, reversed on alternate
    # sides. Corners break into little squares on the hem.
    glyph=('  #     ','  #  #  ','  #  #  ','  ####  ','     #  ','  ## #  ',
           '  #  #  ','  ####  ','  #     ','  # ##  ','  #  #  ','  ####  ',
           '  #     ','  #     ','  ##    ','   #    ')
    def script(x,y,right):
        u=x//2
        if right:u=7-u
        mark=glyph[y//2]
        if mark[u]=='#':return 'rune',3 if (x+y)%5==0 else 2
        if u>0 and mark[u-1]=='#' and x%2==int(right):return 'rune',1
        if u in (0,7):return 'basalt',1
        return 'pit',1 if u<4 else 2
    for s,n in SIDES:
        r.texture(n+'_call',16,32,lambda x,y:script(x,y,s>0))
    lower=core.joint('whorl',0,15.64,.18)
    taper(lower,'basalt',(0,16,0,4.71),(-1.6,9.73,0,3.46),(1.33,7.71,.5,3.21),
          (4.13,6.83,.12,2.76),(4.21,4.55,-.21,2.33),(.31,2.83,0,1.63),
          (1.16,1.94,0,.91),(-.27,1.08,0,.19))
    taper(lower,'violet',(1.51,8.93,.42,1.16),(4.17,7,-.83,1.13),
          (4.28,5.01,-1.31,.66),(-.31,2.69,.05,.16))
    taper(lower,'pit',(0,14,0,2.73),(2.88,11,1,2.37),(-1,7,-.37,1.91),
          (-3.31,6,.2,1.35),(-4.27,3,.49,.21))
    taper(lower,'basalt',(-2.84,9.04,-.73,2.36),(-6.11,7.34,-1.62,1.77),
          (-6.74,5.43,-1.36,1.61),(-4.91,4.16,-1.37,.32))
    taper(lower,'basalt',(-4.17,3.53,-.81,.41),(-5.08,2.74,-.84,.79),
          (-4.11,1.78,-.84,.64),(-2.79,1.51,-.84,.22))
    for i in range(6):
        bevel(lower,'basalt',(-1)**i*(4.61+i*.99),3.26+i*1.79,1.04,.49,.97,.71,rz=-27)
    tablets=core.joint('wheel',0,28.21,3.66)
    tablets.hoop('rune',0,28.21,3.61,11.29,1.67,1.43,21,start=-2,stop=182)
    tablets.hoop('silk',0,28.21,2.84,10.86,.64,.94,21,start=5,stop=175)
    for s,n in SIDES:
        # Broken runestones pivot with the wheel. Crooked glyph strokes
        # give each stone its own face, including the two inner fragments.
        for j in range(2):
            angle=19+j*38
            x,y,z=arc(0,28.21,11.73,angle,2.93)
            x*=s
            part=tablets.joint(n+'_stone'+str(j),x,y,z)
            tilt=-s*(64-angle*.72)
            pivot=(x,y,z)
            cut(part,'basalt',R(y-3.14,4.31,2.63,.52,x+s*.42,z),
                R(y+3.14,5.47,2.21,.46,x-s*.44,z),rz=tilt,pivot=pivot)
            cut(part,'pit',R(y-2.74,3.79,1.39,.32,x+s*.42,z-1.06),
                R(y+2.81,4.66,1.17,.31,x-s*.41,z-1.04),rz=tilt,pivot=pivot)
            shape=[(-.96,-1.96),(.36,-.29),(-1.27,.44),(.6,1.58)] if j else [
                (-1.69,1.18),(-.22,-.61),(1.26,.48),(.63,-1.02)]
            part.path('rune',[(x+s*u,y+v,z-1.87) for u,v in shape],.71,.64)
            for b in range(3):
                part.box('basalt',x+s*(2.15+.83*b),y+2.84-b*1.52,z-1.4,
                         1.38-.28*b,1.88-.31*b,1.17,rz=s*(48-13*b))
        bevel(tablets,'basalt',s*2.43,40.42,3.78,1.69,3.63,2.17,.18,rz=s*14)
        for j in range(4):
            a=11+j*17.74
            u,v,w=arc(0,28.21,15.44+j%2,a,3.37)
            bevel(tablets,'basalt',u*s,v,w,.68+.23*(j%3),1.43+.81*(j%2),1.07,.23,rz=-s*(58-a))
        taper(hood,'basalt',(0,33.61,-1.89,1.99,5.43),(s*1.36,31.91,-2.24,2.06,5.43),
              (s*4.33,28.16,-1.67,1.73,5.31),(s*4.13,27.31,-1.82,1.49,4.61))
        taper(hood,'rune',(s*1.13,32.86,-5.02,.33,.61),(s*1.42,31.91,-5.02,.37,.61),
              (s*4.41,28.16,-4.64,.41,.59),(s*3.46,27.21,-4.51,.42))
        taper(hood,'basalt',(s*4.08,28.29,-3.31,1.71,1.93),
              (s*3.77,24.74,-3.33,1.66,1.87),(s*3.91,22.79,-3.47,.91,1.03))
        taper(hood,'rune',(s*3.41,27.31,-4.51,.47,.49),(s*3.79,24.53,-4.51,.51,.51),
              (s*3.87,22.78,-4.13,.36,.38))
        taper(hood,'basalt',(s*3.49,29.87,.23,2.04,2.48),(s*4.86,30.97,-.19,1.67,1.84),
              (s*5.47,33.29,-.49,.24,.47))
        for j in range(3):
            x=s*(1.06+j*1.41)
            y=32.79-j*1.74
            strip(hood,'pit',(x,y,.81),(x+s*1.23,y+2.01,.41),1.43,2.11,end=(.17,.54))
        taper(core,'old',(s*4.36,25.67,-3.14,.73),(s*2.39,25.23,-3.24,.76),
              (s*.46,23.31,-3.47,.51))
        strip(core,'rune',(s*3.33,25.71,-3.53),(s*1.21,24.17,-3.6),.29,.33)
        # Two stepped pauldrons. Their inner facets are recessed
        # beneath the cowl, their pale edges break the silhouette.
        cross(core,('pit','basalt','pit'),s,(3.31,25.91,-.41,3.24,6.17,.23),
              (5.96,25.31,-.69,4.71,6.79,.29),(8.61,26.22,-.29,4.11,6.21,.24),
              (11.87,27.66,.14,.41,2.33,.21))
        cross(core,('basalt','pit'),s,(4.49,25.72,-3.63,1.79,1.76,.19),
              (6.38,26.31,-3.81,2.49,1.91,.21),(9.51,27.06,-3.16,.33,1.34,.24))
        taper(core,'gold',(s*11.73,27.76,-.94,.37),(s*9.43,27.28,-3.84,.77),
              (s*7.81,27.48,-4.47,.71),(s*5.71,24.53,-4.31,.41))
        strip(core,'gold',(s*7.44,27.31,-4.47),(s*4.27,27.16,-4.11),.48,.55)
        gem(core,s*7.86,27.19,-4.37,.81,'rune','old')
        for j in range(2):
            strip(core,'basalt',(s*(5+j*2),26,1),(s*(7+j*3),30-j*1.03,.56),
                  1.81,2.14,end=(.18,.58))
        hem=core.joint(n+'_vest',s*2.26,18.71,0)
        bands(hem,('basalt','pit'),R(8.41,3.34,2.51,.57,s*4.13,1.61,s*.76),
              R(14.18,4.81,6.61,1.49,s*3.37,.36),R(19.32,3.27,4.74,.81,s*2.14,.13))
        cut(hem,'pit',R(7.73,2.77,1.21,.23,s*1.21,-3.66,s*.46),
            R(18.67,2.14,1.34,.27,s*.97,-3.31),north=n+'_call',south=n+'_call')
        cut(hem,'pit',R(9.97,3.13,1.64,.37,s*5.03,-2.76,s*.39),
            R(18.03,2.23,1.71,.31,s*3.11,-2.74),north=n+'_call',south=n+'_call')
        strip(hem,'rune',(s*.21,17.73,-4.14),(s*.21,8.06,-4.33),.26,.23)
        taper(hem,'rune',(s*4.31,14.77,-.48,.69,.81),(s*5.87,10.48,-.74,1.36,1.13),
              (s*9.66,9.14,-.39,1.53,1.49),(s*10.51,6.91,.38,1.21,1.51),
              (s*8.83,3.47,.23,.27,.61))
        taper(hem,'pit',(s*5.71,10.41,-1.05,.34),(s*9.21,9.08,-1.26,.41),
              (s*10.39,6.95,-.21,.39),(s*8.91,3.59,.01,.16))
        taper(hem,'gold',(s*1.74,19.19,-3.73,.41),(s*3.67,17.82,-3.73,.67),
              (s*5.41,18.26,-3.39,.31))
        cut(hem,'basalt',R(17.31,2.13,1.98,.41,s*3.86,-2.39,s*.18),
            R(19.14,1.89,2.4,.47,s*2.84,-1.71,-s*.28))
        for low in (False,True):
            dx= -1.64 if low else 0
            ref=n+('_lower' if low else '_upper')
            h=18.37 if low else 25.71
            elbow=h-4.09
            wrist=h-4.89 if low else h-2.68
            arm=core.joint(ref,s*(6+dx),h,0)
            fore=arm.joint(ref+'_wrist',s*(10.87+dx),elbow,-.97)
            strip(arm,'basalt',(s*(6+dx),h,0),(s*(10.87+dx),elbow,-.97),
                  2.31,2.33,end=(1.21,1.46))
            bevel(arm,'old',s*(9.06+dx),h-2.44,-.54,.73,2.19,2.33,rz=-s*37)
            bevel(arm,'basalt',s*(8.76+dx),h-2.64,-.86,1.61,2.46,2.37,.19,rz=-s*37)
            strip(arm,'rune',(s*(7.74+dx),h-2.07,-2.13),(s*(8.79+dx),h-2.99,-2.26),.27,.36)
            bevel(fore,'basalt',s*(10.87+dx),elbow,-.97,2.21,2.24,2.36,.31,rz=45)
            strip(fore,'pit',(s*(10.87+dx),elbow,-.97),(s*(16.27+dx),wrist,-3.06),
                  2.07,2.11,end=(1.46,1.51))
            bevel(fore,'basalt',s*(14.77+dx),wrist,-2.67,1.14,2.43,2.51,rz=s*(13 if not low else -19))
            bevel(fore,'rune',s*(15.18+dx),wrist,-2.81,.21,2.17,2.53,rz=s*(13 if not low else -19))
            hand=fore.joint(ref+'_palm',s*(16.67+dx),wrist,-3)
            x=17.49+dx
            bevel(hand,'basalt',s*x,wrist,-3.31,3.31,1.43,2.97,.3,rz=s*13)
            for k in (-1,0,1):
                a=x+(2.79 if low else 2.31)*k
                z=-3.22-(1-abs(k))*1.07
                bend=.78 if low else 0
                taper(hand,'pit',(s*(x+k),wrist,z,.83),(s*a,wrist+1.24,z,.91),
                      (s*(a-.18),wrist+2.51+bend,z,.64),
                      (s*(a-(1.86 if low else 1.12)*k),wrist+3.13+bend,z-.21,.19))
                bevel(hand,'basalt',s*a,wrist+1.36,z,.93,.93,.91,.23,rz=31)
            spark=hand.joint(ref+'_ember',s*x,wrist+4.57,-3.42)
            if not low:
                h0=wrist+4.97
                gem(spark,s*x,h0,-3.42,2.17,'blush','rune')
                for a in range(4):
                    strip(spark,'silk',arc(s*x,h0,.38,a*90,-3.54),
                          arc(s*x,h0,2.41+.53*(a%2),a*90,-3.54),1.22,.87,end=(.1,.13))
                gem(spark,s*x,h0,-4.21,1.14,'blush','rune',.71)
                for dx,dy in ((.67,4.16),(-1.33,3.74),(2.17,1.71)):
                    bevel(spark,'silk',s*(x+dx),h0+dy,-3.21,.39,.46,.55)
                taper(spark,'rune',(s*x,h0+1.33,-3.12,.71),(s*(x-.61),h0+3.27,-3.02,.77),
                      (s*(x+.16),h0+4.81,-2.74,.11))
            else:
                bevel(spark,'rune',s*x,wrist+2.11,-3.64,.33,.41,.36,rz=36)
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
    torso=r.root.joint('torso',0,22.73,0)
    def vow(x,y):
        j=abs(7-x)
        if j==7 or y in (0,35):return 'gold',3
        if j==6 or y in (1,34):return 'old',2
        if 29<=y<32:return ('gold' if x%3 else 'old'),2
        if (j in (3,4) and y in range(2,8)) or (j<=4 and y in (7,8)):return 'jade',3
        if j in (1,2) and y in (4,5):return 'jade',2
        if j<1+(y<7) and y<=29:return 'jade',2+(y//4)%2
        return 'porcelain',2+(x%4>1)
    def seam(x,y):
        if x in (0,14) or y in (0,35):return 'gold',3
        if x in (1,2,12,13) or y in (1,2,33,34):return 'porcelain',3
        if (x in range(5,10) and y in (9,10,16,17,25,26)) or (x in (8,9) and 17<y<26):
            return 'linen',3
        if x in (5,6) and y<=10 or x in (8,9) and y<=5:return 'porcelain',2
        return 'jade',2+(x//3+y//4)%2
    def pennant(x,y):
        j=abs(9-x)
        if j==9:return 'old',2
        if j==8:return 'gold',2
        if j==7:return 'linen',3
        if y<11:
            if j<=3 and y in (9,10) or j in (3,4) and y in range(2,11):return 'gold',2
        if y in (32,33) and j<=5 or j==5 and y>=32:return 'porcelain',3
        if y in (39,40) and j<=5 or (j in (4,5) and 34<=y<39):return 'gold',2
        if 36<=y<=39 and j<2 or j==2 and y in (36,37):return 'gold',3
        return 'jade',1+int(x>7)+int(x>13 and y%4!=2)
    r.texture('votive',15,36,vow)
    r.texture('edged',15,36,seam)
    r.texture('pennant',19,42,pennant)
    # The breastplate is suspended above a short articulated waist.
    bands(torso,('jade','night','jade','night'),R(18.33,4.47,4.24,1.23),
          R(21.41,3.64,3.46,1.14),R(24.39,3.05,3.01,.93),
          R(27.41,4.44,3.78,1.1),R(31.33,1.67,1.77,.54))
    bands(torso,('old','linen','porcelain','gold'),R(24.81,4.03,3.21,.83,0,-.73),
          R(25.11,4.89,3.81,1.02,0,-.56),R(27.41,5.38,4.51,1.12,0,-.37),
          R(28.22,4.27,3.84,.94,0,-.34),R(28.44,4.27,3.84,.94,0,-.34))
    bevel(torso,'old',0,22.81,-.08,4.85,1.11,4.23,.27)
    bevel(torso,'gold',0,22.95,-.04,4.96,.62,4.35,.27)
    bevel(torso,'old',0,22.88,-2.21,1.71,1.17,.49)
    bevel(torso,'gold',0,22.97,-2.51,1.28,.81,.21)
    taper(torso,'gold',(0,28.36,-2.64,2.54,.74),(0,25.51,-3.07,2.21,.57),
          (0,24.25,-2.68,.52,.74))
    taper(torso,'jade',(0,27.93,-3.13,1.86,.56),(0,26.59,-3.31,1.47,.57),
          (0,25.41,-3.46,.43,.48))
    bevel(torso,'aegis',0,27.16,-3.64,.98,.94,.36,.29)
    veil=torso.joint('veil',0,28.97,0)
    bands(veil,('night','jade','old'),R(29.32,2.79,3.14,.88,0,-.17),
          R(30.71,4.16,4.34,1.18,0,-.21),R(34.42,4.97,4.71,1.39,0,-.13),
          R(35.27,3.68,4.12,1.01))
    # A narrow, warm white funerary mask. Ink-dark slits remain legible
    # beneath the crown at range. Tear lines glow separately at night.
    bands(veil,'porcelain',R(29.12,.71,1.16,.17,0,-2.91),R(30.07,2.58,1.94,.54,0,-2.79),
          R(31.77,3.31,2.08,.51,0,-2.71),R(33.16,3.31,1.96,.49,0,-2.64),
          R(33.57,2.17,1.49,.49,0,-2.54))
    taper(veil,'porcelain',(0,30.05,-3.74,.04),(0,31.44,-3.74,.28),(0,33.17,-3.57,.13))
    veil.hoop('old',0,32.71,.34,4.46,.78,1.62,6,28,152)
    veil.hoop('gold',0,32.71,-.38,4.58,.45,.49,6,28,152)
    bevel(veil,'old',0,34.44,-.21,5.41,.81,4.79,.26)
    bevel(veil,'gold',0,34.93,-.21,5.69,.39,4.97,.26)
    bevel(veil,'old',0,35.76,-2.77,2.76,4.38,1.79,.18)
    bevel(veil,'jade',0,36.53,-3.61,2.17,2.48,.84,.17)
    bevel(veil,'gold',0,38.04,-2.84,3.14,.49,2.13)
    bevel(veil,'gold',0,34.44,-3.66,1.41,2.87,.93)
    bevel(veil,'porcelain',0,34.28,-4.17,.93,1.92,.31)
    bevel(veil,'aegis',0,34.55,-4.48,.54,.58,.31)
    # Fluted skirts with separately articulated outer plates.
    bands(torso,('linen','porcelain','jade','jade'),R(1.19,.49,.81,.17,0,.57),
          R(2.16,1.87,2.77,.58,0,.71),R(4.61,2.78,3.79,.86,0,.92),
          R(6.56,7.11,5.16,1.23,0,.67),R(22.39,4.47,4.81,1.21,0,.19))
    apron=torso.joint('apron',0,22.37,-3.16)
    cut(apron,'jade',R(6.81,5.41,1.16,.31,0,-4.64),
        R(22.34,3.46,1.17,.27,0,-2.91),north='pennant')
    bands(apron,('porcelain','green','gold','jade'),R(3.89,.69,.91,.18,0,-4.93),
          R(4.64,1.26,1.01,.23,0,-4.81),R(5.69,2.21,1.16,.28,0,-4.7),
          R(6.02,3.77,1.21,.28,0,-4.67),R(6.81,4.41,1.15,.28,0,-4.64))
    bevel(apron,'old',0,20.43,-3.81,2.87,3.07,.72)
    bevel(apron,'gold',0,20.46,-4.13,2.71,2.92,.42)
    bevel(apron,'jade',0,20.31,-4.37,2.14,1.97,.49)
    bevel(apron,'gold',0,21.13,-4.72,1.06,2.21,.37)
    bevel(apron,'aegis',0,20.06,-4.81,.51,.46,.29)
    for j in range(3):
        bevel(apron,'gold' if j!=1 else 'old',0,18.44-j*.56,-4.77,1.13-j*.14,.52,.59)
    bevel(apron,'old',0,14.39,-4.87,1.16,4.68,.83,rx=6)
    bevel(apron,'gold',0,14.39,-5.16,.71,4.62,.38,rx=6)
    for s,n in SIDES:
        strip(veil,'night',(s*.46,31.64,-3.81),(s*1.34,31.98,-3.67),.29,.31,end=(.39,.51))
        strip(veil,'jade',(s*.71,31.64,-3.79),(s*.73,30.22,-3.79),.14,.17,end=(.06,.12))
        strip(veil,'aegis',(s*.73,31.47,-3.91),(s*.73,30.49,-3.86),.11,.14,end=(.04,.11))
        taper(veil,'gold',(s*2.08,30.79,-2.22,.68,2.27),
              (s*2.06,33.43,-2.39,.76,2.61),(s*.58,34.26,-2.21,.69,2.21))
        taper(veil,'porcelain',(s*2.51,31.14,-1.69,1.09,2.84),
              (s*2.21,33.63,-1.79,1.21,2.99),(s*.53,34.58,-1.92,.64,2.72))
        bevel(veil,'old',s*1.87,30.45,-1.28,.43,2.84,1.82)
        strip(veil,'gold',(0,33.91,.34),(s*7.13,33.91,.34),.57,.72)
        for j in (0,1):
            x=s*(4.27+j*1.58)
            y=29.47-j*.38
            bevel(veil,'old',x,33.36,.34,.31,1.46,.37)
            bevel(veil,'gold',x,32.63,.34,.67,.56,.57)
            cut(veil,'jade',R(y-1.17,.77,.84,.21,x,.34),R(32.36,.58,.64,.16,x,.34))
        strip(torso,'gold',(s*1.36,28.07,-2.36),(s*1.84,25.39,-2.52),.48,.61)
        strip(torso,'old',(s*1.54,27.75,-2.11),(s*1.89,25.11,-2.23),.55,.68)
        cross(torso,'old',s,(2.21,27.12,.03,1.11,3.91,.18),
              (3.61,27.11,.14,2.03,4.38,.19),(7.39,25.92,.47,1.29,4.01,.24))
        cross(torso,'gold',s,(2.49,26.76,-.12,.49,4.41,.17),
              (3.81,26.46,.12,.59,5.23,.17),(7.58,26.04,.29,.57,4.98,.17))
        cross(torso,'porcelain',s,(2.64,27.18,-.12,.76,4.31,.21),
              (3.71,27.53,.11,1.51,4.94,.19),(6.31,27.22,.12,1.46,4.79,.21),
              (7.62,26.52,.27,.56,4.41,.21))
        strip(torso,'gold',(s*3.27,28.31,-.11),(s*4.13,26.39,-.21),.67,4.91)
        skirt=torso.joint(n+'_skirt',s*1.97,22.21,.9)
        cut(skirt,'green',R(5.09,4.49,5.29,1.37,s*3.11,1.63,s*.51),
            R(22.14,2.94,4.31,1.09,s*1.07,.56))
        for j in range(3):
            low=3.04+j*1.39
            x=s*(1.11+j*1.57)
            cut(skirt,('jade','green','porcelain')[j],R(low,2.53,5.87,.86,x+s*1.56,-.33,s*.42),
                R(21.97,1.76,4.12,.54,s*(1.07+j*.46),-.17))
        for j in range(4):
            x=s*(2.91+j*1.03)
            y=22.42-3.67*j
            w=2.73-j*.07
            d=6.11+j*.29
            low=R(y-4.43,w+1.52,d+.31,.49,x+s*.74,-.18,-s*.61)
            edge=R(y-3.96,w+1.39,d+.23,.48,x+s*.67,-.18,-s*.61)
            top=R(y,w,d,.69,x-s*.64,.07,-s*.24)
            bands(skirt,('gold' if j<2 else 'linen','porcelain'),low,edge,top)
            strip(skirt,'old' if j<2 else 'linen',(x-s*.93,y-3.67,-d*.54),
                  (x+s*2.37,y-5.41,-d*.54),.39,.46,end=(.49,.41))
        strip(apron,'gold',(s*1.66,22.28,-3.51),(s*2.63,6.71,-5.16),.18,.34)
        temple_arm(torso,s,n)
    dial=torso.joint('dial',0,22.92,4.24)
    for j in range(9):
        # Each gold-edged tablet is an independent moving part.
        a=90+(j-4)*20.07
        x,y,z=arc(0,22.92,17.28,a,4.24)
        plate=dial.joint('vow'+str(j),x,y,z)
        p=dict(rz=a-90,pivot=(x,y,z))
        cut(plate,'porcelain',R(y-5.81,2.63,1.44,.19,x,z),
            R(y+4.17,3.69,1.41,.21,x,z),north='votive',south='votive',**p)
        cut(plate,'porcelain',R(y+4.13,3.68,1.41,.22,x,z),R(y+5.64,.19,.54,.06,x,z),**p)
        bevel(plate,'aureole',x,y-5.31,z,2.99,.72,1.62,.19,**p)
        bevel(plate,'old',x,y-4.68,z,2.92,.31,1.57,.19,**p)
        bevel(plate,'jade',x,y+3.18,z-.77,.66,.79,.41,**p)
    return temple_drill(r)


def temple_arm(torso,s,n):
    arm=torso.joint(n+'_bicep',s*4.43,26.72,0)
    strip(arm,'night',(s*4.29,26.87,0),(s*6.08,21.27,.33),1.62,2.08)
    strip(arm,'linen',(s*4.37,26.14,0),(s*5.64,23.37,.16),2.41,3.14,end=(2.93,3.47))
    strip(arm,'porcelain',(s*4.83,25.23,0),(s*5.96,23.76,.16),2.58,3.51,end=(3.04,3.68))
    strip(arm,'linen',(s*4.21,25.16,-1.21),(s*4.91,22.63,-1.46),.69,1.37,end=(1.06,1.48))
    elbow=arm.joint(n+'_sleeve',s*6.31,21.37,.34)
    wrist=(12.56 if s>0 else -10.71,22.51 if s>0 else 18.91,-6.61)
    tip=wrist[1]
    strip(arm,'night',(s*5.97,22.04,.19),(s*6.53,21.36,.34),1.94,2.02)
    strip(elbow,'night',(s*6.33,21.36,.33),wrist,1.77,2.02,end=(1.93,2.39))
    grip=(s*7.31,21.54 if s>0 else 20.76,-1.31)
    strip(elbow,'porcelain',grip,wrist,3.06,3.29,end=(2.87,3.12))
    strip(elbow,'linen',grip,(s*8.31,21.79 if s>0 else 20.41,-2.71),
          3.23,3.37,end=(3.41,3.42))
    # One bell sleeve held high against the shaft, the other offering a hand.
    # The trailing fold has a heavier hem and hangs below the jade braid.
    x=10.19 if s>0 else 8.43
    a=s*x
    d=1.51 if s>0 else 0
    cut(elbow,'linen',R(10.36+d,4.53,5.91,.84,a,-2.81,-s*.53),
        R(22.93,3.11,3.97,.87,s*7.32,-.81,-s*.57))
    cut(elbow,'porcelain',R(9.57+d,4.36,4.96,.89,a+s*.12,-4.51,-s*.61),
        R(tip+1.44,4.37,5.59,1.17,a-s*.21,-4.37,-s*.23))
    cut(elbow,'jade',R(9.03+d,3.07,1.31,.29,a+s*.11,-6.67,-s*.56),
        R(tip+1.31,3.21,1.16,.23,a,-6.87,-s*.23),north='edged')
    cut(elbow,'jade',R(9.34+d,3.47,1.39,.33,a+s*.17,-2.68,-s*.56),
        R(tip+.96,3.61,1.29,.27,a,-2.41,-s*.23),south='edged')
    cut(elbow,'jade',R(8.22+d,.81,4.57,.18,a+s*1.94,-4.99),
        R(tip+1.14,.94,4.96,.19,a+s*1.71,-4.74))
    taper(elbow,'jade',(a+s*2.03,tip+1.12,-6.73,.79),
          (a+s*2.09,tip-4.18,-6.81,.93),(a+s*2.34,7.17+d,-6.72,.66))
    bevel(elbow,'gold',a+s*2.27,8.41+d,-6.71,.93,.67,.85)
    hand=elbow.joint(n+'_palm',*wrist)
    if s<0:
        bevel(hand,'pearl',-11.39,18.91,-6.61,2.39,1.14,2.54,.26,rz=14)
        for j in range(4):
            tip=-14.41-.52*sin(pi*j/3)
            taper(hand,'porcelain',(-12.27,18.69,-7.54+j*.61,.51),
                  (-13.56,18.11,-7.61+j*.72,.49),(tip,18.31,-7.73+j*.81,.37))
        taper(hand,'linen',(-11.59,19,-5.86,.71),(-12.31,19.57,-4.89,.59),(-13.21,19.71,-4.79,.41))
        return
    bevel(hand,'porcelain',*wrist,2.23,2.46,2.34,.27,rz=-10)
    for j in range(4):
        y=21.49+.58*j
        x=12.46+.09*j
        taper(hand,'linen',(x+.76,y,-7.01,.66),(x+.69,y,-8.29,.57),(x-.71,y+.19,-8.49,.49))
    taper(hand,'porcelain',(11.93,22.97,-6.77,.71),(11.67,23.04,-8.01,.59),(11.98,23.48,-8.17,.43))
    pole=hand.joint('staff',*wrist)
    bevel(pole,'leather',12.67,23.02,-7.32,.88,42.94,.89,.29)
    bevel(pole,'old',12.67,22.94,-7.71,.29,42.91,.27)
    for y in (2.13,3.04,7.18,9.89,28.66,30.83,32.81,39.04,41.79,43.78):
        bevel(pole,'gold',12.67,y,-7.32,1.78,.96,1.75,.29)
        bevel(pole,'old',12.67,y-.41,-7.32,1.83,.39,1.79,.29)
    bevel(pole,'aureole',12.67,43.51,-7.32,3.87,1.23,1.17)
    bevel(pole,'gold',12.67,42.87,-7.32,1.38,3.77,1.99)
    wheel=pole.joint('chime',12.67,37.61,-7.32)
    for j in (-1,1):
        pts=[]
        for i in range(17):
            a=i*pi/8
            pts.append((12.67+j*1.97+3.49*sin(a),37.61+j*.31+4.74*cos(a),
                        -7.36+j*2.69*sin(a)-.94*j,1.17,1.46))
        taper(wheel,'gold',*pts)
        for i in range(2,16,4):
            u,v=pts[i],pts[i+1]
            mid=tuple(.5*(a+b) for a,b in zip(u,v))
            bevel(wheel,'old',*mid[:3],1.41,1.41,1.48,.31,rz=-22.5*i)
    for j in (-1,1):
        x=18.21 if j>0 else 15.03
        start=37.61 if j>0 else 33.34
        clapper=wheel.joint('clapper'+str(1+j),x,start,-6.64)
        y=29.18 if j>0 else 24.53
        strip(wheel,'old',(x,37.76 if j>0 else 33.43,-5.54),(x,start,-6.64),.31,.37)
        strip(clapper,'old',(x,start,-6.64),(x,y,-8.21),.31,.34)
        cut(clapper,'jade',R(y-2.41,1.17,1.26,.26,x,-8.21),R(y+2.61,.92,1.03,.21,x,-8.21))
        bevel(clapper,'gold',x,y+2.44,-8.09,1.04,.61,1.03)
        for i in range(1 if j>0 else 2):
            h=y+4.19+1.91*i
            z=-8.21+.13*(h-y)
            bevel(clapper,'gold',x,h-.97,z-.11,.87,.57,.87)
            bevel(clapper,'jade',x,h,z,1.46,1.25,1.39,.33)


def temple_drill(r):
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',2.21 if walk else 4.2,True)
        c.sway('torso',(.32,.51,.32),move=True)
        c.sway('torso',(1.49,2.98,1.38),base=(-5 if walk else 0,0,0))
        c.sway('veil',(-3,4,-1),.24)
        c.sway('apron',(-5,1,1),.37,base=(-16 if walk else 0,0,0))
        c.sway('staff',(2,3,1.3),.38,base=(1,0,-11))
        c.sway('chime',(2,6,3),.28,base=(4,-19,1))
        c.sway('dial',(2,4,3),.14)
        for s,n in SIDES:
            c.sway(n+'_skirt',(-8,4*s,3*s),s*.27,base=(-17 if walk else -2,0,0))
            c.sway(n+'_bicep',(2,3*s,2.1*s),s*.24)
            c.sway(n+'_sleeve',(-2,1,1.7*s),s*.24)
            c.sway(n+'_palm',(-3,-3,1.3*s),s*.19)
            c.sway('clapper'+str(s+1),(5,8,s*7),s*.21,base=(0,0,11))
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
        c.attack('torso',(0,2.88,-.24),(0,-13 if dying else (2.04 if i==9 else .07+mode*.63),-1.1),
                 (0,-14,0) if dying else ZERO,move=True)
        c.attack('veil',(8,-wind[1]*.7,0),(-12,-hit[1]*.71,5))
        c.attack('apron',(-11,3,0),(-22,6,-3))
        c.attack('staff',(-11,6,toss),(13,-33,-toss*1.14),rest=(1,0,-11))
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

def mirror_face(mantle):
    head=mantle.joint('face',0,26.12,-.34)
    bands(head,('shade_skin','shade_skin','shade_skin','hair'),
          R(26.61,1.37,1.36,.39,.13,-1.71),
          R(27.33,3.36,3.64,.84,.07,-.58),
          R(29.17,4.24,4.39,1.13,0,-.31),
          R(30.96,4.18,4.46,1.11,0,-.24),
          R(32.06,3.13,3.17,.84,0,-.09))
    # Hair falls over the right eye. The remaining eye is quite narrow,
    # with one violet pupil, two rows of lashes and a near-white catch.
    for s,n in SIDES:
        bevel(head,'shade_skin',s*2.16,28.58,-.36,.74,1.27,.81,.29,rz=-s*11)
        bevel(head,'night',s*1.04,29.02,-2.49,1.49,.66,.29,.21,rz=s*14)
        bevel(head,'pearl',s*1.06,28.94,-2.67,1.11,.47,.24,.23,rz=s*11)
        bevel(head,'andromeda',s*1.01,29,-2.84,.69,.49,.14,.27,rz=s*11)
        bevel(head,'pit',s*.98,29.03,-2.91,.19,.34,.12)
        bevel(head,'aqua',s*.85,29.13,-2.97,.17,.18,.08)
        strip(head,'hair',(s*.27,29.34,-2.74),(s*1.89,29.84,-2.37),.21,.26,end=(.27,.23))
        strip(head,'fringe',(s*.34,29.23,-2.86),(s*1.71,29.46,-2.71),.09,.14,end=(.17,.18))
    keel(head,'shade_skin',(-2.11,.17,28.58,.74,1.13,.21),(-2.89,.21,28.33,.46,.54,.21))
    strip(head,'brow',(-.47,27.57,-2.49),(.73,27.61,-2.51),.11,.13,end=(.09,.12))
    bands(head,('hair','hair','hair'),R(28.69,5.36,4.88,1.17,0,.83),
          R(31.16,5.82,5.34,1.34,0,.29),R(32.48,4.78,4.42,1.13,0,.33),
          R(33.29,2.47,2.84,.74,0,.27))
    for s,n in SIDES:
        for j in range(4):
            z=-1.24+j*1.19
            taper(head,'hair' if j%2 else 'fringe',(s*1.11,31.94,z*.61,1.74),
                  (s*(2.41+j*.17),30.74-.21*j,z,1.54,1.79),
                  (s*(2.59+.31*j),28.51-j*.11,z+.33,.87,1.19),
                  (s*(2.16+j*.38),27.71-.28*j,z+1.24,.16,.52))
        for j in range(2):
            taper(head,'fringe' if j else 'hair',(s*.43,32.68-j*.31,.73,1.74,1.83),
                  (s*2.43,32.43-j*.76,.47,1.31,2.21),
                  (s*(3.17+j*.49),31.76-j*.98,.49,.24,.81))
    for i,(x,y,z) in enumerate([(2.73,28.89,-2.11),(2.41,27.89,-2.87),
                                (1.33,27.54,-2.83),(.34,28.16,-2.81),(-2.26,28.87,-2.17)]):
        mid=(x*.91,30.67-i*.14,-2.46+.11*abs(x))
        taper(head,'hair' if i%2 else 'fringe',(-.66,32.51-i*.02,-.76,1.31,1.77),
              (*mid,1.34,1.47),((x+mid[0])*.51,.47*y+.53*mid[1],z,.91,1.26),
              (x,y,z,.21,.31))
    strip(head,'fringe',(-.81,32.76,-.67),(.18,31.41,-2.87),.91,.74,end=(.56,.41))
    # A crooked forelock, folded points behind both ears and a single
    # strand extending below the hidden eye.
    taper(head,'fringe',(-.41,32.91,-.31,1.33),(.47,31.47,-2.83,1.14),
          (1.09,29.57,-3.09,1.05),(1.17,27.39,-3.19,.28))
    taper(head,'hair',(-1.89,32.11,.34,1.37),(.17,33.39,.21,1.43),
          (2.37,33.21,.39,.87),(3.86,32.79,.83,.14))
    for s,_ in SIDES:
        for k in range(3):
            x=(2.04+.21*k)*s
            y=32.19-1.29*k
            taper(head,'fringe' if k==1 else 'hair',(x,y,.33,1.37,1.96),
                  (x+s*.87,y-.27,.57,.91,1.73),(x+s*(1.31+.17*k),y+.08,.64,.21,.47))
    return head


def mirror_sword(arm):
    # This is the Shadow's casting focus. EventDuel gives it no melee
    # volume. Its balance and the hand are attached to a single pivot.
    w=arm.joint('saber',8.13,16.71,-3.94)
    def along(t,u=0,v=0):
        t+=.061*max(0,t-2.3)
        return 8.13+t*.576+u*.814,16.71-t*.796+u*.578,-3.94-t*.19+v
    strip(w,'pit',along(-2.04),along(2.48),.63,.74,end=(.54,.66))
    for t in (-1.87,-.94,.91,1.73):
        strip(w,'lace',along(t),along(t+.19),.69,.78)
    bevel(w,'lunar',*along(-2.17),1.04,1.21,.92,.29,rz=36)
    # The bevel begins after the silver guard. Keep the point above
    # the paving on an idle breath.
    taper(w,'lace',(*along(2.24),1.82,.77),(*along(4),1.77,.69),
          (*along(16.41),1.49,.47),(*along(18.91),.09,.11))
    w.rig.texture('quartz',6,30,lambda x,y:('lace',4) if x==0 else
                  ('lunar',3 if x<3 or 20<x+y<26 else 2))
    taper(w,'lunar',(*along(2.56,0,-.34),1.07,.39),(*along(16.31,0,-.26),.89,.29),
          (*along(18.64,0,-.11),.07,.08),north='quartz',south='quartz')
    for side in (-1,1):
        strip(w,'pearl',along(2.41,side*.79,-.31),along(16.46,side*.67,-.24),
              .27,.21,end=(.22,.19))
        taper(w,'lace',(*along(2.04,.67*side),.89),(*along(1.47,1.84*side),.76),
              (*along(2.26,2.79*side),.54),(*along(2.44,3.14*side),.26))
        strip(w,'night',along(2.16,side*.81,-.43),along(1.96,side*1.88,-.42),.31,.36)
    gem(w,*along(2.14,0,-.61),2.04,'pit','lace',.68)
    gem(w,*along(2.14,0,-1.07),1.41,'andromeda','violet',.57)
    bevel(w,'violet',*along(2.19,.09,-1.56),.57,.73,.09,.13,rz=45)
    bevel(w,'haze',*along(2.04,.24,-1.61),.32,.41,.12,.19,rz=41)
    strip(w,'pearl',along(3.66,0,-.52),along(13.79,0,-.44),.17,.13,end=(.08,.09))
    bevel(w,'night',8.19,16.82,-3.82,2.07,1.77,1.71,.25,rz=-27)
    strip(w,'shade_skin',along(-.83,.57,-.54),along(.91,.61,-.57),.71,.87,end=(.66,.74))
    for i in range(4):
        j=-.74+i*.42
        taper(w,'shade_skin',(*along(j,.64,-.69),.44,.51),
              (*along(j,.17,-1.08),.39,.46),(*along(j,-.58,-.94),.36,.41))
    strip(w,'shade_skin',along(-.89,-.39,-.77),along(.31,.19,-1.26),.49,.57)


def mirror_body(r,m):
    r.texture('twill',13,29,lambda x,y:('lilac',3) if x in (0,12) or y>=27 else
              ('lace',2) if y in (21,22) or y in (17,18,19,20) and 4<=x<=7 else
              ('twilight',1+(x//4+y//7)%2))
    bands(m,('night','twilight','night','twilight'),R(17.91,5.81,3.79,1.03),
          R(20.19,4.41,3.13,.89),R(23.11,5.84,3.91,1.09),
          R(25.96,6.63,4.28,1.37),R(26.91,3.57,3.11,.91))
    bevel(m,'shade_skin',0,26.41,0,2.04,2.84,2.21,.26)
    mirror_face(m)
    bands(m,('night','twilight'),R(12.91,6.38,3.73,1.06,0,.17),
          R(16.74,6.14,4.06,1.13,0,.21),R(19.46,4.93,3.49,1.16))
    bevel(m,'coal',0,19.74,.01,5.68,1.23,4.07,.21)
    bevel(m,'lace',.46,19.71,-2.13,1.72,1.41,.57,.17)
    bevel(m,'night',.46,19.71,-2.42,.81,.64,.23)
    strip(m,'lace',(2.97,17.81,-2.34),(.34,19.03,-2.48),.36,.31)
    for j in range(8):
        x=1.23-j*.81
        y=18.57-j*.77
        bevel(m,'lace',x,y,-3.11,1.14,.88,.43,.22,rz=-39+j*13)
        bevel(m,'night',x,y,-3.34,.54,.41,.18,rz=-39+j*13)
        if j<7:strip(m,'lunar',(x,y,-3.28),(x-.81,y-.77,-3.28),.33,.34)
    bevel(m,'lace',-4.61,13.11,-3.21,1.76,1.68,.56,rz=-13)
    bevel(m,'night',-4.61,13.11,-3.51,.97,.97,.22,rz=-13)
    strip(m,'lace',(-4.61,12.27,-3.38),(-4.81,11.49,-3.31),.39,.39)
    bevel(m,'lunar',-4.81,11.37,-3.31,1.04,.58,.54,rz=-9)
    for s,n in SIDES:
        x=1.47*s
        # Thigh, fitted gaiter, strapped ankle and a low buckled shoe.
        leg=r.root.joint(n+'_leg',x,18.71,.16)
        k=2.48*s
        q=3.76*s
        bands(leg,('night','twilight','night'),R(7.81,2.37,2.51,.61,k,-.67),
              R(10.61,2.98,3.16,.89,k,-.56),R(15.21,3.16,3.67,.91,x,.16),
              R(19.33,2.41,2.98,.67,x,.19))
        shin=leg.joint(n+'_ankle',k,8.77,-.51)
        bands(shin,('night','hair','twilight'),R(1.07,2.46,2.21,.63,q,.17),
              R(3.13,2.57,2.44,.67,q,.29),R(6.34,2.73,2.41,.67,s*3.11,.47),
              R(9.41,2.17,2.31,.59,k,-.31))
        bevel(shin,'coal',q,4.13,.26,2.91,1.64,2.91,.26,rz=-s*9)
        bevel(shin,'lace',q,4.13,-1.31,1.64,1.67,.62,.18,rz=-s*9)
        bevel(shin,'night',q,4.13,-1.66,.87,.91,.29,rz=-s*9)
        boot=shin.joint(n+'_shoe',q,1.31,.17)
        bevel(boot,'night',s*4.19,.41,-.84,2.94,.69,4.94,.22,ry=-s*21)
        cut(boot,'hair',R(.67,2.79,4.83,.71,s*4.19,-.81),
            R(1.81,2.49,3.31,.69,s*3.98,-.61),ry=-s*21)
        bevel(boot,'twilight',s*4.47,1.18,-2.16,2.81,.86,2.26,.21,ry=-s*21)
        bevel(boot,'hair',s*3.87,1.91,-.29,2.69,.77,2.91,.23,ry=-s*21)
        # Each sleeve has a separate joint for casting and a folded cuff.
        arm=m.joint(n+'_arm',s*3.11,25.06,0)
        elbow=(s*(5.13 if s>0 else 4.21),20.61,-1.17)
        wrist=(8.13,16.71,-3.94) if s>0 else (-5.67,16.31,-2.01)
        strip(arm,'night',(s*2.61,25.73,0),elbow,3.27,3.51,end=(2.22,2.41))
        strip(arm,'twilight',(s*3.31,24.41,0),(s*5.31,20.73,-1.13),
              3.11,3.21,end=(2.73,2.91))
        fore=arm.joint(n+'_hand',*elbow)
        strip(fore,'hair',elbow,wrist,2.47,2.56,end=(1.71,1.95))
        between=lambda t:tuple(a+(b-a)*t for a,b in zip(elbow,wrist))
        strip(fore,'lace',between(.08),between(.21),2.71,2.83,end=(2.69,2.79))
        strip(fore,'twilight',between(.29),between(.86),2.58,2.58,end=(2.17,2.04))
        strip(fore,'lilac',between(.84),between(.94),2.22,2.12,end=(2.11,1.98))
        if s>0:mirror_sword(fore)
        else:
            bevel(fore,'shade_skin',-5.73,15.92,-2.03,1.49,1.52,1.73,.27)
            for j in range(4):
                z=-2.61+.39*j
                taper(fore,'shade_skin',(-5.77,15.62,z,.42),
                      (-6.07-.17*j,14.82,z,.37),(-6.34-.21*j,14.29+.17*j,z-.13,.24))
    return m


def tribulation_shadow():
    r=regalia('tribulation_shadow')
    midnight(r)
    mantle=mirror_body(r,r.root.joint('mantle',0,22,0))
    def shard(x,y):
        d=abs(x-9+y//5)
        if y==0 or x==14 or (x+2*y)%17==0 and d<4:return 'lunar',3
        if d<2 or 18<x+y<22 and x<8:return 'mirror',4 if y>12 else 2
        if d<5:return 'lunar',2 if y<11 else 3
        return 'lilac',2 if x+y//2>16 else 1
    def veil(x,y):
        if x in (0,11) or y==21:return 'haze',4
        if y in (13,14) or x==10-y//3 and y>13:return 'veil',4
        return 'veil',1+(x//4+y//8)%3
    r.texture('glass',15,22,shard)
    r.texture('refraction',12,22,veil)
    gem(mantle,.97,25.09,-3.47,1.28,'night','lace',.68)
    for i in range(4):
        x=1.02-i*.22
        y=24.84-i*.83
        bevel(mantle,'lace',x,y,-3.07,.81,.96,.46,rz=-16+5*i)
        bevel(mantle,'night',x,y,-3.34,.34,.47,.21,rz=-16+5*i)
    bevel(mantle,'lunar',.24,21.84,-3.17,.61,1.07,.39,rz=-9)
    jewel=mantle.joint('crown',0,35.87,.39)
    for side in (-1,1):
        for ink,dx,z,w in [('violet',.17,.26,.71),('andromeda',0,-.13,.44)]:
            taper(jewel,ink,(0,33.53,z,w),(side*(1.51+dx),35.87,z,w),(0,38.41,z,w))
    for s,n in SIDES:
        strip(mantle,'haze',(s*.23,25.69,-2.71),(s*5.68,26.76,-.47),
              .84,1.31,end=(1.83,2.47))
        hood=mantle.joint(n+'_hood',s*4.43,25.47,.25)
        # Asymmetric violet blades rise behind the shoulders, return
        # towards the crown and leave the face in the negative space.
        v=[(s*.41,25.83,-2.94,1.22,1.21),(s*4.91,27.04,-.54,2.34,1.41),
           (s*7.41,28.34,.97,2.87,1.74),(s*7.34,31.17,1.61,2.36,1.32),
           (s*5.67,33.81,2.29,1.57,1.13),(s*3.53,35.66,2.61,.39,.54)]
        taper(hood,'veil',*v,north='refraction')
        taper(hood,'haze',*((x+s*.39,y+.31,z-.66,.19) for x,y,z,_,_ in v))
        taper(hood,'lilac',(s*4.43,26.61,.26,1.97),(s*6.91,27.64,.46,2.19),
              (s*8.31,29.81,.98,1.14),(s*7.91,32.11,1.43,.27))
        for j in range(3):
            taper(hood,'twilight' if j%2 else 'violet',(s*(2.71+j*.33),25.94-j*.51,-.61,1.63,3.54),
                  (s*(4.16+j*.84),24.78-j*.71,-.24,2.01,3.17),
                  (s*(6.24+j*1.07),22.67-j*1.01,-.47,.34,2.17))
        scarf=mantle.joint(n+'_veil',s*4.11,24.23,1.04)
        # The left shoulder carries the long translucent-looking veil.
        for j in range(3):
            x=s*(3.41+j*.77)
            y=24.51-j*.39
            mat='veil' if s<0 else 'twilight'
            if s<0:x+=1.1
            z=-3.69+j*.38 if s<0 else 2.43+j*.64
            bands(scarf,mat,R(y-16.67+j*2.27,.61,.43,.11,x+s*7.87,z+1.46,-s*.29),
                  R(y-10.84+j*1.47,4.77,1.06,.29,x+s*5.06,z+.73,-s*.39),
                  R(y-5.03+j*.47,3.41,1.01,.31,x+s*2.31,z+.29,-s*.43),
                  R(y,2.04,1.31,.27,x,z),north='refraction' if s<0 else 'twill')
            if s<0:
                taper(scarf,'haze',(x+.91,y,z-.63,.21),(x-1.14,y-4.81+j*.47,z-.26,.17),
                      (x-3.31,y-11.11+j*1.53,z+.27,.19),(x-7.61,y-16.23+j*2.27,z+.93,.11))
        stripe=mantle.joint(n+'_ribbon',s*4.21,21.52,4)
        path=[(4.17,21.67,4.01),(9.71,21.71-3*s,4.79),(14.09,21.83-3.91*s,5.19),
              (16.57,21.43-4.1*s,5.36),(17.97,19.91-4.17*s,5.71),
              (17.89,17.34-3.48*s,6.04),(16.4,16.03-3.73*s,6.13)]
        taper(stripe,'twilight',*((s*x,y,z,w,w*1.4) for (x,y,z),w in zip(path,(2.43,1.29,1.41,1.63,1.47,1.01,.21))))
        taper(stripe,'wisp',*((s*x,y+.67,z-.87,.21) for x,y,z in path[1:-1]))
        tail=mantle.joint(n+'_tail',s*3.11,20.09,4.42)
        if s<0:
            taper(tail,'violet',(-3.47,21.04,4.19,2.64,2.99),(-9.11,18.51,4.79,3.48,3.47),
                  (-15.03,16.77,5.71,3.44,2.93),(-18.14,13.11,6.14,3.67,2.64),
                  (-18.61,9.91,6.73,3.57,2.47),(-16.17,6.31,6.86,2.57,2.27),(-12.56,3.01,6.36,.41,.96))
            taper(tail,'twilight',(-11.11,16.41,5.69,2.67),(-15.17,13.31,4.86,2.88),
                  (-15.44,9.11,5.11,2.53),(-12.47,5.81,5.67,1.94),(-11.59,3.41,5.46,.29))
        else:
            taper(tail,'violet',(s*3.42,21,4.19,2.17,3.34),(s*6.81,13.04,4.79,2.77,3.12),
                  (s*9.87,9.08,5.71,2.33,2.64),(s*10.75,5,6.13,2.16,2.13),
                  (s*8.71,2.36,6.29,.41,.87))
        # All eight shards keep the sockets used by the spell release.
        # EventMantle projects the carried item onto left_glass0.
        for i,(x,y,size,turn) in enumerate([(14.11,32.04,5.39,-32),(16.14,26.47,4.39,-58),
                                           (10.38,23.86,3.17,-27),(10.06,34.84,3.47,-19)]):
            z=1.62+i*.64
            wing=mantle.joint(n+'_glass'+str(i),s*x,y,z)
            p=dict(rz=s*turn,pivot=(s*x,y,z))
            for material,w,dz in [('night',1,0),('lace',.94,-.46),('lunar',.83,-.69)]:
                r0=size*(.47 if i!=1 else .36)*w
                dy=size*(.57 if i!=1 else .74)*w
                z0=z+dz
                skew=(.34,.19,-.04,.29)[i]*r0
                cut(wing,material,R(y-dy,1.89*r0,.54,.11,s*(x-skew),z0,-s*.39),
                    R(y+dy,2.01*r0,.54,.11,s*(x+skew),z0,-s*.66),**p,
                    north='glass' if material=='lunar' else material,south='glass' if material=='night' else material)
            for j in (-1,1):
                if i==3 and j==-1:continue
                x0=s*(x+j*(3.66 if i<2 else 2.49))
                y0=y+j*((1.07 if i==3 else 1.61) if i%2 else -2.84)
                bevel(wing,'twilight',x0,y0,z,1.07,1.51,1.01,rz=s*(turn-11))
                bevel(wing,'mirror',x0,y0+.41,z-.54,.57,.66,.38,rz=s*(turn-11))
        flap=mantle.joint(n+'_panel',s*3.07,18.24,1.41)
        for j in range(3):
            x=s*(1.21+j*1.08)
            y=9.27+j*1.11 if s>0 else 5.72+j*1.57
            z=-2.39+j*1.19
            cut(flap,'twilight',R(y,3.66,1.18,.31,x+s*(1.16+j*.87),z-.33,s*.39),
                R(18.89,1.93,1.11,.26,x,z),north='twill')
        strip(flap,'hair',(s*3.67,18.76,1.47),(s*6.51,8.33,2.16),3.31,4.36,end=(4.16,4.06))
    return glass_drill(r)


def broken_glass(r):
    # The sword stays out on the right as the Shadow folds onto the
    # opposite knee. Lower hips and coat together, keeping the right
    # sole on the ground and rolling the other shoe onto its toe.
    c=r.clip('die',1.18)
    times=(0,.19,.285,.38,.485,.59,.685,.78,1)
    angle=(0,2,13,24,39,54,63.5,73,76)
    pitch=(0,7,4,-1,-5,-9,-13,-17,-21)
    dy=[9.94*(cos(radians(a))-1)-.67*sin(radians(a)) for a in angle]
    def keys(name,values,move=False):
        (c.move if move else c.rot)(name,dict(zip(times,values)))
    def bend(name,wind,end):
        c.rot(name,{0:ZERO,.21:wind,.84:end,1:end})
    keys('mantle',[(a,0,0) for a in pitch])
    keys('mantle',[(0,y+3.29*(cos(radians(a))-1),3.29*sin(radians(a))) for a,y in zip(pitch,dy)],True)
    keys('right_leg',[(a,0,0) for a in angle])
    keys('right_ankle',[(-a,0,0) for a in angle])
    keys('left_leg',[(a,0,0) for a in (0,4,22,31,37,31,31,31,28)])
    keys('left_ankle',[(-a,0,0) for a in (0,4,32,58,86,102,118,129,131)])
    bend('face',(7,18,-1),(-13,-9,-2))
    bend('right_arm',(7,3,21),(17,11,14))
    bend('right_hand',(3,0,8),(3,0,-6))
    bend('left_arm',(21,-6,-31),(19,6,-4))
    bend('left_hand',(24,19,-11),(4,1,16))
    bend('saber',(22,4,21),(-1,-12,30))
    bend('crown',(3,-7,12),(47,28,119))
    c.move('crown',{0:ZERO,.36:(1,3,0),1:(-9,-13,-2)})
    for s,n in SIDES:
        keys(n+'_leg',[(0,y,0) for y in dy],True)
        bend(n+'_panel',(-9,3*s,8*s),(89 if s>0 else -52,8*s,13*s))
        bend(n+'_hood',(1,0,-4*s),(15,1,4*s))
        bend(n+'_veil',(-13,0,14*s),(-41,8,11*s))
        bend(n+'_ribbon',(-24,12,11*s),(-37,11,4*s))
        bend(n+'_tail',(-11,23,0),(-53,21*s,0))
        for j in range(4):
            b=n+'_glass'+str(j)
            bend(b,(-4,12*s,6),(-94,12*s,102*s+j*23))
            c.move(b,{0:ZERO,.27:(s*(j+2),2.61,0),1:(s*(7+j),-11.79+j*.47,-3-j*1.24)})


def glass_drill(r):
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',1.38 if walk else 3.13,True)
        c.sway('mantle',(1.13 if walk else .31,.37,.17),move=True)
        c.sway('mantle',(-2.89 if walk else -1.39,3.63,1.19),base=(-.61,-4.17,1.24))
        c.sway('crown',(0,16,7),.17)
        c.sway('crown',(0,.37,0),move=True)
        c.sway('face',(2.12,-3,1.84),.14,(-2.01,-9.71,1.07))
        if walk:c.sway('saber',(3,-2.1,1.31),.19,(7,1,6))
        for s,n in SIDES:
            c.sway(n+'_arm',(s*(14 if walk else 1.21),1,1.38*s),.22,base=(0,0,0 if s>0 else 3.67))
            c.sway(n+'_hand',(s*(7 if walk else 1.63),1,s),.11,(6,0,2*s))
            c.sway(n+'_panel',(-6 if walk else -2,s*4,3*s),s*.2,base=(-8,0,s*1))
            c.sway(n+'_hood',(2.11,-4*s,s*6),s*.12)
            c.sway(n+'_veil',(-9,5*s,4*s),s*.09,base=(-21 if walk else 0,s*5,s*4))
            c.sway(n+'_ribbon',(-8,11*s,-8*s),s*.14,base=(-13 if walk else -1,0,1))
            c.sway(n+'_tail',(-13,23,6*s),s*.27,base=(-24 if walk else -3,0,0))
            for j in range(4):
                name=n+'_glass'+str(j)
                c.sway(name,(.77*s,1.17,1.63),j*.17)
                c.sway(name,(s*.88,1+j*.18,.61),j*.22+s*.17,move=True)
    # Mirror shards leave their sockets and fold back. Directions
    # follow the crossings in the duel. Damage still belongs to the field.
    keyframes=[(-22,16,37,4,.37),(-17,-21,-23,6,1.33),(4,8,71,1,1.1),
                (12,-25,-63,-5,.91),(14,20,12,8,2.21),(-11,13,5,-6,1.6),
                (23,-18,-36,5,.18),(-7,24,17,-1,.75),(13,-13,64,7,1.3),(-8,-21,24,1,.37)]
    for i,label in enumerate([f'm{i+1}' for i in range(10)]+['cast','open']):
        bank,tilt,flare,raise_by,scale=keyframes[i if i<10 else [5,0][i-10]]
        c=r.clip(label,1.81)
        c.attack('mantle',(-4,bank*.21,tilt*.21),(6,-bank*.27,-tilt*.24))
        c.attack('mantle',(0,.46,.24),(0,-.46,-.39),move=True)
        c.attack('crown',(0,bank,-18),(0,-tilt,92))
        c.attack('face',(-4,bank*.47,-tilt*.26),(-6,-bank*.62,tilt*.27))
        c.attack('saber',(13,bank,22+abs(tilt)*.71),(51,tilt,8+abs(flare)*.31),
                 (29,-bank,16),rest=(6,1,5))
        c.attack('crown',(0,3.31,-.61),(0,1.04,-3.41),move=True)
        for s,n in SIDES:
            lead=s==1
            c.attack(n+'_arm',(9 if lead else 36,bank*.61,s*(14 if lead else 34)),
                     (22 if lead else 72,-tilt*.71,s*(11 if lead else 32)))
            c.attack(n+'_hand',(23,bank*.46,s*13),(14 if lead else 31,tilt*.81,s*26))
            c.attack(n+'_panel',(-12,4*s,3*s),(-22,tilt*s,7*s))
            c.attack(n+'_hood',(-7,bank*.37,-s*11),(9,-bank*.33,s*14))
            c.attack(n+'_veil',(3,12*s,-s*11),(-34,bank,-s*13+tilt))
            c.attack(n+'_ribbon',(14,s*8,s*11),(-23,flare*.41,s*23+tilt))
            c.attack(n+'_tail',(-18,11*s,-s*19),(-27,19*s,tilt+s*11))
            for j in range(4):
                b=n+'_glass'+str(j)
                c.attack(b,(-21,tilt*s,bank),(flare,-tilt*1.8,bank*1.46+s*j*17))
                c.attack(b,(s*(.79+j*.63),.41+j,1.83),
                         (s*(2.47+scale*1.64)+tilt*.33,raise_by-2.61*j,-(j+1)*scale*1.91),
                         (s*4.1,j*.81,1.22),move=True)
    broken_glass(r)
    looking_glass(r)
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
