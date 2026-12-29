"""The Sakura hillside: tea, shrine paper and the smithy."""
from carving import ring as R, cut, bevel, bands, strip
from folk_troupe import disc, mount, line, ring, purse, chart, flare
from folk_faces import profile, variation, bun, lock, hoop, parting
from folk_manners import perform, relative, tween
from folk_motion import matrix, product
from rig_art import SIDES, ZERO, arc

A='kimono'
F='lining'
J='obi'


def petals(a,x,y,z,r,colour='blossom'):
    for j in range(5):
        xx,yy,_=arc(x,y,r*.689,j*72+21,z)
        bevel(a,colour,xx,yy,z,.934*r,1.052*r,.572*r,rz=19+72*j)
    bevel(a,'honey',x,y,z-.331*r,.586*r,.571*r,.283*r,rz=45)


def fold(a,x,y,z,r,cloth,face=1):
    for s,_ in SIDES:
        bevel(a,cloth,x+s*1.614*r,y+.158*r,z,2.613*r,1.972*r,1.271*r,rz=s*19)
        strip(a,cloth,(x+s*.38*r,y-.281*r,z),(x+s*1.412*r,y-3.436*r,z-.134*r),
              .84*r,.834*r,end=(1.181*r,.743*r))
    bevel(a,cloth,x,y,z-.48*face*r,1.286*r,1.336*r,1.157*r,rz=-6)


def wrap(p,mat,lining,*,slim=False,waist=15.841):
    b=p.body
    w=7.356 if slim else 8.332
    depth=4.784 if slim else 5.382
    p.vest(mat,w*.823,w,depth,hip=w*1.143)
    for s,_ in SIDES:
        z=-depth*.5
        strip(b,'flour',(s*w*.257,23.201,z+.643),
              (-s*w*.119,waist+.271,z-.229),1.266,.782)
        strip(b,lining,(s*w*.316,22.962,z+.247),
              (-s*.531,waist+.268,z-.431),.813 if slim else 1.331,.683)
    p.belt(J,waist,w*1.11,depth+1.636,2.634,None)
    bevel(b,lining,0,waist+.113,-.031,w*1.121,.62,depth+1.843)
    fold(p.pack,0,waist,4.384,1.138,J,-1)


def pleats(p,mat,hem,width,depth,waist,fan=0):
    a=p.skirt
    cut(a,mat,R(hem,width,depth,depth*.183,fan,.163,-.058),
        R(waist,7.682,5.437,1.144,0,0))
    for j in range(-3,4):
        x=fan+width*j*.14
        z=-depth*.5+.078*j*j
        cut(a,mat,R(hem-.066*j-.167*(j%2),width*.149,1.374,.247,x,z,-.075),
            R(waist,1.099,.974,.211,.979*j,-2.399+j*j*.051))
        strip(a,mat,(x-.061*width,hem-.065*j,z-.423),
              (.979*j-.452,waist,-2.678+j*j*.067),.511,.636,end=(.219,.361))


def levels(p):
    """A hanging sleeve follows the wrist but still hangs down when
    the wearer turns a teapot, a staff, or an open hand."""
    for a in p.rig.clips.values():
        def orientation(k):
            return {float(t):v for t,v in a.tracks[k]['rotation'].items()}
        body=orientation('body')
        for s,side in SIDES:
            name='drop_'+side
            if name not in p.rig.joints:name='drape_'+side
            if name not in p.rig.joints:continue
            tracks=[orientation(k+'_'+side) for k in ('arm','fore','grip')]
            if name.startswith('drape_'):tracks.pop()
            data={}
            for t in tracks[-1]:
                m=matrix(tween(body,t))
                for track in tracks:m=product(m,matrix(track[t]))
                data[t/a.seconds]=relative(m,matrix((2,tween(body,t)[1]+s*6,s*5)))
            a.rot(name,data)


def drop(p,s,mat,edge,length,w=4.729):
    a=p.grip[s].joint('drop_'+('right' if s>0 else 'left'),0,0,0)
    x=-2.244*s
    cut(a,mat,R(-length,w,3.012,.637,x,1.968,s*.169),
        R(.942,w*.858,3.772,.748,x*.93,1.589))
    strip(a,edge,(x+s*w*.487,-length+.389,.593),(x+s*w*.417,.971,.167),.486,.734)
    strip(a,edge,(x-s*w*.497,-length-.472,.431),(x+s*w*.487,-length+.399,.546),.341,.673)
    strip(a,mat,(x-s*w*.413,-length-.276,1.213),(x-s*w*.472,.491,1.789),
          1.127,2.472,end=(1.031,2.871))
    return a


def teapot(p):
    q=p.grip[1]
    bands(q,['white','milk','white'],R(.437,3.526,3.548,.91),R(1.237,4.993,4.763,1.163),
          R(2.721,5.037,4.788,1.211),R(3.943,3.281,3.141,.834))
    disc(q,'indigo',0,3.93,0,3.641,.271)
    disc(q,'white',0,4.166,0,3.416,.372)
    disc(q,'blue',0,4.534,0,.944,.586)
    strip(q,'milk',(1.789,1.939,-.011),(4.876,3.018,-.211),1.637,1.523,end=(1.311,1.356))
    strip(q,'indigo',(4.523,2.883,-.211),(5.572,3.337,-.211),1.493,1.564)
    ring(q,'indigo',-2.367,2.517,.036,1.316,.507,n=7)
    for j in range(4):
        q.box('blue',-.317+j*.422,1.626+.431*j,-2.389,.573,.567,.212,rz=39)
    line(q,'indigo',[(-1.824,1.367,-2.049),(-.491,1.899,-2.491),(1.181,1.683,-2.387)],.296)
    # Through the pour the bowl leaves its loop at the sash and sits
    # on the opposing palm. At rest that hand remains open to visitors.
    a=p.body.joint('bowl',-3.957,14.391,-4.272)
    disc(a,'blue',-3.957,15.034,-4.272,2.479,1.231)
    disc(a,'milk',-3.957,15.67,-4.272,2.722,.316)
    disc(a,'moss',-3.957,15.884,-4.272,2.299,.157)


def serve(p):
    h=profile(p,7.922,shore=True,mouth='smile',age=True,brow=-11,squint=True,cheek=.889)
    d=p.hair_color
    parting(p,1,drop=.236)
    bun(h,d,2.683,32.353,2.869,2.123,11)
    strip(h,'tea',(5.673,31.743,1.043),(-1.231,32.548,1.893),.648,.691)
    bevel(h,'brass',5.741,31.744,1.057,1.141,.93,1.187,rz=13)
    variation(p)
    for s,_ in SIDES:
        # The tea master wears his hair swept back over his ears,
        # a downturned moustache and a short, bound silver plait.
        lock(h,d,[(s*2.314,30.947,-1.669),(s*4.081,29.441,-2.064),
                  (s*4.137,27.966,-2.448),(s*4.768,27.073,-1.184)],1.817,2.316,.706)
        lock(h,d,[(s*3.534,27.616,-1.854),(s*3.428,26.071,-1.738),
                  (s*3.021,25.126,-1.621)],1.017,1.191,.577)
        lock(h,d,[(s*.114,26.043,-3.714),(s*1.419,26.122,-3.901),
                  (s*2.081,25.789,-3.842),(s*2.517,24.983,-3.246)],.714,.689,.633)
        bevel(h,d,s*1.433,28.993,-3.683,1.452,.516,.417,rz=-s*4)
    q=h.joint('plait',0,24.563,-3.339)
    lock(q,d,[(0,24.684,-3.237),(.293,23.343,-3.417),(.112,21.737,-3.613),
              (.363,19.843,-3.872)],1.649,1.772,.693)
    disc(q,'honey',.117,21.642,-3.647,1.653,.732)
    bevel(q,'gold',.121,21.643,-4.467,.511,.497,.187,rz=42)
    cut(q,d,R(19.146,1.354,1.348,.227,.381,-3.961),
        R(21.271,.773,.928,.241,.206,-3.756))
    p.motion.append(('plait',(-3.612,3.78,4.28),.117))
    wrap(p,A,F,waist=16.066)
    strip(p.body,'chalk',(-1.793,22.936,-2.327),(1.113,18.761,-2.924),1.228,.739)
    strip(p.body,F,(-2.194,22.827,-2.449),(1.831,16.291,-3.382),1.586,.717)
    bevel(p.body,'flour',0,16.447,-.418,8.846,1.637,6.656,rz=3)
    bevel(p.body,'strap',-.091,16.153,-3.871,7.941,.541,.591,rz=3)
    bevel(p.body,'tea',-.411,16.159,-4.126,1.957,1.081,.718,rz=3)
    pleats(p,F,2.951,15.126,9.29,15.414,.186)
    p.trousers('clove',stock='milk',sandals=True)
    a=p.skirt
    cut(a,'flour',R(6.176,8.034,1.147,.237,-.731,-5.046),
        R(16.112,6.416,.798,.166,.072,-3.246))
    ring(a,A,-.994,10.271,-5.384,1.846,.46,n=12)
    strip(a,A,(-.997,8.651,-5.563),(-.942,10.471,-5.513),.327,.41)
    for s,_ in SIDES:
        strip(a,A,(-.986,9.423,-5.571),(-.987+s*.887,10.549,-5.565),.485,.391,end=(.773,.377))
        strip(a,A,(-.987+s*.887,10.549,-5.565),(-.987+s*1.159,11.247,-5.524),.829,.388,end=(.064,.341))
        p.sleeve(s,A,under=A,tip=A,size=1.116)
        p.hand(s,style='palm',size=1.184 if s>0 else 1.398)
        q=drop(p,s,A,'moss',9.237,5.782)
        for j in range(5):
            x,y,z=arc(-s*1.903,-7.228,1.197,j*72,.318)
            strip(q,'copper',(-s*1.943,-7.221,.311),(x,y,z),.692,.396,end=(.132,.146))
    petals(p.body,3.139,20.535,-2.661,1.131,'copper')
    strip(p.body,'strap',(-3.681,16.081,-3.056),(-4.107,14.763,-4.059),.476,.434)
    purse(a,4.883,11.371,-3.678,3.762,4.926,'bark','strap',-6)
    for j in (-1,1):
        strip(a,'straw',(4.816+j*.539,13.138,-4.266),(4.841+j*.851,16.043,-4.383),.381,.519)
    teapot(p)
    work=perform(p,5.14,(11.047,18.841,-4.418,0,1,0),(-11.272,18.616,-3.716,1,62,5),
        body=(-1,6,0),look=(8,12,-1),blink=False,pace=1.214,speed=2.273,phase=.363,
        r={.19:(7.346,18.642,-5.14,3,34,2),.29:(4.093,20.426,-6.229,1,141,1),
           .412:(2.341,20.894,-5.814,0,180,19),.552:(2.394,20.334,-5.696,0,180,28),
           .676:(4.151,19.864,-6.348,0,138,2),.841:(7.449,18.268,-4.836,0,38,2)},
        l={.174:(-3.957,14.003,-4.272,0,0,0),.323:(-3.241,17.108,-5.763,0,0,0),
           .623:(-3.241,17.108,-5.763,0,0,0),.824:(-3.957,14.003,-4.272,0,0,0)},
        watch={.16:(-16,11,4),.32:(-7,9,0),.56:(-13,3,3),.8:(-7,8,0)})
    raised=(.716,3.105,-1.491)
    work.move('bowl',{0:ZERO,.174:ZERO,.323:raised,.623:raised,.824:ZERO,1:ZERO})
    # The drops leave the spout at successive angles of the pour.
    # Before and after a drop its mesh sits inside the cup.
    for j in range(5):
        x=-3.961+j*.041
        y=22.133-j*.317
        t=.414+j*.028
        q=p.body.joint('pour_'+str(j),0,0,0)
        disc(q,'straw',0,0,0,.197,.58,.21)
        cup=(-3.957,15.046,-4.272)
        waiting=(-3.241,18.151,-5.763)
        spout=(x,y,-5.573)
        work.move(q,{0:cup,.174:cup,.323:waiting,t-.0001:waiting,t:spout,
                     t+.017:(x+.036,y-.313,-5.626),t+.039:(x+.126,(y+18.54)*.5,-5.681),
                     t+.071:waiting,.623:waiting,.824:cup,1:cup})
        for clip in p.rig.clips.values():
            if clip is not work:clip.move(q,{0:cup})
    levels(p)
    return p


def shrine_hair(p):
    h=p.head
    d=p.hair_color
    parting(p,-1,height=.233,drop=.059)
    bun(h,d,-4.269,29.554,1.746,2.545,-25)
    for s,_ in SIDES:
        x=3.193*s
        lock(h,d,[(x,29.871,-2.883),(x+s*.281,27.062,-2.791),
                  (x+s*.286,25.172,-3.162),(x+s*.681,21.369,-3.143)],1.611,1.019,.397)
        a=h.joint('locks'+str(s+1),x,27.991,2.169)
        for j in range(3):
            x0=x+s*j*.581
            z=2.749+j*.917
            lock(a,d,[(x0,29.146,z),(x0-.782,25.802-j*.191,z+.817),
                      (x0-3.47,23.712-j*.493,z+1.747),
                      (x0-4.936-j*.887,20.773,z+2.34),
                      (x0-4.252-j,17.276+j*.821,z+3.649)],2.218,2.074,.614)
        p.motion.append((a.name,(4.073,7.26,4.128*s),.327*s))
    for j in range(3):
        petals(h,-2.084-j*1.09,31.337-j*.951,-3.256+j*.32,1.161-j*.127)
    for j in (0,1):
        x=-4.096-j*.977
        q=h.joint('bells'+str(j),x,29.374,-2.412)
        for v in range(4+j):
            bevel(q,'blossom' if v%2 else 'milk',x,29.187-v*.739,-2.713,.493,.81,.527,rz=7*(-1)**v)
        disc(q,'honey',x,26.471-j*.773,-2.716,.619,.817)
        cut(q,'blossom',R(24.782-j*.815,.873,.693,.136,x,-2.816),
            R(26.258-j*.776,.383,.456,.079,x,-2.712))
        p.motion.append((q.name,(4.716,2,6.231),.141*j))
    lock(h,d,[(-3.487,29.049,1.731),(-6.311,27.139,2.811),
              (-8.315,26.717,3.362),(-9.416,24.317,3.644)],1.782,1.837,.771)
    variation(p)


def pine_twigs(q,s,z):
    path=[(-s*.113,-10.387,z),(-s*1.716,-8.943,z),
          (-s*2.971,-6.341,z),(-s*4.311,-4.951,z)]
    line(q,'smoke',path,.223,.269)
    for j,(u,v) in enumerate(((1.41,9.774),(2.966,6.421),(4.117,5.014),(3.757,8.237))):
        petals(q,-u*s,-v,z-.089,.659+j%2*.186)


def purify(p):
    h=profile(p,7.476,shore=True,mouth='laugh',iris='berry',brow=-6,depth=3.247,
              chin=24.017,cheek=.649,gaze=.212,blush='blossom',nose=.407)
    shrine_hair(p)
    wrap(p,A,F,slim=True,waist=17.682)
    pleats(p,F,2.483,15.179,8.894,17.662,.491)
    p.trousers(F,stock='milk',shoe='milk',wrap=F,sandals=True)
    b=p.body
    bevel(b,F,0,17.871,-.684,8.673,2.641,6.468)
    fold(b,2.672,17.603,-4.642,1.358,F)
    strip(b,F,(3.747,17.486,-4.917),(6.277,13.547,-4.893),1.881,.917,end=(2.831,1.197))
    ring(b,'velvet',-.426,17.838,-4.049,.739,.254)
    petals(b,-.411,17.591,-5.733,1.126)
    for j in (0,1):
        x=-.328-j*.784
        strip(p.skirt,'flour',(x,17.147,-5.481),(x-.523,13.971-j*.84,-5.638),.223,.337)
        disc(p.skirt,'blossom',x-.511,13.912-j*.817,-5.638,.449,.772)
        cut(p.skirt,'milk',R(11.487-j*.813,.891,.782,.164,x-.682,-5.666),
            R(13.619-j*.808,.478,.477,.097,x-.51,-5.616))
    for s,_ in SIDES:
        p.sleeve(s,A,under=A,tip=A,edge=A)
        p.hand(s,style='grasp' if s>0 else 'flat',size=1.092 if s>0 else 1.211)
        q=drop(p,s,A,F,11.621,7.097)
        pine_twigs(q,s,.314)
        cut(q,J,R(-13.733 if s>0 else -11.148,3.258,1.293,.236,-s*3.516,3.053,s*.141),
            R(.11,2.471,.933,.176,-s*3.043,2.994))
        strip(q,A,(-s*2.581,-.14,2.13),(-s*4.795,1.611,2.017),
              3.44,2.312,end=(2.735,1.874),lap=.493)
    q=p.grip[1]
    disc(q,'tea',0,2.798,0,.847,13.147)
    disc(q,'honey',0,8.891,0,1.128,.853)
    for s,_ in SIDES:
        a=q.joint('shide'+str(s+1),0,8.311,0)
        for j in range(6):
            x=s*(.736+j*.731+.359*(-1)**j)
            bevel(a,'milk',x,8.261-j*1.097,-.543,.989+j*.144,2.014,.621,rz=s*(43 if j%2 else -26))
        p.motion.append((a.name,(8.643,14.883,7.184*s),.321*s))
    perform(p,4.75,(10.467,23.761,-4.817,-5,1,11),(-11.841,17.147,-3.472,-7,12,-69),
            body=(1,7,-2),look=(6,-23,-2),pace=.967,speed=2.317,phase=.221,
            r={.14:(6.192,24.742,-5.361,-11,-5,-6),.27:(9.247,22.794,-4.743,4,27,-29),
               .405:(3.401,21.456,-7.294,-7,11,19),.56:(8.105,24.632,-5.409,4,-13,-21),
               .73:(4.548,20.717,-5.91,2,-2,11),.85:(6.741,18.638,-6.192,-4,9,-6)},
            l={.28:(-7.511,21.871,-5.44,7,8,-26),.47:(-11.01,20.862,-3.781,-6,-7,-47),
               .69:(-7.438,15.923,-3.722,1,19,-18)},
            watch={.2:(4,25,6),.46:(-3,-32,-3),.59:(3,18,-3),.82:(-17,-3,0)},
            lean={.27:(-2,21,-6),.44:(-4,-15,-3),.58:(-3,18,7),.81:(-11,4,0)})
    levels(p)
    return p


def forge(p):
    h=profile(p,7.573,shore=True,mouth='grin',iris='clove',brow=6,chin=24.017,cheek=.714)
    d=p.hair_color
    bun(h,d,2.611,31.223,3.161,2.566,7)
    parting(p,1,height=.414,drop=.273)
    for s,_ in SIDES:
        hoop(h,s*3.96,25.794,-1.179,.451)
        lock(h,d,[(2.664*s,30.316,-1.981),(3.712*s,29.332,-2.834),
                  (4.629*s,27.761,-2.981),(4.137*s,26.332,-3.278)],1.588,1.697,.467)
        lock(h,d,[(3.114*s,30.224,-2.084),(5.137*s,29.739,-2.771),
                  (5.771*s,28.847,-2.664),(5.614*s,28.211,-2.813)],1.387,1.223,.447)
    for j in range(4):
        x=4.216+j*.746
        lock(h,d,[(2.697,31.622,2.418),(x,30.73,2.746+j*.722),
                  (x+1.913,29.937-j*.589,3.169),(x+.777,27.473-j*.958,2.513-j*.539)],
             1.859,2.011,.793)
    variation(p)
    disc(h,'chalk',0,30.634,-.591,8.792,1.026,8.727,rz=-7)
    strip(h,'milk',(-4.122,30.921,-3.381),(2.538,30.78,-4.211),.668,.819)
    for j in range(2):
        strip(h,'flour',(-3.612,30.956,-2.444),(-4.724-j*.841,32.944-j*.977,-2.111),
              .417,.611,end=(1.043,.738))
    p.vest('skin',7.314,8.613,5.356)
    b=p.body
    cut(b,A,R(15.81,8.116,5.747,1.127,0,-.017),R(21.214,8.631,6.077,1.339,0,-.193))
    for s,_ in SIDES:
        strip(b,A,(s*3.319,23.113,-1.847),(-s*.314,16.034,-3.416),1.728,.761)
        strip(b,A,(s*3.291,23.057,-1.873),(s*3.217,20.76,2.691),1.641,.84)
        p.sleeve(s,'skin',rolled=s==1,edge='chalk' if s==1 else None,cuff='night',size=1.067)
        p.hand(s,'clove',size=1.224)
        strip(b,'shade',(s*3.041,22.591,-2.484),(s*1.694,19.613,-3.231),.914,.583)
        bevel(b,'smoke',s*2.523,21.714,-3.081,.879,.864,.457,rz=-s*12)
    p.trousers(A,shoe='tea',stock='skin',wrap='clove',sandals=True,flare=1.197)
    for s,_ in SIDES:
        bevel(p.shins[s],A,p.hips*s,5.362,0,4.659,2.674,4.963)
        bevel(p.shins[s],'night',p.hips*s,4.451,0,4.688,.427,5.046)
    flare(p.skirt,A,5.207,12.591,8.174,16.741,8.361,5.164,slope=.025)
    p.belt('clove',16.417,9.057,6.041,2.621,None)
    bevel(b,A,0,17.961,.128,8.963,1.223,6.681,rz=4)
    bevel(b,'chalk',0,16.381,-.414,9.311,1.223,6.417,rz=4)
    fold(b,1.154,16.419,-3.911,.826,'chalk')
    for s,_ in SIDES:
        strip(p.skirt,'chalk',(1.376+s*.421,16.443,-3.426),
              (1.641+s*.934,11.732,-4.296),.68,.512,end=(1.182,.736))
    for j in (0,1):
        for k in (0,1):
            ring(p.skirt,'mist',-2.391+j*3.278,5.402+.979*j,-4.242-j*.137,
                 1.677+k*1.117,.702,.437,n=7,start=6,stop=171)
    for j in range(3):
        x=5.147+j*.951
        strip(p.skirt,'iron',(x,12.893,-1.956+j*.581),(x+.551,6.728-j*.353,-2.546+j*.536),.576,.716)
        ring(p.skirt,'iron',x,13.262+j*.126,-1.813+j*.563,.663,.431,.543,n=7)
    strip(p.skirt,'strap',(4.329,15.914,-1.724),(7.241,12.964,-.612),.782,.714)
    bevel(p.body,A,0,21.182,-1.464,6.815,.726,3.781,rz=-3)
    a=p.grip[-1]
    disc(a,'bark',0,2.937,0,1.077,11.54)
    disc(a,'tea',0,-2.441,0,1.344,.684)
    bevel(a,'ink',0,7.217,0,5.941,2.784,2.922)
    bevel(a,'raven',0,7.281,0,1.386,3.011,3.172)
    for s,_ in SIDES:
        bevel(a,'coal',s*2.614,7.199,.012,1.311,2.978,3.178)
    perform(p,3.87,(5.581,15.936,-3.493,7,9,27,1.827,.394,.611),
            (-9.883,20.517,-4.124,-7,5,21),body=(1,9,0),look=(1,11,2),
            pace=.937,speed=3.527,phase=.097,heavy=(-1,),
            l={.15:(-7.643,23.873,-4.572,16,4,31),.22:(-6.137,26.738,-3.433,31,17,17),
               .29:(-4.266,15.753,-7.262,-101,-8,13),.34:(-4.542,17.284,-7.398,-81,7,9),
               .49:(-6.944,23.938,-4.393,11,21,17),.563:(-6.116,25.22,-4.378,23,14,13),
               .618:(-4.486,15.814,-6.769,-101,-8,13),.663:(-4.633,17.074,-7.41,-84,-11,9),
               .78:(-7.194,19.667,-5.52,-14,-14,7)},
            r={.22:(5.224,16.641,-4.978,18,14,28),.33:(7.931,14.594,-3.261,11,-12,16),
               .62:(7.832,14.381,-3.823,6,-9,2)},
            lean={.2:(7,-15,-4),.29:(-19,12,8),.34:(-13,11,4),.51:(4,-17,-6),
                  .616:(-19,11,6),.76:(-6,8,-2)},
            watch={.2:(-19,-9,3),.3:(-5,1,8),.52:(-18,4,-4),.66:(-6,-9,4),.8:(-8,3,-6)})
    return p
