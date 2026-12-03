package com.dualvlog.diagnostics;

/** One OES-to-RGBA pass; sample the same resulting texture for display and recording. */
final class BeautyGl {
    static final String VERTEX="attribute vec2 aPos;attribute vec2 aUv;uniform mat4 uTransform;varying highp vec2 vUv;varying highp vec2 vLocal;void main(){gl_Position=vec4(aPos,0.,1.);vLocal=aPos*.5+.5;vUv=(uTransform*vec4(aUv,0.,1.)).xy;}";
    static final String RAW="#extension GL_OES_EGL_image_external : require\nprecision highp float;varying highp vec2 vUv;uniform samplerExternalOES uTex;void main(){gl_FragColor=texture2D(uTex,vUv);}";
    static final String COPY="precision mediump float;varying highp vec2 vUv;uniform sampler2D uTex;void main(){gl_FragColor=texture2D(uTex,vUv);}";
    static final String EFFECT="#extension GL_OES_EGL_image_external : require\nprecision highp float;varying highp vec2 vUv;varying highp vec2 vLocal;uniform samplerExternalOES uTex;uniform vec2 uPixel;uniform vec4 uFace;uniform vec4 uBeauty;uniform float uQuality;\n"
        +"float skin(vec3 c){float cb=dot(c,vec3(-.168736,-.331264,.5));float cr=dot(c,vec3(.5,-.418688,-.081312));return smoothstep(.005,.065,cr)*(1.-smoothstep(.19,.30,cr))*(1.-smoothstep(.025,.12,cb))*smoothstep(-.26,-.14,cb);}\n"
        +"vec4 tap(vec2 delta,vec3 c){vec3 q=texture2D(uTex,clamp(vUv+delta,vec2(.001),vec2(.999))).rgb;float w=1.-smoothstep(.035,.18,length(q-c));return vec4(q*w,w);}\n"
        +"void main(){vec3 c=texture2D(uTex,vUv).rgb;vec2 d=(vLocal-uFace.xy)/max(uFace.zw,vec2(.001));float mask=uBeauty.w*(1.-smoothstep(.65,1.15,length(d)))*skin(c);if(mask>.004){vec3 b=c;if(uBeauty.x>.001){vec2 p=uPixel*2.5;vec4 s=vec4(c*2.,2.);s+=tap(vec2(p.x,0.),c)+tap(vec2(-p.x,0.),c);if(uQuality>1.5){s+=tap(vec2(0.,p.y),c)+tap(vec2(0.,-p.y),c);}b=mix(c,s.rgb/s.a,uBeauty.x*.78*mask);}float l=dot(b,vec3(.299,.587,.114));b+=uBeauty.y*mask*.18*(1.-b)*smoothstep(.04,.3,l);vec3 neutral=mix(b,vec3(l),.14);neutral.b+=.015; b=mix(b,neutral,uBeauty.z*mask);c=b;}gl_FragColor=vec4(clamp(c,0.,1.),1.);}";
}
