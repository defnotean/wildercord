"""Objects that occupy a pupil's hands, and the habits of those hands."""
from carving import ring as R,cut,bands,bevel,strip
from sect_art import C,F,M,Y
from folk_art import HAND as X
from sect_anatomy import swatch

# Body, gaze, step, then the two wrist sockets, outward elbow hints,
# tool directions and closed-hand orientations in the torso frame.
POSES={
    1:((.19,15,-.63),(-2,-5.4,-3.21),(4.08,7,2.43),
       ((.611,18.947,-5.144),(1,-.16,.46),(11,0,38),(2,-23,-78)),
       ((-1.527,19.51,-5.341),(-.71,-1,.37),(0,0,0),(5,14,66))),
    2:((1.19,22.31,1.49),(-2.136,-13.81,-12.79),(7.718,11.26,2.16),
       ((.918,15.731,-4.872),(1,-.36,.62),(0,-16,0),(24,18,-43)),
       ((-5.938,15.872,-4.411),(-.77,-.69,.48),(0,0,0),(15,19,14))),
    3:((2.13,22.457,-1.37),(2.617,-2.26,4.12),(11.94,14,3.62),
       ((8.263,14.783,-.571),(.317,-1,.689),(-174,1,32.1),(10,-5,17)),
       ((-6.147,14.073,-1.309),(-.661,-1,.434),(0,0,0),(3.61,9,-17))),
}


def scroll(p):
    a=p.rig.joints['kit_roll']
    a.boxes.clear()
    z=.631
    bevel(a,'laces',X,Y+2.429,z,2.137,7.674,2.213,.278)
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
    x=X-3.934
    y=Y-1.916
    z=-.248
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
    bands(a,['solewrap','willow'],R(y-1.574,6.33,4.883,1.108,x,z),
          R(y-1.203,6.648,5.384,1.314,x,z),R(y+2.236,7.318,5.889,1.367,x,z),
          north='basketry',south='basketry',west='basketry',east='basketry')
    bevel(a,'willow',x,y+2.178,z,7.987,1.06,6.34,.207)
    bevel(a,'solewrap',x,y+1.733,z,8.067,.284,6.408,.208)
    for j in range(7):
        a.box('welt',x-2.416+j*.789,y+2.161,z-3.163,.104,.817,.146)
    for j,(dx,dz,h,d) in enumerate(((-1.328,-.666,3.043,2.413),(1.068,-.817,2.97,2.117),
                                    (-.18,.751,3.858,2.431),(2.487,.545,3.49,1.688),
                                    (-2.525,.74,3.314,1.634))):
        hue='apple' if j!=3 else 'cherry_apple'
        bands(a,hue,R(y+h-d*.486,d*.588,d*.529,d*.141,x+dx,z+dz),
              R(y+h-.074,d,d,d*.278,x+dx,z+dz),R(y+h+d*.302,d*.864,d*.886,d*.224,x+dx,z+dz),
              R(y+h+d*.469,d*.489,d*.436,d*.136,x+dx,z+dz))
        a.box('butter',x+dx+.49,y+h+d*.266,z+dz-d*.45,.19,.249,.113)
        a.box('sable',x+dx-.099,y+h+d*.506,z+dz,.243,.633,.214,rz=19)
    strip(a,'sedge',(x-1.863,y+2.671,z+1.22),(x-3.017,y+5.863,z+.694),.321,.296)
    for x1,y1,x2,y2 in [(-2.228,3.723,-1.209,5.334),(-2.631,4.573,-4.86,4.381),
                         (-2.772,5.174,-4.138,6.419),(-2.568,4.817,-2.426,6.474)]:
        strip(a,'sedge',(x+x1,y+y1,z+.82),(x+x2,y+y2,z+.598),1.004,.698,end=(.422,.571))
    for j in range(3):
        u=x-2.214+j*.856
        t=2.746-.451*(j%2)
        a.box('rice',u,y+2.967,z-2.787,1.016,.43,2.349,rx=12,rz=j*6)
        a.box('rice',u,y+2.611-t*.48,z-3.719,1.018,t+.68,.441,rx=4,rz=j*4)
        a.box('laces',u+.403,y+2.611-t*.51,z-3.969,.129,t+.591,.132,rx=4,rz=j*4)


def waster(p,span=13.956):
    a=p.rig.joints['kit_waster']
    a.boxes.clear()
    def r(h,w,d):return R(Y+h,w,d,min(w,d)*.236,X,-.24)
    bevel(a,'glove',X,Y-.193,-.24,1.024,4.304,1.001)
    bevel(a,'solewrap',X,Y-2.312,-.24,1.132,.374,1.13)
    bevel(a,'wheat',X,Y+1.792,-.24,2.923,.59,1.364)
    bevel(a,M,X,Y+2.021,-.24,3.076,.222,1.427)
    bands(a,'wood',r(2.076,1.376,.836),r(span-.938,1.287,.738),r(span,.214,.351))
    strip(a,'welt',(X+.239,Y+2.137,-.677),(X+.177,Y+span-1,-.631),.292,.118)


def shape(p,i):
    from sect_anatomy import yarn
    yarn(p,{'cherry_apple':'6a3720 96432a cc7240 f6a35d ffd480'})
    {1:scroll,2:produce,3:waster}[i](p)


def fidget(p,i,clip):
    # A roll shifts in two hands. The bundle and the supporting wrist
    # must stay together, so the larger motions come from the shoulders.
    if i==1:
        clip.sway('kit_roll',(1.71,4.82,1.31),.37)
    elif i==2:
        clip.sway('kit_basket',(.873,.736,.97),.31)
    elif i==3:
        clip.sway('kit_waster',(1.492,2.31,1.319),.69)
