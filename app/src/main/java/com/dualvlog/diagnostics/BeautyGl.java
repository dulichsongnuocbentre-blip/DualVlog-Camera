package com.dualvlog.diagnostics;

/** One OES-to-RGBA pass; sample the same resulting texture for display and recording. */
final class BeautyGl {
    static final String VERTEX="attribute vec2 aPos;attribute vec2 aUv;uniform mat4 uTransform;varying highp vec2 vUv;varying highp vec2 vLocal;void main(){gl_Position=vec4(aPos,0.,1.);vLocal=aPos*.5+.5;vUv=(uTransform*vec4(aUv,0.,1.)).xy;}";
    static final String RAW="#extension GL_OES_EGL_image_external : require\nprecision highp float;varying highp vec2 vUv;uniform samplerExternalOES uTex;void main(){gl_FragColor=texture2D(uTex,vUv);}";
    static final String COPY="precision mediump float;varying highp vec2 vUv;uniform sampler2D uTex;void main(){gl_FragColor=texture2D(uTex,vUv);}";
    static final String EFFECT="#extension GL_OES_EGL_image_external : require\nprecision highp float;varying highp vec2 vUv;varying highp vec2 vLocal;uniform samplerExternalOES uTex;uniform vec2 uPixel;uniform vec4 uFace;uniform vec4 uBeauty;uniform float uQuality;uniform vec4 uEyeL,uEyeR,uMouth,uNose;\n"
        +"float lum(vec3 c){return dot(c,vec3(.299,.587,.114));}\n"
        +"float skin(vec3 c){float cb=dot(c,vec3(-.168736,-.331264,.5));float cr=dot(c,vec3(.5,-.418688,-.081312));return smoothstep(-.015,.027,cr)*(1.-smoothstep(.20,.32,cr))*(1.-smoothstep(.045,.14,cb))*smoothstep(-.32,-.19,cb);}\n"
        +"vec4 tap(vec2 delta,vec3 c){vec3 q=texture2D(uTex,clamp(vUv+delta,vec2(.001),vec2(.999))).rgb;float w=(1.-smoothstep(.035,.19,length(q-c)))*skin(q);return vec4(q*w,w);}\n"
        +"float keep(vec4 r){return smoothstep(.65,1.35,length((vLocal-r.xy)/max(r.zw,vec2(.001))));}\n"
        +"void main(){vec3 c=texture2D(uTex,vUv).rgb;if(uBeauty.w<.5){gl_FragColor=vec4(c,1.);return;}vec2 d=(vLocal-uFace.xy)/max(uFace.zw,vec2(.001));float mask=uBeauty.w*(1.-smoothstep(.75,1.10,length(d)))*skin(c);if(mask>.004)mask*=min(min(keep(uEyeL),keep(uEyeR)),keep(uMouth));float l=lum(c);mask*=smoothstep(.035,.14,l)*(1.-smoothstep(.85,.98,l));if(mask>.004){vec3 b=c;if(uBeauty.x>.001){vec2 p=uPixel;vec4 s=vec4(c,1.);s+=tap(vec2(p.x,0.),c)+tap(vec2(-p.x,0.),c);if(uQuality>1.5){s+=tap(vec2(0.,p.y),c)+tap(vec2(0.,-p.y),c);s+=tap(p*.707,c)+tap(-p*.707,c);}vec3 delta=s.rgb/s.a-c;float protect=1.-.65*smoothstep(.045,.16,length(delta));b=c+delta*(.74*uBeauty.x*mask*protect*mix(.45,1.,keep(uNose)));}float y=lum(b);float peak=max(b.r,max(b.g,b.b));float lift=.105*uBeauty.y*mask*smoothstep(.045,.15,y)*(1.-smoothstep(.58,.90,y));float gain=1.+min(lift/max(y,.08),max(0.,(.98-peak)/max(peak,.001)));b*=gain;float tone=uBeauty.z*mask*(1.-smoothstep(.72,.95,lum(b)));b+=vec3(.022,.002,-.018)*tone;c=clamp(b,c-vec3(.10),c+vec3(.12));}gl_FragColor=vec4(clamp(c,0.,1.),1.);}";
}
