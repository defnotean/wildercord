"""Merchants, officials, repair workers and passersby of Oathhold."""
from folk_city import (Person,X,S,G,H,L,M,B,W,C,I,A,F,K,U,D,P,Y,SWATCH,TIME,GUILD,
    Motion,hold,say,star,roll,brim,barrel,bun,sleeved,apron,clothes,feather,codex,flask,
    glasses,purse,basket,flower,knot,shawl,sleeves,citizen,hammer,finish,weave)


def banker(v=1):
    p=citizen(8,v,hair='curl',smile=0,brow=8,boots='coal')
    clothes(p,5.67)
    p.cloak(A,G,15.39)
    p.cuffs(A,W)
    h=p.head
    h.box(F,0,31.04,.27,10.57,2.07,10.56,rz=7)
    h.box(A,0,32.67,.31,12.08,2.84,11.63,ry=11,rz=8)
    h.box(A,1.31,34.06,.31,8.71,1.98,8.31,rz=-6)
    h.box(G,0,31.64,.21,11.23,.71,10.76,rz=7)
    star(h,3.56,32.39,-5.59,A,1.63)
    for j in range(6):
        h.box('sage' if j%2==0 else F,4.41+j*1.41,
              33.28+2*j-.51*j*j,-3.46,2.31,2.71+j*.19,1.64,rz=29-j*16)
    h.hoop(G,-1.91,27.74,-5.07,1.58,.37,.7,10)
    h.box('wisp',-2.68,28.34,-5.46,1.26,.37,.41,rz=51)
    h.path(G,[(-3.04,26.72,-5.06),(-4.63,24.07,-4.14),(-5.06,26.32,-.18)],.27)
    for s in S:
        purse(p.skirt,s*4.47,11.65,-3.81,3.16)
        p.skirt.box(G,s*4.04,6.36,-3.79,2.54,.78,1.14)
        p.arms[s].box(A,s*X,19.17,-.07,5.31,5.22,5.79,rz=s*7)
        p.arms[s].box(G,s*X,17.06,-.07,5.49,.61,6.06,rz=s*7)
        star(p.arms[s],s*X,19.13,-3.09,F,.94)
        p.legs[s].box(G,s*2.09,2.93,-2.27,1.81,1.41,.67)
    for j in range(4):p.trim.box(W,-1.54+j*1.04,22.63,-3.31,.91,2.42,1.21,rz=13*j-21)
    codex(p.grip[1],X,Y+2.29,-1.54,B)
    a=p.grip[-1]
    q=a.joint('shilling',-X,Y+2.81,-1.07)
    q.hoop(G,-X,Y+2.81,-1.07,1.94,.84,1.17,8)
    q.box('ochre',-X,Y+2.81,-1.07,3.41,3.41,.97)
    star(q,-X,Y+2.81,-1.81,G,1.43)
    m=Motion(p,hold(16,63,2,out=16,reach=28),hold(24,77,-3,out=18,roll=-7),
             look=(7,13,-4),torso=(1,-7,3),free=0,greet='nod',step=16,phase=.18)
    a=m.work(TIME[8])
    m.arms(a,-1,{.23:hold(52,67,0,reach=26,out=11),.51:hold(49,66,6,reach=31,out=12),
                 .7:hold(39,64,3,out=22),.82:hold(15,53,1,out=28)})
    m.turn(a,'shilling',{.17:(4,11,6),.32:(-5,54,-2),.48:(3,123,4),.79:(4,43,-7)})
    m.turn(a,'head',{.18:(-1,23,6),.35:(2,11,-9),.49:(-5,17,8),.74:(-9,28,-6)})
    return finish(p,m,a)


def herald(v=0):
    p=citizen(9,v,hair='curl',brow=-5,boots=L)
    clothes(p,8.16)
    p.cuffs(F,L)
    p.cloak(A,G,15.81)
    h=p.head
    h.box('ochre',0,30.64,.43,9.73,.61,9.87,rz=-7)
    for s in S:
        for j in range(5):
            h.box(G,s*(2.16+.74*j),31.74-j*.48,-4.86+j*.87,
                  1.16,2.41,.72,rz=s*(-24+j*19))
        a=p.arms[s]
        a.box(A,s*X,19.77,-.31,5.21,4.61,5.79,rz=s*7)
        a.box(L,s*X,17.54,-.26,5.26,1.27,5.78,rz=s*8)
        a.box(G,s*X,20.81,-3.31,4.87,.71,.48,rz=s*14)
        p.legs[s].box(L,s*2.09,7.94,-.08,4.72,5.73,4.74)
        for j in S:p.legs[s].box(A,2.09*s+j*1.11,7.94,-2.47,1.19,5.43,.42)
        p.skirt.box(G,s*3.41,11.86,-4.79,.66,13.69,.69)
    a=p.skirt
    a.box(A,0,12.39,-4.29,6.47,11.42,.71)
    for j in range(5):
        a.box(G,-2.51+j*1.26,13.82,-4.73,.81,3.43-abs(2-j)*.43,.57)
    for y in (12.37,15.24):
        a.box(G,0,y,-4.82,6.41,.71,.58)
    a.hoop(G,0,12.39,-4.88,2.46,.54,.54,8,198,342)
    for s in S:
        p.skirt.box(A,1.63*s,6.91,-4.23,3.67,2.19,.92,rz=26*s)
        p.skirt.box(G,1.83*s,6.16,-4.48,3.61,.74,.96,rz=26*s)
    purse(a,4.81,11.47,-1.91,3.11)
    a=p.grip[-1]
    a.box(M,-X,Y+1.93,-1.17,.99,5.51,1.11)
    for j in range(6):
        z=1.16-j*1.87
        r=1.91+.31*j+.16*j*j
        a.box(G if j%3==0 else 'ochre',-X,Y+4.17,z,r,r,2.18,rz=19)
        a.box('ochre',-X,Y+4.17,z,r*.96,r*.96,2.16,rz=64)
    a.hoop(G,-X,Y+4.17,-9.11,3.99,.97,1.29,10)
    a.box(B,-X,Y+4.17,-9.44,5.76,5.71,.63,rz=39)
    a.box(M,-X,Y+4.17,-9.51,6.59,5.11,.64)
    a.box(B,-X,Y+4.17,-9.76,4.67,4.56,.47)
    m=Motion(p,hold(9,21,15,out=39),hold(14,58,-9,out=26,turn=39),
             torso=(3,11,1),look=(9,-9,-3),free=1,greet='wave',pace=.86,phase=.28)
    a=m.work(TIME[9])
    m.arms(a,-1,{.14:hold(33,76,-1,reach=38,out=9,turn=21),
                 .3:hold(44,61,9,reach=45,out=3,turn=3),
                 .69:hold(44,62,11,reach=44,out=4,turn=-11),.82:hold(31,57,-4,reach=24,out=17)})
    m.arms(a,1,{.23:hold(44,27,0,out=78),.39:hold(21,53,6,out=46),
                .51:hold(35,47,12,out=87),.7:hold(47,31,4,out=63)})
    m.turn(a,'head',{.19:(-4,2,4),.31:(5,-4,4),.6:(8,7,-2),.81:(2,11,-3)})
    m.turn(a,'body',{.23:(1,-29,6),.38:(6,-12,3),.66:(9,27,-4),.84:(0,13,-6)})
    say(a)
    return finish(p,m,a)


def artisan(v=1):
    p=citizen(10,v,hair='short',brow=6,boots='mist')
    h=p.head
    sleeved(p,L)
    for s in S:p.fore[s].box(B,s*X,14.49,-.36,3.78,1.11,4.14)
    apron(p,A,F,n=4.71)
    h.box(F,1.11,31.16,.97,8.39,3.23,9.83,rx=9,rz=16)
    h.box(F,3.91,30.39,2.37,4.04,4.14,6.14,rz=21)
    knot(h,5.26,29.12,2.44,F,.84)
    for j in range(6):
        p.hair.box(K,-1.21-j*.83,32.14-j*j*.28,-3.74+.47*j,2.71,
                   3.46,2.63,rx=24,ry=j*33,rz=23-j*11)
    star(h,2.87,32.43,-4.44,F,.89)
    p.pack.box(B,1.37,18.54,5.31,9.11,11.81,5.16)
    for j in range(3):
        x=-1.94+j*3.47
        y=22.07+j%2
        p.pack.box(L,x,y,6.01,2.64,14.89-j*.74,2.77,rz=-x*4)
        p.pack.box('blue',x*1.49,y+7.34-j*.37,6.14,1.39,.71,1.94,rz=-x*4)
        p.pack.box(M,x*1.23,y+2.77,6.01,2.91,1.13,3.07,rz=-x*4)
    for j in range(3):
        x=-2.41+1.21*j
        p.trim.box('wood',x,15.94,-4.39,.68,4.16+j*.76,.69,rz=(1-j)*18)
        p.trim.box('silver',x*1.58+.71,18.39+j*.38,-4.37,
                   1 if j!=1 else 2.46,1.41,.98,rz=(1-j)*18)
    purse(p.skirt,-1.02,12.61,-4.69,5.71,H)
    p.skirt.path(G,[(-4.23,7.91,-4.98),(-4.23,12.47,-4.98),
                     (.31,7.91,-4.98),(-4.23,7.91,-4.98)],.87,.77)
    for j in range(5):
        p.skirt.box(L,2.16+.91*(j%2),5.57+j*.76,-4.37,.82,.59,.47,rz=16)
    hammer(p.grip[1],X,Y,.91)
    m=Motion(p,hold(10,24,-108,out=17,roll=-14),hold(19,54,16,reach=31,out=21),
             look=(-2,-6,5),torso=(0,13,1),greet='nod',phase=.34)
    a=m.work(TIME[10])
    m.arms(a,1,{.18:hold(19,29,-73,out=24),.32:hold(34,69,-13,out=23),
                .49:hold(39,81,-17,out=21),.66:hold(29,36,-68,out=21),
                .73:hold(21,21,-97,out=18)})
    m.arms(a,-1,{.4:hold(16,44,11,out=19,reach=23),.62:hold(3,33,0,out=21)})
    m.turn(a,'head',{.14:(-13,-13,3),.32:(3,-31,-7),.51:(-3,-26,9),
                     .73:(-14,-21,7),.85:(-7,21,-4)})
    return finish(p,m,a)


def cleric(v=0):
    p=citizen(11,v,hair='plait',brow=-6,age=True,bearded=True,shirt=W)
    p.robe(A,G,1.45)
    p.cloak(F,G,18.23)
    sleeves(p,A,G,9.88)
    shawl(p,A,G)
    p.cuffs(W,G)
    h=p.head
    h.box(G,0,29.83,4.69,11.71,10.84,1.59,rz=22)
    h.hoop('ochre',0,30.04,4.53,6.38,1.43,1.91,12)
    h.hoop(G,0,30.04,4.06,6.21,.54,1.74,12)
    for j in range(11):
        h.box(G,0,37.87,4.47,.86,3.44,1.02,rz=j*20-100,pivot=(0,30,4.47))
    h.box(W,0,30.71,-.16,9.87,1.23,9.84,rz=4)
    a=p.body
    a.box(F,0,17.53,-2.49,7.33,10.26,2.07)
    a.box(G,0,17.96,-3.36,6.36,5.33,1.17)
    star(a,0,17.88,-4.03,L,2.39)
    for s in S:
        b=p.skirt
        b.box(A,s*3.27,12.26,-4.38,3.81,15.66,1.01,rz=5*s)
        b.box(G,s*4.99,12.26,-4.78,.46,15.73,.73,rz=5*s)
        b.box(G,s*3.86,4.52,-4.77,4.01,.91,.86)
        for j in range(3):
            b.box('jade',s*(4.03-j*.32),7.13+j*3.31,-5.02,1.81,3.49,.62,rz=s*17)
            b.box(G,s*(3.93-j*.32),7.54+j*3.31,-5.37,1.49,1.77,.38,rz=s*26)
            b.box(F,s*(3.94-j*.32),7.54+j*3.31,-5.57,1.06,1.16,.31,rz=s*29)
            b.box('ochre',s*(2.27+j*1.47),3.73,-4.61,.72,1.72,.68,rz=s*7)
    a=p.grip[-1]
    x=-X
    a.hoop(G,x,Y,-1.66,1.53,.48,.51,7)
    a=a.joint('censer',x,Y-.51,-1.71)
    for s in [-1,0,1]:
        a.beam(M,(x,Y-1.5,-1.71),(x+s*2.1,Y-8,-1.71+s*.66),.39)
        for j in range(4):
            a.box(G,x+s*(.43+j*.47),Y-3.11-j*1.51,-1.79+s*.19*j,.66,.71,.61,rz=s*32)
    for j,(w,metal) in enumerate([(2.1,G),(3.89,M),(5.01,G),(4.24,B),(5.21,G),(3.77,M),(1.81,G)]):
        barrel(a,x,Y-7.16-j*.88,-1.74,metal,w,.98)
    a=a.joint('lit_embers',x,Y-10,-1.74)
    for j in range(3):a.box('cinder',x+(j-1)*1.12,Y-9.74,-3.94,.41,.72,.37)
    p.motion.append(('censer',(9,18,8),.41))
    m=Motion(p,hold(11,51,-8,out=29),hold(19,66,-4,out=24),torso=(1,-12,-2),
             look=(9,12,4),step=11,pace=1.34,free=1,greet='bow',phase=.34)
    a=m.work(TIME[11])
    m.arms(a,1,{.19:hold(27,27,1,out=38),.36:hold(54,36,6,out=41),
                .61:hold(64,41,-6,out=48),.78:hold(31,48,13,out=36)})
    m.arms(a,-1,{.26:hold(32,66,2,out=32),.49:hold(36,72,1,reach=21),
                 .73:hold(37,68,-6,out=36)})
    m.turn(a,'censer',{.19:(11,13,19),.31:(-8,-23,-17),.47:(26,14,-24),
                       .62:(-13,-7,18),.75:(6,11,22),.89:(-6,-11,-9)})
    m.turn(a,'head',{.26:(16,-4,3),.53:(11,16,-6),.76:(-17,-3,4)})
    m.turn(a,'body',{.26:(6,-3,-4),.53:(3,17,4),.81:(-15,-1,0)})
    return finish(p,m,a)


def watch(v=1):
    p=citizen(12,v,hair='plait',brow=12,smile=0,age=True,bearded=True,shirt=D,boots=D)
    p.cloak(A,F,15.17)
    p.cuffs(D,'silver',B)
    p.robe(D,'mist',6.41)
    h=p.head
    h.box(D,0,31.51,0,10.23,3.83,10.36)
    h.box(D,0,33.64,0,8.21,1.79,8.46)
    h.box('silver',0,30.11,-.31,10.34,.93,10.28)
    h.box('mist',0,32.67,.11,1.28,4.17,10.91)
    h.box('silver',0,29.1,-5.47,1.07,3.13,.68,rx=6)
    for s in S:
        h.box(D,s*5.27,27.83,1.44,1.26,5.74,7.86,rz=-16*s)
        h.box('silver',s*5.73,25.34,1.47,1.39,.58,7.94,rz=-16*s)
        a=p.arms[s]
        for j in range(3):
            x=s*(6.11+.54*j)
            a.box(D,x,22.24-j*1.44,.14,5.67-j*.63,2.34,6.31-j*.41,rz=s*(5+j*8))
            a.box('silver',x,21.43-j*1.44,.11,5.88-j*.63,.67,6.47-j*.41,rz=s*(5+j*8))
        a=p.legs[s]
        a.box(D,s*2.09,3.84,-1.89,3.94,5.18,1.91)
        a.box('mist',s*2.09,6.38,-2.43,2.31,2.34,1.38,rz=45)
        a.box('silver',s*2.09,1.91,-3.06,4.07,1.14,1.53)
    h.box(G,0,35.34,1.74,2.29,1.77,2.33)
    crest=h.joint('crest',0,35.47,1.97)
    for j in range(6):
        crest.box(A if j%2 else F,0,36.89+1.41*j-.56*j*j,1.61+j*1.71,
                  3.18-j*.31,2.71,2.81,rx=7+j*11)
    p.motion.append(('crest',(8,6,3),.16))
    b=p.body
    b.box(A,0,18.02,-2.82,7.06,8.89,1.23)
    b.box(L,0,18.21,-3.56,4.89,2.91,.67)
    for j in [-1,0,1]:b.box(L,2.11*j,19.84,-3.61,1.23,1.69,.68)
    b.box(A,0,17.51,-3.94,1.68,1.79,.43)
    b.box(B,0,13.74,-.47,9.81,1.74,7.32)
    b.box(G,0,13.74,-4.37,2.34,2.16,.76)
    b.box(B,0,13.74,-4.76,1.36,1.22,.36)
    p.skirt.box(A,0,8.49,-4.22,5.76,8.97,1.29)
    for s in S:p.skirt.box(L,s*2.47,8.52,-4.93,.62,8.83,.57)
    purse(p.skirt,4.68,11.54,-3.43,3.31)
    a=p.grip[1]
    a.box('wood',X,Y+1.97,-1.36,1.23,36,1.26)
    for j in (-15,-9,9,13,17):a.box(G,X,Y+j,-1.36,1.62,1.14,1.61)
    a.box(D,X,Y+16.26,-1.44,2.07,6.63,2.44)
    for j in range(4):
        a.box('silver',X,Y+19.91+j*.99,-1.41,2.01-j*.42,1.33,1.96-j*.38)
    a.box(D,X+.44,Y+15.34,-1.41,8.21,2.74,1.82)
    a.box('mist',X+3.44,Y+15.29,-1.41,2.77,5.23,1.68)
    for s in S:
        a.box('silver',X+5.17,Y+15.29+1.51*s,-1.41,1.04,4.74,1.13,rz=-s*9)
        a.box('mist',X+4.16,Y+15.29+3.21*s,-1.41,2.29,2.41,1.14,rz=-s*21)
        a.box(F,X+.96*s,Y+9,-1.43,1.03,4.41,.77,rz=s*11)
    m=Motion(p,hold(11,59,1,out=19,roll=-4),hold(19,57,-8,out=21,reach=41),
             look=(3,-9,-1),torso=(2,13,-2),step=25,pace=.94,phase=.28,greet='nod',free=-1)
    a=m.work(TIME[12])
    m.turn(a,'head',{.17:(1,-36,-6),.33:(-9,-34,1),.51:(0,7,4),.67:(6,39,0),.86:(-4,28,-3)})
    m.turn(a,'body',{.21:(-3,-16,-4),.49:(1,4,-3),.72:(0,24,4)})
    m.arms(a,1,{.24:hold(13,58,4,out=21,roll=-12),.59:hold(17,54,1,out=12),
                .72:hold(19,57,1,out=16,roll=-4)})
    m.arms(a,-1,{.34:hold(16,56,-6,out=24),.58:hold(74,73,6,out=11,reach=19),
                 .75:hold(71,76,13,out=13,reach=26),.82:hold(56,51,1,out=21)})
    return finish(p,m,a)


def sweeper(v=0):
    p=citizen(13,v,hair='curl',brow=-3,width=.93,boots=B)
    p.robe(A,F,6.43)
    h=p.head
    h.box(A,0,31.39,0,10.47,3.61,10.41,rz=17)
    h.box(F,1.51,32.61,.31,10.16,3.01,9.71,rz=9)
    h.box(A,4.47,33.46,.62,6.38,3.07,6.24,rz=-7)
    h.box(H,6.67,32.87,.76,1.19,3.23,5.23,rz=-21)
    h.box(F,8.27,31.77,.71,3.74,3.51,3.11,rz=33)
    h.box(A,9.61,30.52,.76,1.76,2.61,2.04,rz=16)
    a=h.joint('toggle',9.66,29.71,.78)
    a.box(B,9.67,27.76,.78,.51,4.26,.47)
    for j in (26.23,28.41):a.box(G,9.67,j,.78,.91,.92,.94)
    p.motion.append(('toggle',(11,4,9),.27))
    p.scarf(C,B)
    sleeved(p,A)
    for s in S:
        p.body.box(L,0,17.81,-2.57,3.37,7.61,1.26)
        p.body.box(F,s*2.36,18.23,-2.72,1.88,9.44,1.27,rz=-s*7)
        p.skirt.box(B,s*1.03,9.34,-3.86,2.16,6,.74,rz=s*6)
        p.arms[s].box(L,X*s,17.21,.07,4.77,1.66,4.86,rz=s*7)
        p.legs[s].box(L,s*2.09,5.71,0,4.16,1.63,4.11)
    for a,x,y,z,mat in [(p.skirt,3.32,8.89,-3.87,H),(p.arms[1],6.28,20.1,-2.37,L),
                        (p.skirt,-3.76,10.91,-3.76,'sage'),(p.arms[-1],-6.7,19.94,-2.37,B)]:
        a.box(mat,x,y,z,2.59,2.41,.61,rz=-9)
        for j in range(3):a.box(L,x-1+j,y+1-.16*j,z-.36,.34,.61,.23,rz=21)
    a=p.grip[-1]
    a.box('wood',-X,Y-1.11,-1.21,1.11,23.41,1.16)
    for j in range(9):
        x=j-4
        a.box('straw' if j%2==0 else H,-X+x*.46,Y-11.84,-1.26+(j%3)*.56,
              .94,6.76-j%2,1.29,rx=-12+j*3,rz=x*7)
    for j in range(3):barrel(a,-X,Y-6.88-1.21*j,-1.09,L,2.34+j*.68,.83)
    a=p.grip[1].joint('pail',X,Y,-.44)
    a.hoop(B,X,Y-3.26,-1.41,3.57,.51,.58,9,0,180)
    barrel(a,X,Y-6.11,-1.41,H,6.43,5.78)
    for y in [-8.78,-4.23]:barrel(a,X,Y+y,-1.41,B,6.73,.81)
    a.box(L,X-.23,Y-4.62,-4.58,2.91,3.46,1.24,rz=9)
    a.box(W,X-.21,Y-6.26,-4.85,3.17,.56,.96,rz=9)
    p.motion.append(('pail',(11,6,11),.23))
    m=Motion(p,hold(6,18,-1,out=22),hold(17,54,1,out=19,roll=8),
             look=(1,17,4),torso=(-8,-13,-1),free=0,phase=.4,greet='nod')
    a=m.work(TIME[13])
    m.arms(a,-1,{.14:hold(23,43,11,out=35,roll=-17),.31:hold(28,41,7,reach=24,roll=22),
                 .51:hold(21,41,11,out=33,roll=-19),.68:hold(29,41,4,reach=24,roll=21),
                 .86:hold(21,43,10,out=21,roll=-4)})
    m.arms(a,1,{.23:hold(-8,14,7,out=27),.53:hold(8,19,10,out=31),.77:hold(-2,18,8,out=27)})
    m.turn(a,'body',{.16:(-12,13,4),.31:(-14,-19,-3),.48:(-11,19,1),.68:(-13,-16,-3),.85:(-7,6,4)})
    m.turn(a,'head',{.19:(-15,24,1),.33:(-14,-8,-3),.52:(-16,23,4),.73:(-13,3,-4)})
    a.sway('pail',(-9,6,8),.39,cycles=2)
    return finish(p,m,a)


def market(v=1):
    p=citizen(14,v,hair='curl',brow=-6,width=1.04)
    h=p.head
    h.box(L,.11,32.23,1.34,9.84,2.91,9.48,rx=16,rz=9)
    h.box(L,1.93,31.33,4.28,9.43,4.19,4.61,ry=9,rz=11)
    for j in range(4):
        h.box(C,2.61,33.66-j*.41,-2.11+j*2.09,.76,.71,1.71,rx=16,rz=11)
        h.box(C,4.89,32.67-j*.51,-2.41+j*2.41,.56,.78,1.22,rx=16,rz=11)
    knot(h,3.76,29.23,4.82,L,.88,-1)
    p.robe(A,F,1.56 if v%2 else 5.41)
    for s in S:
        p.arms[s].box(A,s*X,19.86,.12,5.26,5.37,5.81,rz=6*s)
        p.arms[s].box(W,s*X,17.17,.16,5.41,1.46,5.91,rz=9*s)
        p.body.box(F,s*3.23,20.96,-3.24,1.71,5.16,.97,rz=-18*s)
        p.skirt.box(A,s*5.27,8.01,-.1,3.49,9.42,7.14,rz=s*13)
    p.body.box(F,0,17.71,-2.98,7.91,6.41,.87)
    p.body.box(B,0,13.81,-.36,9.76,2.11,7.46)
    for j in range(5):
        p.body.box(L,0,15.93+.91*j,-3.61,2.76,.36,.47,rz=26*(-1)**j)
    p.skirt.box(L,0,8.31,-4.03,8.76,8.94,1.41)
    p.skirt.box(C,0,6.73,-4.81,8.79,.51,.51)
    for j in (-1,0,1):
        x=j*2.67
        for s in S:p.skirt.box(F,x+s*.62,5.61,-4.91,.63,1.74,.57,rz=-s*41)
    purse(p.skirt,5.57,11.46,-1.26,3.76)
    a=p.body.joint('apples',0,16.58,-7.83)
    basket(a,0,16.41,-7.83,10.16)
    for j in range(5):
        x=-3.64+1.86*j
        y=20.44+(j%3)*.42
        z=-8.01-1.31*(j%2)
        a.box(C if j!=2 else 'ochre',x,y,z,2.84,2.61,2.57,ry=j*24,rz=21-j*11)
        a.box(B,x,y+1.78,z,.38,1.23,.46,rz=-17)
        a.box('sage',x+.89,y+1.98,z,1.61,.69,.91,rz=29)
        a.box(P,x-.59,y+.67,z-1.29,.48,.44,.23)
    a.box(W,-2.26,18.93,-11.09,4.61,4.16,1.39,rx=14,rz=12)
    for j in range(3):
        a.box(C,-3.89+j*1.51,18.96,-11.87,.57,4.27,.47,rx=13,rz=12)
        a.box(C,-2.29,17.94+j,-11.98,4.63,.34,.31,rz=12)
    p.motion.append(('apples',(1,2,2),.21))
    m=Motion(p,hold(23,46,1),hold(23,46,1),free=0,look=(6,-11,-3),
             torso=(2,19,3),step=16,phase=.36,greet='nod')
    a=m.work(TIME[14])
    m.turn(a,'head',{.19:(-13,-3,6),.32:(-11,-13,1),.58:(13,-27,-6),.77:(8,21,3),.86:(4,16,6)})
    m.turn(a,'body',{.22:(-1,-6,-2),.43:(1,4,1),.62:(0,-11,-4),.81:(2,11,4)})
    m.arms(a,1,{.19:hold(24,51,1,reach=6),.36:hold(35,65,9,reach=34),.48:hold(21,56,6,reach=19),
                .64:hold(36,68,-9,reach=14,out=39),.77:hold(26,51,1,out=24)})
    m.arms(a,-1,{.34:hold(24,47,0,reach=9),.68:hold(16,62,0,reach=9)})
    m.turn(a,'apples',{.26:(-.41,.43,-.13),.46:(-.91,.14,-.21),.67:(-1.21,.51,-.07)},True)
    say(a)
    return finish(p,m,a)


def noble(v=0):
    p=citizen(15,v,brow=4,width=.925,hair='bun',boots='coal',smile=0)
    p.locks()
    p.head.box(K,-1.44,32.14,-3.54,5.14,3.76,3.71,rz=-16)
    p.head.box(K,1.93,31.36,-4.36,3.94,2.21,1.91,rz=31)
    for j in range(4):p.hair.box(K,3.43+j*.62,31.36-j*1.31,-2.03+j*1.36,2.13,3.18,3.23,rz=j*23)
    p.robe('coal',B,7.06)
    p.cloak(A,W,20.17)
    p.cuffs(A,W)
    shawl(p,F,G)
    a=p.body
    a.box('coal',0,17.91,-.91,7.81,9.47,4.73)
    a.box(W,0,21.47,-3.49,2.94,3.67,1.47)
    knot(a,0,22.31,-3.87,W,.72)
    for s in S:
        p.arms[s].box(A,s*X,19.43,.21,5.03,5.73,5.71,rz=s*6)
        p.fore[s].box(W,s*X,14.97,.23,5.06,2.11,5.24,rz=s*4)
        if s>0:
            q=p.cape
            q.box(A,6.16,12.38,3.36,5.19,19.71,4.31,rz=16)
            q.box(W,9.06,12.86,2.37,2.11,20.13,3.17,rz=16)
            for j in range(6):
                q.box('coal',11.23-j*.81,5.47+j*2.96,1,.49,1.31,.68,rz=11)
        else:
            a=p.arms[s]
            a.box(W,-6.43,22.07,-.26,6.14,3.28,6.36,rz=-11)
            for j in range(4):
                a.box('coal',-8.74+j*1.31,21.51+j%2*1.33,-3.36,.59,1.01,.67,rz=-14)
        p.legs[s].box(G,s*2.08,1.83,-3.41,2.11,1.51,.73)
        p.legs[s].box(B,s*2.08,1.83,-3.87,1.27,.74,.39)
        star(p.trim,3.61*s,21.21,-4.09,'ochre',1.41)
    p.trim.hoop(G,0,21.54,-4.17,3.68,.48,.53,11,190,350)
    p.trim.hoop(G,0,20.36,-4.1,3.97,.41,.51,11,200,340)
    star(p.trim,0,16.6,-4.24,'gem',1.23)
    a=p.grip[-1]
    a.box('coal',-X,Y-6.78,-.92,1.04,16.58,1.04)
    for y in [-14.67,-3.44,-2.11,1.47]:
        a.box(G,-X,Y+y,-.93,1.46,.84,1.51)
    a.box(G,-X,Y+2.66,-1.12,2.03,2.49,2.43,rz=-31)
    a.box(G,-X+.34,Y+3.44,-2.16,2.47,2.16,2.32)
    a.box('ochre',-X+1.69,Y+3.24,-2.19,1.57,.94,1.66,rz=-21)
    a.box(B,-X+.68,Y+3.66,-3.41,.61,.54,.46)
    m=Motion(p,hold(-8,39,2,out=14,reach=11),hold(9,54,-2,out=16),
             torso=(5,-9,-1),look=(14,9,-4),greet='nod',free=1,step=13,pace=1.17,phase=.11)
    a=m.work(TIME[15])
    m.arms(a,1,{.19:hold(3,49,0,out=31),.36:hold(31,87,-3,reach=28),
                .48:hold(36,96,1,reach=37),.56:hold(32,87,4,reach=26),
                .62:hold(28,94,1,reach=34),.79:hold(8,51,1,out=23)})
    m.turn(a,'head',{.16:(9,-9,3),.31:(0,-36,1),.52:(-4,-19,6),.76:(13,19,1),.91:(17,11,-3)})
    m.turn(a,'body',{.31:(1,12,7),.6:(1,-4,-7),.86:(8,-16,-3)})
    return finish(p,m,a)


PEOPLE=GUILD+(banker,herald,artisan,cleric,watch,sweeper,market,noble)


def off_watch(p,i,v):
    # The pillow is the origin. Each of the four cuts rests its weight
    # differently, on a shoulder, curled round a knee or facing the ceiling.
    if 'shin_left' not in p.rig.joints:
        p.bend_knees()
    breath=4.32+.148*((i*5+3*v)%11)
    a=p.rig.clip('sleep',breath,True)
    tip=(-1,1,-1,1)[v]
    yaw=(7,23,36,1)[v]*tip
    a.rot('root',{0:(90,180,0)})
    a.move('root',{0:(0,2.47,23.94)})
    a.move('blink',{0:(0,-1.3,-1.13)})
    a.sway('body',(1.19,.94,.24),.1,(1,yaw,tip*1.19))
    a.sway('head',(1.61,1.97,1.06),.22,(4,tip*(21-v*3),tip*4))
    for s,k in ((-1,'left'),(1,'right')):
        arm=s==tip
        a.rot('arm_'+k,{0:((24 if arm else 12),s*(37 if arm else 8),s*5)})
        a.sway('fore_'+k,(1.22,1.46,1),.09,(51 if arm else 23,s*(28 if arm else 9),0))
        a.rot('leg_'+k,{0:((19 if arm and v in (1,2) else 3),yaw*.51,s*3)})
        a.rot('shin_'+k,{0:(-29 if arm and v in (1,2) else -6,0,0)})


def write(g):
    for i,actor in enumerate(PEOPLE):
        for v in range(4):
            p=actor(v)
            assert p.trade==i
            off_watch(p,i,v)
            from folk_portraits import refine
            refine(p,i,v)
            weave(p.rig,p.swatches).write(g)
