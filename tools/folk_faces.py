"""Sculpted heads for the wayhouse and coast traders.
Keep identity visible at both distances. Fine locks, eyelids, creases and
glints may disappear with distance without taking the expression away.
"""
from carving import ring as R, cut, strip, bevel, bands
from folk_troupe import line, ring, disc, mount
from rig_art import SIDES


def profile(p,w,*,mouth='smile',iris='chestnut',brow=7,lift=.1,squint=False,
            age=False,gaze=-.19,depth=3.452,cheek=.765,nose=.648,chin=23.748,
            freckle=False,temples=True,bare=False,ears=True,arch=None,blush='skin',shore=False):
    h=p.head
    f=p.face
    m=p.mouth
    hair=p.hair_color
    face=w*.5
    g=depth
    p.depth=g
    p.temple=face
    p.chin=chin
    def plane(y,width,d,front,corner):
        return R(y,w*width,d,corner,0,-front+d*.5)
    jaw=[plane(chin,.597+cheek*.109,g*1.437,g-.518,.824),
         plane(25.106,.862+cheek*.069,g*1.761,g-.082,1.018)]
    if shore:
        # Leave a little room below the smile. The angle of the jaw
        # continues round to the nape, even when the head tips back.
        jaw=[plane(chin,.413+cheek*.172,g*1.281,g-.684,.923),
             plane(24.298,.649+cheek*.167,g*1.541,g-.219,1.024),
             plane(25.174,.825+cheek*.088,g*1.69,g-.087,1.13)]
    bands(h,'skin',*jaw,
          plane(26.384,.965+cheek*.046,g*1.976,g,1.143),
          plane(28.918,.995,g*2.043,g-.012,1.227),
          plane(30.981,.861,g*1.788,g-.368,1.219))
    if not bare:
        bands(h,hair,R(24.157,w*.794,2.69,.794,0,g*.754),
              R(28.997,w*1.061,3.614,1.13,0,g*.652),
              R(30.317,w*1.057,4.112,1.214,0,g*.534))
        bands(h,hair,R(29.672,w*1.049,2.018*g,1.361,0,.048),
              R(31.134,w*.982,1.983*g,1.246,0,.081),
              R(31.926,w*.681,1.312*g,1.073,0,.283))
    for s,_ in SIDES:
        if ears:
            bevel(h,'skin',s*(face+.029),26.397,-.46,1.036,1.623,1.294,rz=-s*13)
            bevel(f,'lace' if blush=='skin' else blush,s*(face+.101),26.452,-1.093,
                  .672,1.066,.317,rz=-s*13)
        if temples and not bare:
            cut(h,hair,R(26.462,1.073,1.762,.236,s*(face-.077),-1.229),
                R(30.346,1.823,3.742,.531,s*(face-.423),-.967))
        x=s*(w*.207+(.048 if p.v==2 else -.049 if p.v else 0))
        y=27.368+lift
        z=-g
        angle=-.042 if mouth in ('laugh','smile','grin') else .083 if mouth=='wry' else .163
        if shore and squint:
            line(h,'pupil',[(x-s*.789,y-.154,z-.139),(x-s*.556,y+.193,z-.177),
                            (x-s*.174,y+.349,z-.199),(x+s*.434,y+.314,z-.136),
                            (x+s*.763,y+.107,z-.079)],.269,.281)
        elif squint:
            line(h,'pupil',[(x-.724,y-.147,z-.126),(x-.349,y+.241,z-.158),
                            (x+.244,y+.334,z-.167),(x+.777,y-.014,z-.121)],.209,.214)
        else:
            high=1.113 if age else 1.247
            bevel(h,'white',x,y,z-.046,1.852,high,.247,rz=s*3)
            xx=x+gaze-s*.077
            bevel(h,iris,xx,y+.029,z-.174,1.038,high-.041,.205)
            bevel(h,'pupil',xx,y+.176,z-.281,.827,high-.318,.151)
            if shore:
                bend=brow*.004
                line(h,'pupil',[(x-.971*s,y+.362-bend,z-.194),(x-.486*s,y+.577-bend,z-.273),
                                (x+.438*s,y+.633+bend,z-.276),(x+.911*s,y+.618+bend,z-.161)],.236,.212)
                bevel(h,iris,xx,y-.273,z-.31,.552,.214,.123,rz=s*5)
            else:
                line(h,'pupil',[(x-.967,y+.387-angle*s,z-.222),
                                (x-.229,y+.569,z-.287),(x+.967,y+.48+angle*s,z-.226)],.249,.222)
            f.box('white',xx+.234,y+.284,z-.387,.287,.313,.117)
            f.box('white',xx-.128,y-.252,z-.31,.112,.116,.115)
            if not age:
                strip(f,'pupil',(x+s*.652,y+.544,z-.214),
                      (x+s*1.237,y+(.629 if angle<0 else .844),z-.132),.302,.244,end=(.071,.093))
            p.lids.box('skin',x,y+1.347,z+.709,2.181,1.589,.314)
            p.lids.box('pupil',x,y+.798,z+.534,1.856,.167,.266)
        # Brow angle and height sit clear of the upper lash even in a frown.
        b=y+(1.387 if squint else 1.576)+(.094 if p.v==1 else -.111 if p.v==2 else 0)
        inner=(x-s*.839,b-brow*.014,z-.119)
        peak=(x+s*.129,b+.204,z-.209)
        out=(x+s*1.093,b+.013+brow*.013,z-.064)
        colour=arch or hair
        thickness=.479 if age else .339
        if shore:
            inner=(x-s*.851,b-.052-brow*.018,z-.211)
            peak=(x+s*.144,b+.165,z-.198)
            out=(x+s*.951,b-.041+brow*.015,z-.128)
            thickness+=.068
            strip(h,colour,inner,peak,thickness,.311,end=(thickness+.059,.38),lap=.09)
            strip(h,colour,peak,out,thickness+.126,.38,end=(thickness*.66,.241),lap=.062)
        else:
            strip(h,colour,inner,peak,thickness,.317,lap=.196)
            strip(h,colour,peak,out,thickness+.117,.369,end=(thickness*.55,.213),lap=.136)
        if age:
            strip(f,'closed' if blush=='skin' else blush,
                  (x+s*.823,y-.4,z-.071),(x+s*1.187,y-.589,z+.002),.101,.165)
        if blush!='skin':
            bevel(f,blush,s*(face*.601),y-.892,z-.031,.873,.25,.156,rz=-s*5)
        if freckle or p.v==2:
            for j in range(3):
                f.box('strap' if blush=='skin' else blush,s*(1.526+.387*j),26.331-(j%2)*.269,
                      z-.116,.147,.149,.096,rz=j*26)
    if nose:
        cut(f,'skin',R(26.046,nose,.547,.134,0,-g-.221),
            R(26.903,nose*.527,.45,.087,-.043,-g+.091))
    if mouth=='laugh':
        cut(m,'laugh',R(24.743,1.512,.424,.097,0,-g+.139),R(25.966,2.832,.36,.073,0,-g-.074))
        bevel(m,'white',0,25.774,-g-.273,2.147,.278,.177)
        bevel(m,'tongue',.113,24.929,-g-.141,1.593,.389,.139)
    elif mouth=='grin':
        cut(m,'closed',R(25.064,1.083,.297,.083,0,-g+.028),
            R(25.647,2.346,.309,.071,0,-g-.112))
        cut(m,'milk',R(25.218,1.055,.246,.079,0,-g-.073),
            R(25.639,2.011,.292,.093,0,-g-.204))
    elif shore and mouth in ('quiet','smile'):
        rise=.137 if mouth=='quiet' else .257
        width=1.046 if not squint else 1.284
        line(m,'closed',[(x*width,y,-g-.091) for x,y in
                         [(-.86,25.417+rise),(-.471,25.376),(.281,25.339),
                          (.748,25.401),(.944,25.422+rise*.667)]],.189,.213,.028)
    else:
        rise={'smile':.294,'still':.018,'stern':-.288,'quiet':.142,'wry':.344}[mouth]
        line(m,'closed',[(x,y,-g-.067) for x,y in
                         [(-.862,25.321+rise),(-.314,25.283),(.329,25.32),
                          (.88,25.368+(rise if mouth!='wry' else .02))]],.161,.216)
    return h


def lock(a,mat,path,w,d=None,end=.184):
    depth=d or w
    for j,(u,v) in enumerate(zip(path,path[1:])):
        t=1-.377*j/max(1,len(path)-1)
        q=end if j==len(path)-2 else 1-.339*(j+1)/len(path)
        strip(a,mat,u,v,w*t,depth*t,end=(w*q,depth*q),lap=min(w*.482,.567))


def parting(p,side=1,*,drop=.33,height=0,width=1,temple=True):
    mat=p.hair_color
    z=-p.depth
    for j in range(4):
        x=side*(1.321-j*.837)
        low=30.118-j*.242+height
        lock(p.head,mat,[(x,31.37,z+1.103),(x-.919*side,low+.418,z-.111),
                         (x-1.313*side,low-drop,z-.346)],1.503*width,1.218,.43)
    lock(p.head,mat,[(side*1.093,31.126,z+.734),(side*2.334,30.496,z-.117),
                     (side*3.031,29.036+height,z+.271)],1.646,1.201,.47)
    if temple:
        for s,_ in SIDES:
            x=s*(p.temple-.819)
            lock(p.hair,mat,[(x,30.273,z+.711),(x+s*.383,28.56,z+.384),
                             (x+s*.431,26.695-drop,z+.569)],1.226,1.112,.278)


def bun(a,mat,x,y,z,r,angle=0):
    # Build up the knot in overlapping wrapped rolls.
    disc(a,mat,x,y,z,1.878*r,1.594*r,1.728*r,rz=angle)
    for j in range(4):
        bevel(a,mat,x+r*(j-1.499)*.437,y+r*(.053-.122*abs(j-1.5)),z,
              .687*r,1.821*r,1.794*r,rx=18-j*11,rz=angle-11+j*7)
    disc(a,mat,x,y+.427*r,z,1.483*r,1.117*r,1.437*r,rz=angle+4)


def whiskers(p,*,beard=0,w=1,mat=None,grin=False):
    mat=mat or p.hair_color
    z=-p.depth
    h=p.head
    for s,_ in SIDES:
        if grin:
            lock(h,mat,[(s*.157,26.277,z-.472),(s*1.361*w,26.389,z-.616),
                        (s*2.323*w,26.114,z-.559),(s*2.654*w,25.436,z-.251)],.657*w,.719,.41)
        else:
            lock(h,mat,[(s*.129,26.076,z-.572),(s*1.23*w,26.072,z-.786),
                        (s*2.333*w,26.324,z-.574),(s*2.618*w,26.847,z-.229)],.784*w,.714,.36)
        if beard:
            x=(p.temple-.391)*s
            strip(h,mat,(x,26.429,-1.626),(x*.884,24.609,-2.407),1.474,2.21)
            lock(h,mat,[(x*.846,25.187,-2.621),(x*.635,24.262,z+.147),
                         (x*.448,23.938-beard*.607,z+.111)],1.876,1.678,.672)
    if beard:
        for j in range(-2,3):
            x=j*.837
            lock(h,mat,[(x,24.791 if grin else 25.168,z-.032),(x*.987,24.064,z-.176),
                        (x*.869,24.033-beard+.211*abs(j),z+.329)],1.237,1.361,.549)


def hoop(a,x,y,z,r=.573):
    bevel(a,'honey',x,y+.631*r,z,.444,.567,.322)
    ring(a,'honey',x,y,z-.131,r,.296,.291,n=7)


def variation(p):
    mat=p.hair_color
    if p.v==1:
        hoop(p.head,p.temple+.118,25.734,-1.681)
        x=p.temple-.571
        lock(p.hair,mat,[(x-.852,30.747,-p.depth),(x,29.561,-p.depth-.507),
                         (x-.271,27.295,-p.depth-.486)],1.221,1.068)
    elif p.v==2:
        for s,_ in SIDES:
            x=s*(p.temple-.446)
            lock(p.hair,mat,[(x,29.544,-p.depth+.116),(x+s*.217,27.162,-p.depth+.094),
                             (x-s*.463,25.618,-p.depth-.308)],.914,.862,.499)
