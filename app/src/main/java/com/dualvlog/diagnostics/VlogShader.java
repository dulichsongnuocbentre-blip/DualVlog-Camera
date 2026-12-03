package com.dualvlog.diagnostics;
/** One GLSL source for OES preview and 2D export. SDR nonlinear RGB. */
final class VlogShader {
    static final String VERTEX="attribute vec2 aPos;attribute vec2 aUv;uniform mat4 uTransform;varying vec2 vUv;void main(){gl_Position=vec4(aPos,0.,1.);vUv=(uTransform*vec4(aUv,0.,1.)).xy;}";
    static final String ORIGINAL_OES="#extension GL_OES_EGL_image_external : require\nprecision mediump float;varying vec2 vUv;uniform samplerExternalOES uTex;void main(){gl_FragColor=texture2D(uTex,vUv);}";
    static String fragment(boolean oes){return (oes?"#extension GL_OES_EGL_image_external : require\n":"")+"precision mediump float;varying vec2 vUv;uniform "+(oes?"samplerExternalOES":"sampler2D")+" uTex;\n"+BODY;}
    private static final String BODY="""
        uniform vec4 uColor;
        uniform vec2 uDetail;
        uniform vec2 uStep;
        uniform float uStrength;
        float luma(vec3 c){return dot(c,vec3(.2126,.7152,.0722));}
        float skinWeight(vec3 c){
            float rg=c.r-c.g, gb=c.g-c.b;
            return smoothstep(.015,.10,rg)*smoothstep(-.035,.025,gb)
                 *(1.-smoothstep(.26,.48,c.r-c.b));
        }
        void main(){
            vec4 src=texture2D(uTex,vUv);
            if(uStrength<=0.){gl_FragColor=src;return;}
            vec3 c=src.rgb;
            float y=luma(c),skin=skinWeight(c);
            vec3 a=texture2D(uTex,vUv+vec2(uStep.x,0.)).rgb;
            vec3 b=texture2D(uTex,vUv-vec2(uStep.x,0.)).rgb;
            vec3 d=texture2D(uTex,vUv+vec2(0.,uStep.y)).rgb;
            vec3 e=texture2D(uTex,vUv-vec2(0.,uStep.y)).rgb;
            vec3 avg=(a+b+d+e)*.25;
            float delta=y-luma(avg);
            float edge=max(max(length(c-a),length(c-b)),max(length(c-d),length(c-e)));
            float safe=(1.-smoothstep(.09,.35,edge));
            float mid=smoothstep(.07,.24,y)*(1.-smoothstep(.70,.98,y));
            // Slight smoothing of skin-like low-contrast colors; no face mask.
            c=mix(c,avg,uDetail.y*skin*safe*mid);
            // Mild luminance-only local detail, reduced on skin, dark noise and hard edges.
            c+=vec3(clamp(delta,-.09,.09)*uDetail.x*(1.-.78*skin)*safe*mid);
            float l=luma(c);
            float lift=uColor.x*l*(1.-l)*(1.-smoothstep(.68,.98,l));
            float contrast=uColor.y*(l-.5)*4.*l*(1.-l)*(1.-.65*skin);
            float dy=lift+contrast;
            // Saturation with protection for skin and near-gamut colors.
            vec3 chroma=c-vec3(l);
            float sat=uColor.z*(1.-.72*skin)*(1.-smoothstep(.60,.98,max(max(c.r,c.g),c.b)));
            vec3 outc=vec3(l+dy)+chroma*(1.+sat)+vec3(1.,.12,-.75)*uColor.w*mid;
            // Blend with original at user intensity, preserve black/white and bound per-channel change.
            outc=clamp(outc,c-vec3(.14),c+vec3(.14));
            gl_FragColor=vec4(clamp(mix(src.rgb,outc,uStrength),0.,1.),src.a);
        }
        """;
}
