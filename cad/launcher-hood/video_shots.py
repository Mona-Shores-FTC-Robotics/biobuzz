import subprocess, numpy as np, json
from scipy import ndimage
EV={ # clip: (color, fps, diam_mm, [(g0,g1)])
 '2496':('yellow',120,71.1,[(613,618),(631,635),(668,673),(696,701)]),
 '2497':('yellow',120,71.1,[(168,175),(191,196),(254,260),(262,268)]),
 '2498':('yellow',120,71.1,[(143,149),(168,174),(200,209),(238,243)]),
 '2499':('yellow',120,71.1,[(229,235),(268,274),(292,297),(331,337),(373,379)]),
 '2507':('yellow',240,71.1,[(673,685),(722,733),(775,786),(841,852),(905,916)]),
 '2500':('red',120,91.4,[(183,187),(232,237),(281,285),(337,341)]),
 '2501':('red',240,91.4,[(305,323),(418,435),(529,546)]),
 '2502':('red',240,91.4,[(417,435),(510,526),(636,652)]),
 '2503':('red',240,91.4,[(357,374),(455,469),(578,596)]),
 '2506':('red',240,91.4,[(666,683)]),
}
S=2; W,H=1080//S,1920//S
def grab(f,a0,a1):
    p=subprocess.run(['ffmpeg','-v','error','-i',f,'-vf',f"select='between(n\\,{a0}\\,{a1})',scale={W}:{H}",'-vsync','0','-f','rawvideo','-pix_fmt','rgb24','-'],capture_output=True)
    return np.frombuffer(p.stdout,np.uint8).reshape(-1,H,W,3).astype(np.float32)
F=1500.0
res=[]
for clip,(col,fps,D,evs) in EV.items():
    f=f'IMG_{clip}.mov'
    for g0,g1 in evs:
        pad=3 if fps==120 else 6
        a0=max(0,g0-pad); fr=grab(f,a0-8,g1+pad); B=np.median(fr[:5],axis=0); fr=fr[8:]
        pts=[]
        for k,im in enumerate(fr):
            r,g,b=im[...,0],im[...,1],im[...,2]; d=np.abs(im-B).sum(-1)
            m=((r>120)&(g>110)&(b<130)&(r+g>2.4*b) if col=='yellow' else (r>110)&(r>1.6*g)&(r>1.5*b))&(d>60)
            m=ndimage.binary_opening(m,iterations=2)
            lab,nl=ndimage.label(m)
            if nl==0: continue
            sz=ndimage.sum(m,lab,range(1,nl+1)); m=lab==(1+int(np.argmax(sz)))
            m=ndimage.binary_fill_holes(m)
            n=m.sum()
            if n<300: continue
            ys,xs=np.nonzero(m)
            if xs.min()<=1 or ys.min()<=1 or xs.max()>=W-2 or ys.max()>=H-2: continue
            cx,cy=xs.mean(),ys.mean(); C=np.cov(np.vstack([xs-cx,ys-cy])); ev=np.linalg.eigvalsh(C)
            dmin=4*np.sqrt(max(ev[0],1e-6))*S
            pts.append((a0+k,cx*S,cy*S,dmin,n))
        if len(pts)<3: res.append(dict(clip=clip,ev=(g0,g1),note='too few frames')); continue
        P=np.array(pts)
        big=P[:,4]>0.45*P[:,4].max(); P=P[big]
        # contact = frame of max x (rightmost) among those; outgoing = after it with x decreasing
        ic=int(np.argmax(P[:,1])); out=P[ic+1:]; inn=P[:ic+1]
        def vel(Q):
            if len(Q)<3: return None
            Z=F*D/Q[:,3]; X=(Q[:,1]-540)*Z/F; Y=-(Q[:,2]-960)*Z/F; t=(Q[:,0]-Q[0,0])/fps
            vx,vy,vz=[np.polyfit(t,c,1)[0]/1000 for c in (X,Y,Z)]
            # speed robust to depth: in-image speed only
            vi=np.hypot(vx,vy)
            return dict(up=vy,left=-vx,toward=-vz,speed=float(np.sqrt(vx*vx+vy*vy+vz*vz)),elev=float(np.degrees(np.arctan2(vy,np.hypot(vx,vz)))),n=len(Q),Z=float(Z.mean()))
        res.append(dict(clip=clip,ev=(g0,g1),contact_frame=int(P[ic,0]),out=vel(out),inn=vel(inn)))
for r in res:
    o=r.get('out'); i=r.get('inn')
    s=f"{r['clip']} {r['ev']}: "
    if o: s+=f"OUT elev {o['elev']:5.1f} speed {o['speed']:4.2f} (up {o['up']:.2f} left {o['left']:.2f} toward {o['toward']:.2f}, n{o['n']}, Z{o['Z']:.0f})"
    else: s+="OUT -"
    if i: s+=f" | IN up {i['up']:.2f} speed {i['speed']:.2f} n{i['n']}"
    if 'note' in r: s+=r['note']
    print(s)
json.dump(res,open('allshots.json','w'),default=float,indent=1)
