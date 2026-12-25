"""Nyxara, an eclipse moth. Wing membranes are individually printed in
rows, with a separate border, relief veins and eight luminous eye-spots.
"""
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
    },{'pink':'glow','blush':'glow','star':'glow'})
    body=r.root.joint('thorax',0,33,0)
    body.box('black',0,32,.5,8,11,8)
    body.box('violet',0,33,1,8.41,6.71,7.86,rz=45)
    head=body.joint('mask',0,34,-2)
    head.box('black',0,34.63,-5.76,10.06,7.32,7.12)
    head.box('indigo',0,31.59,-6.54,6.56,4.72,5.36,rz=45)
    head.box('lilac',0,33.2,-9.16,1.84,2.2,1.72,rz=45)
    head.box('pink',0,33.39,-10.27,.93,1.13,.71,rz=45)
    abdomen=body
    for i in range(5):
        abdomen=abdomen.joint('abdomen_'+str(i),0,29.71-3*i,i*1.21)
        abdomen.box('black',0,28-i*3,1.11+i*1.21,6-i*.68,4.81,6-i*.65,rx=-16)
        abdomen.box('violet',0,27.91-i*3,1.04+i*1.21,6.34-i*.68,1.39,6.23-i*.65,rx=-16)
        abdomen.box('star',0,28.91-i*3,-2.13+i*1.48,1.61-i*.15,1.53,.64,rz=45)
    # The moon is a free satellite. Its bite remains empty from either side.
    halo=body.joint('orbital',0,57,1.5)
    halo.hoop('glass',0,56,1.5,6.65,2.42,3.12,n=10,start=57,stop=307)
    halo.hoop('lilac',1.43,56,1.24,5.69,1.86,2.97,n=8,start=83,stop=281)
    halo.hoop('star',-.03,56,.18,7.32,.63,.73,n=12,start=66,stop=300)
    for i in range(11):
        p=arc(0,56,9.68+(i%3)*.86,17+i*32,1-1.47*(i%3))
        halo.box(('violet','purple','star')[i%3],*p,1.07+(i%4)*.2,1.23+(i%2)*.6,1.64,rz=31*i)

    upper=[(10,11),(8,13),(7,14),(6,15),(6,16),(6,16),(6,17),(7,17),(8,18),
           (9,18),(9,18),(8,18),(7,18),(6,18),(4,17),(3,17),(2,16),(1,16),(0,15),(0,14),(0,8)]
    lower=[(0,11),(1,14),(2,16),(3,17),(5,18),(7,18),(9,17),(10,17),(11,16),
           (11,16),(11,15),(11,15),(11,14),(10,14),(10,13),(10,12),(10,11)]
    # Each strip receives the correct sliver of the eye, chevron and stars
    # on its front and back faces, even on the mirrored wing.
    def paint(which,row,a,b,s):
        def sample(x,y):
            x0=(b-a)*3-1-x if s==1 else x
            u,v=x0+a*3,y+row*3
            edge=min(x0,(b-a)*3-1-x0)
            if edge==0:
                return ('lilac',4) if which else ('star',3)
            if edge<3 or (v<11 and x0<7):
                return 'purple',4 if (u+v)%7==0 else 3
            if (u+2*v)%31==5 and u%7==1:
                return 'blush',3
            eye=(36,40) if which else (37,14)
            dx,dy=abs(u-eye[0]),abs(v-eye[1])
            distance=max(dx,dy,(dx+dy)*.71)
            if distance<=8:
                if distance<3.7:
                    return ('blush',4) if dx==2 and v<eye[1]-1 else ('black',1)
                if distance<=5.4:
                    return 'pink',4
                return ('pink',1) if distance<=6.45 else ('indigo',1)
            if which:
                if (u-43)**2+(v-5)**2<17*17:
                    return 'purple',2
                if (u-42)**2+(v-39)**2<17*17:
                    return 'violet',2 if u%6 else 3
            if (u+v*2)%18<2 or (u*2+v)%29<2:
                return 'violet',2
            return ('indigo',3 if u+v>64 else 2)
        return sample

    for s,n in SIDES:
        head.box('violet',s*3.87,35.51,-8.36,4.52,4.29,2.86,rz=s*16)
        head.box('pink',s*3.72,35.46,-10.15,3.16,3.49,1.62,rz=s*16)
        head.box('black',s*3.47,35.56,-10.98,1.41,2.1,.38,rz=s*16)
        head.box('blush',s*3.74,36.31,-11.39,.66,.72,.64)
        head.box('pink',s*1.65,32.1,-9.54,1.09,1.38,.82,rz=s*32)
        head.beam('indigo',(s*4,36,-6),(s*6.53,39,-4.83),2.14)
        head.beam('glass',(s*1,31,-7.6),(s*1.6,28.91,-8.54),.84)
        horn=head.joint('plume_'+n,s*2.11,37,-5.1)
        horn.beam('pearl',(s*2.11,37,-5.1),(s*14,51.4,-3.67),.94)
        for i in range(7):
            p=(s*(4.7+i*1.51),40+i*1.81,-4.79+i*.16)
            horn.beam('pearl',p,offset(p,-s*(.82+i*.06),3.75-i*.18),1.25,.83)
            horn.beam('pearl',p,offset(p,s*3.36,1.3),1.27,.84)
        horn.beam('pearl',(s*13,50,-4),(s*15.4,53.6,-3.5),1.05,1)
        for i in range(3):
            leg=body.joint(n+'_leg_'+str(i),3*s,32-i,0)
            end=(s*(15.41-i*2.61),27.81-2.86*i,-5.6+i*2.46)
            foot=leg.joint(n+'_tarsus_'+str(i),*end)
            leg.beam('black',(3*s,32-i,0),end,1.44)
            leg.box('purple',*end,1.57,1.83,1.52,rz=s*45)
            mid=offset(end,s*1.64,-5.74,1.2)
            foot.beam('indigo',end,mid,.94)
            foot.beam('black',mid,offset(mid,-s*1.82,-3.67,2.74),.7)

        for j,outline in enumerate((upper,lower)):
            primary=j==0
            segment=('upper_' if primary else 'lower_')+n
            wing=body.joint(segment,s*2,34,1+j)
            y0=67.1 if primary else 33
            step=1.79
            for i,(a,b) in enumerate(outline):
                f=segment+str(i)
                r.texture(f,(b-a)*3,3,paint(primary,i,a,b,s))
                r.texture(f+'b',(b-a)*3,3,paint(primary,i,a,b,-s))
                wing.box('violet',s*(1.6+(a+b)*step/2),y0-(i+.5)*step,1.41+j*2.68,
                         (b-a)*step,step,2.79-j*.58,north=f,south=f+'b')
            t=1.41+j*2.68
            if primary:
                wing.path('purple',[(s*x,y,t-1.84) for x,y in [(2,34),(11,38),(22,40),(30,36)]],1.27,1.15)
                wing.path('lilac',[(s*x,y,t-1.75) for x,y in [(13.1,53),(12.8,58),(16,63),(20,66.2)]],1.76,.91)
                wing.beam('violet',(s*2,34,t-2),(s*17.1,49,t-1.62),1.14,.92)
                wing.box('star',s*17,48.5,t-2,1.53,1.53,.61,rz=45)
            else:
                wing.path('purple',[(s*x,y,t-1.51) for x,y in [(3,32),(13,30),(20,26),(23,20)]],1.33,1.31)
                wing.beam('lilac',(s*20,3,t),(s*18,1,t),1.33)
            for i,(x,y) in enumerate([(25,58),(31,46),(17,44),(12,37)] if primary else [(28,24),(25,15),(22,10)]):
                wing.box('blush' if i==0 else 'star',s*x,y,t-1.58,2.46,.54,.59)
                wing.box('blush' if i==0 else 'star',s*x,y,t-1.7,.54,2.57,.64)
        silk=body
        p=(s*2,27,4.64)
        for i,(x,y) in enumerate([(5,20),(6,14),(11,9),(12,5),(10,1.65)]):
            t=silk.joint('silk_'+n+str(i),*p)
            q=(x*s,y,5.36+1.3*sin(i))
            t.beam('purple' if i<3 else 'lilac',p,q,2.05+.26*i,1.63)
            t.box('star',*offset(q,z=-.71),1.62,1.89,.87,rz=45)
            silk,p=t,q

    for name,tempo,flap in [('idle',2.16,19),('stride',1.13,36)]:
        c=r.clip(name,tempo,True)
        c.sway(body,(0,.93,0),move=True).sway(body,(3,4,3),.32)
        c.sway(head,(-4,5,-6),.25).sway(halo,(0,12,8),.35)
        c.sway(halo,(0,1.57,.66),.54,move=True)
        for s,n in SIDES:
            c.sway('upper_'+n,(0,flap*s,4*s),.18,base=(0,-s*11,0))
            c.sway('lower_'+n,(0,flap*.73*s,-6*s),.039,base=(0,-s*8,-s*4))
            c.sway('plume_'+n,(-5,0,s*7),.44)
            for i in range(5):
                c.sway('silk_'+n+str(i),(14,s*6,s*11),.3-i*.1)
            for i in range(3):
                c.sway(n+'_leg_'+str(i),(9,7,s*6),.44-i*.09)
                c.sway(n+'_tarsus_'+str(i),(-11,2,s*8),.32-i*.09)
        for i in range(5):
            c.sway('abdomen_'+str(i),(7,1,4),.23-i*.07)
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
        c.attack(body,(0,5,1.84),(0,-.75,-9 if name=='lunar_dive' else -3),ZERO,at,True)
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
    return r
