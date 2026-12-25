"""Thalassor, the Lantern Deep. A ray with gill-bells, a fishing lure and
eight undulating ribbon arms. Skirt membranes and feelers have separate pivots.
"""
from rig_art import Rig, SIDES, ZERO, sin, cos, radians, offset


def thalassor():
    r=Rig('overhaul/thalassor',{
        'abyss':'090824 0b1132 172041 2f3352 494475',
        'mantle':'07142f 102342 16416c 176583 3693b3',
        'ocean':'102348 1a4263 227290 35a7b2 76cfcd',
        'reef':'135168 24788b 42adb0 7acea5 b9fbb6',
        'foam':'274255 396976 72b9b6 a7dece e8fae6',
        'fang':'654051 986d6a e7bf96 ffe5bb fff9ec',
        'brine':'2d113c 502368 8f3e94 c66db2 ffb3d0',
        'throat':'110923 240f30 3f1b44 6a336a ae6499',
        'tongue':'431a51 723674 b4538a df75a3 f6a3c5',
        'current':'122855 2a4983 416bc3 71aeeb 94eaf6',
        'iris':'12638e 19dfd8 a2fff7',
        'pupil':'46eee5 a5fffb f3fffb',
        'star':'752e9f e88bea ffdcca',
    },{'iris':'glow','pupil':'glow','star':'glow'})
    # An offset spiral breaks over the leading edge, as on a butterfly ray.
    for s,n in SIDES:
        def tide(x,y,sgn=s):
            if sgn<0:
                x=25-x
            xx=x-13
            yy=y-7
            if (xx+yy)%6==0 and (xx-yy)%5==1:
                return 'foam',3
            if abs(xx)+abs(yy) in (5,6,10) and not (x<11 and 5<y<8):
                return ('reef',4 if y<5 else 3)
            if y in (6,7) and 5<=x<=13 or y in (8,9) and x==13:
                return 'iris',1
            if y>=12:
                return 'mantle',1
            if y<=1:
                return 'ocean',3
        r.texture('tide_'+n,26,14,tide)

    back=r.root.joint('manta',0,28,0)
    back.box('mantle',0,27,1,33,16,29)
    back.box('ocean',0,32,1,27,11,34,rx=4,up='tide_right')
    back.box('abyss',0,23,3,28,12,28,rx=7)
    back.box('foam',0,20,5,25,9,24,rx=7)
    head=back.joint('mask',0,29,-8)
    head.box('abyss',0,29,-13,28,14,15)
    head.box('mantle',0,33.8,-14.5,23,8.1,13)
    head.box('ocean',0,37,-9,10,4.1,15,rx=11)
    head.box('mantle',0,34,-20,5.37,7.45,7.61,rx=14)
    # Open negative space in the bite, with the throat set back from the fangs.
    head.box('throat',0,22.95,-19,23.31,13,3.7)
    head.box('abyss',0,23.6,-21,19.6,9.46,.46)
    head.box('mantle',0,29.15,-21.56,22,3.26,6.87,rx=-7)
    head.box('fang',0,27.8,-23,16,1.48,4.2,rx=-7)
    jaw=head.joint('jaw',0,21,-10)
    jaw.box('mantle',0,16.74,-17.09,19.4,4.3,13.77,rx=6)
    jaw.box('fang',0,16.36,-20,13.17,3.65,9.63)
    jaw.box('tongue',0,18.83,-20.6,13.96,2.17,7.64,rx=-8)
    jaw.box('fang',0,14.2,-23.81,4.26,3.22,3.14)
    for j in range(-5,6):
        x=j*1.99
        y=27.72-.07*j*j
        z=-24.21+.11*j*j
        reach=4.12 if abs(j)==4 else 2.44 if j%2==0 else 3.03
        head.box('fang',x,y-reach*.31,z,1.45,reach*.73,1.53,rz=-j*2)
        head.box('fang',x+.07*j,y-reach*.84,z-.13,.75,reach*.51,1.01,rz=-j*2)
        if j in (-5,5):
            continue
        jaw.box('fang',x,18.78+.053*j*j,z+.71,1.27,2.39+(j%2)*1.06,1.27,rz=j*3)
    for s,n in SIDES:
        jaw.box('fang',s*9.54,18.03,-17.86,4.83,4.63,10.51,rx=22,rz=s*21)
        head.box('mantle',s*12.87,27.74,-16.64,7.6,11.43,10.8,rz=-s*16)
        head.box('ocean',s*11.41,33.21,-16.64,9.34,8.43,10.39,rz=s*19)
        for i,(x,y,z) in enumerate([(6.52,34.42,-22.91),(10.62,29.32,-24.02)]):
            socket=head.joint('eye_'+n+str(i),x*s,y,z)
            socket.box('abyss',x*s,y,z,5.86,5.23,3.6,rz=s*(23-i*31))
            socket.box('reef',x*s,y,z-1.97,4.68,4.16,1.12,rz=s*(23-i*31))
            socket.box('iris',x*s,y,z-2.74,3.91,3.44,.97,rz=s*(23-i*31))
            socket.box('pupil',(x-.31)*s,y+.32,z-3.33,2.44,2.47,.67,rz=s*(23-i*31))
        head.beam('mantle',(s*3.2,36.13,-22.9),(s*12.31,39.26,-18.96),2.21,3.46)
        horn=head.joint('horn_'+n,s*7,36,-14.81)
        path=[(s*x,y,z) for x,y,z in [(7,36,-14.8),(13,39,-13.2),(16,43,-12.1),(15,47,-13.1),
                                      (11.3,49,-14.4),(8.4,47.9,-15.6),(8.3,45.36,-17),(10.6,44.6,-17.65)]]
        for j,(p,q) in enumerate(zip(path,path[1:])):
            horn.beam('fang',p,q,4.21-.47*j,4.35-.47*j,lap=1.19)
        # The wings hinge fore and aft. The transparent gaps are geometric.
        last=back
        for i,(x,y,z,w,h,d,a) in enumerate([
            (18.4,28.97,2,12.61,10.81,33,12),(28.1,30.12,4,11.7,9.32,31.4,3),
            (36.14,29.57,7.21,8.1,7.48,28.3,-8),(42.44,27.86,11.41,7.08,5.27,23.3,-21),
            (47.1,25.09,16.8,5.64,3.76,15.53,-33),(49.66,22.41,21.4,3.37,2.52,10.6,-49)]):
            wing=last.joint('wing_'+n+str(i),s*(x-w*.42),y,z)
            def slab(mat,dy,dz,ww,hh,dd,**faces):
                wing.box(mat,s*x,y+dy,z+dz,ww,hh,dd,rx=5,rz=s*a,pivot=(s*x,y,z),**faces)
            slab('mantle',0,0,w,h,d)
            slab('ocean',h*.17,-.41,w-.19,h*.77,d-.65,up='tide_'+n,north='tide_'+n)
            slab('reef',-h*.29,.36,w-.04,h*.48,d-.41)
            slab('foam',-h*.49,1.03,w-.19,h*.44,d-1.52)
            slab('mantle',h*.41,-d*.43,w-.18,h*.31,2.67)
            if i<4:
                wing.box('reef',x*s,y+.48,z+d*.5,w*.81,h*.53,d*.43,rx=13,ry=s*8,rz=s*a)
            last=wing
        for i in range(3):
            back.box('abyss',s*(14-i),20.1,2.4-i*3,4.3,1.76,1.12,rz=s*19)
            back.box('iris',s*(14-i),19.67,2.4-i*3,3.43,1.31,.58,rz=s*19)
    lure=head.joint('lantern_stem',0,36,-12)
    lure.path('mantle',[(0,36,-12),(0,45,-13),(1,51,-16),(4,55,-20),(10,56,-24),(16,54,-27),
                       (19,50,-29),(19,46,-29.5)],1.34,1.47,.34)
    bulb=lure.joint('lantern',19,46,-29.5)
    bulb.box('reef',19,45,-29.5,2.93,2.21,2.93)
    bulb.box('iris',19,42,-29.5,4.16,4.17,4.16)
    bulb.box('pupil',19,41,-29.81,3.4,3.42,4.12)
    tail=back
    for i,(z,y,w,d) in enumerate([(15,29,17,16),(26,31,10,13),(36,35,6,11),(44,40,3.5,10),(52,44,2.36,11)]):
        tail=tail.joint('tail_'+str(i),0,y,z-d*.4)
        tail.box('mantle',0,y,z,w,w*.68,d,rx=-22)
        tail.box('ocean',0,y+w*.26,z,w*.61,w*.33,d,rx=-22)
        tail.box('reef',0,y+w*.47,z,1.61,1.37,d,rx=-22)
        if i in (2,3):
            for s,n in SIDES:
                tail.box('ocean',s*3.2,y+3,z,6.31,1.6,14,rx=-27,ry=s*21)
    for s,n in SIDES:
        for i in range(4):
            parent=back
            z=-8.4+i*5.4
            p=(s*(8.82+i*2.2),20,z)
            for j,(x,y,dz) in enumerate([(11.6,15,1),(15.7,10,.3),(16.4,6,-2.73),
                                         (14.4,4,-5.71),(12.97,6,-7.4)]):
                arm=parent.joint('ribbon_'+n+str(i)+'_'+str(j),*p)
                q=(s*(x+5.53*i+sin(i*1.84+j)*1.63),y+i*1.3,z+dz+i*j)
                arm.beam('brine' if j%2==0 else 'tongue',p,q,3.76-.56*j,2.89-.39*j,lap=.87)
                if j<4:
                    arm.box('star',q[0],q[1],q[2]-.98,1.37-.14*j,1.47-.13*j,1.32,rz=45)
                parent,p=arm,q

    # Lift the lantern clear of the port eye. Separate the tendril fans.
    lure.translate(2.51,.91,0)
    head.beam('mantle',(0,36,-12),(2.51,37.91,-12.1),2.95)
    for s,n in SIDES:
        for i in range(4):
            r.joints['ribbon_'+n+str(i)+'_0'].translate(s*(i-1)*1.21,-.46,-5.33)
    idle=r.clip('swim_idle',3.14,True)
    idle.sway(back,(0,1.36,0),move=True).sway(back,(3.8,3.6,2.1),.32)
    idle.sway(head,(1.92,-4.4,-2.3),.19).sway(jaw,(4.53,0,0),.61,(-7.6,0,0))
    idle.sway(lure,(4,7,3),.63).sway(bulb,(11,2,9),.53)
    for j in range(5):
        idle.sway('tail_'+str(j),(4,10+j*1.44,3),.46-j*.11)
    for s,n in SIDES:
        for j in range(6):
            idle.sway('wing_'+n+str(j),(1.41,1.53*s,s*(9.7 if j==0 else 5.47)),
                      .06-j*.088)
        for i in range(4):
            for j in range(5):
                idle.sway('ribbon_'+n+str(i)+'_'+str(j),(12+j*1.2,s*8,s*(12-i)),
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
