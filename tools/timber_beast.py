"""Timbermaul. Overlapping tufts, five hooked scimitars per hand and a
broken taiga growing over the shoulder blades. Pixel tiles are authored
here for the small atlas. No outside image data is used."""
from math import cos,sin,pi
from rig_art import Rig,ZERO,SIDES


def timbermaul_bear():
    r=Rig('overhaul/timbermaul_bear',{
        'ash':'190f13 28151b 442024 6a3530 8c4630',
        'sable':'1b1114 3e1a1e 5c2720 80381f 9b4a26',
        'cocoa':'210d16 48221e 803a23 a85423 cb762b',
        'russet':'2e131b 6c3121 964520 cd622b ef9e49',
        'honey':'54221e 9b4b2b c16b30 e5a44c ffc467',
        'snout':'542a26 82422d ad7149 ddab76 f7d59b',
        'nose':'0e0b14 24151a 3a252a 4f373e 775553',
        'mouth':'13090f 200811 471120 802339 b44952',
        'ivory':'74432f b68052 f0bf7a ffdfad fff0b9',
        'eye':'e44c0c f67d09 ffad19 ffd135 fff58a',
        'scar':'7b2321 b34733 db6d42 f78b61 ffb781',
        'lichen':'1b2010 303717 575515 8c8228 b79f30',
        'moss':'372710 59521b 8a811f b6a331 d7c44b',
        'bark':'261317 421e1a 642f1f 894126 b7703f',
        'split':'6b3422 9c5026 ce7c3d efb266 f5d88e',
        'turn':'8b1e0e c54612 df7514 ffa025 ffc33c',
        'shelf':'74221a 9e3024 c5492e dd7251 f19d6d'
    },{'eye':'eyes','turn':'glow'})

    def mantle(x,y):
        row=(y+2*(x//3)%4)//5
        dx=(x+row*2)%5
        dy=(y+(x//5)*3+int(abs(dx-2)))%5
        return ('cocoa' if (x//4+row)%3==0 else 'russet', (3,3,2,2,1)[dy])
    r.texture('mane',19,16,mantle)
    def slash(x,y):
        for i in range(3):
            d=x-3-i*5-(14-y)//3
            if d==0 and i<y<14-i*2:return 'scar',2+(y<6)
            if d==-1 and i+1<y<13-i*2:return 'ash',1
        m,l=mantle(x,y)
        return 'sable',l
    r.texture('old_cut',18,16,slash)
    def log(x,y):
        ring=max(abs(x-4),abs(y-4))
        if ring==4:return 'bark',2
        return 'split',(1,3,2,4)[ring]
    r.texture('rings',9,9,log)

    # Hips are the fulcrum when the bear stands up.
    hip=r.root.joint('hips',0,16,11)
    ring=hip.joint('shoulder_ring',0,16,0)
    fore=ring.joint('hump',0,20,3)
    bib=fore.joint('bib',0,25,-12)
    head=fore.joint('head',0,26,-15)
    chin=head.joint('jaw',0,21.1,-21)
    bed=fore.joint('bed',0,32,-6)
    hip.box('sable',0,17.1,11.92,22.7,18.64,17.3,rx=6)
    hip.box('cocoa',0,23,11,21.8,11.6,15.3,rx=-12,north='mane')
    hip.box('sable',0,17.5,20.9,6.4,7,4.9,rx=26)
    fore.box('ash',0,18,-2,24.7,21.2,26.5,rx=9)
    fore.box('cocoa',0,24.6,-6.5,28.5,17.07,21.3,rx=6,north='mane')
    fore.box('russet',0,27.6,-9.5,26.4,12.66,17.9,rx=12,north='mane')
    bib.box('sable',0,17.7,-15,23.2,18.4,11.4,rx=13,north='mane')
    bib.box('ash',0,13.9,-17.6,16.2,11.91,7.24,rx=11)

    def clump(joint,mat,x,y,z,width,height,depth,slip=0,tilt=0):
        joint.box(mat,x,y,z,width,height,depth,tilt,0,slip)
        joint.box(mat,x+.16*width*sin(slip*pi/45),y-.56*height,z+.13*depth,
                  width*.64,.33*height,depth*.69,tilt-9,0,slip*.72)

    # Tuft tips alternate so the ruff breaks both the face and shoulder line.
    for s,name in SIDES:
        fore.box('sable',s*12.26,20.65,.03,4.98,17.39,20.08,rx=8,east='old_cut',west='old_cut')
        for i in range(4):
            clump(bib,'cocoa' if i%2 else 'sable',s*(2.19+3.22*i),14.5+i*2,-21+.92*i,4.05,7.14,4,-s*(4+4*i),-7)
        for i in range(4):
            clump(hip,'cocoa' if i%2==0 else 'sable',s*(10+i*.37),21.9-i*.98,6+3.47*i,5.07,9.1,5.26,9*s,-21)

    head.box('cocoa',0,25.42,-21.2,17.85,14.2,13.2,north='mane')
    head.box('russet',0,28.22,-22.8,15.1,9.27,9.5,rx=11,north='mane')
    head.box('cocoa',0,30.5,-20,14.01,7.53,7.9,rx=9)
    # Offset ears in their dark rims.
    for s,name in SIDES:
        ear=head.joint('ear_'+name,6.8*s,30.8,-21)
        ear.box('sable',7.6*s,32.87,-21,5.1,5.8,3.2,rx=14,rz=-s*27)
        ear.box('russet',8.46*s,33.55,-21.6,4.9,4.17,2.8,rx=5,rz=-s*32)
        ear.box('ash',8.1*s,33,-23.1,3.26,3.59,1.26,rx=5,rz=-s*32)
        ear.box('scar',8.34*s,32.5,-23.83,1.7,1.83,.36,rz=-s*31)

        # A near-black socket sharpens the little orange eye.
        head.box('ash',3.81*s,25.93,-27.45,6.76,3.9,2.25,ry=-s*12,rz=s*13)
        head.box('nose',4.03*s,25.91,-29.31,4.91,3.31,1.49,rz=s*15)
        head.box('eye',4.07*s,25.78,-30.1,3.24,1.97,.65,rz=s*15)
        head.box('nose',3.96*s,25.86,-30.53,.78,1.56,.28)
        head.box('ivory',4.59*s,26.45,-30.71,.6,.6,.27)
        head.box('russet',3.95*s,28.24,-28.55,7.5,2.76,3.2,rx=-9,rz=s*24)
        head.box('honey',3.91*s,29.64,-28.12,5.8,1.6,2.4,rx=-7,rz=s*29)
        for k in range(3):
            clump(head,('russet','honey','cocoa')[k],s*(7.34+.68*k),25.94-k*2.33,
                  -25.31+1.14*k,5.73,6.8,4.75,-s*(38-7*k),-3)
            clump(head,'cocoa' if k else 'russet',s*(7.25+1.45*k),28.42-2.69*k,
                  -19.6,7.66,8.23,7.81,-s*33,-8)
        for k in range(2):
            head.box('honey',s*(3.4+k*1.82),30.73,-25.34+k,2.57,6.27,3.23,
                     rx=29,rz=-s*(26+k*8))
    head.box('russet',0,30.4,-26,4.82,8.97,4.8,rx=12,north='mane')
    head.box('honey',0,33.4,-24.7,3.92,6.44,3.62,rx=24,rz=9)
    head.box('russet',-1.11,33.37,-22.33,3.44,7.51,3.12,rx=28,rz=22)
    # The scar crosses a single brow, skipping the lid itself.
    for i,(x,y,z,l) in enumerate([(2.65,29.6,-30.01,3.26),(3.53,27.68,-30.42,2.04),
                                 (4.68,24.1,-28.96,2.72),(5.7,22.34,-28.23,2.2)]):
        head.box('scar',-x,y,z,1.18 if i else .76,l,.67,rx=-5,rz=-25)
    head.box('mouth',0,20.63,-26.9,8.35,6.74,4.71,rx=8)
    head.box('snout',0,22.05,-28.55,8.61,5.28,6.73,rx=8)
    head.box('sable',0,21.69,-31.15,8.47,3.25,1.66)
    for s,name in SIDES:
        head.box('snout',s*2.16,21.18,-31.82,4.17,3.01,1.96,rz=s*5)
        head.box('nose',s*2.98,21.35,-32.9,.49,.42,.31)
        head.box('nose',s*1.99,20.81,-32.9,.51,.38,.31)
    head.box('nose',0,23.04,-32.19,5.85,3.17,2.53,rx=8)
    head.box('ash',0,22.25,-32.87,3.75,2.24,1.93,rx=8)
    head.box('sable',0,20.71,-32.7,.54,2.04,.46)
    for s,name in SIDES:
        head.box('nose',s*1.71,23.10,-33.57,1.32,1.26,.45,rz=s*11)
        head.box('ash',s*1.58,23.07,-33.83,.85,.43,.15,rz=s*11)
        head.box('ivory',s*3.21,19.14,-30.38,1.47,3.21,1.56,rx=-12,rz=-s*5)
        head.box('ivory',s*3.12,17.55,-30.04,.92,1.51,1.09,rx=-16,rz=-s*6)
        for k in range(2):
            head.box('ivory',s*(.66+k*1.13),19.61,-31.4,.94,1.38-k*.29,1.13)
        chin.box('ivory',s*2.87,18.96,-28.77,1.02,2.47,1.08,rx=-7,rz=s*9)
    chin.box('cocoa',0,18,-25.27,8.54,3.45,9.44,rx=-4)
    chin.box('mouth',0,19.61,-25.71,7.7,1.36,9.57)
    chin.box('scar',0,20.34,-26.74,4.58,.76,6.39,rx=6)
    chin.box('snout',0,17.23,-29.22,6.9,2.8,3.44,rx=-7)
    chin.translate(0,-1.16,0)

    # Separate elbows, wrists, hocks and toes. The hooked tips lie
    # above the floor in the rest pose and follow the paw in a rake.
    for s,name in SIDES:
        thigh=hip.joint('thigh_'+name,s*9.5,17.8,12)
        ankle=thigh.joint('heel_'+name,s*11.7,9,16)
        thigh.box('sable',s*9.9,13.5,12.7,11.32,14.62,13.8,rx=-12,east='old_cut',west='old_cut')
        thigh.box('cocoa',s*11,17.62,14.11,9.14,11.62,11.23,rx=13,north='mane')
        clump(thigh,'cocoa',s*13.69,15,14,5.16,9.63,6.97,s*18,-12)
        ankle.box('ash',s*11.75,7.1,15.83,8.93,10.66,9.35,rx=14)
        ankle.box('sable',s*11.69,2.18,12.7,10.23,4.3,13.11)
        for k in range(-2,3):
            x=s*(11.91+k*2.05)
            ankle.box('ash',x,2.32,6.32+k*k*.34,1.97,4.45,5.13,rx=5)
            ankle.box('ivory',x,1.64,3.45+k*k*.34,1.08,1.72,2.11,rx=-18)

        arm=fore.joint('arm_'+name,14.17*s,24.74,-10.2)
        elbow=arm.joint('elbow_'+name,16.45*s,15.36,-10.64)
        paw=elbow.joint('paw_'+name,16.42*s,6.97,-18.15)
        arm.box('sable',s*15.21,20,-10.22,13.36,17.39,13.83,rz=s*11)
        arm.box('cocoa',s*14.92,24.66,-9.01,14.79,14.87,15.54,rx=8,rz=s*12,north='mane')
        arm.box('russet',s*14.76,29.48,-7.71,13.52,9.81,14.41,rx=13,rz=s*11,north='mane')
        for k in range(4):
            x=s*(11.89+3.17*k)
            clump(arm,'russet' if k!=1 else 'honey',x,23.74-1.1*k,-17+k*.61,
                  4.56,9.01,5.78,s*(10+3*k),-6)
        for k in range(3):
            clump(arm,'cocoa',s*(20.43-k*.31),21.34+k*.8,-10+k*4.2,6.39,10.21,7.42,s*22,-7)
        elbow.box('ash',s*16.93,11.95,-14.74,12.49,14.84,15.3,rx=29)
        elbow.box('cocoa',s*16.93,15.06,-16.21,13.82,13.16,14.65,rx=23,north='mane')
        for k in range(4):
            clump(elbow,('russet','honey','russet','cocoa')[k],s*(11.41+3.65*k),
                  15.79-k*.47,-22.48+k*.24,4.32,7.57,5.36,s*(k*7-6),21)
        paw.box('ash',s*16.95,4.48,-20.73,14.96,8.42,15.1,rx=4)
        paw.box('sable',s*17.1,6.13,-22.06,14.64,7.37,13.67,rx=12,north='mane')
        for k in range(-2,3):
            x=s*(17.25+3.33*k)
            z=-27.97+.58*k*k
            paw.box('ash',x,3.31,z,3.26,6.31,7.38,ry=-s*k*6,rx=5)
            paw.box('cocoa',x,5.13,z-.34,3.07,4.33,5.83,ry=-s*k*6,rx=17)
            paw.box('ivory',x,4.28,z-3.47,2.28,2.84,3.58,ry=-s*k*6,rx=-15)
            paw.box('ivory',x+s*k*.22,3.18,z-5.39,1.88,2.11,3.15,rx=-41,ry=-s*k*5)
            paw.box('ivory',x+s*k*.39,1.49,z-6.71,1.14,1.4,2.23,rx=-66,ry=-s*k*5)

    # An island of moss capped with split trunks. One side has
    # the largest broken log on purpose, like the illustrated profile.
    bed.box('lichen',0,33.27,-5.08,26.11,5.44,19.44,rx=14)
    bed.box('moss',0,34.6,-4.87,25.4,3.86,18.97,rx=12)
    for s,name in SIDES:
        for i in range(6):
            j=bed if i<4 else hip
            x=s*(7.77+2.07*i)
            y=35.57-.42*i
            z=-13+2.04*i
            if i>=4:
                x=s*(10.9-i*.61)
                z=7.45+(i-4)*6.36
                y=30.66-2.52*(i-4)
            j.box('lichen',x,y,z,9.72,4.6,10.37,8,15*i,-s*17)
            j.box('moss',x,y+1.75,z,10.03,2.78,9.77,11,-4,-s*19)
            for k in range(2):
                j.box('moss' if (k+i)%2 else 'lichen',x+s*(4.21+.78*k),y-1.03-k*1.23,z+k*4.22-2.55,
                      1.85,4.13+(i*3+k)%4,2.63,rx=-7,rz=-s*7)
        for k in range(3):
            j=bed if k<2 else hip
            x=s*(15.54+k*2.63) if k<2 else s*11
            y=37.03-k*2.43 if k<2 else 30.52
            z=-11+6*k if k<2 else 12.08
            j.beam('snout',(x,y-1,z),(x+s*2.8,y+2.2,z+.27),.87)
            j.box('ivory',x+3.12*s,y+2.19,z,5.86,1.07,4.66,rz=-s*7)
            j.box('shelf',x+3.1*s,y+2.93,z,5.65,1.29,4.7,rz=-s*7)
            j.box('shelf',x+3.05*s,y+3.77,z,4.27,.77,3.48,rz=-s*7)
            j.box('scar',x+2.77*s,y+4.22,z,2.14,.37,2.1,rz=-s*7)
    for i,(x,y,z,w,h,roll) in enumerate([(-13.14,33,-7,5.11,13.71,27),(-4.63,33,-4,6.82,19.33,14),
                                        (5.57,33,-3,5.82,14.63,-13),(14.78,31.1,1,5.24,12.1,-28),
                                        (-.2,29,9.3,6.44,9.05,12)]):
        branch=bed.joint('snag_'+str(i),x,y,z)
        branch.box('bark',x,y+h/2,z,w,h,w*.91,rx=21,rz=roll,up='rings')
        for k in range(3):
            f=h*((k*11+i*7)%5+2)/16
            branch.box('split' if k%2 else 'bark',x+(k-1)*w*.31,y+h*.8+f*.5,z+h*.17-.31*k,
                       w*.34,h*.41+f,w*.66,rx=21,rz=roll,up='rings')
        branch.box('moss',x,y+h*.29,z-w*.38,w+1.05,2.22,w*.55,rx=16,rz=roll+6)
    for i,(x,y,z) in enumerate([(-12,39,-5),(4,37,-9),(10,35.6,-13),(14.15,34.5,1),(-7,36,1.5),(-16,34.41,-10)]):
        for j in range(5):
            a=2*pi*j/5+.35*i
            bed.beam('turn',(x,y,z),(x+3.26*cos(a),y+.72+cos(j),z+3.4*sin(a)),1.36,.87)
        bed.box('honey',x,y+1.23,z,2.14,1.39,2.2,ry=i*17)

    # Keep the eyes beyond the cheek planes even as the head dips.
    for j in (head,chin,r.joints['ear_left'],r.joints['ear_right']):
        for box in j.boxes:
            box['origin'][0]*=1.17
            box['size'][0]*=1.17
            if 'pivot' in box:
                box['pivot'][0]*=1.17
        pivot=j.data['pivot']
        pivot[0]*=1.17
        j.point=tuple(pivot)
    head.translate(0,1.95,-2.3)
    for s,n in SIDES:
        r.joints['ear_'+n].translate(s*1.04,1.24,0)
    rake(r,1)
    rake(r,-1)
    bear_stride(r)
    bear_clips(r)
    return r



def bear_stride(r):
    for label,duration in [('idle',3.44),('walk',1.21)]:
        stride=label=='walk'
        c=r.clip(label,duration,True)
        c.sway('hips',(0,2.6 if stride else .49,2.71 if stride else .53),.04)
        c.sway('hump',(1.44,1.8,1.15),.4,cycles=2 if stride else 1)
        c.sway('hump',(0,.91 if stride else .32,.43),.26,cycles=2 if stride else 1,move=True)
        c.sway('bib',(2.7,0,1.29),.14,cycles=2)
        c.sway('head',(3,4.25,2.21),.55,(1.83,0,2.23))
        c.sway('jaw',(6.8,0,0),.72,(-31,0,0),cycles=2)
        c.sway('bed',(1.53,1.66,2.51),.13)
        for i in range(5):
            c.sway('snag_'+str(i),(1.06,0,(2+i*.3) if stride else 1.35),i*.145,cycles=2)
        for s,n in SIDES:
            offset=0 if s<0 else .5
            c.sway('ear_'+n,(6,4*s,5*s),offset*.46,cycles=3)
            if not stride:
                c.sway('arm_'+n,(-1.13,1.29*s,-1.7*s),.33)
                c.sway('elbow_'+n,(-.51,.58*s,2.19*s),.04)
                continue
            for bone,phase,angle in [('thigh',.24,29),('arm',.51,26)]:
                keys={}
                lift={}
                for i in range(17):
                    a=(i/16+offset+phase)*pi*2
                    keys[i/16]=(angle*sin(a),-s*3.4*cos(a),s*1.94*sin(a))
                    lift[i/16]=(0,3.7*max(0,cos(a))**2+2.37*sin(a),-.52*cos(a))
                c.rot(bone+'_'+n,keys)
                c.move(bone+'_'+n,lift)
            c.sway('heel_'+n,(20,0,0),offset+.69)
            c.sway('elbow_'+n,(16,0,1.2),offset+.08,(4,0,0))
            c.sway('paw_'+n,(12,1,0),offset+.27,(2,0,0))


def bear_clips(r):
    # lift of the spine at the hips, torso twist, head pitch,
    # gaping jaw and front paw swing. The opposed paw is the brace.
    # Positive pitch lifts the snout in this frame.
    chart=[
      ('cast', (17,18,9,-24,29), (8,-6,-4,-9,6), 0),
      ('open', (4,-2,9,-6,2), (13,0,24,-32,5), 0),
      ('die', (7,13,-9,-8,0), (-3,19,-23,-33,-7), 0),
      ('m1',  (33,6,-15,-7,4), (59,0,-43,-27,-12), 0), # warning
      ('m3',  (6,-8,21,-36,5), (-3,2,-8,-3,8), 0), # jaws
      ('m4',  (68,0,-51,-29,24), (-5,0,-6,-5,12), 0), # body drop
      ('m5',  (38,-9,-16,-27,4), (21,-26,13,-21,-26), 0),
      ('m6',  (-6,0,14,-4,10), (9,0,2,-24,38), 0), # jump
      ('m7',  (4,-8,4,-15,19), (-5,-9,-3,-9,36), 0),
      ('m8',  (-3,8,-6,-8,8), (-1,0,3,-27,13), 0),
      ('m9',  (9,0,17,-12,8), (-2,13,-7,-19,6), 0),
      ('m10', (-7,4,-8,-8,23), (21,0,-13,-23,46), 0),
      ('m11', (-9,11,-8,-7,19), (-6,-9,5,-9,21), 1),
      ('m12', (55,3,-46,-30,35), (-4,0,-8,-3,37), 0),
      ('m13', (7,-7,1,-37,16), (-4,3,-16,-2,21), 1),
      ('m14', (24,0,-3,-6,18), (63,0,-29,-41,11), 0),
      ('m16', (17,-29,-14,-16,48), (5,26,-17,-11,35), 1), # fell
      ('m17', (1,5,29,-8,21), (-3,0,-13,-21,36), 0), # heave
      ('m18', (28,11,-24,-14,25), (13,-13,23,-37,0), 0), # sneeze
      ('m19', (18,26,-5,-11,45), (-6,-17,7,-23,23), -1), # tear
      ('m20', (-2,-7,5,-5,14), (8,11,22,-15,12), 0), # shake
      ('m21', (8,31,-11,-19,32), (5,-13,2,-31,39), -1), # broadside
      ('m22', (46,-13,-28,-37,7), (6,14,-12,-4,13), 1)] # ram
    for name,wind,hit,lead in chart:
        c=r.clip(name,1.64 if name in ('m4','m12','m14','m1','m10') else 1.41)
        up,spin,nose,gape,swing=wind
        down,yaw,fall,shut,thrust=hit
        topple=name in ('m5','die')
        rock=9 if name=='m20' else 1.5
        c.attack('hips',(up,spin*.22,spin*-.19),(down,yaw*.36,83 if topple else yaw*-.23),
                 (down*.4,yaw*.17,73 if topple else -lead*3))
        c.attack('hump',(2,spin*.78,3*-lead),(1,yaw*.64,5*lead),(-1,-yaw*.18,2*lead))
        c.attack('bib',(up*-.21,5*lead,1),(6,-5*lead,-3),(0,-2,2))
        c.attack('head',(nose,-spin*.58,-spin*.27),(fall,-yaw*.32,lead*11+rock),
                 (fall*.55,-yaw*.37,-lead*4-rock))
        c.attack('jaw',(gape,0,0),(shut,0,0),(-12,0,0),rest=(-17,0,0))
        c.attack('bed',(-up*.12,-spin*.35,.13*spin),(3,-yaw*.29,11 if name=='m20' else 2),(-1,3,-8))
        reach=7 if name in ('m3','m13','m22') else 1.5
        c.attack('head',(0,1,reach*.48),(0,0,-reach),(0,0,-reach*.53),move=True)
        fall_y=-4 if name in ('m5','m7','die') else -1.6 if name in ('m4','m12','m19') else .2
        c.attack('root',(0,min(1,up*.51),1.9),
                 (-2 if topple else 0,fall_y,-1.68),(0,fall_y*.3,-1.2),move=True)
        for i in range(5):
            c.attack('snag_'+str(i),(-4-i,-spin/2,i-3),(9+i,-yaw*.51,7-i),(-5-i,3,-5))
        for s,n in SIDES:
            live=not lead or lead==s
            fan=61 if name=='m12' else 29 if name in ('m14','m1','m4','m6') else 14
            pull=-29 if name in ('m12','m13') else -42 if live and lead else 4
            c.attack('arm_'+n,(swing if live else -4,s*fan*.17,s*fan if live else -s*4),
                (thrust if live else 3,s*pull*.34,s*pull),(6 if live else 0,s*5,-s*2))
            c.attack('elbow_'+n,(-12 if live else 4,s*9,2*s),(12 if live else 1,-s*7,6*s),(3,-2*s,-3*s))
            c.attack('paw_'+n,(29 if live else 2,-s*10,4*s),(-31 if live else -1,0,-4*s),(-4,0,0))
            c.attack('ear_'+n,(-18,s*5,19*s),(21,-s*4,-16*s),(2,-s*6,-3*s))
            kick=-54 if name=='m11' else -32 if name=='m6' else 0
            c.attack('thigh_'+n,(-up*.89,0,-4*s),(-down+kick,yaw*-.5,s*(28 if topple else 4)),
                     (-down*.37,yaw*-.4,2*s))
            c.attack('heel_'+n,(up*-.09,-2*s,3*s),(kick*.31,4*s,6*s if topple else -2*s))

def rake(r,lead):
    # A continuous 180 degree pass at constant reach. The server
    # samples this same shoulder, wrist and five nail tips on each
    # of the six contact ticks. Two aligned pivots split the turn
    # between the load on the hind legs and the shoulder girdle.
    c=r.clip('m15' if lead==1 else 'm2',2)
    stamps=[.3125+i*.0625 for i in range(7)]

    def axis(f):
        keys={0:ZERO,.18:(0,-62*lead*f,0),.75:(0,116*lead*f,0),.889:(0,41*lead*f,0),1:ZERO}
        for i,k in enumerate(stamps):
            keys[k]=(0,(20.883525-90+30*i)*lead*f,0)
        return keys

    def hold(value,exit=ZERO,rest=ZERO):
        return {0:rest,.23:value,stamps[0]:value,stamps[-1]:value,.825:exit,1:rest}

    c.rot('root',axis(.33))
    c.rot('shoulder_ring',axis(.67))
    c.rot('hips',{0:ZERO,.198:(3,-7*lead,-5*lead),stamps[0]:ZERO,stamps[-1]:ZERO,
                  .78:(-4,0,-7*lead),1:ZERO})
    c.rot('hump',hold(ZERO,(-3,14*lead,1)))
    c.move('hump',hold(ZERO))
    c.rot('head',{0:ZERO,.239:(5,35*lead,3),.5:(-6,-11*lead,-6*lead),
                  .74:(2,-58*lead,5*lead),1:ZERO})
    c.rot('jaw',{0:(-15,0,0),.29:(-35,0,0),.59:(-13,0,0),1:(-15,0,0)})
    c.rot('bed',{0:ZERO,.247:(0,6*lead,-3*lead),.541:(0,-8*lead,12*lead),.79:(0,11*lead,-7*lead),1:ZERO})
    for s,n in SIDES:
        active=lead==s
        c.rot('arm_'+n,hold((25,0,0) if active else (6,0,-9*s),(13 if active else 0,0,-12*s)))
        c.move('arm_'+n,hold((0,-.7,-3) if active else ZERO))
        c.rot('elbow_'+n,hold(ZERO if active else (-13,0,4*s)))
        c.rot('paw_'+n,hold(ZERO if active else (17,0,2*s),(-14,0,7*s)))
        c.rot('thigh_'+n,hold((6,8*s,0),(10,0,5*s)))
        c.rot('heel_'+n,hold((-6,-7*s,0)))
