import sys, math; sys.path.insert(0,'.')
import numpy as np, matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
from matplotlib.patches import Polygon
from shot_model import *
E,MU=0.325,0.25
srP=bounce(18.5,E,MU)[1]; srNF=bounce(20.5,E,MU)[1]; NS=0.915*srP/srNF
def face(lo,up,s345):
    sc=s345+math.tan(math.radians(lo))*71
    return [(s345,345),(sc,416),(sc+math.tan(math.radians(up))*29.9,445.9)]
F=face(15.5,18.5,-50.0); Gf=face(13.5,18.5,-49.0)
fig,(a,b)=plt.subplots(1,2,figsize=(15,7.2),gridspec_kw=dict(width_ratios=[1,1.7]))
for pts,col,lab in ((F,'#888','hood F: 15.5° under 18.5°'),(Gf,'#c0392b','hood G: 13.5° under 18.5°')):
    a.plot(*zip(*pts),color=col,lw=3,label=lab)
a.axhline(416,color='k',ls=':',lw=0.8); a.text(-58,417.5,'crease h 416',fontsize=8)
a.axvline(0,color='k',lw=0.6,ls='-.'); a.text(1,447,'turret axis',fontsize=8)
a.axhline(445.9,color='#555',lw=0.6); a.text(-58,447,'lip h 445.9',fontsize=8)
a.axhspan(385,410,xmin=0,xmax=0.25,color='#7b3fa0',alpha=0.15); a.text(-59,395,'NECTAR\ntouches here',color='#7b3fa0',fontsize=8)
a.axhspan(420,445,xmin=0,xmax=0.25,color='#d4a000',alpha=0.18); a.text(-59,428,'POLLEN\ntouches here',color='#8a6d00',fontsize=8)
a.annotate('G lip 1.65 mm behind F',xy=Gf[2],xytext=(-12,436),fontsize=8,arrowprops=dict(arrowstyle='->'))
a.annotate('NECTAR face 2° more upright',xy=(Gf[0][0]+8*0.24,375),xytext=(-25,360),fontsize=8,arrowprops=dict(arrowstyle='->'))
a.set_xlim(-60,30); a.set_ylim(340,452); a.set_aspect('equal'); a.grid(alpha=.3); a.legend(loc='lower right',fontsize=9)
a.set_xlabel('s, mm along the shot from the turret axis'); a.set_ylabel('h, mm above the floor'); a.set_title('F and G in section (turret at home)')
R=45.0; Z0=17.0
def path(piece,v,el,dt=0.001):
    p=PIECES[piece];k=drag_k(p);X=AIM_X+R;Z=Z0;vx=-v*math.cos(math.radians(el));vz=v*math.sin(math.radians(el));xs=[X];zs=[Z]
    for _ in range(4000):
        s=math.hypot(vx,vz);vx+=-k*s*vx*dt;vz+=(-386.09-k*s*vz)*dt;X+=vx*dt;Z+=vz*dt;xs.append(X);zs.append(Z)
        vv,ww=world_to_rocker(X,Z)
        if Z<0 or (vv<OPEN and (ww<FLOOR+p['d']/2 or vv<BACK+p['d']/2)): break
    return np.array(xs)-AIM_X,np.array(zs)
elP=bounce(18.5,E,MU)[0]; w=speed_window('POLLEN',R,Z0,elP,step=0.5); vP=(w[0]+w[1])/2; wheel=vP/srP
cases=[('POLLEN, F or G','POLLEN',wheel*srP,elP,'#d4a000','-'),
       ('NECTAR on F, boost 55','NECTAR',wheel*(1+55/1650.)*NS*srNF,bounce(20.5,E,MU)[0],'#7b3fa0',':'),
       ('NECTAR on G, boost 110','NECTAR',wheel*(1+110/1650.)*NS*bounce(18.5,E,MU)[1],bounce(18.5,E,MU)[0],'#7b3fa0','-')]
cell=[rocker_to_world(*q) for q in ((OPEN,FLOOR),(BACK,FLOOR),(BACK,ROOF),(OPEN,ROOF))]
b.add_patch(Polygon([(x-AIM_X,z) for x,z in cell],closed=False,fill=False,ec='k',lw=2.5))
b.axhspan(58,60,color='#3a9a3a',alpha=0.15); b.text(44,58.6,'target apex 58–60 in',color='#2a6a2a',fontsize=9)
for lab,pc,v,el,col,ls in cases:
    xs,zs=path(pc,v,el); ok=fly(pc,R,Z0,v,el)
    b.plot(xs,zs,color=col,ls=ls,lw=2.2,label=f'{lab}: {el:.0f}°, {v*0.0254:.2f} m/s → '+('in' if ok else 'short'))
b.set_xlim(-12,48); b.set_ylim(10,72); b.set_aspect('equal'); b.invert_xaxis(); b.grid(alpha=.3); b.legend(loc='lower left',fontsize=9)
b.set_xlabel('in from the CELL aim point'); b.set_ylabel('in above the floor')
b.set_title('45 in, wheels at POLLEN\'s speed: NECTAR on F lands short;\non G, one boost puts it on POLLEN\'s arc (model, calibrated to the video)')
plt.tight_layout(); plt.savefig('/home/user/biobuzz/cad/launcher-hood/hood_G_from_video.png',dpi=100)
