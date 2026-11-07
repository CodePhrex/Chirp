package com.codephrex.chirp.orb

import android.graphics.Paint
import android.os.Build
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
internal fun LiquidGlassOrbCanvas(
    modifier: Modifier, accent: Color, time: Float, flow: Float,
    transmit: Float, receive: Float, connecting: Float,
    reducedMotion: Boolean, glow: Float, deformation: Float
) {
    val shader = remember { if (Build.VERSION.SDK_INT >= 33) runCatching { RuntimeShader(LIQUID_GLASS_AGSL) }.getOrNull() else null }
    Canvas(modifier) {
        val runtime = shader ?: return@Canvas
        val w = size.width
        val h = size.height
        runtime.setFloatUniform("resolution", w, h)
        runtime.setFloatUniform("time", if (reducedMotion) 0f else time * 6.28318f)
        runtime.setFloatUniform("flow", if (reducedMotion) 0f else flow)
        runtime.setFloatUniform("tx", transmit)
        runtime.setFloatUniform("rx", receive)
        runtime.setFloatUniform("connecting", connecting)
        runtime.setFloatUniform("glow", glow.coerceIn(0.25f, 2f))
        runtime.setFloatUniform("deform", if (reducedMotion) 0f else deformation.coerceIn(0f, 2f))
        runtime.setFloatUniform("accent", accent.red, accent.green, accent.blue, accent.alpha)
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = runtime }
            canvas.nativeCanvas.drawRect(0f, 0f, w, h, paint)
        }
    }
}

// AGSL runs on Android 13+. The shader owns BOTH the silhouette and glass material.
// No vector droplet is drawn over or under this surface.
private const val LIQUID_GLASS_AGSL = """
uniform float2 resolution;
uniform float time;
uniform float flow;
uniform float tx;
uniform float rx;
uniform float connecting;
uniform float glow;
uniform float deform;
uniform float4 accent;

float hash21(float2 p) {
    p=fract(p*float2(123.34,345.45));
    p+=dot(p,p+34.345);
    return fract(p.x*p.y);
}
float noise21(float2 p) {
    float2 i=floor(p),f=fract(p);
    f=f*f*(3.0-2.0*f);
    return mix(mix(hash21(i),hash21(i+float2(1.0,0.0)),f.x),
               mix(hash21(i+float2(0.0,1.0)),hash21(i+float2(1.0,1.0)),f.x),f.y);
}
half4 main(float2 frag) {
    float scale=min(resolution.x,resolution.y);
    float2 p=(frag-resolution*0.5)/scale;
    float t=time;
    float energy=clamp(tx+rx,0.0,1.0);
    float a=atan(p.y,p.x);
    float rr=length(p);
    // Spherical at rest; voice-driven elastic surface displacement.
    // Keep deformation zero in idle/reduced-motion, never flatten the apex.
    float wobble=(sin(a*3.0+t*1.4+flow)*0.022
                +sin(a*5.0-t*1.7)*0.014
                +sin(a*7.0+t*0.9)*0.008)*energy*deform;
    float asym=(tx-rx)*0.030*cos(a*2.0+t)*deform;
    float radius=0.355+wobble+asym+connecting*0.008*sin(a*4.0+t)*deform;
    float sd=rr-radius;
    float aa=1.6/scale;
    float body=1.0-smoothstep(-aa,aa,sd);
    float2 q=p/max(radius,0.001);
    float3 normal=normalize(float3(q.x*0.92,q.y*0.92,sqrt(max(0.015,1.0-dot(q,q)*0.84))));
    float3 view=float3(0.0,0.0,1.0);
    float3 key=normalize(float3(-0.55,-0.72,0.95));
    float3 fill=normalize(float3(0.82,0.30,0.72));
    float fresnel=pow(1.0-clamp(dot(normal,view),0.0,1.0),3.0);
    float spec=pow(max(dot(reflect(-key,normal),view),0.0),48.0);
    float spec2=pow(max(dot(reflect(-fill,normal),view),0.0),85.0);
    float light=max(dot(normal,key),0.0);
    // Curved, refracted optical bands, deliberately not a square grid.
    float2 lens=q+float2(0.13*sin(q.y*4.0+t*0.7),0.11*cos(q.x*5.0-t*0.6));
    float curl=sin(lens.x*8.0+sin(lens.y*4.5+t)*2.4+t*0.6);
    float fold=sin(lens.y*9.0+sin(lens.x*5.0-t)*2.0-t*0.8);
    float caustic=pow(max(curl,0.0),18.0)*0.13
                 +pow(max(fold,0.0),22.0)*0.09;
    float n=noise21(q*4.0+float2(t*0.12,-t*0.08));
    float3 deep=float3(0.003,0.012,0.062);
    float3 cobalt=float3(0.007,0.11,0.36);
    float3 cyan=float3(0.025,0.76,1.0);
    float3 col=mix(deep,cobalt,clamp(0.17+light*0.44+n*0.08,0.0,1.0));
    col+=cyan*caustic*(0.5+energy*0.5);
    col+=float3(0.76,0.95,1.0)*spec*1.55;
    col+=float3(0.26,0.79,1.0)*spec2*0.65;
    col+=cyan*fresnel*(0.85+glow*0.27);
    col+=accent.rgb*fresnel*0.23;
    // A broad crescent of transmitted light near the bottom of the sphere.
    float crescent=exp(-pow((q.y-0.67-0.08*sin(q.x*3.0+t*0.3))*8.0,2.0));
    col+=cyan*crescent*0.19;
    float rim=exp(-abs(sd)*scale*0.036);
    col+=cyan*rim*(0.28+glow*0.17);
    float halo=exp(-max(sd,0.0)*scale*0.052)*0.10*glow;
    float alpha=clamp(body+halo*0.35,0.0,1.0);
    return half4(half3(mix(cyan*halo,col,body)),half(alpha));
}
"""
