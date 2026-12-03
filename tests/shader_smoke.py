import ctypes as C, os, re, pathlib, numpy as np
os.environ['EGL_PLATFORM']='surfaceless';os.environ['LIBGL_ALWAYS_SOFTWARE']='1'
egl=C.CDLL('libEGL.so.1');I=C.c_int;U=C.c_uint;P=C.c_void_p;F=C.c_float
for n,ret,args in [('eglGetDisplay',P,[P]),('eglInitialize',U,[P,C.POINTER(I),C.POINTER(I)]),('eglBindAPI',U,[U]),('eglChooseConfig',U,[P,C.POINTER(I),C.POINTER(P),I,C.POINTER(I)]),('eglCreatePbufferSurface',P,[P,P,C.POINTER(I)]),('eglCreateContext',P,[P,P,P,C.POINTER(I)]),('eglMakeCurrent',U,[P,P,P,P]),('eglGetProcAddress',P,[C.c_char_p])]:
 f=getattr(egl,n);f.restype=ret;f.argtypes=args
d=egl.eglGetDisplay(None);a=I();b=I();assert egl.eglInitialize(d,C.byref(a),C.byref(b));assert egl.eglBindAPI(0x30A0)
attrs=(I*13)(0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3033,1,0x3040,4,0x3038);cfg=P();n=I();assert egl.eglChooseConfig(d,attrs,C.byref(cfg),1,C.byref(n)) and n.value
surf=egl.eglCreatePbufferSurface(d,cfg,(I*5)(0x3057,64,0x3056,64,0x3038));ctx=egl.eglCreateContext(d,cfg,None,(I*3)(0x3098,2,0x3038));assert surf and ctx and egl.eglMakeCurrent(d,surf,surf,ctx)
def gl(name,r,*a):
 ptr=egl.eglGetProcAddress(name.encode());assert ptr,name;return C.CFUNCTYPE(r,*a)(ptr)
g={}
for name,r,args in [('GetString',C.c_char_p,[U]),('CreateShader',U,[U]),('ShaderSource',None,[U,I,C.POINTER(C.c_char_p),C.POINTER(I)]),('CompileShader',None,[U]),('GetShaderiv',None,[U,U,C.POINTER(I)]),('GetShaderInfoLog',None,[U,I,C.POINTER(I),P]),('CreateProgram',U,[]),('AttachShader',None,[U,U]),('LinkProgram',None,[U]),('GetProgramiv',None,[U,U,C.POINTER(I)]),('GetProgramInfoLog',None,[U,I,C.POINTER(I),P]),('UseProgram',None,[U]),('GetAttribLocation',I,[U,C.c_char_p]),('GetUniformLocation',I,[U,C.c_char_p]),('Uniform1i',None,[I,I]),('Uniform1f',None,[I,F]),('Uniform2f',None,[I,F,F]),('Uniform4f',None,[I,F,F,F,F]),('UniformMatrix4fv',None,[I,I,U,C.POINTER(F)]),('EnableVertexAttribArray',None,[U]),('VertexAttribPointer',None,[U,I,U,U,I,P]),('GenTextures',None,[I,C.POINTER(U)]),('BindTexture',None,[U,U]),('TexParameteri',None,[U,U,I]),('TexImage2D',None,[U,I,I,I,I,I,U,U,P]),('Viewport',None,[I,I,I,I]),('DrawArrays',None,[U,I,I]),('ReadPixels',None,[I,I,I,I,U,U,P]),('GetError',U,[])]:g[name]=gl('gl'+name,r,*args)
print('GPU',g['GetString'](0x1F01).decode(),g['GetString'](0x1F02).decode())
file=(pathlib.Path(__file__).resolve().parents[1] / 'app/src/main/java/com/dualvlog/diagnostics/VlogShader.java').read_text()
vert=re.search(r'VERTEX="(.*?)";',file).group(1);body=re.search(r'BODY="""\n(.*?)""";',file,re.S).group(1)
def compile(kind,src):
 s=g['CreateShader'](kind);buf=C.c_char_p(src.encode());g['ShaderSource'](s,1,C.byref(buf),None);g['CompileShader'](s);ok=I();g['GetShaderiv'](s,0x8B81,C.byref(ok));log=C.create_string_buffer(4096);g['GetShaderInfoLog'](s,4096,None,log);assert ok.value,log.value;return s
def program(frag):
 p=g['CreateProgram']();g['AttachShader'](p,compile(0x8B31,vert));g['AttachShader'](p,compile(0x8B30,frag));g['LinkProgram'](p);ok=I();g['GetProgramiv'](p,0x8B82,C.byref(ok));log=C.create_string_buffer(4096);g['GetProgramInfoLog'](p,4096,None,log);assert ok.value,log.value;return p
header='precision mediump float;varying vec2 vUv;uniform '
p=program(header+'sampler2D uTex;\n'+body)
print('2D shader link PASS')
if b'GL_OES_EGL_image_external' in g['GetString'](0x1F03):
 program('#extension GL_OES_EGL_image_external : require\n'+header+'samplerExternalOES uTex;\n'+body);print('OES shader link PASS')
else:print('OES unsupported on host')
g['UseProgram'](p)
loc=lambda n:g['GetUniformLocation'](p,n.encode())
vertices=(F*8)(-1,-1,1,-1,-1,1,1,1);uv=(F*8)(0,0,1,0,0,1,1,1)
for n,arr in [('aPos',vertices),('aUv',uv)]:
 i=g['GetAttribLocation'](p,n.encode());g['EnableVertexAttribArray'](i);g['VertexAttribPointer'](i,2,0x1406,0,0,C.cast(arr,P))
g['UniformMatrix4fv'](loc('uTransform'),1,0,(F*16)(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1));g['Uniform1i'](loc('uTex'),0);g['Uniform4f'](loc('uColor'),.24,.14,.24,.018);g['Uniform2f'](loc('uDetail'),.38,.16);g['Uniform2f'](loc('uStep'),1/64,1/64)
t=U();g['GenTextures'](1,C.byref(t));g['BindTexture'](0x0DE1,t);[g['TexParameteri'](0x0DE1,x,v) for x,v in [(0x2801,0x2600),(0x2800,0x2600),(0x2802,0x812F),(0x2803,0x812F)]];g['Viewport'](0,0,64,64)
def render(img,strength):
 img=np.ascontiguousarray(img,dtype=np.uint8);g['TexImage2D'](0x0DE1,0,0x1908,64,64,0,0x1908,0x1401,img.ctypes.data_as(P));g['Uniform1f'](loc('uStrength'),strength);g['DrawArrays'](5,0,4);out=np.zeros_like(img);g['ReadPixels'](0,0,64,64,0x1908,0x1401,out.ctypes.data_as(P));assert g['GetError']()==0;return out
colors=[(166,115,82),(45,40,35),(55,85,135),(128,128,128),(230,205,180),(255,255,255),(0,0,0)]
for rgb in colors:
 im=np.tile([*rgb,255],(64,64,1)).astype(np.uint8);a=render(im,0);b=render(im,.5);c=render(im,1);assert np.array_equal(a,im);assert np.abs(c[:,:,:3].astype(int)-a[:,:,:3]).max()<=37;print(rgb,tuple(b[32,32,:3]),tuple(c[32,32,:3]))
 if rgb in [(255,255,255),(0,0,0)]:assert np.array_equal(c,im)
# actual spatial test, mild neutral texture: one bright stripe should gain contrast
im=np.tile([100,100,100,255],(64,64,1)).astype(np.uint8);im[:,32,:3]=120
out=render(im,1);flat=render(np.tile([120,120,120,255],(64,64,1)).astype(np.uint8),1);print('detail stripe',out[32,32,:3], 'flat',flat[32,32,:3]);assert out[32,32,0]>flat[32,32,0]
print('PASS shader rendering: 7 synthetic swatches, 0% identity, bounded color, endpoints, spatial detail')
