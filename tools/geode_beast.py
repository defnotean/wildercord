"""An agate-banded dune worm. Independent jaws hinge around an open throat."""
from math import cos, sin, pi, radians, degrees, hypot, atan2, tan
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset
from geode_steps import grit, seat


def sandmaw_wyrm():
    r=Rig('overhaul/sandmaw_wyrm',{
        'jet':'0b0812 181122 21192b 392d41 69576a',
        'scale':'442626 693e32 90573b b4764a e2ad72',
        'sand':'643521 905138 c28557 e2ac76 f8d49e',
        'cap':'915535 c28455 dfa575 f2c58e ffe4aa',
        'agate':'491826 83232a a1312b d24c3a f38265',
        'scar':'671f20 89241d ba3827 d45940 fe9673',
        'gold':'854111 ba681c e59923 faba3c ffe38e',
        'ivory':'af8056 dcaa74 f4c996 fde1b4 fff4d1',
        'bone':'814028 a46040 d0905b e2ae73 fce0ae',
        'dark':'080307 0c0507 170810 200d14 2b131c',
        'pulp':'1a0710 360f18 53101a 76211f aa3729',
        'vein':'bb380a f5801f fff498',
        'spark':'860b09 e42d0c ffc937'
    },{'vein':'glow','spark':'eyes'})

    def geode(x,y):
        r=hypot(x-14+1.83*sin(.43*y),y-14+1.34*sin(x*.48))
        d=min(14,round(r))
        if d<13:
            ink='agate' if y<13 else 'scar'
            return ink,(0,1,1,2,2,4,2,3,3,4,2,1,1)[d]
        if r<14:return 'cap',3
        return 'sand',1+(y<17)+(x//7+y//4)%5//4

    def stone(x,y):
        if y==12:return 'scale',3
        if y==0:return 'cap',4
        if x in (0,14):return 'scale',3
        if (x+2*y+3)%17<2:return 'cap',3
        return 'sand',2+int(((x+1)//5+y//4)%3==0)

    def enamel(x,y):
        if x==0 or x==8:return 'bone',3
        if y<2+int(x%3==1):return 'bone',2+(x%2)
        if x==6 and y<8:return 'bone',3
        return 'ivory',2+int(x<4)
    r.texture('strata',15,13,stone)
    r.texture('geode',29,29,geode)
    r.texture('tooth',9,11,enamel)

    def segment(owner,i,x,y,z,rad):
        # Each shoulder overlaps the vertebra below it. The stones sit
        # flush in the face, continuing across the side of the collar.
        bevel(owner,'jet',x,y,z,rad*1.83,17.18,rad*1.82,.3)
        for k in range(8):
            angle=k*45+9*(i%2)
            a=radians(angle)
            u,v=sin(a),-cos(a)
            def local(d,h,w,t):
                return R(y+h,w,t,min(w,t)*.19,x,z-d)
            p=dict(ry=-angle,pivot=(x,y,z))
            cut(owner,'scale',local(rad-.17,-6.69,rad*.91,3.61),
                local(rad-.76,7.29,rad*.77,3.46),**p)
            d=rad+1.39
            cut(owner,'sand',local(d,-5.87,rad*1.02,2.32),
                local(rad-.23,6.39,rad*.89,2.57),
                north='geode' if (k+2*i)%4==1 or k==7 and i==0 else 'strata',**p)
            cut(owner,'gold',local(d-.19,-6.49,rad*1.03,2.45),
                local(d,-4.87,rad*1.05,2.71),**p)
            # The scale dips to a small golden point over the next one.
            cut(owner,'gold',local(d-.47,-7.97,.48,.97),
                local(d+.72,-5.86,3.86,1.96),**p)
            if v>.18 or abs(u)>.98:
                taper(owner,'jet',(x+u*(rad-.71),y+1.53,z+v*(rad-.71),4.78),
                      (x+u*(rad+3.22),y+2.33,z+v*(rad+3.22),2.73),
                      (x+u*(rad+7.51),y-.84,z+v*(rad+7.51),.16))
            elif k%2==0:
                bevel(owner,'vein',x+u*(rad+2.46),y-5.57,z+v*(rad+2.46),1.44,.57,.61,ry=-angle)
    # The first visible plates come out of the ground at an angle,
    # followed by progressively shorter vertebrae under the jaw.
    tail=r.root.joint('foot',0,0,0)
    waist=tail.joint('waist',0,11,3)
    neck=waist.joint('neck',0,24,1)
    skull=neck.joint('cowl',0,37,-2)
    # The lower ring rises out of the sand when the worm lifts its
    # throat to aim. It is buried again with the main stack.
    cut(tail,'scale',R(-27.21,20.64,20.33,5.41,0,-.42),
        R(-12.37,26.14,25.89,7.41,0,.77),north='strata',east='strata',west='strata')
    segment(tail,3,0,-8.21,.77,13.24)
    segment(tail,0,0,4,2,12.9)
    segment(waist,1,0,16,3,12.3)
    segment(neck,2,0,28,0,11.8)
    # The second arc breaks the surface off the right cheek. Shift
    # each vertebra so even a head-on silhouette has two humps.
    back=r.root.joint('back',-12,0,14)
    # One continuous curve, open beneath the arch. Axis +Y runs along
    # the tangent and the dorsal spikes point normal to it, never up
    # through the animal at either end.
    theta=pi*.243
    for j in range(11):
        b=j*pi/10
        x,y,z=-30+17.96*cos(b),-2.11+22.26*sin(b),29-18.66*cos(b)
        p=dict(rx=degrees(b),ry=-degrees(theta),pivot=(x,y,z))
        rad=9.61-j*.21
        def station(u,h):
            w=2*(rad+u)
            return R(y+h,w,w,.296*w,x,z)
        bevel(back,'scale',x,y,z,rad*1.79,10.41,rad*1.81,.29,**p)
        cut(back,'sand',station(1.53,-4.58),station(.04,4.49),
            north='strata',south='strata',east='geode' if j%5 in (1,3) else 'strata',
            west='geode' if j%5 in (2,4) else 'strata',**p)
        cut(back,'gold',station(.97,-5.01),station(1.7,-3.79),**p)
        def dorsal(u,d,h):
            dz=h*sin(b)-d*cos(b)
            return (x+u*cos(theta)-dz*sin(theta),y+d*sin(b)+h*cos(b),
                    z+u*sin(theta)+dz*cos(theta))
        if j not in (0,10):
            taper(back,'jet',(*dorsal(0,rad,-.77),3.76),
                  (*dorsal(0,rad+3.08,.1),2.23),(*dorsal(0,rad+5.92,2.97),.14))
            for side,_ in SIDES:
                taper(back,'jet',(*dorsal(side*rad*.63,rad-.77,-.72),2.47),
                      (*dorsal(side*(rad*.63+2.2),rad+2.86,2.47),.13))

    # The cavity recedes past the ring of inner teeth. The last plate
    # hides the neck even viewed from below, but no face fills the mouth.
    y0=46.25
    bevel(skull,'dark',0,y0,-1,24.5,11.2,24.5,.29,rx=-90)
    # The neck feeds into a domed nape with overlapping rows of agate.
    # A collar of swept spines breaks the outline behind the hinges.
    keel(skull,('scale','jet','scale'),
         (15.44,0,y0-5.49,5.91,7.71,.29),(12.61,0,y0-3.79,17.71,19.71,.28),
         (6.27,0,y0-1.37,27.93,27.48,.32),(.17,0,y0,30.36,31.31,.29))
    for i in range(12):
        a=i*pi/6
        u,v=sin(a),cos(a)
        def nape(r,z,h=0):return r*u,y0+r*v+h,z
        strip(skull,'sand',nape(15.94,1.41),nape(12.89,9.43,-2.64),8.79,5.34,
              end=(6.13,4.47),south='geode' if i%3==0 else 'strata',up='strata')
        strip(skull,'gold',nape(13.57,8.34,-2.41),nape(13.01,9.37,-2.68),7.22,5.22,
              end=(6.51,4.16))
        strip(skull,'cap',nape(12.54,8.76,-2.91),nape(6.12,14.93,-4.71),6.74,4.73,
              end=(3.69,2.61),south='geode' if i%2 else 'strata')
        if i not in (5,6,7):
            taper(skull,'jet',(*nape(12.22,10.04,-2.57),4.26),
                  (*nape(15.46,13.67,-3.51),2.69),(*nape(16.93,18.06,-4.91),.16))
    keel(skull,('gold','sand'),(17.37,0,y0-5.04,4.77,4.28,.27),
         (15.77,0,y0-4.91,10.22,10.43,.28),(12.21,0,y0-4.82,13.41,13.41,.28),south='geode')
    throat=skull.joint('throat',0,y0,-10)
    for i in range(16):
        a=i*22.5
        x,y=sin(radians(a)),cos(radians(a))
        def radial(d,z):return d*x,y0+d*y,z
        def ring(owner,mat,d,z,w,h,length,rx=0,**surfaces):
            bevel(owner,mat,*radial(d,z),w,h,length,rx=rx,rz=-a,**surfaces)
        ring(skull,'jet',12.93,-3.04,6.11,5.74,19.82)
        ring(skull,'scale',15.44,-4.79,7.51,4.44,17.34,6)
        ring(skull,'sand',16.91,-5.37,7.89,3.16,15.78,5,up='geode' if i%3==0 else 'strata')
        ring(skull,'gold',18.38,-12.21,7.23,1.36,2.17,5)
        if i%2:
            taper(skull,'jet',(*radial(17.33,.21),4.8),
                  (*radial(20.01,2.26),3.39),(*radial(23.13,6.71),.16))
        # Three rows of smaller inward teeth disappear into the dark.
        ring(throat,'pulp',10.59,-12,4.94,3.64,7.91,-18)
        ring(throat,'dark',7.97,-9.89,4.29,3.67,6.61,-17)
        ring(throat,'pulp',6.84,-9.62,3.02,1.86,3.19,-11)
        if i%2==0:ring(throat,'spark',9.73,-13.57,1.21,.51,.81,4)
        taper(throat,'bone',(*radial(10.53,-15.61),2.51),
              (*radial(8.93,-16.17),1.93),(*radial(6.21+.49*(i%3),-14.21),.12))
        taper(throat,'pulp',(*radial(7.53,-11.31),1.71),
              (*radial(4.53+.66*(i%2),-10.53),.13))
    # Four independently hinged quadrants. The fangs flare laterally,
    # curve around the lip and turn back rather than plug the throat.
    for j in range(4):
        a=45+90*j
        x,y=sin(radians(a)),cos(radians(a))
        plate=skull.joint('jaw_'+str(j),x*13.83,y0+y*13.83,-9.43)
        tusk=plate.joint('tusk_'+str(j),x*14,y0+y*14,-17.32)
        sx=1 if j<2 else -1
        sy=1 if j in (0,3) else -1
        sign=-sx*sy
        def lip(owner,mat,*points,**detail):
            # Octagonal sections cut across a fan. At either end the
            # edge is almost radial, leaving narrow seams above & below.
            sections=[]
            for angle,radius,z,width,depth in points:
                u=radians(angle-45)
                w=width*cos(u)
                sections.append(R(y0+radius*sin(u),w,depth,min(w,depth)*.27,
                                  sign*radius*cos(u),z,sign*tan(u)))
            bands(owner,mat,*sections,pivot=(0,y0,0),rz=degrees(atan2(-sx,-sy)),**detail)
        lip(plate,'jet',(2,14.43,-13.11,5.69,11.47),(29,14.66,-13.1,6.73,12.83),
            (63,14.1,-13.22,6.67,13.07),(87,14.06,-12.21,4.56,10.23))
        lip(plate,'pulp',(1,11.16,-15.81,3.47,8.51),(27,11.53,-15.73,4.21,9.18),
            (55,10.72,-15.37,3.71,10.24),(89,10.34,-14.42,2.81,8.22))
        lip(plate,'gold',(3,17.15,-14.01,3.52,9.79),(29,17.29,-14.03,4.34,11.34),
            (61,17.31,-13.45,4.83,10.43),(87,17.01,-12.94,3.38,9.19))
        # A single exposed face of agate on each quarter.
        side='east' if sign>0 else 'west'
        lip(plate,'sand',(4,18.03,-13.82,3.29,8.81),(24,18.71,-13.41,4.16,10.16),
            (66,18.43,-13.11,4.02,9.67),(84,17.31,-12.58,3.67,7.71),**{side:'strata'})
        lip(plate,'sand',(23,20.48,-13.43,1.34,9.84),
            (67,20.19,-13.09,1.37,9.51),**{side:'geode'})
        lip(plate,'gold',(2,17.42,-18.36,4.21,1.32),(25,17.29,-18.94,3.95,2.24),
            (61,17.11,-18.72,3.24,1.76),(87,15.34,-17.71,4.71,1.79))
        lip(plate,'vein',(8,18.43,-19.39,.73,.76),(49,18.31,-19.81,.64,.91))
        lip(tusk,'bone',(4,14.03,-20.44,2.56,4.17),(28,14.74,-20.61,5.64,5.81),
            (59,14.34,-20.32,6.27,5.61),(84,12.77,-19.11,2.11,4.76))
        lip(tusk,'ivory',(6,13.97,-22.13,.64,1.42),(27,14.57,-22.67,3.45,3.31),
            (58,14.29,-22.74,4.57,3.44),(77,13.21,-21.43,1.83,2.34))
        # The upper hook closes over the rim. The opposed lower hook
        # turns back and down, leaving the inward row visible between.
        def barb(x,h,z):return sx*x,y0+sy*h,z
        if sy>0:
            tip=[(10.03,10.53,-20.18,6.31,6.42),(11.81,11.26,-23.27,7.36,6.21),
                 (13.24,10.57,-26.77,6.48,5.67),(14.29,8.59,-29.31,4.81,4.41),
                 (14.81,5.88,-30.83,2.76,2.73),(14.36,1.62,-31.57,.13,.21)]
        else:
            tip=[(10.27,10.43,-20.41,6.31,6.47),(12.38,9.88,-22.51,7.19,6.37),
                 (13.67,10.82,-25.83,6.27,5.87),(13.89,13.38,-28.15,4.68,4.74),
                 (12.98,16.71,-29.99,2.84,2.77),(10.81,20.29,-30.59,.18,.16)]
        taper(tusk,('bone','ivory','ivory','ivory','ivory'),
              *((*barb(x,h,z),w,d) for x,h,z,w,d in tip),north='tooth')
        # Curved smaller cusps lead back to the gold seam at the top.
        for n in range(5):
            angle=radians(7+n*12.84)
            def cusp(radius,z,angle=angle):return barb(sin(angle)*radius,cos(angle)*radius,z)
            d=7.63+(n%2)*.71
            taper(plate,('bone','ivory'),(*cusp(13.73,-21.21),3.42,3.33),
                  (*cusp(11.27,-22.39),2.67,2.32),(*cusp(d,-21.17),.16,.31))
        taper(tusk,'ivory',(*barb(13.72,7.77,-21.71),3.27,3.39),
              (*barb(13.21,5.19,-23.89),2.42,2.69),(*barb(11.56,2.53,-23.48),.13))
        taper(tusk,'ivory',(*barb(11.13,8.26,-21.41),2.93,2.48),
              (*barb(10.38,5.86,-23.33),2.16),(*barb(9.26,3.69,-22.17),.17))

    def flare(j,angle):
        a=pi/4+j*pi/2
        return (angle*cos(a),-angle*sin(a),0)

    for name,duration,w in [('idle',3.12,1),('walk',1.33,1.78)]:
        c=r.clip(name,duration,True)
        c.sway('foot',(2,4*w,3*w),.12,(-10,0,-12))
        c.sway('waist',(-2*w,2,3*w),.02,(11,0,20))
        c.sway('neck',(3*w,-3,3*w),.85,(5,0,7))
        c.sway('cowl',(-4*w,-3,-2*w),.31,(-11,0,-16))
        c.sway('throat',(0,0,6),.5,cycles=2)
        c.sway('throat',(0,0,1.44),.36,cycles=2,move=True)
        c.sway('back',(0,1.68*w,1.5*w),0,(0,-1,0),move=True)
        for j in range(4):
            c.sway('jaw_'+str(j),flare(j,4.61*w),.21*j,flare(j,6.12),cycles=2)
            c.sway('tusk_'+str(j),flare(j,3.15*w),.21*j-.11,cycles=2)

    # Curl, recoil and follow-through down three vertebrae. A jaw can
    # be charging, catching or dumping sand independently of the back.
    moves=[
        (  4,-19,  2,12, 4,  0,-10), # tunnel
        (-14,  7, -6, 4,12, 10,  1), # rumble
        (-21, 13,  9, 1,36, 21,  7), # surface
        (  8,-47,-13,21, 2,-24, -4), # dive
        ( 23,-72,  8,24,-8, -9,-19), # slam
        (-42,-58,  2,17, 9,  9,-17), # jaw stuck
        ( 14,-16,-15,-4,34,  6,  0), # spit
        ( 19,-61, -4,43,-9,-15,-26), # gulp
        (-31,  6, 23,-4, 3, 17, -9), # swallow
        ( -6, 33,-24,22,42, 31, -8), # choke
        ( 14,-23, 18,27,-5, 23,-20), # funnel
        (-14, 25, -8, 0,39, 38, -7), # geyser
        ( -1, -9, 34,-6, 5, 19,  4), # quills
        ( 32,-58, 13,12,28, 11, -7), # leap
        (-63,-73,-14,31,11, 12,-22), # beached
        (-11, 22, 32, 7,32,  8,  5), # thrash
        ( 16, -7,-37,23,13,  5,  8), # shed armour
        ( 12,-45,-29,21,-2, -8, -3), # shear left
        (  7,-37, 31,24,-1, 13, -5)  # shear right
    ]
    extra=[('plunge',(17,-71,0,39,7,-33,-7)),('cast',(18,-25,16,12,19,5,3)),('open',(-13,8,-14,18,33,8,1)),
           ('die',(11,-65,-31,0,28,8,-25))]
    for name,(rear,whip,twist,jaw,clamp,pitch,lift) in extra+[('m'+str(i+1),q) for i,q in enumerate(moves)]:
        c=r.clip(name,1.81)
        for part,f,k in [('foot',.27,.48),('waist',.42,.77),('neck',.31,1)]:
            c.attack(part,(rear*f,twist*.41*k,-twist*f*.64),(whip*f,-twist*.48*k,twist*f),
                     (whip*f*.44,twist*.33*k,twist*f*.39),rest=(-27,0,-13) if name=='die' else ZERO)
        c.attack('foot',(0,-2,0),(0,lift,-1.6),(0,lift*.47,0),move=True)
        c.attack('cowl',(.26*rear,0,-twist*.59),(pitch,twist*.26,-twist*.69),(pitch*.47,0,4))
        c.attack('throat',(0,0,twist),(0,0,-twist*1.4))
        c.attack('throat',(0,0,2.36),(0,0,-2.87),move=True)
        c.attack('back',(0,lift*.21-2,1),(0,4.21-abs(lift)*.64,1.8),(0,-2,0),move=True)
        c.attack('back',(-rear*.34,twist*.36,4),(-whip*.21,-twist*.69,-7))
        for j in range(4):
            lead=1 if j==0 or j==3 else .88
            c.attack('jaw_'+str(j),flare(j,lead*jaw),flare(j,clamp),flare(j,(jaw+clamp)*.4))
            c.attack('tusk_'+str(j),flare(j,jaw*.37),flare(j,clamp*.32),flare(j,-3.7),at=.575)
        seat(c,name)
    grit(r,flare)
    return r
