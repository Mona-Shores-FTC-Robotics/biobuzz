import trimesh, numpy as np, json
import os
M=os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'advantagescope', 'Robot_BIOBUZZ') + '/'
AX=np.array([-0.0844,-0.06791]); A=np.radians(51.5)
def hood_frame(v):
    """model metres -> mm in a frame: origin on turret axis at z=0 floor, x along the shot (51.5 deg CCW of nose), y left of shot, z up"""
    p=v[:,:2]-AX; c,s=np.cos(-A),np.sin(-A)
    x=p[:,0]*c-p[:,1]*s; y=p[:,0]*s+p[:,1]*c
    return np.c_[x,y,v[:,2]]*1000
def meshes(f):
    s=trimesh.load(M+f)
    out={}
    for name in s.graph.nodes_geometry:
        T,g=s.graph[name]; m=s.geometry[g].copy(); m.apply_transform(T)
        m.vertices=hood_frame(m.vertices); out[name]=m
    return out
