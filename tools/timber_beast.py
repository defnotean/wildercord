"""Timbermaul. Overlapping tufts, five hooked scimitars per hand and a
broken taiga growing over the shoulder blades. Pixel tiles are authored
here for the small atlas. No outside image data is used."""
from math import cos,sin,pi
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig,ZERO,SIDES


def timbermaul_bear():
    r=Rig('overhaul/timbermaul_bear',{
        'ash':'200d12 30161a 482327 6a342c 8e4535',
        'sable':'2a1315 421a1f 632821 883e2a 974929',
        'cocoa':'371817 5c2c22 833d25 a75327 d5742f',
        'russet':'58241a 723321 a34c26 c76b29 f4974c',
        'honey':'843820 b25b28 d7772e f8a94d ffc16a',
        'snout':'5e3722 9f5c36 c78451 dfac74 f8d795',
        'nose':'0a0811 16131a 2f2325 45333a 685050',
        'mouth':'11070d 210a10 42131c 6e232c a44346',
        'ivory':'a1633a c28449 e9b674 f8d393 fff0c2',
        'eye':'dc2f07 ef5706 ff7d10 ffb61d ffd54c',
        'scar':'7f2527 af3732 dc5d4c f77f6b ffa783',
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
    def tuft(x,y):
        left=x<4+y//3
        shade=1+(y<11)+int(x//3%3==0 and y<7)
        return ('russet' if left else 'cocoa'),shade
    r.texture('fringe',11,13,tuft)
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
    keel(hip,('sable','cocoa','sable'),(23.21,0,17.47,8.03,10.31,.27),
         (18.71,0,17.73,21.61,19.37,.28),(10.61,0,18.61,25.24,22.14,.31),
         (3.17,0,17.81,22.57,19.74,.26))
    keel(fore,('sable','cocoa','russet'),(10.31,0,18.73,21.46,20.26,.23),
         (1.23,0,20.83,28.37,25.78,.27),(-8.01,0,21.31,30.11,29.61,.32),
         (-18.71,0,19.81,22.01,22.47,.24),north='mane')
    bands(bib,('ash','sable','cocoa'),R(6.47,4.21,5.71,1.47,0,-17.66),
          R(13.72,15.34,9.31,3.16,0,-17.6),R(19.27,24.13,13.47,3.27,0,-16.11),
          R(27.87,17.43,11.67,3.14,0,-14.64))

    def clump(joint,mat,x,y,z,width,height,depth,slip=0,tilt=0):
        # Three facets meet at one narrow curl. Offset secondary tips
        # follow the local fall of the coat instead of the grid.
        h=height*.54
        dx=h*sin(slip*pi/180)
        dz=h*sin(tilt*pi/180)
        tip=.13*width
        bands(joint,mat,R(y-h,tip,depth*.12,.031,x-dx,z-dz),
              R(y+.31,width,depth,.29*min(width,depth),x,z),
              R(y+h*.91,width*.61,depth*.77,.19*min(width,depth),x+dx*.63,z+dz*.91),
              **({'north':'fringe'} if mat=='cocoa' else {}))

    for s,name in SIDES:
        bevel(fore,'sable',s*12.26,20.65,.03,4.98,17.39,20.08,.28,rx=8,east='old_cut',west='old_cut')
        for i in range(4):
            clump(bib,'cocoa' if i%2 else 'sable',s*(1.49+2.91*i),12.56+i*1.46,-21+.92*i,
                  5.43,11.81,5.39,-s*(4+4*i),-7)
            clump(hip,'cocoa' if i%2==0 else 'sable',s*(10+i*.37),21.9-i*.98,6+3.47*i,6.07,10.1,5.26,9*s,-21)
    # A narrow black nose projects beyond the pale cheeks. The entire
    # lower arcade hinges independently when Timbermaul roars.
    keel(head,('cocoa','cocoa','russet'),(-13,0,26.16,15.44,15.91,.21),
         (-20,0,26.06,20.31,17.03,.27),(-25.11,0,25.79,17.27,14.92,.27),
         (-29.41,0,24.68,10.31,9.01,.31))
    for s,name in SIDES:
        ear=head.joint('ear_'+name,6.8*s,30.8,-21)
        for ink,d,z,t in [('honey',5.23,-22.37,3.04),('cocoa',4.58,-23.67,1.84),
                          ('ash',3.68,-24.43,1.18),('nose',2.56,-24.81,.78)]:
            bevel(ear,ink,6.31*s,31.76,z,d*.87,t,d*.81,.304,rx=-82,rz=-s*12)
        # Ember irises are tucked beneath the heavy arch.
        bevel(head,'ash',3.69*s,25.63,-27.64,5.34,3.69,2.91,ry=-s*13,rz=s*17)
        bevel(head,'nose',3.87*s,25.57,-29.11,4.29,2.81,1.67,ry=-s*11,rz=s*15)
        bevel(head,'eye',3.73*s,25.37,-30.02,1.64,.71,1.57,.3,rx=-90,rz=s*13)
        bevel(head,'nose',3.64*s,25.58,-30.34,.79,.36,.87,.28,rx=-90)
        head.box('ivory',4.13*s,25.87,-30.51,.37,.38,.24)
        taper(head,'russet',(.94*s,25.78,-30.13,1.54,2.37),(4.23*s,27.45,-29.01,3.18,3.41),
              (7.14*s,28.11,-27.13,.47,1.07))
        taper(head,'honey',(1.01*s,26.93,-30.73,.81),(3.21*s,28.71,-29.97,1.82),
              (6.71*s,29.68,-27.36,.16))
        for k in range(4):
            ink=('honey','russet','cocoa','sable')[k]
            clump(head,ink,s*(7.76+.28*k),26.48-k*2.19,-25.54+.71*k,
                  5.27,7.93,5.21,-s*(47-7*k),16)
            clump(head,'cocoa' if k else 'russet',s*(6.72+.92*k),29.77-2.63*k,
                  -19.6,6.21,8.41,6.21,-s*33,1)
            clump(head,'cocoa' if k else 'russet',s*(5.53+.24*k),24.11-1.93*k,
                  -28.24+.37*k,3.11,5.27,3.24,-s*(54-k*9),7)
        for k in range(3):
            x=s*(1.14+k*1.84)
            taper(head,'russet' if k%2 else 'honey',(x,27.16,-27.36,3.08,3.71),
                  (x+s*.97,30.83,-26.18,3.71,3.56),(x+s*2.21,34.73-k,-23.83,.19))
    for i in range(4):
        z=-27.29+i*2.19
        x=(i%2-.5)*1.41
        taper(head,'russet' if i%2 else 'honey',(x,27.73,z,3.13,3.26),
              (x,32.33+i*.67,z+.31,4.32,3.79),(x+.31,34.34+i*1.34,z+1.52,.23))
    # A single healed cut skips the eyelid before continuing down the cheek.
    taper(head,'scar',(-2.41,31.16,-28.44,.21),(-3.26,29.31,-30.58,.61),
          (-4.61,26.69,-30.77,.43))
    taper(head,'scar',(-4.73,24.94,-30.09,.61),(-5.46,23.21,-29.91,.67),
          (-6.91,20.87,-28.81,.21))
    keel(head,'mouth',(-22.16,0,20.16,7.19,9.11,.24),(-28.61,0,18.24,6.83,7.33,.27))
    keel(head,'snout',(-25.46,0,22.38,8.18,5.41,.24),
         (-29.76,0,22.11,7.71,5.64,.24),(-32.41,0,21.82,5.11,4.31,.21))
    for s,name in SIDES:
        keel(head,'snout',(-28.21,s*2.11,21.53,4.38,3.61,.31),
             (-32.89,s*1.87,21.21,3.71,2.96,.26))
        for x,y in [(2.84,21.33),(1.91,20.86)]:
            bevel(head,'nose',x*s,y,-32.89,.37,.34,.21)
    bands(head,'nose',R(21.39,2.71,1.73,.41,0,-32.57),
          R(23.11,4.66,2.01,.61,0,-32.96),R(24.17,4.31,2,.42,0,-32.34))
    head.box('sable',0,20.79,-32.97,.49,1.84,.41)
    for s,name in SIDES:
        bevel(head,'ash',s*1.29,22.87,-33.88,1.16,.77,.39,rz=s*13)
        taper(head,'ivory',(s*2.87,20.69,-30.81,1.29),
              (s*2.87,18.46,-30.48,1.12),(s*2.64,16.76,-29.61,.17))
        for k in range(2):
            bevel(head,'ivory',s*(.61+k*.91),19.61,-31.4,.84,1.27-k*.27,.96)
        taper(chin,'ivory',(s*2.63,18.74,-28.77,1.17),(s*2.41,21.61,-28.77,.22))
    keel(chin,('cocoa','snout'),(-20.18,0,17.93,8.71,4.21,.29),(-26.77,0,17.59,7.73,3.14,.24),
         (-30.36,0,17.86,6.64,2.71,.26))
    bevel(chin,'mouth',0,19.61,-25.71,6.71,1.36,9.57,rx=-4)
    bevel(chin,'mouth',0,21.13,-24.11,5.01,4.76,4.66,rx=17)
    bevel(chin,'scar',0,20.34,-26.74,3.84,.76,5.72,rx=6)
    chin.translate(0,-1.16,0)

    # Separate elbows, wrists, hocks and toes. The hooked tips lie
    # above the floor in the rest pose and follow the paw in a rake.
    for s,name in SIDES:
        thigh=hip.joint('thigh_'+name,s*9.5,17.8,12)
        ankle=thigh.joint('heel_'+name,s*11.7,9,16)
        bands(thigh,('sable','cocoa'),R(6,8.31,10.37,2.13,s*11.51,16.34),
              R(15.7,12.67,14.72,3.77,s*10.46,13.37),
              R(23.17,9.41,10.37,2.31,s*10.69,12.36),east='old_cut',west='old_cut')
        for j in range(3):
            clump(thigh,'cocoa' if j%2 else 'sable',s*13.69,15,10+j*4,5.16,9.63,6.97,-s*18,-12)
        bevel(ankle,'ash',s*11.75,7.1,15.83,8.93,10.66,9.35,.29,rx=14)
        bevel(ankle,'sable',s*11.69,2.18,12.7,10.23,4.3,13.11,.23)
        for k in range(-2,3):
            x=s*(11.91+k*2.05)
            z=6.32+k*k*.34
            bevel(ankle,'ash',x,2.32,z,2.06,4.45,5.13,.21,rx=5)
            taper(ankle,'ivory',(x,2.41,z-1.96,1.22),(x,.51,z-4.71,.11))

        arm=fore.joint('arm_'+name,14.17*s,24.74,-10.2)
        elbow=arm.joint('elbow_'+name,16.45*s,15.36,-10.64)
        paw=elbow.joint('paw_'+name,16.42*s,6.97,-18.15)
        bands(arm,('sable','cocoa','russet'),R(12.41,11.83,11.34,3.17,s*16.61,-10.51),
              R(20.47,15.31,16.28,4.36,s*15.12,-10.67),R(29.01,14.63,16.03,4.21,s*14.31,-7.73),
              R(35.43,9.67,9.71,2.67,s*11.41,-6.53),north='mane')
        for i in range(2):
            for k in range(4):
                x=s*(11.17+3.17*k+.36*i)
                clump(arm,('russet','honey','russet','cocoa')[k],x,28.76-1.17*k-i*4.36,
                      -14.94-i*2.11+k*.61,5.13,10.01,5.33,-s*(21+4*k),16)
        for k in range(4):
            clump(arm,'cocoa' if k%2 else 'sable',s*(20.43-k*.31),21.34+k*.8,
                  -13+k*4.2,6.39,10.21,7.42,-s*22,-7)
        bands(elbow,('ash','sable','cocoa'),R(5.31,12.91,12.67,3.67,s*16.82,-18.61),
              R(10.91,15.28,14.71,4.03,s*16.93,-16.37),
              R(16.67,14.11,14.26,3.95,s*16.44,-14.13),
              R(21.33,10.48,11.79,3.47,s*15.71,-12.11))
        for i in range(2):
            for k in range(5):
                clump(elbow,('cocoa','russet','honey','russet','cocoa')[k],
                      s*(10.52+3.14*k+i*.47),19.62-k*.28-i*3.91,-20.03+k*.24-i*1.81,
                      4.23,7.91,4.76,s*(23-k*12),17)
        bevel(paw,'ash',s*16.95,4.48,-20.73,14.96,8.42,15.1,.27,rx=4)
        bevel(paw,'sable',s*17.1,6.13,-22.06,14.64,7.37,13.67,.29,rx=12)
        for k in range(-2,3):
            x=s*(17.25+3.33*k)
            z=-27.97+.58*k*k
            # The two centres are also sampled in TimberRake.point.
            # Keep both boxes and all ancestor pivots at the exact
            # simulation positions even as their corners curve inward.
            bevel(paw,'ash',x,3.31,z,3.26,6.31,7.38,.29,ry=-s*k*6,rx=5)
            bevel(paw,'sable',x,5.13,z-.34,3.07,4.33,5.83,.24,ry=-s*k*6,rx=17)
            bevel(paw,'cocoa',x,5.41,z-2.64,2.63,2.48,2.33,.29,rx=26)
            taper(paw,'ivory',(x,4.83,z-2.36,2.38),(x,4.33,z-4.31,2.07),
                  (x+s*k*.31,2.38,z-6.19,1.61))
            u,v=x+s*k*.39,z-6.71
            cut(paw,'ivory',R(.31,.26,.31,.061,u,v),R(2.67,2.02,1.81,.51,u,v),rx=24,ry=-s*k*5)

    # An island of moss capped with split trunks. One side has
    # the largest broken log on purpose, like the illustrated profile.
    bands(bed,('lichen','moss'),R(29.14,27.37,20.11,5.81,0,-6.31),
          R(34.73,30.91,21.72,6.7,0,-5.46),R(38.73,19.34,17.71,5.49,0,-6.71))
    def fungus(parent,x,y,z,d,s):
        def section(h,w):
            return R(y+h*d,w*d,w*d*.95,.27*w*d,x,z)
        taper(parent,'snout',(x-s*1.81,y-1.16,z+.13,1.53*d),(x,y+2.51*d,z,1.09*d))
        bands(parent,('ivory','shelf','shelf'),section(2.24,6.11),section(3,6.46),
              section(3.97,4.21),section(4.49,1.97))
    for s,name in SIDES:
        for i in range(6):
            j=bed if i<4 else hip
            x=s*(7.77+2.07*i)
            y=35.57-.81*i
            z=-13+2.04*i
            if i>=4:
                x=s*(10.9-i*.61)
                z=7.45+(i-4)*6.36
                y=30.66-2.52*(i-4)
            bevel(j,'lichen',x,y,z,9.72,4.6,10.37,.23,rx=8,ry=15*i,rz=-s*17)
            bevel(j,'moss',x,y+1.75,z,10.03,2.78,9.77,.27,rx=11,ry=-4,rz=-s*19)
            for k in range(3):
                xx=x+s*(3.77+.58*k)
                length=3.84+(i*3+k)%4
                u=z+k*2.83-4.31
                taper(j,'moss' if (k+i)%2 else 'lichen',(xx,y+.67,u,2.21,2.67),
                      (xx+s*.74,y-1.67,u-.34,1.79,2.21),
                      (xx+s*1.31,y-length,u-.61,.31,.51))
        for k in range(3):
            j=bed if k<2 else hip
            x=s*(15.13+k*2.97) if k<2 else s*11
            y=36.67-k*2.27 if k<2 else 30.52
            z=-11+6*k if k<2 else 12.08
            fungus(j,x,y,z,1.06-.17*k,s)
        if s<0:
            fungus(bed,-20.01,29.13,-9.77,.86,s)
            fungus(bed,-22.13,26.71,-7.21,.69,s)
        for j in range(5):
            x=s*(4.31+j*2.26)
            y=34.31-j*.91
            clump(fore,('honey','russet','cocoa')[j%3],x,y,-16.11,
                  4.73,9.81-j*.43,4.61,-s*(27+3*j),17)
    for i,(x,y,z,w,h,roll) in enumerate([(-13.14,33,-6,4.31,10.71,13),(5.23,33,-4,5.62,15.33,12),
                                        (-4.67,33,1,4.14,13.21,19),(13.23,30.31,1,3.74,8.11,-17),
                                        (-.2,28.61,9.3,4.62,10.13,12)]):
        branch=bed.joint('snag_'+str(i),x,y,z)
        # Ridges rise past the uneven break, one blond cut on each trunk.
        def point(t,dx=0,dz=0):
            return x-t*h*sin(roll*pi/180)+dx,y+t*h,z+t*h*.26+dz
        strip(branch,'bark',point(0),point(.94),w,w*.93,end=(w*.83,w*.87),up='rings')
        for k in range(4):
            f=.87+((k*11+i*7)%5)*.067
            p=(k-1.5)*w*.24
            d=-w*.39
            taper(branch,'split' if k==1 or k==2 and i%2 else 'bark',
                  (*point(.41,p,d),w*.28,w*.36),(*point(.91,p,d),w*.25,w*.31),
                  (*point(f,p,d),w*.23,w*.26),up='rings')
        bevel(branch,'moss',*point(.36,0,-w*.39),w+1.05,2.22,w*.55,rx=16,rz=-roll+6)
    for i,(x,y,z) in enumerate([(-12,37.37,-8),(4,38.21,-9),(10,37.6,-13),
                                 (16.15,34.5,1),(-7,38.47,1.5),(-16,34.41,-10)]):
        for j in range(5):
            a=2*pi*j/5+.35*i
            taper(bed,'turn',(x,y,z,.87,.76),(x+2.02*cos(a),y+1.33+cos(j),
                  z+2.03*sin(a),1.86,1.11),(x+3.63*cos(a),y+.77+cos(j),z+3.68*sin(a),.21,.24))
        bevel(bed,'honey',x,y+1.23,z,2.14,1.39,2.2,ry=i*17)

    head.translate(0,1.95,-2.3)
    for s,n in SIDES:
        r.joints['ear_'+n].translate(s*.89,.97,0)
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
