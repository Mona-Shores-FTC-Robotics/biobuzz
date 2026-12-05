import sys; sys.path.insert(0,'.')
from multiprocessing import Pool
import shot_model as S
from shot_model import bounce
E,MU,TILT=0.325,0.25,5.0; Z0=17.0; RANGES=(35,40,45,50,55,60)
def win(args):
    piece,R,el=args; return (args, S.speed_window(piece,R,Z0,el,lo=150,hi=360,step=1.0))
def main():
    designs=[(lo,up) for lo in (13.5,14.0,14.5,15.0,15.5) for up in (19.5,20.0,20.5,21.0,21.5)]
    els=set()
    for lo,up in designs: els.add(('POLLEN',round(bounce(up,E,MU)[0],2))); els.add(('NECTAR',round(bounce(lo+TILT,E,MU)[0],2)))
    jobs=[(p,R,el) for p,el in els for R in RANGES]
    with Pool(8) as pool: W=dict(pool.map(win,jobs))
    for lo,up in designs:
        elP,srP=bounce(up,E,MU); elN,srN=bounce(lo+TILT,E,MU); out=[]
        for d in (0.0,0.04,0.08):
            per=[]
            for R in RANGES:
                wp=W[('POLLEN',R,round(elP,2))]; wn=W[('NECTAR',R,round(elN,2))]
                if not wp or not wn: per.append(-99); continue
                def band(w,sr,k): m=(w[0]+w[1])/2/sr/k; h=(w[1]-w[0])/2/sr/k*0.5; return m-h,m+h,m
                a0,a1,am=band(wp,srP,1); b0,b1,bm=band(wn,srN,1-d)
                per.append(round(100*(min(a1,b1)-max(a0,b0))/am,1))
            out.append((min(per),min(per[1:5]),per))
        print(f'NECTAR {lo:4.1f} / POLLEN {up:4.1f}: exit P {elP:4.1f} N {elN:4.1f} | worst 35–60, 40–55 at NECTAR 0% / 4% / 8% slower: '
              + '  '.join(f'{o[0]:5.1f},{o[1]:5.1f}' for o in out), flush=True)
main()
