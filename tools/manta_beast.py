"""Thalassor, the Lantern Deep. A ray with gill-bells, a fishing lure and
eight undulating ribbon arms. Skirt membranes and feelers have separate pivots.
"""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, sin, cos, radians, offset


def thalassor():
    r=Rig('overhaul/thalassor',{
        'abyss':'090824 0b1132 172041 2f3352 494475',
        'mantle':'07142f 102342 16416c 176583 3693b3',
        'ocean':'102348 1a4263 227290 35a7b2 76cfcd',
        'reef':'135168 24788b 42a1a4 7ebaa5 cde5ac',
        'foam':'28425e 405079 71a8a6 abcdc1 d8e9c3',
        'fang':'654051 986d6a e7bf96 ffe5bb fff9ec',
        'brine':'271543 391b58 532c73 7446a6 9651c7',
        'throat':'100d25 1f122e 3b1c4d 572868 763b88',
        'tongue':'351854 712b84 9753bd c172e2 f3c4fc',
        'current':'122855 2a4983 416bc3 71aeeb 94eaf6',
        'iris':'12638e 19dfd8 a2fff7',
        'pupil':'46eee5 a5fffb f3fffb',
        'star':'752e9f e88bea ffdcca',
    },{'iris':'glow','pupil':'glow','star':'glow'})
    # The same tessellated spiral runs across six articulated ribs.
    # Its highlights continue over the *upper* face at each change of camber.
    def wave(a,b):
        line=[(0,7),(4,7),(6,10),(10,10),(10,14),(19,14),(19,3),
              (12,3),(12,8),(15,8),(15,6)]
        if a>20:
            a,b=(a-20)*.93,15-b
            line=[(0,8),(5,8),(8,5),(13,5),(13,11),(9,11),(9,8)]
        for (x,y),(u,v) in zip(line,line[1:]):
            if min(x,u)-.86<=a<=max(x,u)+.86 and min(y,v)-.83<=b<=max(y,v)+.83:
                if abs((a-x)*(v-y)-(b-y)*(u-x))<1.18*(abs(v-y)+abs(u-x)):
                    return 'reef',4 if b<13 else 3
        if abs(a-5)+abs(b-12)<=1.71 or abs(a-4)+abs(b-3)<=1.91:
            return 'foam',3
        if b>14:return 'mantle',1
        if b<2:return 'ocean',3
        return 'ocean',2 if (int(a)*5+int(b)*3)%9>3 else 1

    def currents(side,k,u,v,across=22):
        def pattern(x,y):
            b=(x if side>0 else across-1-x)*16/across
            return wave((u+(v-u)*(1-y/24)-12)*1.03,b)
        name=f'mark_{side}_{k}'
        r.texture(name,across,25,pattern)
        return name
    def scallop(x,y):
        return wave(x*.68,y*.48)
    r.texture('crest',48,33,scallop)
    back=r.root.joint('manta',0,28,0)
    keel(back,'mantle',(18,0,28,19,12,.31),(7,0,27,31.24,19.61,.34),
         (-10,0,27,33.14,17.76,.32),(-15,0,26,26,15.21,.31))
    keel(back,'ocean',(17,0,33,17,6,.19),(0,0,34,28.41,9.73,.23),
         (-16,0,32,21,9.18,.27),south='crest')
    keel(back,'foam',(16,0,23.6,18,7.31,.21),(4,0,21.76,27.1,10.51,.28),
         (-10,0,21.3,24.31,11.14,.31))
    head=back.joint('mask',0,29,-8)
    keel(head,'abyss',(-5,0,29,30.88,17.15,.27),(-17.36,0,29.43,28.14,15.71,.31),
         (-22.07,0,30,24.16,9.91,.32))
    keel(head,'mantle',(-4.54,0,34.43,23.57,9.52,.29),(-14.5,0,34.72,25.82,9.41,.24),
         (-21.41,0,33.64,19.54,8.17,.23))
    keel(head,'ocean',(-3,0,37.44,9.45,4.67,.27),(-14.33,0,37.09,7.61,5.91,.31),
         (-23.84,0,32.46,4.15,6.23,.29))
    strip(head,'mantle',(0,38.94,-13.27),(0,30.21,-24.37),2.3,1.53,end=(1.09,1.92))
    # A vaulted mouth with gums, recurved ivory spikes and a violet
    # tongue recessed several pixels behind the forward teeth.
    keel(head,'throat',(-13.04,0,22.95,24.25,16.43,.31),(-21.48,0,22.93,23.58,15.01,.27))
    keel(head,'throat',(-21.26,0,23.6,20.73,13.34,.28),(-22.24,0,23.6,19.66,12.87,.31))
    keel(head,'abyss',(-22.17,0,24.84,15.27,8.86,.27),(-22.57,0,24.76,14.97,8.13,.29))
    keel(head,'brine',(-22.14,0,20.83,14.23,3.94,.29),(-22.96,0,20.41,12.87,3.34,.26))
    bevel(head,'brine',0,20.05,-22.89,11.36,2.31,1.43,.24)
    jaw=head.joint('jaw',0,21,-10)
    keel(jaw,'mantle',(-10.02,0,18.3,19.93,5.26,.27),(-17.09,0,16.74,20.12,4.76,.21),
         (-22.81,0,16.34,14.29,4.42,.24))
    keel(jaw,'tongue',(-14.09,0,19.21,11.54,3.82,.31),(-20.11,0,18.94,13.33,4.11,.29),
         (-23.77,0,17.89,10.61,2.03,.27))
    bevel(jaw,'tongue',0,19.11,-23.14,10.67,2.24,1.29,.27)
    strip(jaw,'fang',(0,17.41,-25.36),(0,12.73,-24.63),2.91,2.53,end=(1.43,1.41))
    for s,n in SIDES:
        taper(head,'mantle',(0,30.24,-23.98,1.69,3.21),(6.72*s,29.58,-23.52,2.11,3.72),
              (10.91*s,26.71,-21.91,2.28,3.42),(12.34*s,22.88,-20.97,2.31,3.25))
        taper(head,'fang',(0,29.37,-24.66,.84,1.92),(6.42*s,28.86,-24.13,.9,2.29),
              (10.61*s,26.17,-22.27,1.17,2.1))
        taper(jaw,'fang',(0,16.67,-24.31,2.41,2.93),(6.54*s,17.93,-23.48,1.86,2.72),
              (9.19*s,19.96,-21.64,2.12,3.14),(10.19*s,20.78,-14.12,3.66,2.54))
        for j in range(6):
            x=s*(.96+j*1.74)
            y=29.57-.13*j*j
            z=-24.69+.063*j*j
            reach=(3.79,2.87,3.43,2.76,3.33,6.13)[j]
            strip(head,'fang',(x,y,z),(x-s*.31,y-reach,z-.28),1.47 if j<5 else 1.79,1.68,
                  end=(.18,.39))
            if j==5:continue
            low=16.31+.155*j*j
            strip(jaw,'fang',(x,low,z-.27),(x-s*.39,low+3.14+(j%2)*1.71,z-.47),
                  1.49,1.47,end=(.19,.32))
        strip(head,'mantle',(s*12.55,22.21,-16.42),(s*14.09,33.05,-15.53),
              5.22,10.04,end=(7.72,11.27))
        bevel(head,'ocean',s*12.65,33.61,-16.44,8.23,8.49,10.78,.26,rz=s*18)
        for i,(x,y,z) in enumerate([(6.52,34.42,-22.91),(10.62,29.32,-24.02)]):
            socket=head.joint('eye_'+n+str(i),x*s,y,z)
            # Gills merge into each socket. Two different-sized pairs.
            d=.81 if i else .94
            def lens(mat,cz,w,h,depth,u=0,v=0):
                bevel(socket,mat,(x+u)*s,y+v,z-cz,d*w,depth,d*h,.27,rx=-90,rz=s*(13-i*24))
            lens('abyss',-.62,5.26,5.17,5.39)
            lens('ocean',1.71,4.59,4.41,1.04)
            lens('iris',2.14,3.29,3.27,.99)
            lens('pupil',2.61,1.89,2.21,.57,-.24,.29)
            lens('pupil',2.63,.63,.61,.61,.78,1.01)
        horn=head.joint('horn_'+n,s*7,36,-14.81)
        taper(horn,'fang',*[(s*x,y,z,w,w*1.05) for x,y,z,w in (
            (2.97,34.43,-22.46,1.45),(5.41,37.79,-20.61,2.54),
            (14.17,40.68,-17.54,3.81),(17.13,43.78,-16.36,3.86),
            (16.63,47.18,-16.87,3.17),(14.23,49.15,-17.99,2.79),
            (10.72,49.25,-18.42,2.16),(9.61,47.64,-18.76,1.68),
            (9.67,45.63,-19.17,1.42),(11.73,45.51,-19.76,.78),
            (11.88,46.61,-19.99,.24))])
        for j in range(3):
            bevel(horn,'fang',s*(8.42+j*2.48),38.84+j*.81,-19.62+j*.89,
                  .58,3.61+j*.23,3.72+j*.26,.22,rz=s*17)
        # The wings hinge fore and aft. The transparent gaps are geometric.
        last=back
        for i,(x,y,z,w,h,d,a) in enumerate([
            (18.4,28.97,2,12.61,10.81,33,12),(28.1,30.12,4,11.7,9.32,31.4,3),
            (36.14,29.57,7.21,8.1,7.48,28.3,-8),(42.44,27.86,11.41,7.08,5.27,23.3,-21),
            (47.1,25.09,16.8,5.64,3.76,15.53,-33),(49.66,22.41,21.4,3.37,2.52,10.6,-49)]):
            wing=last.joint('wing_'+n+str(i),s*(x-w*.42),y,z)
            def station(index):
                # An arched leading edge lets the pale underside sweep
                # down in a crest below the first dark spiral.
                return ((12.36,29.9,-1.11,14.93,35.1),
                        (23.36,27.14,-.36,14.31,34.2),
                        (32.51,30.62,1.71,11.67,31.51),
                        (39.11,31.26,3.14,8.43,26.92),
                        (45.47,29.91,5.61,5.81,22.18),
                        (50.39,27.49,8.11,4.42,16.84),
                        (54.31,24.59,10.14,1.31,8.94))[index]
            u,v=station(i),station(i+1)
            def sheet(mat,rise,thick,offset,deep,**faces):
                def section(g,lap):
                    a,b,c,d,e=g
                    return a+lap,b+d*rise,c+offset,d*thick,e*deep,.13
                cross(wing,mat,s,section(u,-.37),section(v,.37),**faces)
            pat=currents(s,i,u[0],v[0])
            sheet('foam',-.49,.67,1.14,.91)
            sheet('reef',-.22,.46,.72,.96)
            sheet('mantle',.01,.84,-.21,.99)
            sheet('ocean',.21,.81,-.46,.99,north=pat,
                  **{('east' if s<0 else 'west'):pat})
            if i<4:
                strip(wing,'reef',(s*(x-w*.34),y-1,z+d*.24),(s*(x+w*.38),y+1,z+d*.54),
                      4.66,4.2,end=(1.49,2.63))
            last=wing
        for i in range(3):
            back.box('abyss',s*(14-i),20.1,2.4-i*3,4.3,1.76,1.12,rz=s*19)
            back.box('iris',s*(14-i),19.67,2.4-i*3,3.43,1.31,.58,rz=s*19)
    lure=head.joint('lantern_stem',0,36,-12)
    # Port-side lantern, mounted and swinging about the same stud as the
    # idle, net and drop clips. The camera looks back along positive Z.
    taper(lure,'mantle',(0,35.61,-12,2.14),(0,46.41,-13,1.31),
          (1.79,54.31,-16.28,1.38),(5.61,58.11,-20.67,1.29),
          (12.41,59.69,-24.33,1.17),(17.31,57.84,-27.48,1.13),
          (20.71,54.14,-29.32,1.18),(20.71,49,-29.5,1.11))
    bulb=lure.joint('lantern',19,46,-29.5)
    bevel(bulb,'reef',19,45,-29.5,2.93,2.21,2.93)
    bevel(bulb,'iris',19,42,-29.5,5.04,4.53,4.68,.17)
    bevel(bulb,'pupil',19,41.62,-29.81,3.72,3.51,4.39,.16)
    bulb.translate(1.71,3,0)
    tail=back
    for i,(z,y,w,d) in enumerate([(15,29,17,16),(26,31,10,13),(36,35,6,11),(44,40,3.5,10),(52,44,2.36,11)]):
        tail=tail.joint('tail_'+str(i),0,y,z-d*.4)
        strip(tail,'mantle',(0,y-d*.2,z-d*.54),(0,y+d*.2,z+d*.54),
              w*1.39,w*.76,end=(w*.73,w*.41))
        strip(tail,'ocean',(0,y+w*.28-d*.2,z-d*.54),(0,y+w*.23+d*.2,z+d*.54),
              w*.81,w*.41,end=(w*.47,w*.21))
        strip(tail,'reef',(0,y+w*.44-d*.2,z-d*.54),(0,y+w*.27+d*.2,z+d*.54),
              1.51,1.19,end=(1.04,.91))
        if i==4:
            taper(tail,'mantle',(0,y,53.1,2.91),(0,48.71,60.17,1.84),(-1.79,49.19,65.76,.17))
            strip(tail,'reef',(0,46.31,56.31),(-.41,49.13,62.86),1.07,1.04,end=(.31,.21))
        if i in (2,3):
            for s,n in SIDES:
                strip(tail,'ocean',(0,y+1,z-.9),(s*5.97,y+1.84,z+9.41),
                      4.91,1.82,end=(.3,.28))
    # Four different sweeps on each side. The paired dark streamers
    # keep their own curl, recessed behind the three lit tendrils.
    fans={
        -1:[
            [(3,18,-6),(5,14,-9),(7,10,-8),(6,6,-9),(4,4,-9),(5,2,-10)],
            [(8,19,-8),(11,14,-10),(15,10,-11),(20,7,-13),(20,3,-12),(17,2,-11)],
            [(12,21,-6),(18,15,-6),(24,13,-5),(29,10,-3),(31,7,-4),(29,5,-4)],
            [(15,21,3),(22,17,4),(29,14,4),(36,10,3),(36,7,3),(33,7,2)]],
        1:[
            [(3,18,-5),(4,14,-7),(5,10,-6),(7,8,-5),(7,5,-6),(5,3,-7)],
            [(8,19,-6),(8,14,-7),(10,10,-9),(9,7,-11),(8,3,-13),(11,2,-13)],
            [(11,19,-4),(13,16,-6),(16,13,-8),(22,10,-9),(23,6,-10),(21,4,-11)],
            [(14,20,2),(19,15,3),(22,12,4),(27,13,3),(28,16,3),(30,16,4)]]
    }
    for s,n in SIDES:
        for i,stations in enumerate(fans[s]):
            parent=back
            pink=i==1 or i==2
            knots=[(s*x,y,z) for x,y,z in stations]
            for j,(p,q) in enumerate(zip(knots,knots[1:])):
                arm=parent.joint('ribbon_'+n+str(i)+'_'+str(j),*p)
                h=4.24-.59*j
                ink='tongue' if pink else 'brine'
                bevel(arm,ink,*p,h*.91,h*.87,h*.89,.17)
                strip(arm,ink,p,q,h,h*.89,end=(h-.46,h*.89-.29),lap=.79)
                if pink and j<4:
                    mid=tuple(a*.43+b*.57 for a,b in zip(p,q))
                    bevel(arm,'star',*offset(mid,z=-h*.42),1.54-.17*j,1.61-.14*j,1.24,.21,rz=45)
                    bevel(arm,'brine',*offset(mid,z=-h*.42-.66),.61,.61,.41,.22,rz=45)
                if j==4:
                    if i==0:
                        taper(arm,ink,(*q,1.11),(*offset(q,s*.67,.43,1.04),.81),
                              (*offset(q,s*1.63,1.26,1.39),.27))
                    elif i==1 or i==3:
                        full=2.86 if i==1 else 2.09
                        taper(arm,ink,(*q,1.36),(*offset(q,s*.19,full,.21),1.14),
                              (*offset(q,s*2.36,full,.73),.91),(*offset(q,s*2.17,full-1.13,.93),.41))
                    else:
                        taper(arm,ink,(*q,1.17),(*offset(q,s*.13,-1.61,.19),.73),
                              (*offset(q,s*1.36,-2.17,.63),.26))
                parent=arm
    lure.translate(2.51,.91,0)
    head.beam('mantle',(0,36,-12),(2.51,37.91,-12.1),2.95)
    idle=r.clip('swim_idle',3.14,True)
    idle.sway(back,(0,1.19,0),base=(0,2.47,0),move=True).sway(back,(2.47,3.6,1.61),.32)
    idle.sway(head,(1.92,-4.4,-2.3),.19).sway(jaw,(3.17,0,0),.61,(-2.71,0,0))
    idle.sway(lure,(4,7,3),.63).sway(bulb,(11,2,9),.53)
    for j in range(5):
        idle.sway('tail_'+str(j),(2.41,5+j*.71,2),.46-j*.11,
                  ((-4,-11,-5,17,22)[j],(-23,-17,-11,-7,-6)[j],0))
    idle.sway('horn_right',(1,4,2),.37,(0,7,11))
    idle.sway('horn_left',(2,3,1),.49,(0,-6,4))
    for s,n in SIDES:
        for j in range(6):
            idle.sway('wing_'+n+str(j),(1.41,1.53*s,s*(7.13 if j==0 else 3.73)),
                      .06-j*.088)
        for i in range(4):
            for j in range(5):
                idle.sway('ribbon_'+n+str(i)+'_'+str(j),(7+j*.91,s*5,s*(6-.61*i)),
                          .72+i*.21-j*.1+s*.02)
    for name,length,at,bend,flap,roll,yaw,jaw_open in [
        ('hydro_beam',2.2,.42,11,22,12,0,21),
        ('maelstrom_spin',2.06,.54,23,-25,25,360,18),
        ('bite_lunge',1.5,.48,16,14,3,0,0),
        ('lantern_drop',1.84,.49,-26,35,4,0,14),
        ('ribbon_net',2.13,.53,17,11,9,0,29),
        ('breach',1.82,.51,-21,18,32,0,13),
        ('tail_whip',1.72,.56,7,-17,24,-360,16)]:
        c=r.clip(name,length)
        if yaw:
            c.rot(back,{0:ZERO,.17:(-5,-yaw*.068,roll),.39:(bend,yaw*.15,roll*.43),
                        at:(-8,yaw*.49,-roll),.73:(-bend,yaw*.85,-roll*.36),.85:(0,yaw,2),1:(0,yaw,0)})
        else:
            c.attack(back,(bend*.56,0,-roll),(-bend*.73,0,roll),(3,0,3),at)
        c.attack(back,(0,4,3),(0,2,-9 if name=='bite_lunge' else -3),(0,1,-.5),at,True)
        c.attack(head,(bend,0,0),(-bend*.31,0,0),(3,0,0),at)
        c.attack(jaw,(-32,0,0),(-jaw_open,0,0),(-jaw_open*.8,0,0),at)
        c.attack(lure,(-9,8,12),(21 if name=='lantern_drop' else 7,-8,2),(-3,0,-4),at+.04)
        c.attack(bulb,(-7,0,-18),(20,0,9),(-9,0,-6),at+.07)
        for j in range(5):
            c.attack('tail_'+str(j),(-3,18 if yaw else 4,0),
                     (9,-31 if yaw else -9,5),(4,7,0),at+j*.031)
        for s,n in SIDES:
            for j in range(6):
                d=(1 if j==0 else .26)*s
                c.attack('wing_'+n+str(j),(1,-8*d,flap*d),(-4,3*d,-.9*flap*d),
                         (0,2*d,4*d),at+j*.027)
            for i in range(4):
                for j in range(5):
                    lash=name=='ribbon_net'
                    c.attack('ribbon_'+n+str(i)+'_'+str(j),(-5,6,s*8),
                             (41 if lash and j==0 else 12,8*s,-s*(24 if lash else 10)),
                             (6,0,s*7),at+.022*j+.017*i)
    return r
