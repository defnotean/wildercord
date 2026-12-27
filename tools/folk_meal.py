"""A shared meal and applause. Each guest brings their own clothes and
expression, but leaves work tools at home. Times are in game ticks.
"""
from folk_motion import facing,hold


def company(p):
    mood=sum((i+1)*ord(letter) for i,letter in enumerate(p.role))
    amt=(mood%19-9)/9
    drift=(mood%9)-4
    hands={1:'right',-1:'left'}

    def line(a,k,beats,move=False):
        a.keys(k,{t/(a.seconds*20):pose for t,pose in beats.items()},'position' if move else 'rotation')

    def arm(a,s,keys):
        for j,name in enumerate(('arm','fore','grip')):
            line(a,name+'_'+hands[s],{t:facing(s,h)[j] for t,h in keys.items()})

    a=p.rig.clip('supper',366/20,False)
    line(a,'head',{0:(2,8,0),36:(-3,-14,5),69:(4,17*amt,-6),91:(-11,8,1),119:(-13,7,3),
                   132:(-5,5,-2),142:(-2,3,-4),151:(3,6,-4),164:(-7,0,1),179:(1,5,-1),
                   195:(-4,1,0),221:(6,21*amt,2),237:(-6,5,4),260:(4,13,-4),273:(2,-7,1),
                   300:(-7,9*amt,-2),320:(6,-2,6),345:(-11,4,-4),366:(4,-1,2)})
    line(a,'body',{0:(-2,-8,1),23:(-6,2,-3),65:(-3,19*amt,-5),99:(-11,-9,-1),121:(-8,3,1),
                   139:(-2,1,-2),149:(2,1,-2),170:(-6,-11,3),196:(-3,-5,-1),237:(2,17,-5),
                   271:(-1,3,3),309:(-5,9*amt,-3),327:(1,-4,1),348:(-12,2,2),366:(-1,-7,3)})
    arm(a,1,{0:hold(14,62,1,out=17),38:hold(27,63,-7,out=22,reach=17),
             70:hold(19,31,4,out=12+drift),98:hold(41,9,-7,out=8,reach=16),
             114:hold(54,19,-8,out=8,reach=13),124:hold(53,39,13,out=7,reach=24),
             138:hold(79,73,1,out=4,reach=48),147:hold(81,72,3,out=5,reach=47),
             157:hold(51,58,-6,out=8,reach=28),179:hold(12,39,-5,out=18),
             205:hold(18,59,-7,out=11),234:hold(41,46,0,out=21+drift,reach=13),
             253:hold(24,56,13,out=21),278:hold(19,71,13,out=6,reach=16),
             302:hold(36,41,1,out=16),323:hold(52,67,16,out=26,reach=-12),
             336:hold(55,73,-8,out=32),349:hold(14,23,-9,out=11),366:hold(9,23,0,out=8)})
    arm(a,-1,{0:hold(8,44,-2),16:hold(48,84,-7,out=21),25:hold(52,79,13,out=34),
             45:hold(33,47,23,out=21,reach=17),72:hold(17,76,11,out=18,reach=16),
             98:hold(31,44,8,out=24,reach=17),131:hold(31,66,-2,out=9,reach=32),
             145:hold(35,67,-2,out=14,reach=37),173:hold(17,41,4,out=19),
             211:hold(16,62,0,out=9),233:hold(7,28,-7,out=21),257:hold(51,72,4,out=36),
             284:hold(24,46,7,out=14),315:hold(32,38,13,out=18),346:hold(17,57,-4,reach=18),366:hold(4,16,8)})
    speech={}
    for t in (41,62,84,154,167,184,226,243,267,291,311):
        for u,v in ((0,0),(3,.417),(7,.172),(11,0)):speech[t+u]=(0,-v,-v*.861)
    line(a,'mouth',speech,True)
    line(a,'blink',{t+q:(0,-1.31,-1.12) if q==2 else (0,0,0)
                     for t in (29+drift,84+drift,143,184+drift,302,341+drift) for q in (0,2,4)},True)

    a=p.rig.clip('wedding_guest',490/20,False)
    faces={0:(0,0,0),41:(0,7,1),72:(-17,-9,5),94:(6,3,-3),131:(-3,11*amt,5),171:(6,-9,4),
           221:(-1,9,-4),268:(4,-11*amt,-7),331:(-9,1,4),356:(-5,9,-7),382:(2,-3,8),
           421:(11,9*amt,3),483:(-3,0,-4),490:(-1,0,0)}
    beats=[(13+drift,48),(77+drift,112),(188+drift,216),(366+drift,481)]
    line(a,'head',faces)
    a.sway('body',(3.366,9.163,-3.041),amt,(-3,2,1),6)
    for s in (-1,1):
        rest=hold(8+drift,22+drift,out=14+drift)
        pose={0:rest,140:hold(12,32,out=9+drift),240:hold(11,21,out=11),
              288:hold(19,48,9,reach=19,out=11),325:hold(27,63,1,reach=18,out=7),490:rest}
        for start,end in beats:
            opened=hold(32+drift,58,5,out=18+drift,reach=17)
            pose[start]=opened
            for t in range(start+6,end,12+(mood%3)):
                pose[t]=hold(48,61,3,out=4,reach=37)
                pose[t+5]=opened
            pose[end+7]=rest
        arm(a,s,pose)
    line(a,'blink',{t+q:(0,-1.31,-1.12) if q==2 else (0,0,0)
                     for t in (38+drift,83+drift,167,249+drift,354,447+drift) for q in (0,2,4)},True)
