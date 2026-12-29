"""Objects that occupy a pupil's hands, and the habits of those hands."""
from carving import ring as R,cut,bands,bevel,strip
from sect_art import C,M,Y
from folk_art import HAND as X
from sect_anatomy import swatch, set_pose

# Body, gaze, step, then the two wrist sockets, outward elbow hints,
# tool directions and closed-hand orientations in the torso frame.
POSES={
    1:((.516,13.479,-1.013),(-1.39,-.673,-3.167),(4.832,12.351,3.124),
       ((-.154,18.939,-5.592),(1,-.048,.239),(-23,0,36),(2,-23,-78)),
       ((-1.716,19.738,-6.162),(-.91,-.739,.316),(0,0,0),(5,4,73))),
    2:((1.217,21.784,1.189),(-2.174,-10.826,-12.576),(8.583,12.097,3.218),
       ((1.446,15.783,-5.344),(1,-.129,.291),(0,-8,0),(3,36,-47)),
       ((-6.192,15.454,-5.104),(-.793,-.704,.326),(0,0,0),(15,19,14))),
    3:((2.104,17.946,-1.217),(-.377,3.598,1.913),(11.663,17.92,4.164),
       ((8.461,14.696,-.389),(.407,-1,.681),(-176,-3,25.411),(7,-11,19)),
       ((-5.848,14.092,-1.318),(-.414,-1,.517),(0,0,0),(3,13,-13))),
    4:((1.181,15.419,-3.937),(1.956,8.966,10.392),(11.961,23.8,4.381),
       ((7.253,14.623,-1.213),(1.23,0,.326),(0,0,0),(9,-20,-19)),
       ((-7.293,14.184,-.641),(-1.619,0,.334),(0,0,0),(13,13,-11))),
    5:((.781,10.621,1.239),(-2.013,6.872,4.979),(13.673,19.276,4.687),
       ((7.768,14.416,-1.147),(.423,-1,.314),(0,0,0),(11,-18,7)),
       ((-7.414,28.29,3.234),(-1,-1.17,-.743),(26,-4,-115.11),(-12,-18,-61))),
    6:((-.916,-7.342,-2.09),(3.193,-8.612,-11.003),(5.765,7.747,3.339),
       ((3.564,16.181,-3.828),(.727,-1,.087),(0,0,0),(32,-21,-23)),
       ((-4.588,14.177,-2.644),(-.209,-1,.411),(0,0,0),(28,5,12))),
    7:((1.713,24.117,-.836),(-1.672,-6.072,5.37),(5.141,8.741,2.466),
       ((-2.424,19.193,-5.328),(1,-.613,.277),(0,0,0),(6,11,-83)),
       ((-3.438,19.292,-4.672),(-.341,-1,.271),(-3,-15,0),(-14,31,57))),
    8:((1.033,25.883,-.543),(-2.414,-8.827,4.712),(7.461,17.448,2.631),
       ((-1.274,21.445,-6.117),(1,-.264,.593),(.413,-17,.831),(-4,11,-74)),
       ((-6.544,17.972,-6.55),(-.689,-1,.239),(0,0,0),(24,31,24))),
    9:((1.519,-6.213,-2.417),(1.613,-1.417,-9.198),(10.128,15.135,2.691),
       ((5.621,13.919,-1.582),(.721,-1,.648),(147.7,7,35.15),(4,-21,-23)),
       ((-4.869,14.126,-.921),(-.666,-1,.618),(0,0,0),(1.69,20,-8))),
    10:((1.719,17.721,-1.657),(4.243,-3.992,4.236),(12.176,15.472,3.728),
        ((3.268,17.225,-2.943),(1,-.024,.511),(0,0,0),(27,-12,-77)),
        ((-3.997,23.813,-3.822),(-.537,-1,.426),(-2,-18.342,1.146),(-4,19,47))),
    11:((1.211,23.619,-.947),(-1.884,-5.198,-8.211),(7.441,12.963,3.221),
        ((-.28,19.061,-6.437),(1,-.601,.449),(-4,-14.27,19.131),(7,16,-66)),
        ((-2.741,18.924,-3.161),(-.737,-1,.423),(0,0,0),(14,5,54))),

}


def scroll(p):
    a=p.rig.joints['kit_roll']
    a.boxes.clear()
    z=.493
    bevel(a,'laces',X,Y+2.429,z,2.137,7.674,2.213,.441)
    # Waxed closure on the lower third of the manuscript and an
    # open edge which follows the actual bevel around the roll.
    bevel(a,'solewrap',X,Y+3.619,z,2.159,.264,2.25,.419)
    bevel(a,'wheat',X,Y+3.69,z,2.172,.097,2.272,.426)
    bevel(a,M,X+.329,Y+3.567,z-1.161,.327,.318,.213,rz=43)
    bevel(a,'silkshade',X,Y+6.371,z,2.238,.233,2.332,.303)
    bevel(a,'rice',X,Y+6.544,z,1.868,.24,2.052,.279)
    bevel(a,'solewrap',X,Y+6.658,z,1.359,.083,1.43,.24)
    bevel(a,'sable',X,Y+6.704,z,.85,.073,.777,.31)
    for j in (-1.293,5.869):
        bevel(a,'silkshade',X,Y+j,z,2.197,.141,2.228,.277)
    a.box('silkshade',X+.381,Y+2.429,z-1.102,.071,7.314,.093)
    a.box('rice',X+.317,Y+2.429,z-1.119,.126,7.397,.117)


def produce(p):
    a=p.rig.joints['kit_basket']
    a.boxes.clear()
    x=X-4.036
    y=Y-1.881
    # The wrists meet the back halves of the two handles. Keep the
    # rear edge in front of the apron even as the apples tilt in transit.
    z=-1.323
    swatch(p,'basketry','willow',[
        '01111110111111101111111011111110','12322221232222212322222123222221',
        '12322221232222212322222123222221','12222221222222212222222122222221',
        '00000100000001000000010000000100','22222123222221232222212322222123',
        '22222123222221232222212322222123','22222122222221222222212222222122',
        '01111110111111101111111011111110','12322221232222212322222123222221',
        '12322221232222212322222123222221','12222221222222212222222122222221',
        '00000100000001000000010000000100','22222123222221232222212322222123',
        '22222123222221232222212322222123','22222122222221222222212222222122',
        '00000000000000000000000000000000'])
    bands(a,['solewrap','willow'],R(y-1.764,6.517,3.912,1.046,x,z),
          R(y-1.32,6.83,4.316,1.191,x,z),R(y+2.236,7.506,4.686,1.276,x,z),
          north='basketry',south='basketry',west='basketry',east='basketry')
    bevel(a,'willow',x,y+2.178,z,7.917,.97,4.966,.259)
    bevel(a,'solewrap',x,y+1.733,z,7.994,.268,5.047,.259)
    for s in (-1,1):
        for n in range(3):
            # Woven ends turn back under the rim beside each fist.
            u=x+s*(3.459-.114*n)
            v=z-.745+.439*n
            strip(a,'willow',(u,y+.763,v),(u+s*.589,y+1.657,v-.147),.318,.358)
            strip(a,'welt',(u+s*.589,y+1.657,v-.147),(u+s*.357,y+2.712,v+.199),.236,.341)
        for j in range(3):
            a.box('welt',x+3.92*s,y+2.146,z-.651+j*.72,.168,.968,.119)
    for j in range(7):
        a.box('welt',x-2.416+j*.789,y+2.161,z-2.478,.104,.817,.146)
    for j,(dx,dz,h,d) in enumerate(((-1.389,-.435,3.477,2.261),(1.037,-.786,3.233,2.149),
                                    (-.081,.871,4.337,2.319),(2.679,.221,3.491,1.867),
                                    (-2.673,.531,3.492,1.684))):
        hue='apple' if j!=3 else 'cherry_apple'
        bands(a,hue,R(y+h-d*.486,d*.588,d*.529,d*.141,x+dx,z+dz),
              R(y+h-.074,d,d,d*.278,x+dx,z+dz),R(y+h+d*.302,d*.864,d*.886,d*.224,x+dx,z+dz),
              R(y+h+d*.469,d*.489,d*.436,d*.136,x+dx,z+dz))
        a.box('butter',x+dx+.49,y+h+d*.266,z+dz-d*.45,.19,.249,.113)
        a.box('sable',x+dx-.099,y+h+d*.506,z+dz,.243,.633,.214,rz=19)
    strip(a,'sedge',(x-1.863,y+2.671,z+1.22),(x-3.017,y+5.863,z+.694),.321,.296)
    for x1,y1,x2,y2 in [(-2.228,3.723,-1.209,5.334),(-2.631,4.573,-5.351,4.431),
                         (-2.772,5.174,-4.679,6.227),(-2.568,4.817,-2.414,7.071)]:
        mid=(x+.53*x2+.47*x1,y+.48*y1+.52*y2+.303,z+.571)
        strip(a,'sedge',(x+x1,y+y1,z+.82),mid,.628,.552,end=(1.089,.467))
        strip(a,'sedge',mid,(x+x2,y+y2,z+.598),1.02,.467,end=(.136,.282))
    for j in range(3):
        u=x-2.579+j*.816
        t=2.653-.496*(j%2)
        a.box('rice',u,y+2.967,z-2.151,1.016,.43,2.349,rx=12,rz=j*6)
        a.box('rice',u,y+2.611-t*.48,z-3.01,1.018,t+.68,.441,rx=4,rz=j*4)
        a.box('laces',u+.403,y+2.611-t*.51,z-3.262,.129,t+.591,.132,rx=4,rz=j*4)


def waster(p,span=13.956,side=1,wrapped=False):
    a=p.rig.joints['kit_waster']
    a.boxes.clear()
    def r(h,w,d):return R(Y+h,w,d,min(w,d)*.236,X,-.24)
    bevel(a,'glove',X,Y-.193,-.24,1.024,4.304,1.001)
    if side<0:
        bevel(a,'wood',X,Y-3.691,-.24,1.047,3.741,.884)
        bevel(a,'wheat',X,Y-5.564,-.24,1.138,.31,.941)
    bevel(a,'solewrap',X,Y-2.312,-.24,1.132,.374,1.13)
    if wrapped:
        # The traveller carries a short, plain wooden trainer by the hip.
        # It has a cord collar in place of the sprinter's gilded crossbar.
        bevel(a,'solewrap',X,Y+1.772,-.24,1.301,.621,1.056)
        for row in (1.592,1.951):
            bevel(a,'welt',X,Y+row,-.24,1.414,.162,1.121,rz=-7)
    else:
        bevel(a,'wheat',X,Y+1.792,-.24,2.923,.59,1.364)
        bevel(a,M,X,Y+2.021,-.24,3.076,.222,1.427)
    bands(a,'wood',r(2.076,1.376,.836),r(span-.938,1.287,.738),r(span,.214,.351))
    strip(a,'welt',(X+.239,Y+2.137,-.677),(X+.177,Y+span-1,-.631),.292,.118)
    if side<0:
        a.translate(-2*X,0,0)
        a.data['parent']='grip_left'


def shape(p,i):
    from sect_anatomy import yarn
    yarn(p,{'cherry_apple':'6a3720 96432a cc7240 f6a35d ffd480'})
    if i in (4,6):return
    if i==5:return waster(p,18.231,-1)
    if i==9:return waster(p,11.296,wrapped=True)
    {1:scroll,2:produce,3:waster,7:fan,8:supper,10:fishing,11:folio}[i](p)


def fidget(p,i,clip):
    # A roll shifts in two hands. The bundle and the supporting wrist
    # must stay together, so the larger motions come from the shoulders.
    if i==1:
        clip.sway('kit_roll',(1.71,4.82,1.31),.37)
    elif i==2:
        clip.sway('kit_basket',(.873,.736,.97),.31)
    elif i==3:
        clip.sway('kit_waster',(1.28,1.84,.68),.69)
    elif i==5:
        clip.sway('kit_waster',(2.417,1.417,1.109),.19)
    elif i==7:
        from sect_youth_courtyard import hemline
        clip.sway('kit_fan',(2.077,1.134,1.879),.43)
        suspend(p)
        hemline(p)
    elif i==8:
        # Tilt the spoon around the gripping hand, independently of the bowl.
        from math import sin,cos,tau
        clip.rot('spoon',{j/32:(6.6*sin(tau*j/16),.46*sin(tau*j/8),6.63*cos(tau*j/16))
                          for j in range(33)})
        clip.sway('kit_mortar',(.641,1.024,.561),.23)
        for action in p.rig.clips.values():
            action.rot('cup_fingers',{0:(0,0,0) if action is clip else (107,21,-9)})
    elif i==9:
        from sect_stride import ground
        # Settle onto the cloak-side hip. The braced wrist carries the
        # wooden blade out to the side as well as behind the upper leg.
        ground(clip,[(0,(-2.095,-.23,0),{
            1:(1.677,0,-.64,-14,0),-1:(-5.625,0,.68,20,0)})])
        set_pose(clip,'body',POSES[i][0],(.69,.46,.26),.073*i)
        clip.sway('kit_waster',(.61,1.7,.53),.21)
    elif i==10:
        clip.sway('kit_catch',(1.581,3.74,.875),.49)
        # Settle the creel and shade as one piece, turning from the
        # shoulder straps. Raising the pole lets the weight pull back.
        set_pose(clip,'pack',(2.893,-6.873,.717),(.882,.527,.344),.19)
    elif i==11:
        from sect_youth_courtyard import hemline
        clip.sway('kit_ledger',(1.662,1.21,.634),.76)
        suspend(p)
        hemline(p,11)


def fan(p):
    from math import sin,cos,radians
    a=p.rig.joints['kit_fan']
    a.boxes.clear()
    # The painting continues across the folded leaves. The red plum
    # blossoms and the house bird occupy opposite sides of the fan.
    x=-X
    z=-.416
    def paint(j):
        def pixel(q,y):
            angle=radians(10.5*(j+(.5-(q+.5)/12)))
            reach=5.192-(y+.5)*3.643/42
            u=-reach*sin(angle)
            v=reach*cos(angle)
            if u<-.196:
                x0=int((u+4.287)*10.669)
                y0=int((4.752-v)*14.313)
                if 0<=x0<40 and 0<=y0<49:
                    thread,tone=p.rig.paint['gilt_flight'][2](x0,y0)
                    if thread!='rice':return thread,tone
            else:
                if abs(v-(u*.669+1.716))<.091 and u<2.993:return 'solewrap',2
                if abs(v-(3.923-.32*u))<.078 and .881<u<3.552:return 'solewrap',1
                if abs(v-(1.714*u+.821))<.082 and 1.167<u<2.148:return 'solewrap',3
                for xx,yy,d in [(1.3,2.519,.52),(3.341,2.839,.483),(1.96,4.073,.473),
                                  (2.509,3.173,.363),(.718,2.143,.293),(3.694,2.062,.333)]:
                    r=(u-xx)**2+(v-yy)**2
                    if r<.012:return M,4
                    for k in range(5):
                        tx=xx+d*.501*sin(radians(k*72))
                        ty=yy+d*.501*cos(radians(k*72))
                        if (u-tx)**2+(v-ty)**2<(.482*d)**2:
                            return C,1 if r<.031 else 2+(v>ty)
            if y<1:return 'silkshade',2
            if q in (0,11):return 'laces',2
            return 'rice',3 if (j%2==1)==(q<6) else 2
        return pixel
    for j in range(-7,8):
        leaf=p.rig.texture('plum'+str(j),12,42,paint(j))
        turn=j*10.5
        base=z+(j%2)*.119
        cut(a,'rice',R(Y+1.543,.317,.156,.017,x,base),R(Y+5.164,1.01,.156,.017,x,base),
            rz=turn,pivot=(x,Y,base),north=leaf,south=leaf)
        a.box('solewrap',x,Y+.877,base-.027,.156,1.978,.219,rz=turn,pivot=(x,Y,base))
        a.box('sable',x,Y+1.624,base-.097,.388,.116,.192,rz=turn,pivot=(x,Y,base))
        a.box('welt',x,Y+1.314,base-.111,.125,.483,.059,rz=turn,pivot=(x,Y,base))
    for s in (-1,1):
        a.box('solewrap',x,Y+2.319,z-.274,.218,5.79,.277,rz=s*80,pivot=(x,Y,z))
    bevel(a,M,x,Y,z-.331,.581,.584,.339,rz=45)


def suspend(p):
    # Counter-rotate the hanging panels of the formal sleeve in forearm
    # space. The elbow and the worker's wrist remain free to turn the fan.
    from folk_motion import matrix,product
    from sect_anatomy import angles,transpose
    from rig_art import SIDES
    for clip in p.rig.clips.values():
        for s,side in SIDES:
            def read(joint):
                keys=clip.tracks.get(joint+'_'+side,{}).get('rotation',{})
                return [(float(t)/clip.seconds,r) for t,r in keys.items()]
            def at(keys,t):
                if not keys:return (0,0,0)
                prev=keys[0]
                for b,v in keys[1:]:
                    a,u=prev
                    if t<=b:
                        part=max(0,min(1,(t-a)/(b-a)))
                        return tuple(f+(g-f)*part for f,g in zip(u,v))
                    prev=(b,v)
                return prev[1]
            arm=read('arm')
            fore=read('fore')
            poses={}
            for t in sorted({0,1,*[min(1,k) for k,_ in arm+fore]}):
                twist=product(matrix(at(arm,t)),matrix(at(fore,t)))
                if p.role=='dancer':
                    # Spread the formal sleeves around the jade knot when
                    # both hands meet at the fan. Leave the wrists alone.
                    from math import sin,tau
                    open_fan='kit_fan' in clip.tracks
                    spread=32.149 if s==1 else 8.372
                    bank=(spread if open_fan else 4.278)+1.457*sin(t*tau+.441*s)
                    pitch=4.6+1.327*sin(t*tau-.332)
                    target=(pitch,-s*4.051,s*bank)
                else:target=(6,-s*4,s*1.497)
                poses[t]=angles(product(transpose(twist),matrix(target)))
            clip.rot('silk_'+side,poses)



def supper(p):
    a=p.rig.joints['kit_mortar']
    a.boxes.clear()
    x=X-1.93
    # Turn the spoon from above the rim. The left hand cradles the
    # lowered bowl from underneath and the right stays clear of the lip.
    y=Y-3.16
    z=.273
    def r(h,w,d):return R(y+h,w,d,.324*d,x,z)
    # Six planes of lathed wood. The dark grooves sit between the copper
    # lip and two raised turning rings around the maple bowl.
    bands(a,['solewrap','wood','willow','solewrap','welt','willow'],
          r(-1.254,3.465,3.079),r(-.883,3.513,3.253),r(-.213,5.314,4.142),
          r(.962,6.083,4.793),r(1.073,6.16,4.815),r(1.346,6.372,4.982),
          r(1.493,6.372,4.99))
    bevel(a,'solewrap',x,y+1.492,z,5.824,.129,4.54,.323)
    bevel(a,'rice',x,y+1.607,z,5.611,.163,4.394,.311)
    for j,(u,v,h,d) in enumerate([(-1.413,.27,.923,1.44),(.123,.483,1.17,1.677),
                                    (1.118,.51,.707,1.069),(-.922,-.497,.94,1.31),
                                    (.487,-.788,.56,1.224),(-1.839,-.567,.455,.953),
                                    (-.467,-1.553,.447,.838)]):
        bevel(a,'laces' if j%2 else 'rice',x+u,y+1.507+h*.35,z+v,d,h,d*.826,.311,rz=j*7-19)
    a.box('butter',x-.138,y+2.617,z+.311,.713,.31,.766,rz=-7)
    a.box('rice',x-1.432,y+2.211,z-.39,.578,.469,.483,rz=12)
    for j in range(3):
        a.box('pearl',x-.988+j*.586,y+1.952+j*.173,z-.792,.299,.174,.478,ry=42*j,rz=-14)
    a.joint('steam',x-.911,y+2.551,z+.013)
    spoon=a.joint('spoon',X,Y,-.24)
    strip(spoon,'willow',(X+.265,Y-.691,-.316),(X-2.594,Y+3.706,-.071),.672,.668,
          end=(.823,.753))
    strip(spoon,'willow',(X-.652,Y-2.316,-.162),(X+.265,Y-.691,-.316),.693,.688,
          end=(.683,.672),lap=.371)
    bevel(spoon,'willow',X-.719,Y-2.206,.039,.922,.721,1.017,.253,rz=-21)
    strip(spoon,'welt',(X-.169,Y-.266,-.661),(X-2.802,Y+3.502,-.422),.139,.108)


def fishing(p):
    from sect_anatomy import pivot
    a=p.rig.joints['kit_catch']
    a.boxes.clear()
    x=-X
    def v(dx,h,z):return (x+dx,Y+h,z)
    points=[v(4.163,-2.107,5.773),v(2.413,-1.216,3.123),v(0,0,-.24),
            v(-1.654,2.599,.19),v(-3.743,4.972,.668),v(-5.977,6.881,.819),
            v(-7.791,8.124,.703),v(-8.938,8.479,.761)]
    for j,(here,there) in enumerate(zip(points,points[1:])):
        d=.714-.064*j
        strip(a,'wood',here,there,d,d,end=(d-.063,d-.063),lap=.124)
        if j not in (1,2):
            bevel(a,'solewrap',*here,d+.218,.487,d+.192,rz=24+6*j)
            bevel(a,'welt',here[0]-.081,here[1]+.151,here[2],d+.239,.109,d+.231,rz=24+6*j)
    strip(a,'sable',v(1.267,-.867,1.216),v(-.921,1.53,-.014),.891,.896)
    u,h,z=points[-2]
    b=p.rig.joints['minnow']
    b.boxes.clear()
    pivot(b,u,h,z)
    bevel(b,'solewrap',u,h-3.064,z,.173,6.393,.197)
    for s in (-1,1):
        strip(b,'wood',(u+s*.461,h-6.482,z),(u,h-5.954,z),.219,.264)
        strip(b,'wood',(u+s*.461,h-6.439,z),(u,h-7.03,z),.219,.264)
    bevel(b,'solewrap',u,h-7.061,z,.331,.847,.258)
    # Triangular fins, asymmetric catchlight and one silver lateral line.
    y=h-8.873
    def r(t,w,d):return R(y+t,w,d,.214*d,u,z)
    bands(b,['iron','silver','iron'],r(-1.947,.603,.703),r(-1.287,1.497,1.168),
          r(1.059,1.802,1.251),r(1.629,.679,.748))
    for s in (-1,1):
        bevel(b,'sable',u+s*.431,y+.884,z-.641,.319,.332,.142)
        b.box('white',u+s*.47,y+.974,z-.727,.126,.132,.071)
        strip(b,'iron',(u+s*.681,y+.159,z),(u+s*1.063,y-.735,z-.126),.481,.427)
        strip(b,'iron',(u+s*.102,y-1.782,z),(u+s*.613,y-2.967,z),.438,.549,end=(.851,.664))
    b.box('silver',u,y+.269,z-.622,1.364,.213,.108)
    for s in (-1,1):
        # Folded gill plates, rays down each fin and a notched tail.
        strip(b,'silver',(u+s*.604,y+.301,z-.286),(u+s*.712,y-.331,z-.308),.423,.518)
        strip(b,'iron',(u+s*.437,y+.197,z+.131),(u+s*1.176,y-.661,z),.409,.389,end=(.307,.208))
        strip(b,'silver',(u+s*.706,y-.113,z-.121),(u+s*1.074,y-.677,z-.194),.168,.138)
        strip(b,'silver',(u+s*.194,y-2.047,z-.221),(u+s*.62,y-3.018,z-.308),.119,.142)
        bevel(b,'silver',u+s*.153,y+1.568,z-.162,.53,.251,.664,.121,rz=s*19)
    bevel(b,'iron',u,y-1.863,z,.746,.369,.914,.151)
    b.box('silver',u,y+.215,z+.612,1.117,.194,.192)
    for j in range(3):
        b.box('paper',u+(1-j%2)*.151,y-.173-j*.391,z-.611,.342,.113,.088)


def folio(p):
    a=p.rig.joints['kit_ledger']
    a.boxes.clear()
    # Enclose the register between the two palms. The thumb rests
    # against the front board, the other palm supports the back.
    x=X-2.087
    y=Y+1.892
    z=1.666
    # A cord-bound register. Visible page edges, leather hinge, dry
    # tooling on the board and a tiny square of burnished gold.
    for s in (-1,1):
        a.box('glove',x,y,z+s*.427,3.752,6.678,.189)
    a.box('laces',x-.071,y,z,3.562,6.407,.794)
    a.box('silkshade',x,y+.36,z-.164,3.654,5.838,.073)
    bevel(a,'solewrap',x+1.627,y,z,.636,6.734,1.069)
    for j in (-2.642,2.628):
        bevel(a,'welt',x+1.646,y+j,z,.663,.291,1.146)
    a.box('solewrap',x-.242,y,z-.511,2.913,6.12,.146)
    a.box('solewrap',x-.242,y,z-.566,2.692,5.869,.083)
    a.box('solewrap',x-.177,y+2.312,z-.625,2.311,.814,.124)
    a.box('welt',x-.177,y+2.391,z-.712,1.314,.113,.068)
    a.box('pearl',x-.174,y+1.124,z-.644,.376,.376,.177,rz=45)
    a.box(C,x+.923,y-3.663,z,.398,1.377,.148,rz=7)
    for j in range(5):
        a.box('silkshade',x-1.841,y+.133*j,z-.223+.116*j,.092,5.856,.053)
    for s in (-1,1):
        a.box('welt',x+s*1.183-.228,y,z-.622,.087,5.719,.095)
        a.box('welt',x-.219,y+s*2.767,z-.626,2.417,.107,.119)
        for end in (-1,1):
            bevel(a,'wheat',x+s*1.075-.188,y+end*2.713,z-.68,.154,.142,.089,rz=45)
    a.box('welt',x-.146,y+1.836,z-.64,1.226,.097,.111)
    a.box('solewrap',x-.143,y+.67,z-.649,.764,.132,.113)
