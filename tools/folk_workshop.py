"""Individual work clothes for the four people who try out a drawing.
The large shapes, stitched trim, loupes, satchels and hair are solid
parts. They use the ordinary shoulder, finger, gaze and sole pivots."""
from math import sin,cos,pi
from carving import ring as R,bands,strip,bevel
from folk_window_cut import A,F,G,S,U,D,L,B
from folk_city import K
from folk_window_seams import belt,skirt
from folk_window_cut import panel
from folk_window_caps import cap
from folk_street_road import sweeper,nightcap,patch
from folk_street_stalls import basket
from folk_portraits import DYES,MARKET,SWEEP
from rig_art import SIDES

# Occupation, face cut, existing appearance bits, hair, garment and facing.
# Keep the palette address (and especially the skin and iris) unchanged.
CUTS={
    'chime':(MARKET,1,396,'haircoal','pumpkin','horology'),
    'satchel':(SWEEP,1,889,'haircoal','sable_ink','lute'),
    'striker':(MARKET,2,980,'haircoal','verdigris','kiln'),
    'brush':(SWEEP,2,1018,'ginger','coalcake','marl')
}


def prepare(f,swatches,name):
    i,v,key,*colours=CUTS[name]
    f.workshop=name
    f.neck=1.916 if f.girl else 2.021
    assert (f.job,f.v)==(i,v)
    for mat,colour in zip((K,A,F),colours):
        bit,ramps=swatches[mat]
        ref=DYES[colour]
        slot=(key>>bit)&3
        dyes=[d for d in ramps if d!=ref]
        dyes.insert(slot,ref)
        swatches[mat]=(bit,tuple(dyes[:4]))
        assert len(set(swatches[mat][1]))==4
    if i==MARKET:
        f.stocky=False
        f.chest,f.waist,f.hip,f.deep,f.depth,f.sleeve,f.palm=(
            (7.084,5.193,7.142,4.01,3.426,2.335,.95) if v==1 else
            (7.624,5.934,7.462,4.201,3.811,2.237,.982))
    else:
        f.chest,f.waist,f.hip=6.483,5.282,6.333


def disc(b,colour,x,y,z,r,d,count=10):
    for j in range(count):
        a=2*pi*j/count
        u=2*pi*(j+1)/count
        strip(b,colour,(x+cos(a)*r,y+sin(a)*r,z),(x+cos(u)*r,y+sin(u)*r,z),d,d,lap=.14)


def watch(b,x,y,z,r):
    bevel(b,'bellmetal',x,y,z,r*1.9,r*1.89,.35,.4,rz=39)
    bevel(b,'cream',x,y,z-.226,r*1.53,r*1.57,.273,.394,rz=41)
    disc(b,'bellmetal',x,y,z-.23,r,.273)
    for a in (.8,2.916):
        strip(b,'deep',(x,y,z-.411),(x+r*.716*cos(a),y+r*.716*sin(a),z-.411),.147,.146)
    bevel(b,G,x,y,z-.453,.234,.224,.124,.1)


def chime(p,f):
    h=p.head
    cap(h,F,30.799,9.832,7.983,3.067,-11,.677)
    bevel(h,F,.163,32.731,.294,8.823,2.301,7.644,.243,rz=-10)
    # Tied kerchief and a jeweller's loupe above the right eyebrow.
    strip(h,F,(3.309,32.793,-.114),(6.187,33.878,-.748),1.326,1.471,end=(.446,.731))
    strip(h,F,(4.022,32.124,-.093),(6.238,30.228,-.683),1.752,1.246,end=(.426,.817))
    bevel(h,'asea',4.118,32.12,-.221,1.795,1.701,1.753,.329,rz=-33)
    strip(h,L,(2.393,33.464,-3.333),(-3.613,32.396,-3.618),.493,.391)
    bevel(h,'gear',-2.107,32.431,-3.921,2.233,2.223,1.277,.438,rz=17)
    disc(h,'bellmetal',-2.107,32.431,-4.642,1.244,.356)
    bevel(h,'blown',-2.083,32.483,-4.635,1.773,1.787,.423,.431,rz=37)
    strip(h,'winter',(-2.802,32.721,-4.864),(-2.14,33.221,-4.866),.241,.146)
    # Apron scallops are made of raised, cut gold thread. Follow the
    # slope of the fabric so the centre stays clear of the underskirt.
    skirt(p,f,A,5.882,14.891,9.348,folds=10,edge='chamomile',fall=-.054)
    skirt(p,f,F,6.732,14.814,10.208,folds=12,edge='bellmetal',fall=.036)
    panel(p.skirt,F,(-.048,7.633,-5.267,9.207),(.032,16.197,-2.318,5.994),d=.874,fall=.037)
    def stitch(x,y,relief=0):
        return (x,y,-5.846+(y-7.634)*.344+relief)
    strip(p.skirt,G,stitch(-4.53,7.793),stitch(4.448,7.918),.214,.253)
    for s in S:
        strip(p.skirt,G,stitch(s*4.302,7.773),stitch(s*2.769,16.379),.191,.183)
        for n in range(6):
            # Turning vine with pairs of pointed leaves, mirrored at the hem.
            x=s*(4.03-.637*n)
            y=8.341+.216*cos(n*1.641)+s*.057
            strip(p.skirt,'bellmetal',stitch(x,y),stitch(x-.649*s,8.341+.21*cos((n+1)*1.641)+s*.057),.162,.197)
            if n!=4:
                strip(p.skirt,'chamomile',stitch(x,y+.076),stitch(x-.459*s,y+.561-.026*n),.267,.178,end=(.087,.122))
        for n in range(3):
            x=s*(3.904-.173*n)
            y=8.771+.514*n
            strip(p.skirt,'bellmetal',stitch(x,y),stitch(x-s*.489,y+.386),.201,.166,end=(.071,.106))
    # Aligned annular links and the pendant watch under the buckle.
    for n in range(7):
        a=n/7
        x=-2.691-1.69*a
        y=16.444-3.197*a
        bevel(p.skirt,'bellmetal',x,y,-3.081-1.182*a,.326,.493,.331,.098,rz=-25)
    watch(p.skirt,-4.292,12.376,-4.287,1.07)


def striker(p,f):
    h=p.head
    cap(h,'sorrel',30.911,9.158,7.813,2.974,-13,.271)
    bevel(h,'berryred',-.18,32.177,-.36,9.263,1.023,7.833,.217,rz=-11)
    bevel(h,'kiln',3.968,30.211,1.291,1.942,1.668,2.061,.211,rz=27)
    for n in S:
        strip(h,'sorrel',(4.359,30.384,1.734),(6.277+n*.626,28.222+n*1.358,1.664),
              1.492,1.137,end=(.512,.527))
        # Tied leather panels open over trousers rather than a full skirt.
        panel(p.skirt,F,(n*3.164,9.18+n*.467,-.134,4.946),
              (n*2.194,16.099,0,3.241),d=5.223,fall=.089*n)
        bands(p.legs[n],B,R(4.727,3.067,3.541,.716,n*2.066),
              R(7.864,3.979,4.136,.738,n*2.133),R(12.896,3.736,4.137,.763,n*2.097))
        patch(p.legs[n],n*2.223,6.338,-1.951,1.984,'marl',n*8)
        strip(p.body,'verdigris',(n*1.479,24.874,-1.653),(n*.511,23.122,-2.139),
              1.039,.834,end=(.673,.931))
    # The overhang and its pocket swing as one heavy apron. Keep the
    # side panels against the hips when a knee lifts under the front.
    fall=p.skirt.joint('swing_apron',0,16.117,-2.551)
    panel(fall,'kiln',(-.107,9.401,-3.782,10.242),(.064,16.138,-2.55,6.15),d=.836,fall=.062)
    for n in range(8):
        bevel(fall,'willow',-4.374+n*1.225,9.561+.046*n,-4.201,.809,.166,.203,.081)
    # Creases start at the tie and lose their edge near the hem.
    for s in S:
        strip(fall,'saddle',(s*2.575,16.036,-3.031),(s*4.639,9.532,-4.207),
              .322,.193,end=(.168,.111))
        strip(fall,'marl',(s*2.478,15.963,-3.086),(s*3.696,12.172,-3.798),
              .236,.173,end=(.057,.092))
    strip(fall,'sorrel',(-2.933,16.162,-2.881),(-4.083,12.932,-3.45),
          .721,.542,end=(.413,.312))
    for n in range(2):
        strip(p.body,G,(-.849,23.716-n*.802,-2.204),(.718,23.716-n*.802,-2.204),.183,.371)
        bevel(p.body,G,.563,23.716-n*.802,-2.367,.352,.351,.294,.119)


def apron(p,f,clock):
    b=p.body
    for s in S:
        strip(b,F,(s*2.613,24.196,-1.546),(s*2.142,20.715,-2.784),.874,.583)
        bevel(b,G,s*2.094,21.671,-3.133,.457,.47,.373,.154)
        # The sleeve is a separate part on each upper arm.
        x=s*f.shoulder
        if clock:
            bevel(p.arms[s],U,x,18.832,.027,3.317,1.176,3.424,.236,rz=-s*8)
            bevel(p.fore[s],'cream',x,18.176,-.126,3.017,.722,3.23,.214,rz=-s*9)
        else:
            bands(p.fore[s],['pique','cream'],R(17.709,2.501,2.804,.581,x,-.041,.078*s),
                  R(18.141,3.154,3.015,.882,x,-.039,.159*s),
                  R(18.591,2.879,2.89,.844,x,.033,.119*s))
    panel(b,F,(0,16.04,-2.349,5.977),(0,21.524,-2.786,4.774),d=.792)
    strip(b,G,(-2.398,21.478,-3.16),(2.398,21.478,-3.16),.192,.217)
    belt(p,f,'saddle',G,.16,1.137,plain=True)
    bevel(b,'saddle',0,16.642,-2.849,6.187,.867,.713,.141)
    bevel(b,'bellmetal',0,16.641,-3.272,1.952,1.238,.451,.194)
    bevel(b,'saddle',0,16.641,-3.518,1.318,.733,.214,.187)
    pocket=p.skirt if clock else p.rig.joints['swing_apron']
    front=-4.624 if clock else -4.003
    low=11.316 if clock else 10.716
    panel(pocket,'horology' if clock else 'kiln',(1.08,low,front,3.734),
          (1.036,13.974,front+.448,3.531),d=.852)
    for s in S:
        edge='chamomile' if clock else 'coalcake'
        strip(pocket,edge,(1.079+s*1.714,low,front-.458),
              (1.048+s*1.651,14.011,front-.037),.183,.196)
    strip(pocket,edge,(-.611,low+.146,front-.426),(2.746,low+.097,front-.426),.211,.229)
    strip(pocket,edge,(-.633,13.989,front-.039),(2.744,13.956,front-.039),.192,.179)
    # Files, key and pair of brass dividers tucked into the pocket.
    for n in range(3):
        x=-.074+1.026*n
        y=15.383-.439*(n%2)
        strip(pocket,'saddle',(x,13.806,front+.263),(x+.127,y-.281,front+.677),.396,.351)
        strip(pocket,'shears',(x+.119,y-.366,front+.634),(x+.198,y+.336,front+.711),.248,.259)
        if n!=2:
            bevel(pocket,'chamomile',x+.131,y-.192,front+.592,.526,.316,.436,.09)
    disc(pocket,'bellmetal',2.181,15.542,front+.567,.412,.213,7)
    if clock:
        for s in S:
            strip(b,'bellmetal',(s*2.459,21.469,-3.173),(s*2.871,16.687,-2.837),.143,.186)
    # The basket is stowed on duty by the same rig layer as other carried work.
    basket(p,f,False)


def courier(p,f):
    nightcap(p,f)
    # A brass star swings with the end of the knitted hat.
    tip=p.rig.joints['toggle']
    for n in range(5):
        a=pi*(.5+.4*n)
        strip(tip,'bellmetal',(8.69,25.718,.187),
              (8.69+1.19*cos(a),25.718+1.19*sin(a),.191),.561,.387,end=(.071,.163))
    b=p.body
    # Split navy tails with woven crimson godets. A diagonal seam
    # continues over the shoulder to the satchel on her other hip.
    for s in S:
        strip(b,'sable_ink',(s*2.892,24.137,1.298),(s*2.836,22.287,-2.574),1.481,1.368)
        strip(b,'lute',(s*3.623,23.973,-2.227),(s*1.496,19.833,-3.006),.177,.19)
        panel(p.skirt,'sable_ink',(s*4.099,9.423+s*.779,-2.388,4.915),
              (s*2.63,15.997,-2.197,2.966),d=1.241,fall=s*.047)
        for j in range(3):
            x=s*(3.628+.831*j)
            y=9.943+s*.776+.21*j
            strip(p.skirt,'sorrel',(x,y,-3.029),(x+.457*s,y+.373,-3.061),.376,.253)
            strip(p.skirt,'lute',(x+.457*s,y+.373,-3.061),(x+.177*s,y+.861,-3.01),.386,.263)
        for j in range(2):
            bevel(p.skirt,'bellmetal',s*(1.963-.302*j),12.369+2.092*j,-3.108,
                  .531,.51,.346,.166)
    strip(b,'saddle',(-2.967,24.269,1.841),(2.587,15.631,2.498),.969,.786)
    strip(b,'saddle',(-2.928,24.103,-2.471),(1.034,19.925,-3.877),1.021,.724)
    strip(b,'saddle',(1.034,19.925,-3.877),(3.76,16.31,-3.401),1.022,.724)
    bevel(b,'bellmetal',1.299,19.718,-4.323,1.634,1.631,.507,.369,rz=31)
    bevel(b,'kiln',1.299,19.718,-4.579,1.131,1.121,.279,.377,rz=36)
    for n in range(3):
        bevel(b,'bellmetal',1.299,19.718,-4.741,1.141,.166,.133,.071,rz=n*60)
    # Leather document roll with paper just visible under the lip.
    start=(3.617,16.719,-2.979)
    end=(5.014,11.706,-3.488)
    strip(p.skirt,'saddle',start,end,1.759,1.56)
    for q in (.06,.22,.89):
        bevel(p.skirt,'bellmetal' if q<.12 else 'marl',start[0]+q*1.397,start[1]-q*5.013,
              start[2]-.509*q,2.014,.433,1.768,.23,rz=16)
    bevel(p.skirt,'cream',3.574,16.911,-2.982,1.354,.614,1.319,.174,rz=16)
    for s,k in SIDES:
        shin=p.rig.joints['shin_'+k]
        bands(shin,'coalcake',R(.954,2.716,3.327,.556,s*2.07),
              R(4.316,2.988,3.713,.561,s*2.07),R(6.038,3.473,3.951,.669,s*2.07))
        bevel(shin,'slub',s*2.11,6.124,-.131,3.781,1.339,4.291,.243,rz=s*6)
        strip(p.skirt,A,(s*2.686,11.616,1.695),(s*3.902,8.179,2.349),
              3.447,2.763,end=(3.651,1.231))


def dustman(p,f):
    h=p.head
    # A close flat cap and folded peak leave the copper curls exposed.
    cap(h,'olive',30.862,8.992,7.822,2.767,-12,.19)
    bevel(h,'olive',.483,32.406,-.392,9.514,1.683,7.758,.357,rz=-9)
    bevel(h,'briar',.069,31.442,-3.522,7.941,.767,3.591,.262,rz=-12)
    bevel(h,'olive',.073,31.491,-4.498,7.199,.631,2.88,.279,rz=-12)
    bevel(h,'marl',.346,33.374,-.123,.931,.472,.867,.166,rz=-9)
    # The coat opens to show the rumpled shirt above his belt.
    bands(p.body,['wash','cream','pique'],
          R(16.117,3.354,1.019,.343,-.083,-2.328,-.051),
          R(17.462,3.53,1.413,.439,-.061,-2.422,.109),
          R(20.826,2.967,1.263,.338,.205,-2.424,-.058),
          R(22.866,3.288,1.462,.513,.061,-2.232,.035))
    strip(p.body,'saddle',(.761,19.821,-3.108),(-.971,17.398,-3.146),
          .164,.156,end=(.374,.111))
    for s in S:
        strip(p.body,'marl',(s*1.736,16.82,-2.891),(s*2.707,23.33,-2.11),
              .481,.686,end=(1.263,.731))
        strip(p.body,'coalcake',(s*1.841,16.74,-2.875),(s*3.241,21.107,-1.493),
              .724,.498,end=(1.447,1.571))
        panel(p.skirt,'olive',(s*4.471,8.323+s*.561,1.374,5.886),(s*2.619,14.077,.337,3.586),
              d=4.177,fall=s*.057)
        # The two sides have worn to different lengths. Underneath the
        # split it is possible to see the ochre edge of the lining.
        # Turn back the facing in front of the breeches. A brown
        # lining shows through the left opening below a moss-green cuff.
        panel(p.skirt,'marl',(s*5.528,9.221+s*.67,-1.808,3.75),
              (s*2.549,15.854,-2.412,2.114),d=1.464,fall=s*.114)
        panel(p.skirt,'olive',(s*5.918,10.218+s*.521,-2.103,3.061),
              (s*2.717,16.118,-2.172,1.932),d=1.186,fall=s*.148)
        strip(p.skirt,'saddle',(s*1.692,15.863,-3.161),(s*4.062,9.576+s*.534,-2.641),
              .351,.279,end=(.473,.291))
        for j in range(4):
            strip(p.skirt,'coalcake',(s*(4.061+j*.657),9.659+s*.567-.12*j,-2.57),
                (s*(4.452+j*.667),9.42+s*.567-.12*j,-2.597),.179,.201)
        strip(p.skirt,'olive',(s*3.173,14.424,2.333),(s*6.767,7.682+s*.576,2.993),
              1.117,1.238,end=(1.596,1.137))
        for n in range(4):
            strip(p.skirt,'olive',(s*(2.526+1.366*n),9.337,1.351),
                  (s*(2.517+1.357*n),7.381+s*.47-(n%2)*.577,1.849),1.423,3.689,
                  end=(.461,2.397))
        strip(p.body,'sorrel',(s*2.261,24.736,-1.347),(-s*.253,22.821,-3.271),
              1.796,1.273)
    bevel(p.body,'bellmetal',-.239,16.112,-2.917,2.141,1.469,.468,.153)
    bevel(p.body,B,-.223,16.111,-3.139,1.579,.918,.202,.149)


def clothes(p,f,name):
    if f.job==MARKET:
        (chime if name=='chime' else striker)(p,f)
        apron(p,f,name=='chime')
    else:
        sweeper(p,f,custom=True)
        (courier if name=='satchel' else dustman)(p,f)
    from sect_court_teacher import head_fit
    head_fit(p,HEAD)
    trim_width(p,name)


# The face performance uses these same proportions about the neck.
HEAD=.539


def fit_speech(p):
    from sect_court_teacher import speech_fit
    speech_fit(p,HEAD)


def trim_width(p,name):
    from rig_art import vector
    span={'chime':.686,'satchel':.704,'striker':.722,'brush':.713}[name]
    p.fit.shoulder*=span
    def point(v):
        return vector([v[0]*span,v[1],v[2]])
    def dress(part):
        # The rigid trug has a fixed span. Re-solve each wrist from the
        # new shoulder rather than changing the distance between handles.
        if part==p.head or part.name=='apples':return
        part.point=tuple(point(part.point))
        part.data['pivot']=vector(part.point)
        for box in part.boxes:
            box['origin']=point(box['origin'])
            box['size']=point(box['size'])
            if 'pivot' in box:box['pivot']=point(box['pivot'])
            for row in box.get('wildercord_sections',()):
                row[0],row[2],row[4]=vector(row[i]*span for i in (0,2,4))
        for child in p.rig.joints.values():
            if child.data.get('parent')==part.name:dress(child)
    dress(p.rig.root)
