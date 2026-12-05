import subprocess, numpy as np, sys
from scipy import ndimage
f='IMG_2508.mov'; FPS=240.0
color=sys.argv[1]; a0=int(sys.argv[2]); a1=int(sys.argv[3]); D=91.4 if color=='red' else 71.1
X0,Y0,W,H=300,0,1300,720
p=subprocess.run(['ffmpeg','-v','error','-i',f,'-vf',f"select='between(n\\,{a0}\\,{a1})',crop={W}:{H}:{X0}:{Y0}",'-vsync','0','-f','rawvideo','-pix_fmt','rgb24','-'],capture_output=True)
fr=np.frombuffer(p.stdout,np.uint8).reshape(-1,H,W,3).astype(np.float32)
ref=fr[0].mean(-1)[540:700,100:1200]
BG=np.median(fr[:6],axis=0)
def shift(g):
    A=np.fft.fft2(ref-ref.mean()); B=np.fft.fft2(g-g.mean()); R=A*np.conj(B); R/=np.abs(R)+1e-9
    c=np.fft.ifft2(R).real; i,j=np.unravel_index(np.argmax(c),c.shape)
    if i>c.shape[0]//2: i-=c.shape[0]
    if j>c.shape[1]//2: j-=c.shape[1]
    return i,j
rows=[]
for k,im in enumerate(fr):
    r,g,b=im[...,0],im[...,1],im[...,2]
    m=((r>140)&(r>1.7*g)&(r>1.7*b)) if color=="red" else ((r>140)&(g>130)&((r+g)/2-b>75))
    m&=(np.abs(im-BG).sum(-1)>70)
    m[600:,:]=False   # the robot and floor (yellow balls lie there)
    m=ndimage.binary_opening(m,iterations=1); lab,n=ndimage.label(m)
    if n==0: continue
    sz=ndimage.sum(m,lab,range(1,n+1)); j=int(np.argmax(sz))
    if sz[j]<150: continue
    mm=ndimage.binary_fill_holes(lab==j+1); ys,xs=np.nonzero(mm)
    if xs.min()<2 or ys.min()<2 or xs.max()>W-3: continue
    dy,dx=shift(im.mean(-1)[540:700,100:1200])
    cx,cy=xs.mean()-dx,ys.mean()-dy
    ev=np.linalg.eigvalsh(np.cov(np.vstack([xs,ys]))); dmin=4*np.sqrt(ev[0]); dmaj=4*np.sqrt(ev[1])
    rows.append((a0+k,cx,cy,dmin,dmaj,dx,dy))
R=np.array(rows)
for row in R: print('%d  x %7.1f y %7.1f  d %5.1f/%5.1f  shake %d,%d'%tuple(row))
np.save(f'side_{color}_{a0}.npy',R)
