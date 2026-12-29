"""The two court pupils' loose lengths, combs and brocade.

The high tie follows the head. The bend below it and the parted ends
trail on their own hinges. Nothing here steers a grip, ankle or blade.
"""
from math import pi, sin
from carving import strip, bevel, ring as R, cut
from sect_court_stitch import C, M, SHADE, RIM, LINEN, lozenge


def glazes(p):
    # Warm highlights travel along the folds. Keep the chosen hair dye,
    # even when this school has a copper or silver haired inner student.
    for name,lines in (
        ('silk_comb',('2233332211','2333222221','2332223221','2322223221',
                      '2322212221','2222212221','1222112221','1221122221',
                      '1221122221','1221122321','1221122221','1211122221')),
        ('silk_arc',('1112221111','1222233221','2222333222','2233332222',
                     '2232222211','2221222211','2211122211','2111122211')),
        ('silk_back',('1222232221','1222232221','1221223221','2221123221',
                      '2322122321','2322112321','1222112221','1222211221',
                      '1122211221','1122211221','1122111221','1111111221'))):
        p.rig.texture(name,len(lines[0]),len(lines),
                      lambda x,y,v=lines:('locks',int(v[y][x])))
    def foil(x,y):
        edge=min(x,8-x)
        if edge==0:return 'shadowgold',3
        if x==2 and y>3 or x==4 and y<=3:return RIM,4
        if x==6 and y>=3:return M,2
        return M,3 if y>2 else 2
    p.rig.texture('silk_foil',9,13,foil)


def feather(a,x,y,z,s,size=1,diadem=False):
    """Layer blunt gold vanes with upturned tips and a hollow at the quill."""
    def pt(u,v,depth):
        return x+s*u*size,y+v*size,z+depth*size
    rays=((3.81,2.31,1.25),(4.414,1.04,1.32),(3.911,-.25,1.27),
          (2.77,-1.096,1.08),(1.526,-1.537,.926))
    for j,(dx,dy,breadth) in enumerate(rays):
        if diadem and j==4:break
        d=.26-.166*j
        w=breadth*size
        root=pt(.15,.07,d)
        elbow=pt(.61*dx,.46*dy-.088*j,d-.046)
        tip=pt(dx,dy,d+.13)
        strip(a,M,root,elbow,.68*w,.73*w,end=(w,.57*w),
              lap=.253*w,north='silk_foil',south='silk_foil')
        strip(a,RIM,elbow,tip,w,.57*w,end=(.108*w,.154*w),
              lap=.16*w,north='silk_foil',south='silk_foil')
        # Fine centre vein with an exposed amber underside.
        a.beam('shadowgold',pt(.43,-.105,d-.317),pt(.674*dx,.421*dy-.088*j,d-.337),.161*w,.122*w)
    lozenge(a,x,y,z-.39*size,1.054*size)


def stream(a,ink,path):
    """Joined narrowing sections. Most of a lock is one continuous
    folded surface, with the last section recurving into a fine point."""
    for p,q in zip(path,path[1:]):
        x,y,z,w,d=p
        u,v,r,k,l=q
        if abs(v-y)<max(abs(u-x),abs(r-z))*.675:
            strip(a,ink,p[:3],q[:3],w,d,end=(k,l),lap=.37*min(w,k),
                  north='silk_arc' if ink=='locks' else ink,
                  south='silk_back' if ink=='locks' else ink)
        else:
            top=R(y,w,d,min(w,d)*.23,x,z)
            bottom=R(v,k,l,min(k,l)*.23,u,r)
            cut(a,ink,*sorted((top,bottom)),north='silk_comb' if ink=='locks' else ink,
                south='silk_back' if ink=='locks' else ink)


def trailing(p):
    """Low field knot. Short strands sit on the collar, the tied one
    crosses behind the moving shoulder before it fans away."""
    glazes(p)
    a=p.head.joint('fall',0,31.35,3.692)
    for k in (-1,0,1):
        strip(a,'locks' if k!=-1 else 'raven_trim',(1.271*k,31.774,3.12),
              (1.682*k+.52,27.873,4.427+.37*k),1.531,1.841,
              end=(2.061,1.938),north='silk_comb',south='silk_back')
    b=a.joint('silk_stream',1.133,27.94,4.68)
    for k in (-1,0,1):
        x=1.489*k
        z=.442*k
        stream(b,'locks' if k!=0 else 'raven_trim',(
            (.466+x,28.717,4.373+z,1.753,1.874),
            (1.348+x,26.571,4.972+z,1.858,2.081),
            (3.936+x,24.857+.241*k,5.61+z,1.937,1.825),
            (6.245+.781*x,23.859+.49*k,6.144+z,1.054,1.37),
            (7.846+.64*x,22.665+.41*k,6.884+z,.287,.566)))
    stream(b,'locks',(
        (.84,28.615,5.373,1.43,1.072),(2.482,26.441,5.815,1.241,1.2),
        (5.684,26.394,5.718,1.297,1.14),(8.98,26.037,5.587,1.002,.969),
        (9.521,24.318,5.839,.489,.758),(9.433,23.733,6.012,.273,.346)))
    bevel(b,M,9.371,24.814,5.758,.969,.438,1.102,rz=14)
    strip(b,'strand',(2.719,27.007,5.113),(6.133,26.693,5.058),.34,.256,end=(.18,.18))
    p.motion.append(('fall',(7,7,6),.23))
    return a


def crest(p):
    """A high bound loop and overlapping, irregular locks. From the back
    the short curl opens towards the nape, the outside one curls in."""
    glazes(p)
    a=p.head.joint('fall',1.547,33.959,2.68)
    b=a.joint('silk_stream',6.765,33.076,5.961)
    c=b.joint('silk_tip',7.815,25.051,7.12)
    for k in range(3):
        s=k-1
        u=1.294*s
        ink='raven_trim' if k==1 else 'locks'
        stream(a,ink,(
            (1.29+.542*s,33.467,2.93+u,1.66,1.77),
            (2.588+.697*s,35.437+.136*s,3.783+u,2.037,1.981),
            (4.477+.526*s,36.184-.2*s,4.785+u,1.932,2.046),
            (6.089+.44*s,35.813-.3*s,5.473+u,2.17,2.122),
            (6.895+.51*s,34.314-.23*s,5.954+u,2.267,2.124),
            (6.997+.692*s,32.326,6.08+u,2.036,2.01)))
    stream(a,'locks',(
        (1.57,34.672,2.339,1.41,1.681),(3.221,35.422,2.601,1.819,1.568),
        (5.027,35.189,3.235,1.723,1.417),(6.392,34.241,4.126,1.262,1.368),
        (6.265,32.105,4.477,.796,1.023)))
    stream(b,'locks',(
        (6.131,33.29,4.721,1.861,1.92),(5.962,30.979,4.811,2.096,2.163),
        (6.488,28.532,5.009,1.861,2.225),(6.006,26.18,5.293,1.872,2.063),
        (6.446,24.226,5.886,1.652,1.835)))
    stream(b,'raven_trim',(
        (6.783,33.472,6.11,2.016,2.163),(7.632,30.513,6.466,2.468,2.752),
        (7.341,27.891,6.516,2.591,2.637),(7.688,25.421,7.136,2.31,2.794),
        (8.047,24.044,7.165,2.173,2.634)))
    stream(b,'locks',(
        (7.507,33.076,7.32,1.938,2.087),(8.18,31.626,7.919,2.262,2.187),
        (8.177,28.741,8.053,2.095,1.729),(9.731,26.425,8.189,1.686,1.644),
        (9.848,23.947,8.602,1.894,1.64)))
    # Looser strands cross the heavy lengths independently. The two
    # negative spaces between the tips are visible from opposite sides.
    stream(b,'locks',(
        (7.336,33.371,7.813,1.181,1.334),(7.336,31.485,9.097,1.113,1.071),
        (6.734,28.616,8.952,.996,.862),(5.743,26.779,8.202,.688,.793),
        (4.908,25.836,7.291,.256,.277)))
    stream(b,'locks',(
        (6.761,32.999,5.513,.821,1.271),(7.896,31.479,5.031,1.242,.991),
        (8.137,28.747,5.523,1.614,.847),(9.571,26.656,5.584,1.37,.926),
        (9.528,24.748,5.486,.724,.911),(8.757,23.721,5.941,.182,.363)))
    stream(c,'locks',(
        (6.289,25.362,5.736,1.746,1.89),(6.847,23.101,5.369,1.852,1.836),
        (6.563,21.464,5.943,1.671,1.783),(5.792,19.98,6.243,1.743,1.652),
        (6.116,17.532,6.54,1.474,1.761),(5.884,15.854,7.062,.976,1.411),
        (4.666,15.326,7.231,.348,.498)))
    stream(c,'raven_trim',(
        (7.812,25.083,7.17,2.078,2.554),(7.782,22.873,7.383,2.124,2.294),
        (7.536,20.263,7.888,1.982,2.121),(8.098,18.064,8.061,1.964,2.211),
        (7.525,16.194,8.33,1.435,1.969),(6.065,15.212,8.708,1.082,1.387),
        (4.619,15.716,8.894,.281,.637)))
    stream(c,'locks',(
        (9.944,25.157,8.549,1.972,1.721),(10.483,23.106,8.967,1.817,1.611),
        (9.857,20.873,9.681,1.846,1.648),(8.351,19.41,9.776,1.748,1.416),
        (8.426,17.559,9.391,1.201,.997),(7.194,15.96,9.42,.733,.713),
        (6.089,15.867,9.242,.274,.422)))
    stream(c,'locks',(
        (9.767,25.216,7.863,.94,1.326),(10.748,23.559,7.239,1.331,1.571),
        (11.946,22.3,7.927,1.278,1.341),(12.029,20.752,8.437,1.218,1.348),
        (10.19,19.804,8.518,.923,1.129),(9.063,20.661,8.529,.31,.638)))
    stream(c,'locks',(
        (7.435,25.413,8.16,1.533,1.257),(6.977,22.757,9.777,1.387,1.335),
        (7.113,20.285,10.211,1.144,1.432),(6.248,18.417,9.617,.694,1.16),
        (5.149,17.862,8.843,.23,.394)))
    return a


def thin(paths,error):
    """Drop redundant samples measured against the actual time axis.
    A constant track needs only its opening mark."""
    rows=sorted(paths.items())
    out=dict((rows[0],))
    def keep(first,last):
        a,start=rows[first]
        b,end=rows[last]
        split=None
        worst=error
        for k in range(first+1,last):
            t,value=rows[k]
            u=(t-a)/(b-a)
            diff=max(abs(v-(x+(y-x)*u)) for x,y,v in zip(start,end,value))
            if diff>worst:
                worst=diff
                split=k
        if split is not None:
            keep(first,split)
            keep(split,last)
        else:out[b]=end
    if all(max(abs(i-j) for i,j in zip(v,rows[0][1]))<error*.1 for t,v in rows[1:]):return out
    keep(0,len(rows)-1)
    return out


def motion(clip,name,i):
    """Bake the delay into the shared house clip. The previous release
    pitched the entire loop by the same angle as the cape. Hold the comb
    at the temple and let the free lengths respond to the actual turn."""
    from folk_motion import matrix, product
    from sect_court_pose import sample, local
    def limit(val,low,high):return max(low,min(high,val))
    if name=='sleep':
        # Laid out over the pillow, not hanging down through the bed.
        clip.tracks.get('fall',{}).pop('rotation',None)
        clip.sway('fall',(.69,.52,.57),.37,(8,16,2))
        clip.sway('silk_stream',(.73,.87,.61),.21,(3,12,21 if i==13 else 3))
        if i==13:clip.sway('silk_tip',(.72,.51,.51),.14,(0,-4,-13))
        return
    times={0.,clip.seconds}
    for joint in ('body','head','fall','root'):
        for v in clip.tracks.get(joint,{}).values():
            times.update(float(t) for t in v)
    form=name.startswith('form_')
    seated=name in ('vigil','doze')
    running=name in ('pursue','amble','walk','laden','porter')
    if form:
        times.update(min(clip.seconds,t+.16) for t in tuple(times))
    paths={'fall':{},'silk_stream':{}}
    if i==13:paths['silk_tip']={}
    def velocity(t,delay):
        prev=t-delay
        if prev<0:prev=prev+clip.seconds if clip.data['loop'] else 0
        r=sample(clip,'body',prev)
        dx,_,dz=sample(clip,'root',prev,'position')
        return limit(r[1]-yaw,-38,38),limit(dx-x,-2.1,2.1),limit(dz-z,-3.6,3.6)
    for t in sorted(times):
        u=limit(t/clip.seconds,0,1)
        pitch,yaw,bank=sample(clip,'body',t)
        hp,hy,hb=sample(clip,'head',t)
        x,_,z=sample(clip,'root',t,'position')
        scalp=product(matrix((pitch,yaw,bank)),matrix((hp,hy,hb)))
        dt,dx,dz=velocity(t,.154)
        delay,lateral,trail=velocity(t,.337)
        wind=sin(2*pi*(u+.116))
        breeze=sin(2*pi*(u-.117))
        bound=limit(pitch+hp,-28,18)
        turn=limit(yaw+hy,-32,32)
        sway=limit(bank+hb,-14,14)
        # Root stays above the pin. The crest has very little travel.
        loop=matrix((bound*.37+wind*1.2,max(-5,turn*.63+2.9+wind*2.4),sway*.31+2*breeze))
        paths['fall'][u]=local(scalp,loop)
        speed=19 if name=='pursue' else 6 if running else 9 if seated else 0
        bend=bound*.35-3.6-speed-4*dz-1.17*wind
        if form and i==13:
            bend+=min(0,sample(clip,'fall',t)[0]*.46)
        if i==13:bend-=max(0,(turn-13)*.46)
        twist=turn*.3+dt*.13+3.7*breeze
        bank=3.21+dx*2.14+dt*.066+wind*2.58-min(0,turn)*.18
        if i==12:
            bend-=2.9
            bank+=6.38
        body=matrix((limit(bend,-34,3),limit(twist,-13,19),limit(bank,-3,15)))
        paths['silk_stream'][u]=local(loop,body)
        if i==13:
            # Different response to translation and to left/right turns.
            # Constrain the join so the loose curl stays in the bundle.
            angle=limit((dz-trail)*2.9+4*breeze,-10,10)
            soft=limit((delay-dt)*.17+wind*3.37,-8,8)
            toss=limit((lateral-dx)*2.4+delay*.087+breeze*3.17,-9,9)
            paths['silk_tip'][u]=angle,soft,toss
    for joint,frames in paths.items():
        clip.tracks.get(joint,{}).pop('rotation',None)
        clip.rot(joint,thin(frames,.18))


def brocade(p):
    """Weave the long returning tail, body, neck, upward feathers and
    triple train on a square chart. The reverse shows the actual school."""
    gold=set()
    def line(*marks):
        for (x,y,width),(a,b,radius) in zip(marks,marks[1:]):
            steps=max(abs(x-a),abs(y-b))*3
            for k in range(steps+1):
                u=k/steps
                xx,yy=x+u*(a-x),y+u*(b-y)
                r=width+u*(radius-width)
                for i in range(round(xx)-2,round(xx)+3):
                    for j in range(round(yy)-2,round(yy)+3):
                        if (i-xx)**2+(j-yy)**2<=r*r:gold.add((i,j))
    # S-neck, curved bill, comb and the two narrow legs.
    line((18,21,.38),(21,18,1.34),(24,16,2.11),(26,15,1.37),
         (26,13,1.07),(24,12,1.19),(23,11,.47))
    line((24,12,.61),(27,12,.8),(28,13,.53))
    line((26,12,.39),(28,11,.65),(29,8,.47))
    line((25,16,.92),(25,19,.88),(24,21,.77),(22,22,.42))
    line((21,18,.73),(20,22,.61),(18,24,.76),(17,24,.38))
    # Turn the upper wing back into the sun in four strokes.
    line((23,16,.71),(20,14,1.15),(19,11,1.14),(20,8,1.03),(24,4,.93),(25,1,.48))
    line((21,12,.6),(23,9,.92),(26,7,.62),(27,5,.49))
    line((20,15,.71),(16,12,1.35),(16,9,.89),(17,6,.5))
    line((20,17,.92),(15,15,1.15),(13,12,.95),(13,10,.48))
    line((21,18,.69),(16,18,1.06),(12,17,.85),(11,15,.38))
    # Three swept ribbons, with a single folded tip on the top one.
    line((21,18,.78),(16,21,1.13),(12,21,.89),(9,20,.96),(7,21,.39))
    line((19,19,.74),(14,23,1.14),(9,24,1.24),(5,25,.96),(3,24,.4))
    line((18,20,.67),(12,26,1.19),(8,27,1.43),(5,29,.75),(2,29,.44))
    line((16,23,.54),(15,26,.88),(13,28,.46))
    def stitches(x,y):
        if (x,y) in gold:
            if (x,y-1) not in gold:return M,4
            return M,2 if (x,y+1) not in gold else 3
        if (x-1,y-1) in gold:return 'shadowgold',2
        return C,1 if x<3 or x in (15,16,17) else 3 if x in (6,7,19) else 2
    p.rig.texture('court_flight',32,32,stitches)
    p.rig.texture('court_answer',32,32,lambda x,y:stitches(31-x,y))
    def edging(x,y):
        d=x%12
        if y<1:return M,4
        if y==5:return 'shadowgold',2
        if y==4 or y==2 and 3<=d<=7 or d==8 and y>1:return M,2
        return M,3
    p.rig.texture('court_edge',36,6,edging)
    def drape(x,y):
        d=(x+y//14)%18
        if d in (0,16,17):return SHADE,2
        if d in (1,2,6,7,8,11):return C,1
        return C,3 if d in (4,13) else 2
    p.rig.texture('court_reverse',18,28,drape)


def mantle(p):
    b=p.cape
    # Raised back yoke slopes below the nape. A crest woven in a deep
    # pleat shows the visitor which house the wearer belongs to.
    cut(b,SHADE,R(15.974,6.57,.716,.142,0,4.871),R(23.379,4.904,.728,.133,0,2.918))
    cut(b,C,R(16.437,5.818,.519,.124,0,5.081),R(22.756,4.309,.493,.119,0,3.373),south='crest')
    for s in (-1,1):
        strip(b,M,(s*2.119,22.653,3.567),(s*2.941,16.434,5.328),.224,.296)
        strip(b,RIM,(s*2.941,16.434,5.328),(0,15.339,5.388),.217,.312)
        strip(b,M,(s*9.641,2.773,6.129),(s*3.66,22.941,2.597),.342,.349)
        strip(b,M,(s*.857,1.644,6.282),(s*.449,21.962,3.06),.296,.354)
        cut(b,C,R(2.194,7.838,.41,.094,s*5.326,6.329,s*.138),
            R(10.322,5.483,.453,.099,s*3.992,4.978),south='court_flight' if s<0 else 'court_answer')
        strip(b,RIM,(s*.97,1.749,6.441),(s*9.64,2.951,6.441),.322,.246)
    lozenge(b,0,15.193,5.219,1.149)
    # Ground-level side return. The inner border turns in twice before
    # it climbs the placket. Keep it inside the paired fit's envelope.
    a=p.rig.joints['silk_front']
    for s in (-1,1):
        strip(a,M,(s*2.469,1.012,-5.078),(s*2.482,2.117,-5.083),.27,.323)
        strip(a,M,(s*2.469,1.012,-5.089),(s*4.056,1.031,-5.111),.247,.302)
    cut(a,M,R(1.847,1.24,.357,.084,10.798,-5.263,-.203),
        R(2.679,1.182,.351,.079,10.694,-5.148,-.194),north='court_edge')
    cut(a,C,R(2.061,.51,.22,.048,10.819,-5.541,-.187),
        R(2.44,.461,.255,.061,10.757,-5.499,-.198))


def forecast(clip,name):
    """Read the ankle marks that the shared stride pass is going to use.
    The authored leg and hand tracks remain the stride pass's to write."""
    from copy import deepcopy
    from types import SimpleNamespace
    from rig_art import Clip
    from sect_stride import follow
    keys=('root','leg_right','leg_left','shin_left','shin_right')
    draft=Clip(clip.rig,clip.seconds,clip.data['loop'])
    draft.tracks.update({k:deepcopy(clip.tracks[k]) for k in keys if k in clip.tracks})
    follow(SimpleNamespace(rig=SimpleNamespace(clips={name:draft})),13)
    return draft


def pleats(clip,name):
    """Open the front of the train over the advancing knee. The trailing
    foot draws out a second fold, independently of the front. No per-tick
    work or extra state on the client or server."""
    from math import atan2, degrees
    from folk_motion import matrix, product
    from sect_anatomy import HINGE, HIP, HIGH, KNEE, BOOT, transpose
    from sect_court_pose import sample, local, mul, sub, plus
    if name in ('sleep','doze','vigil'):return
    draft=forecast(clip,name)
    times={0.,clip.seconds}
    for source,names in ((clip,('body','hem','cape')),(draft,('root','leg_right','leg_left'))):
        for joint in names:
            for keys in source.tracks.get(joint,{}).values():
                times.update(float(k) for k in keys)
    # Blends at the heel plant must have the same clearance as the keys.
    marks=sorted(times)
    for a,b in zip(marks,marks[1:]):
        if b-a>.19:times.add((a+b)*.5)
    knots={}
    limbs={}
    angle={}
    low={}
    for t in sorted(times):
        u=max(0,min(1,t/clip.seconds))
        lift=sample(draft,'root',t,'position')[1]
        pitch,yaw,roll=sample(clip,'body',t)
        body=matrix((pitch,yaw,roll))
        pivot=plus((0,HINGE,0),mul(body,(0,17.52-HINGE,0)))
        turn=yaw*.23+2.9*sin(2*pi*(u+.312)) if name!='at_ease' else yaw*.58
        world=matrix((0,turn,0))
        rise=max(0,17.68-lift-pivot[1])
        pivot=plus(pivot,(0,rise,0))
        front=rear=0
        for side,part in ((1,'right'),(-1,'left')):
            hip=(side*HIP,HIGH,0)
            leg=matrix(sample(draft,'leg_'+part,t))
            shin=product(leg,matrix(sample(draft,'shin_'+part,t)))
            knee=plus(hip,mul(leg,(0,KNEE-HIGH,0)))
            foot=plus(knee,mul(shin,(0,BOOT-KNEE,0)))
            for point,size,tip in ((knee,2.327,2.07),(foot,1.497,1.423)):
                x,y,z=mul(transpose(world),sub(point,pivot))
                under=max(1,-y)
                # Allow the brass toe to peep below the white fold. The
                # broad knee needs more room than the heel behind it.
                front=max(front,degrees(atan2(-z+size-2.21,under))-5.6)
                rear=max(rear,degrees(atan2(z+tip-1.932,under))-11.86)
        angle[t]=min(39,front),min(29,rear)
        limbs[t]=body,world,turn,pivot,lift
        low[t]=rise
    def peak(bank,t,index=None):
        # Ease the change either side of maximum extension. Restrict the
        # lookahead so a quiet arm does not make a moving skirt.
        values=[]
        for k,value in bank.items():
            d=abs(t-k)
            if clip.data['loop']:d=min(d,abs(d-clip.seconds))
            if d<.17:
                values.append((value if index is None else value[index])*(1-(d/.17)**2))
        return max(values)
    tracks={k:{} for k in ('silk_front','silk_back','hem','cape','pendant','silk_knot')}
    lifts={}
    for t in sorted(times):
        u=max(0,min(1,t/clip.seconds))
        body,world,turn,pivot,lift=limbs[t]
        front=peak(angle,t,0)
        rear=peak(angle,t,1)
        fan=sin(2*pi*(u-.13))
        rise=peak(low,t)
        # The two pleats open about different points at the belt.
        tracks['silk_front'][u]=(front,0,0)
        tracks['silk_back'][u]=(-rear,0,0)
        tracks['hem'][u]=local(body,world)
        lifts[u]=mul(transpose(body),(0,rise,0))
        drift=sample(clip,'cape',t)
        flare=min(37,max(9+rear*.81,-drift[0]*.71,8+rise*8.7))
        if name=='at_ease':flare=12+2.9*fan
        tracks['cape'][u]=local(body,matrix((-flare,turn+drift[1]*.28,drift[2]*.32)))
        # The free end hangs from the *moved* pendant. Pulling the dress
        # over a knee should not leave two disconnected pieces of cord.
        upper=matrix((min(44,front*1.13+6+2.7*fan),turn,1.17*fan))
        lower=matrix((min(42,front*.96+4+4.1*fan),turn+fan*2,2.6*fan))
        tracks['pendant'][u]=local(body,upper)
        tracks['silk_knot'][u]=local(body,lower)
        span=(-.397,-5.424,-.988)
        knots[u]=sub(mul(transpose(body),mul(upper,span)),span)
    for part,keys in tracks.items():
        clip.tracks.get(part,{}).pop('rotation',None)
        clip.rot(part,thin(keys,.09 if part in ('hem','pendant','silk_knot') else .21))
    clip.move('hem',thin(lifts,.017))
    clip.move('silk_knot',thin(knots,.012))


def neckline(p):
    """A turned collar, the narrow cloud-work above it and a double
    belt clasp. The hidden layer crosses underneath the left lapel."""
    a=p.trim
    cut(a,SHADE,R(22.19,4.217,1.164,.25,0,-1.687),
        R(24.944,3.022,2.625,.521,0,-.446))
    for s in (-1,1):
        strip(a,LINEN,(s*1.299,25.253,.69),(s*1.631,24.794,-1.471),
              .941,.823,end=(.74,.763),lap=.296)
        strip(a,LINEN,(s*1.631,24.794,-1.471),(-s*.184,22.311,-2.194),
              .84,.659,end=(.831,.744),lap=.278)
        strip(a,C,(s*1.971,24.588,-1.835),(-s*.11,21.872,-2.581),
              .87,.648,end=(.962,.653),lap=.087)
        strip(a,M,(s*1.855,24.721,-2.169),(-s*.377,21.91,-2.866),
              .21,.27,end=(.187,.21),lap=.217)
        # The clasp has a curled wing on either side of the garnet.
        strip(a,M,(s*.311-.412,19.283,-2.671),(s*1.944-.412,19.588,-2.318),
              .686,.469,end=(.21,.397),lap=.073)
        strip(a,RIM,(s*.394-.412,18.824,-2.727),(s*1.749-.412,18.309,-2.641),
              .341,.38,end=(.167,.298),lap=.123)
    lozenge(a,-.39,19.344,-2.859,1.478)
