"""Banner Marshal. A hooded, sun-crowned suit in ivory and pine.
The banner has two animated pivots, the nimbus has a third. Separate
panels frame the knees so the white greaves can take a full stride.
"""
from math import sin, cos, radians
from carving import ring as R, bands, cut, strip, bevel
from rig_art import SIDES, arc
from oath_armour import star, point, shifted


def solar(a,x,y,z,r,light=False):
    # Solid medallion, broad cardinal spikes, four shorter points.
    for k in range(8):
        length=r if k%2==0 else r*.819
        strip(a,'gold',arc(x,y,.278*r,k*45,z),arc(x,y,length,k*45,z),
              r*.163,.563,end=(r*.022,.363))
        if k%2==0:
            strip(a,'brass',arc(x,y,.344*r,k*45,z+.314),arc(x,y,length,k*45,z+.321),
                  r*.214,.467,end=(r*.044,.474))
    a.hoop('brass',x,y,z-.076,r*.371,r*.155,.714,n=12)
    a.hoop('gold',x,y,z-.434,r*.383,r*.072,.512,n=12)
    bevel(a,'gold',x,y,z-.5,r*.573,r*.641,.541)
    bevel(a,'gold',x,y,z-.504,r*.636,r*.583,.546)
    if light:
        bevel(a,'amber',x,y,z-.769,r*.507,r*.535,.342)
        bevel(a,'sun',x+.066,y+.136,z-.886,r*.313,r*.321,.219)
    else:
        bevel(a,'brass',x,y,z-.726,r*.791,.281,.219)
        bevel(a,'brass',x,y,z-.728,.287,r*.777,.231)
        a.box('gold',x+r*.116,y+r*.164,z-.952,.784,.814,.271,rz=45)


def branch(a,base,end,side,count,width):
    strip(a,'brass',base,end,width*.246,.332,end=(width*.147,.213))
    for j in range(count):
        u=point(base,end,(j+.13)/count)
        h=width*(1.12-.42*j/count)
        for s in (-1,1):
            v=shifted(u,s*side*h*.811+side*.173,h*(.471 if s>0 else .984),-.157)
            strip(a,'gold',u,v,h*.532,.416,end=(.113,.193))


def hood(h):
    bands(h,'night',R(30.406,3.717,4.732,.733,0,-.424),
          R(34.741,4.431,5.272,.872,0,-.841),R(37.394,3.969,4.144,.781,0,-.327))
    bands(h,'silver',R(30.174,8.823,4.611,.768,0,.73),
          R(35.518,6.644,5.148,1.092,0,.418),R(38.006,4.979,4.497,.93,0,-.309),
          R(39.219,2.371,3.041,.529,0,-.343))
    # Fold a deep hood over the helm. Its front lip is separate from
    # the black metal sight and the molten inlay under the brow.
    for s,_ in SIDES:
        cut(h,'pearl',R(30.243,2.088,4.662,.398,s*3.569,-.822,-s*.309),
            R(36.484,1.467,4.273,.337,s*2.478,-1.122,-s*.384))
        strip(h,'silver',(s*2.861,30.109,-2.977),(s*1.928,36.442,-3.115),.639,.685)
        strip(h,'glint',(s*2.936,30.201,-3.281),(s*2.043,36.524,-3.438),.184,.348)
        strip(h,'pearl',(s*2.851,36.187,-2.235),(s*.472,38.687,-1.834),2.008,1.994)
        strip(h,'silver',(s*2.424,35.632,-2.92),(s*.169,37.978,-2.739),.783,1.039)
        strip(h,'iron',(s*.129,34.417,-3.643),(s*2.163,35.461,-3.022),.828,1.069)
        strip(h,'amber',(s*.067,34.097,-3.928),(s*1.819,34.994,-3.656),
              .567,.479,end=(.211,.294))
        strip(h,'sun',(s*.043,34.147,-4.174),(s*1.422,34.802,-3.921),
              .149,.184,end=(.064,.161))
        branch(h,(s*3.271,35.161,-.871),(s*2.914,39.329,-.249),s,4,.927)
    cut(h,'silver',R(34.814,.143,.37,.036,0,-3.934),
        R(38.819,1.692,1.941,.356,0,-2.194))
    strip(h,'glint',(0,35.026,-4.107),(0,38.912,-3.163),.161,.441,end=(.266,.317))
    strip(h,'amber',(0,31.508,-3.431),(0,34.294,-4.063),.144,.232,end=(.391,.394))
    strip(h,'sun',(0,32.427,-3.916),(0,34.164,-4.167),.079,.117,end=(.196,.188))
    ring=h.joint('halo',0,34.69,2.56)
    ring.hoop('gold',0,37.787,2.263,5.883,.477,.691,n=28)
    ring.hoop('amber',0,37.787,1.878,5.891,.185,.252,n=28)
    for k in range(12):
        t=k*30
        length=8.651 if k%3==0 else 7.096
        strip(ring,'gold',arc(0,37.787,5.511,t,2.078),arc(0,37.787,length,t,2.073),
              .684,.596,end=(.074,.203))
        if k%3==0:
            strip(ring,'sun',arc(0,37.787,5.817,t,1.752),arc(0,37.787,8.128,t,1.843),
                  .156,.196,end=(.081,.154))


def colours(body):
    # The two translations preserve oath_drill's existing socket. The
    # hanging field moves independently below the brass crossarm.
    a=body.joint('crest',-3,27,4.88)
    x=-4.28
    z=6.96
    bevel(a,'old',x,31.643,z,1.266,33.946,1.363)
    bevel(a,'gold',x,32.326,z-.498,.393,31.279,.714)
    bevel(a,'gold',x,48.269,z,1.962,.692,2.038)
    bevel(a,'brass',x,47.426,z,1.079,1.147,1.16)
    bevel(a,'gold',x,48.839,z,1.027,.891,1.068)
    strip(a,'old',(x-9.871,46.642,z),(x+9.872,46.642,z),1.149,1.279)
    for s,_ in SIDES:
        for t,w,d in ((6.377,1.722,.507),(8.683,1.628,.582),(9.72,2.692,.634),(10.22,1.644,.544)):
            strip(a,'gold',(x+s*(t-d*.5),46.639,z),(x+s*(t+d*.5),46.639,z),w,w)
        strip(a,'gold',(x+s*10.376,46.647,z),(x+s*11.313,46.647,z),1.14,1.154,end=(.179,.261))
    b=a.joint('standard',-4.28,46.51,6.91)
    for j in range(-2,3):
        q=x+j*2.673
        v=z-.319-.283*(j%2)
        low=26.536+abs(j)*1.727
        cut(b,'pine' if j%2 else 'green',R(low,3.103,1.119,.161,q+.714,v+.642,.32*j),
            R(46.814,2.907,1.136,.172,q,v,.041*j))
        bevel(b,'gold',q+.714,low+.047,v+.644,3.122,.678,1.232,rz=14*j)
        if abs(j)==1:bevel(b,'green',q,46.614,z-.014,3.065,2.136,2.013)
    for s,_ in SIDES:
        q=x+6.739*s
        cut(b,'garnet',R(32.303,1.736,1.372,.281,q+.577,z+.13,.518*s),
            R(47.507,1.859,1.711,.317,q,z-.479))
        for u in (-1,1):
            strip(b,'gold',(q+.593+.848*u,32.333+.492*s*u,z-.617),
                  (q+.873*u,47.371,z-1.287),.441,.509)
    solar(b,x,40.566,z-1.664,5.411)
    solar(b,x,40.566,z+.664,5.093)
    a.translate(-5.11,6.98,0)
    strip(a,'old',(-3.17,19.41,4.11),(-9.39,27.1,6.96),1.633,1.731)
    strip(a,'gold',(-8.871,24.081,6.961),(-9.39,34.731,6.961),.92,1.941)


def wings(a,s):
    # Four overlapping feathers with a gilded upper edge. Their sockets
    # stay above the rotating upper arm, not welded to the forearm.
    for j in range(4):
        shoulder=(s*(5.316+.297*j),28.862+.526*j,-2.416-.313*j)
        mid=(s*(9.198+.331*j),28.973+.841*j,-2.616-.317*j)
        end=(s*(12.407+.647*j),28.347+1.264*j,-1.934-.436*j)
        strip(a,'silver',shoulder,mid,2.231,3.229,end=(2.367,3.718),lap=.466)
        strip(a,'quill',mid,end,2.306,3.618,end=(.435,1.771),lap=.713)
        strip(a,'pearl',shifted(shoulder,y=.509,z=-1.627),shifted(end,y=.11,z=-.862),
              .723,.916,end=(.356,.577))
    strip(a,'brass',(s*5.076,29.784,-4.731),(s*8.049,33.723,-3.864),1.368,1.799,end=(.862,1.279))
    strip(a,'gold',(s*7.696,33.427,-4.217),(s*12.248,35.616,-2.553),1.223,1.511,end=(.791,1.247))
    strip(a,'gold',(s*6.711,31.413,-4.886),(s*11.375,34.314,-3.276),.714,.854,end=(.61,.681))
    bevel(a,'gold',s*5.172,30.423,-4.843,1.727,2.147,1.132,rz=11*s)
    bevel(a,'brass',s*5.116,30.418,-5.371,1.108,1.338,.438,rz=11*s)
    bevel(a,'gold',s*5.12,30.396,-5.651,.652,.726,.337,rz=46)


def coat(body):
    bands(body,['pine','green','green'],R(16.714,10.832,6.722,1.341),
          R(21.765,8.936,6.172,1.249),R(26.331,10.941,7.187,1.563),R(29.517,12.413,7.983,1.371))
    bevel(body,'brass',0,21.63,0,10.483,1.969,7.362)
    bevel(body,'pine',0,21.579,0,10.93,1.013,7.513)
    bevel(body,'gold',0,21.866,-4.21,2.253,2.145,1.023,rz=45)
    bevel(body,'old',0,21.966,-4.732,1.657,1.574,.879,rz=45)
    bevel(body,'gold',0,22.054,-5.227,1.181,1.184,.446,rz=45)
    for s,_ in SIDES:
        x=s*3.193
        strip(body,'silver',(s*.469,22.347,-2.797),(s*3.412,30.551,-3.159),2.174,1.632,end=(4.044,1.737))
        strip(body,'quill',(s*.213,22.689,-3.726),(s*2.113,30.338,-4.313),.766,.663,end=(1.244,.889))
        strip(body,'gold',(s*2.197,22.933,-3.007),(s*5.214,29.676,-3.847),.553,.954)
        strip(body,'green',(s*.726,25.033,-4.419),(s*6.493,27.012,-3.681),1.138,.839)
        bevel(body,'gold',x,21.483,-3.539,1.729,2.149,.991,rz=-s*24)
        bevel(body,'brass',x,21.433,-4.027,1.081,1.502,.63,rz=-s*24)
        # Ruby tabs under the shoulder pinions.
        x=7.322*s
        bands(body,['pine','green'],R(24.893,5.475,6.986,1.132,x,.057,-s*.243),
              R(27.879,5.829,7.117,1.208,x-.236*s,.024,-s*.27),
              R(29.691,4.917,6.026,1.164,x-.572*s,-.174,-s*.164))
        bevel(body,'gold',x,25.416,.011,5.937,.683,7.21,rz=-s*13)
        cut(body,'brass',R(21.823,2.316,1.199,.232,s*6.698,-3.585),
            R(29.216,1.974,.996,.227,s*6.122,-4.263))
        cut(body,'wine',R(22.317,1.943,.634,.124,s*6.727,-4.046),
            R(29.178,1.671,.588,.14,s*6.187,-4.739),north='lily_wine')
        strip(body,'gold',(s*3.388,28.151,-3.447),(s*5.146,32.738,-2.134),1.479,1.462,end=(.583,.741))
    bands(body,'silver',R(28.213,6.739,5.286,.936,0,-.123),
          R(30.696,8.488,7.142,1.112,0,-.257),R(31.347,7.947,6.887,1.243,0,-.376))
    bevel(body,'quill',0,31.187,-.383,8.043,.343,7.074)
    solar(body,0,27.476,-5.119,4.696,True)


def tabard(a):
    for s,_ in SIDES:
        cut(a,'gold',R(4.831,6.407,1.331,.318,s*3.142,-5.633,.703*s),
            R(21.281,4.746,1.063,.211,s*2.323,-3.159,.037*s))
        cut(a,'green',R(5.526,6.064,.839,.216,s*3.174,-6.094,.726*s),
            R(20.883,4.431,.971,.221,s*2.224,-3.703,.067*s))
        strip(a,'gold',(s*.063,2.589,-6.163),(s*6.29,7.067,-6.314),.493,.612)
        branch(a,(1.367*s,6.917,-6.632),(4.918*s,13.211,-5.904),s,5,1.243)
        strip(a,'gold',(s*1.792,9.117,-6.715),(s*1.417,21.272,-4.482),.436,.477)
        strip(a,'gold',(s*.097,8.01,-6.814),(s*1.886,9.246,-6.674),.414,.532)
    cut(a,'wine',R(8.754,3.632,.758,.148,0,-6.449),R(21.361,2.799,.613,.112,0,-4.255))
    cut(a,'garnet',R(10.027,3.187,.372,.084,0,-6.519),R(16.417,2.843,.456,.105,0,-5.457),north='lily_garnet')
    cut(a,'garnet',R(16.43,2.811,.517,.126,0,-5.473),R(20.438,2.524,.539,.126,0,-4.77),north='lily_garnet')


def paths(a,s):
    # Split at the hip. A cut reveals the rim under the ivory side flap.
    cut(a,'green',R(8.841,4.429,3.457,.771,s*8.196,-1.419,-.447*s),
        R(21.582,2.647,3.87,.593,s*3.817,-.942,.049*s))
    for j in range(3):
        x=s*(5.54+j*.821)
        y=19.877-j*2.423
        strip(a,'gold',(x-1.712*s,y+.88,-3.173),(x+.526*s,y-.64,-3.101),.476,.413)
    cut(a,'silver',R(8.335,1.974,1.758,.34,s*8.811,-2.813,-.547*s),
        R(21.172,1.084,1.214,.246,s*4.838,-3.398))
    strip(a,'quill',(s*8.988,8.217,-3.427),(s*5.081,21.249,-4.039),.489,.426)


def back(a,s):
    # The red lining faces the wearer, with ivory between lining and
    # mantle. The two halves overlap at the centre of the back.
    cut(a,'wine',R(2.438,12.093,2.417,.631,s*5.404,6.217,.058*s),
        R(28.841,5.674,1.436,.237,s*2.416,3.182))
    cut(a,'pine',R(2.499,14.927,2.53,.526,s*6.613,8.219,.066*s),
        R(28.243,6.369,2.031,.417,s*2.707,4.028))
    strip(a,'brass',(s*1.854,2.483,9.538),(s*13.764,2.486,9.426),.746,1.057)
    for j in range(3):
        x=s*(3.716+j*4.651)
        strip(a,'green' if j!=1 else 'pine',(x,2.814,9.097),
              (s*(2.62+j*1.271),27.71,5.117),3.674,1.512,end=(1.963,1.196))
        bevel(a,'brass',x,2.685,6.919,1.235,1.759,1.429)


def train(a,s):
    # Gold facings frame the partly open cape; the rear runs farther
    # along the ground than the front.
    cut(a,'quill',R(1.981,5.271,4.73,.792,s*13.483,4.264,-.069*s),
        R(25.427,3.616,3.989,.619,s*6.827,1.662))
    cut(a,'green',R(6.621,6.568,2.847,.547,s*12.333,3.617,.586*s),
        R(27.361,3.762,3.319,.816,s*7.723,1.633))
    strip(a,'gold',(s*15.672,8.621,2.361),(s*9.512,27.517,.912),.577,.964)
    strip(a,'gold',(s*9.18,4.868,2.098),(s*15.659,8.684,2.123),.659,.922)
    for j in range(3):
        x=s*(12.693+j*1.871)
        z=4.831+j*1.311
        y=2.017+.372*j
        cut(a,'pearl' if j else 'silver',R(y,3.137,2.816,.627,x,z),
            R(20.966-j*5.231,2.434,1.872,.418,s*(7.848+j*2.037),2.923+j*.764))
        bevel(a,'brass',x,y,z,3.48,.716,3.044)


def marshal(r):
    a=r.root.joint('breast',0,17.5,0)
    colours(a)
    coat(a)
    tabard(a)
    for s,n in SIDES:
        paths(a.joint(n+'_fold',s*4.7,18.52,.48),s)
        back(a.joint(n+'_mantle',s*5.4,28,4),s)
        wings(a.joint(n+'_wing',s*6.61,27.72,0),s)
    hood(a.joint('mask',0,28.41,-.48))
    for s,n in SIDES:
        train(a.joint(n+'_train',s*6.31,25.72,2),s)
