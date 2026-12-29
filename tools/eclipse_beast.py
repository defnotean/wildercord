"""Nyxara, an eclipse moth. Wing membranes are individually printed in
rows, with a separate border, relief veins and luminous eye-spots.
"""
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, arc, offset, sin, cos, pi


def nyxara():
    r=Rig('trials/nyxara',{
        'black':'0c091c 17102a 24132d 372346 643d71',
        'indigo':'140825 211033 311146 441759 6b3485',
        'violet':'271341 392052 58287c 7f3898 b269bf',
        'purple':'411466 713094 9048b4 b473ce d394eb',
        'lilac':'64368b 9954bd bd7bdb dda7eb fad3fb',
        'pearl':'936586 c792b2 ead3b0 f7e6bb fff9e9',
        'glass':'341045 6a396e a29bb5 b8c6e1 e8e9fb',
        'pink':'bc1886 ff46ad ff9cca',
        'blush':'efa5e5 ffcbef fffffa',
        'star':'7827ae b757dc e299f5',
        'light':'533673 824e94 ac74cc d397f1 fbcaff',
    },{'pink':'glow','blush':'glow','star':'glow','light':'glow'})
    body=r.root.joint('thorax',0,33,0)
    bands(body,('black','violet','indigo'),
          R(26.72,3.45,3.94,1.01,0,1.41),R(31.23,5.23,6.12,1.28,0,.42),
          R(34.93,5.81,5.36,1.38,0,.13),R(37.36,3.41,3.64,1.01))
    head=body.joint('mask',0,34,-2)
    keel(head,'black',(-.92,0,34,5.31,5.32,.32),(-5.73,0,34.11,7.48,5.96,.28),
         (-8.96,0,34.12,5.27,4.58,.29))
    bevel(head,'lilac',0,33.31,-9.08,1.06,1.35,1.27,.23,rz=45)
    bevel(head,'pink',0,33.47,-9.83,.68,.77,.49,.24,rz=45)
    abdomen=body
    for i in range(5):
        abdomen=abdomen.joint('abdomen_'+str(i),0,29.71-3*i,i*1.21)
        z=1.04+i*1.21
        y=27.91-i*3
        w=5.12-i*.71
        bands(abdomen,('black','violet','indigo'),
              R(y-1.92,w*.81,w*.81,w*.24,0,z+.43),R(y,w,w,w*.28,0,z),
              R(y+.48,w*1.04,w*1.04,w*.29,0,z-.18),R(y+2.13,w*.9,w*.89,w*.27,0,z-.49))
        bevel(abdomen,'star',0,y+.09,z-w*.5,.79,.88,.4,.22,rz=45)
    # Layered broken moon. The void opens to the viewer's right. A
    # craggy muted silhouette behind the bright rim is the eclipsed face.
    halo=body.joint('orbital',0,57,1.5)
    r.texture('crater',8,5,lambda x,y:('indigo',1 if (x+y*3)%11 else 2))
    r.texture('silver',7,4,lambda x,y:('light',2 if (x+y*3)%7 else 3))
    def moon(ink,rows,z):
        for (y0,i,o),(y1,u,v) in zip(rows,rows[1:]):
            cut(halo,ink,R(y0,o-i,2.11,min(.12,(o-i)*.17),(o+i)/2,z),
                 R(y1,v-u,2.11,min(.12,(v-u)*.17),(u+v)/2,z),north='crater' if ink=='indigo' else 'silver')
    moon('indigo',[(49.31,-1.11,.3),(50.03,-4.66,3.4),(51.58,-6.27,4.91),
                  (52.01,-3.21,5.37),(53.27,-2.44,5.91),(54.23,-4.51,6.17),
                  (55.69,-6.14,6.71),(56.98,-4.66,6.82),(57.23,-7.09,6.61),
                  (59.4,-6.06,5.54),(61.33,-4.54,3.81),(62.7,-2.14,.74)],1.39)
    moon('glass',[(48.91,-1.13,.32),(49.47,-4.44,2.91),(50.79,-6.31,4.69),
                  (51.54,.13,5.42),(54.31,2.73,6.71),(57.32,3.12,6.52),
                  (59.73,1.78,5.64),(61.34,-3.01,4.21),(62.81,-1.35,.54)],.07)
    for d in range(6):
        bevel(halo,'violet',(d*2.53)%6.4-3.2,52.78+d*1.64,-.33,
              .93+(d%3)*.64,1.49,1.0,.21)
    for i in range(11):
        p=arc(0,56,9.68+(i%3)*.86,17+i*32,1-1.47*(i%3))
        halo.box(('violet','indigo','violet')[i%3],*p,1.04+(i%4)*.17,1.17+(i%2)*.5,1.61,rz=31*i)

    # (height, inside edge, outside edge, sweep). The forward and
    # reverse sides share the same markings, including under a roll.
    upper=[(33.57,1.62,6.53,0),(34.04,2.31,11.01,-.32),(34.74,3.99,17.21,-.76),
           (35.19,5.12,22.73,-.82),(35.53,6.21,26.47,-.83),(40.09,10.41,28.86,-1.01),(44.28,14.06,30.04,-1.03),
           (48.86,16.55,30.69,-.51),(53.77,17.63,29.27,.14),
           (57.86,17.67,26.79,.82),(61.83,16.19,23.15,1.4),
           (65.24,13.11,18.48,1.92),(67.72,9.57,13.53,2.32),(69.16,6.22,6.47,2.71)]
    lower=[(2.53,24.64,24.88,2.6),(5.47,23.17,25.96,1.96),
           (9.63,20.26,27.52,1.09),(14.13,18.03,27.89,.21),
           (19.49,13.78,27.24,-.49),(23.83,10.23,26.49,-.84),
           (26.69,8.46,25.21,-.57),(31.83,5.11,20.31,.23),
           (32.51,2.62,13.41,.8),(33.48,2.11,5.76,1.02)]
    def sample(a,b,x,y,first):
        cx,cy=(23.26,41.83) if first else (15.21,25.03)
        dx,dy=abs(x-cx),abs(y-cy)
        d=max(dx,dy,(dx+dy)*.76)
        if d<4.62:
            if d<1.36:return ('blush',2) if dx>.86 and y>cy+.67 else ('indigo',1)
            if d<1.83:return 'blush',2 if y<cy-.69 else 1
            if d<2.63:return 'pink',2 if x<cx else 1
            if d<3.27:return 'pink',0
            return 'purple',1 if d<3.89 else 0
        u,v=int(x*2),int(y*2)
        if (u*17+v*31)%193==6:return 'blush',4
        grain=(u//4+v//3+(u+v*5)%3)%7
        edge=min(x-a,b-x)
        if edge<.61:return ('glass',4 if y>57 else 2) if first else ('lilac',4)
        if first:
            if y>48 and x-a<1.84:return 'indigo',0
            # The broken edge of the eclipse lights the upper margin
            # in flecks. The dark diagonal beneath it is the main rib.
            arc=b-x
            if y>44 and arc<max(1,(y-43)*.33)+(grain==4):
                if grain==3 and y>=55:return 'blush',2
                return ('glass',4) if arc<1.61 and y>58 else ('light',3 if grain<4 else 2)
            if arc<max(1,(y-43)*.33)+1.54 and y>49:return 'violet',0
            if abs(y-33.33-x*.72)<.74:return 'violet',3
            if y<36.87+.043*x and x>7:
                if y<34.63+x*.071:return 'lilac',2
                return 'purple',2 if grain<4 else 1
            if y>46.31:return 'indigo',1 if x-a<6.93 else 2
        else:
            if y<15.36+(grain==4) and x-a<1.48+(14.8-y)*.41:
                return 'light',3+int(grain==1) if y<10.12 else 2
            if b-x<1.67 or x-a<1.31:return 'lilac',3
            if y>30-.16*(x-15):return 'lilac',2+int(grain<3)
            if abs(y-30+(x-6)*.51)<.57:return 'violet',2
        if (u+v*2)%17<3 or (u*2+v)%29<2:return 'violet',2
        return 'indigo',3 if x>22 else 2
    def wing_sheet(joint,outline,first,s,offset):
        for i,(low,high) in enumerate(zip(outline,outline[1:])):
            y0,a,b,z0=low
            y1,u,v,z1=high
            w,h=max(4,int(max(b-a,v-u)*2.35)),max(3,int((y1-y0)*2.35))
            def surface(sign):
                def draw(x,y):
                    t=1-(y+.5)/h
                    inside=a+t*(u-a)
                    outside=b+t*(v-b)
                    p=(x+.5)/w
                    return sample(inside,outside,inside+(outside-inside)*(p if sign>0 else 1-p),
                                  y0+t*(y1-y0),first)
                return draw
            f=joint.name+str(i)
            r.texture(f,w,h,surface(-s))
            r.texture(f+'b',w,h,surface(s))
            def section(y,x1,x2,z):
                width=x2-x1
                depth=.53+min(.58,width*.041)
                return R(y,width,depth,min(.14,width*.21),s*(x1+x2)*.5,z+offset)
            cut(joint,'purple',section(*low),section(*high),north=f,south=f+'b')
    for s,n in SIDES:
        bevel(head,'violet',s*2.49,34.89,-8.36,2.63,2.81,2.06,.22,rz=s*14)
        bevel(head,'pink',s*2.38,34.94,-9.47,1.82,1.97,1.12,.23,rz=s*14)
        bevel(head,'black',s*2.29,34.98,-10.02,.83,1.12,.47,.26,rz=s*14)
        bevel(head,'blush',s*2.45,35.36,-10.34,.39,.44,.28)
        strip(head,'indigo',(s*1.82,35.29,-6),(s*4.73,38.89,-5.27),1.94,1.67,end=(.16,.17))
        strip(head,'glass',(s*.71,32.06,-7.83),(s*.62,30.41,-8.54),.83,.62,end=(.13,.11))
        horn=head.joint('plume_'+n,s*2.11,37,-5.1)
        taper(horn,'pearl',(s*1.22,36.47,-5.1,.43),(s*5.34,44.37,-4.61,.76),
              (s*10.83,49.36,-3.76,.57),(s*13.41,51.27,-3.61,.12))
        for i in range(7):
            y=39.62+i*1.51
            x=(2.82,3.61,4.43,5.41,7.01,8.62,10.21)[i]
            p=(s*x,y,-4.94+i*.18)
            strip(horn,'pearl',p,offset(p,-s*(.33+i*.06),3.23-i*.18),1.52,.84,end=(.14,.22))
            strip(horn,'pearl',p,offset(p,s*2.49,.69),1.59,.87,end=(.14,.16))
        for i in range(3):
            leg=body.joint(n+'_leg_'+str(i),3*s,32-i,0)
            end=(s*(8.61-i*1.62),26.41-2.13*i,-5.87+i*1.63)
            foot=leg.joint(n+'_tarsus_'+str(i),*end)
            strip(leg,'black',(3*s,32-i,0),end,1.24,1.08,end=(.67,.71))
            bevel(leg,'purple',*end,1.01,1.09,.97,.22,rz=s*45)
            mid=offset(end,s*.71,-5.08,1.2)
            taper(foot,('indigo','black'),(*end,.73),(*mid,.63),(*offset(mid,s*1.82,-3.29,2.74),.16))
        for j,outline in enumerate((upper,lower)):
            primary=j==0
            segment=('upper_' if primary else 'lower_')+n
            wing=body.joint(segment,s*2,34,1+j)
            t=1.41+j*2.68
            wing_sheet(wing,outline,primary,s,t)
            def vein(mat,*rows):
                taper(wing,mat,*[(x*s,y,t+z,w*.92,w*.83) for x,y,z,w in rows])
            if primary:
                vein('violet',(1.76,34,-.53,1.32),(10.11,37.06,-1.38,.76),
                     (16.78,45.08,-1.37,.61),(26.01,52.46,-.63,.12))
                vein(('purple','lilac'),(27.54,40.89,-.64,2.79),
                     (26.95,36.43,-.47,2.21),(25.02,33.95,-.29,.16))
                vein(('purple','glass'),(29.11,53.76,.1,1.47),(31.36,47.12,-.34,1.51),(31.79,40.71,-.91,.19))
            else:
                vein(('violet','lilac'),(5.86,31.29,-.53,2.72),(11.23,24.04,-1.06,2.19),
                     (18.81,13.97,-.49,.17))
                vein(('purple','lilac'),(17.72,29.23,-.36,2.81),(25.43,27.11,-.68,3.64),
                     (30.54,21.56,-.81,.16))
            stars=[(26.57,52.68,-.44),(14.89,39.73,-1.6),(19,60,.91)] if primary else [
                    (21.54,22.39,-1.33),(19.63,17.14,-.98),(23.56,8.01,.53)]
            for i,(x,y,z) in enumerate(stars):
                wing.box('blush' if i==0 else 'star',s*x,y,t+z,1.86,.47,.48)
                wing.box('blush' if i==0 else 'star',s*x,y,t+z-.07,.43,2.45,.49)
        # Wind the two streamers behind the tarsi and let the light
        # spread along the folds. A ribbon has broad faces and a broken hem.
        silk=r.joints['abdomen_2']
        p=(s*.87,21.49,5.13)
        for i,(x,y) in enumerate([(1.73,16.43),(4.48,11.39),(8.91,7.44),(11.64,4.11),(11.85,-1.49)]):
            t=silk.joint('silk_'+n+str(i),*p)
            q=((x+max(s,0)*min(1,i/3)*2.1)*s,y,7.18+1.3*sin(i))
            w=(.42,.76,1.76,3.27,2.94,.19)
            m=('indigo','violet','purple','lilac','light')[i]
            cut(t,m,R(y,w[i+1],.79,min(.08,w[i+1]*.24),q[0],q[2]),
                R(p[1],w[i],.79,min(.08,w[i]*.24),p[0],p[2]))
            if i in (2,3,4):
                strip(t,'light',offset(p,x=s*w[i]*.38,z=-.36),
                      offset(q,x=s*w[i+1]*.34,z=-.36),.61,.46,end=(.32,.37))
                strip(t,'light',offset(p,x=-s*w[i]*.37),
                      offset(p,x=-s*w[i]*.18,y=-2.62-.64*i),.72,.53,end=(.11,.19))
            if i<4:bevel(t,'star' if i%2 else 'blush',*offset(q,z=-.43),.72,.78,.44,rz=45)
            silk,p=t,q
    # Central train trails the last abdomen joint through a bank.
    taper(abdomen,('violet','purple','lilac','light','light'),
          (0,16,5.71,1.21,.97),(.62,10,6.72,1.62,.93),(2.58,5.61,6.39,2.78,.88),
          (7.15,1.88,6.04,3.51,.92),(9.54,-2.62,5.89,2.28,.82),(9.84,-6.13,5.91,.12,.25))
    for x,y,z in ((.79,9.32,6.08),(2.67,5.38,5.76),(6.61,2.19,5.36),(9.78,-2.03,5.23)):
        bevel(abdomen,'blush',x,y,z,.63,.87,.48,.23,rz=45)
    for x,y in ((2.83,4.64),(5.47,2.59),(7.61,.51),(9.11,-1.56)):
        strip(abdomen,'light',(x,y,6.22),(x-.65,y-3.69,6.03),1.27,.59,end=(.19,.23))

    for name,tempo,flap in [('idle',2.16,19),('stride',1.13,36)]:
        c=r.clip(name,tempo,True)
        c.sway(body,(0,.78,0),move=True).sway(body,(2,3,1.82),.32)
        c.sway(head,(-4,5,-6),.25).sway(halo,(0,12,8),.35)
        c.sway(halo,(0,1.57,.66),.54,move=True)
        for s,n in SIDES:
            c.sway('upper_'+n,(0,flap*s,4*s),.18,base=(0,-s*11,0))
            c.sway('lower_'+n,(0,flap*.73*s,-6*s),.039,base=(0,-s*8,-s*4))
            c.sway('plume_'+n,(-5,0,s*7),.44)
            for i in range(5):
                c.sway('silk_'+n+str(i),(6.72,s*4,s*3.11),.3-i*.1)
            for i in range(3):
                c.sway(n+'_leg_'+str(i),(9,7,s*6),.44-i*.09)
                c.sway(n+'_tarsus_'+str(i),(-11,2,s*8),.32-i*.09)
        for i in range(5):
            c.sway('abdomen_'+str(i),(3.51,1,1.29),.23-i*.07)
    for name,duration,at,fold,roll,wing in [
        ('crescent_sever',1.5,.44,-41,-34,53),
        ('prism_convergence',2.14,.57,46,7,-39),
        ('total_eclipse',2.85,.7,69,0,-53),
        ('starfall',2.08,.55,-24,31,41),
        ('moon_shears',1.59,.58,31,18,63),
        ('silken_cage',2.19,.61,57,-8,-29),
        ('lunar_dive',1.75,.58,-62,17,32)]:
        c=r.clip(name,duration)
        eclipse=name=='total_eclipse'
        c.attack(body,(-8,roll*.41,roll),(24,-roll*.91,-roll*.71),(6,3,4),at)
        c.attack(body,(0,7,1.84),(0,.17,-9 if name=='lunar_dive' else -3),ZERO,at,True)
        c.attack(head,(0,-roll,-roll),(7,roll,roll*.66),ZERO,at)
        c.attack(halo,(13,34,-23),(-17,-58,40),(16,13,11),at)
        c.attack(halo,(0,5,-4),(0,-21 if eclipse else -4,-18 if eclipse else -7),
                 (0,-7 if eclipse else 1,-3),at,True)
        for s,n in SIDES:
            c.attack('upper_'+n,(0,s*fold,s*10),(0,s*wing,-s*8),(0,s*8,s*5),at)
            c.attack('lower_'+n,(0,s*fold*.71,-s*7),(0,s*wing*.72,s*11),(0,s*3,s*8),at+.06)
            c.attack('plume_'+n,(21,0,-s*9),(-22,0,s*11),ZERO,at)
            for i in range(5):
                c.attack('silk_'+n+str(i),(-11,3,s*9),(25 if i==0 else 10,-6,-s*14),(8,0,s*3),at+i*.024)
            for i in range(3):
                c.attack(n+'_leg_'+str(i),(11,17*s,12*s),(31,29*s,-14*s),ZERO,at+i*.02)
                c.attack(n+'_tarsus_'+str(i),(7,-4,31*s),(4,-4,-11*s),ZERO,at+.05)
    # Align the eyes with the 2.68-block gaze height used by the trial.
    for clip in r.clips.values():
        clip.move('root',{0:(0,7.94,0),1:(0,7.94,0)})
    return r
