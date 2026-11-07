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
 p=fract(p*float2(123.34,456.21)); p+=dot(p,p+45.32); return fract(p.x*p.y);
}
float noise21(float2 p) {
 float2 i=floor(p),f=fract(p); f=f*f*(3.0-2.0*f);
 return mix(mix(hash21(i),hash21(i+float2(1,0)),f.x),mix(hash21(i+float2(0,1)),hash21(i+float2(1,1)),f.x),f.y);
}
half4 main(float2 frag) {
 float2 p=(frag-resolution*0.5)/min(resolution.x,resolution.y);
 float t=time, energy=clamp(tx+rx,0.0,1.0), a=atan(p.y,p.x), r=length(p);
 float wave=sin(a*3.0+t*1.2+flow)*0.018+sin(a*5.0-t*0.8)*0.009+sin(a*2.0+t*1.8)*0.012*energy;
 float top=cos(a+1.5707963);
 float droplet=1.0-0.22*max(top,0.0)+0.035*max(-top,0.0);
 float radius=0.405*droplet+(wave+0.035*sin(a+1.2)+0.018*cos(a*2.0))*deform+(tx-rx)*0.075*deform*cos(a)+flow*0.012*deform*cos(a);
 radius+=0.018*connecting*sin(a*4.0-t*2.0);
 float d=r-radius, aa=1.5/min(resolution.x,resolution.y), body=1.0-smoothstep(-aa,aa,d);
 float n=noise21(p*8.0+float2(t*0.16,-t*0.11))*0.5+noise21(p*16.0)*0.22;
 float3 col=mix(float3(0.003,0.018,0.052),float3(0.008,0.10,0.27),smoothstep(0.02,0.43,r));
 col+=float3(0.015,0.22,0.43)*(0.15+0.12*n);
 float rim=exp(-abs(d)*125.0), fresnel=pow(clamp(r/0.42,0.0,1.0),3.0);
 float spec=exp(-((p.x+0.18)*(p.x+0.18)*34.0+(p.y+0.22)*(p.y+0.22)*85.0));
 float caustic=sin(p.y*29.0+sin(p.x*13.0+t)*2.0+t*1.5);
 float ribbon=exp(-abs(p.y-0.16*sin(p.x*8.0+t*0.7))*35.0);
 col+=float3(0.08,0.62,1.0)*rim*(0.72+0.6*glow);
 col+=float3(0.02,0.30,0.78)*fresnel*0.26+float3(0.72,0.94,1.0)*spec*1.35;
 col+=float3(0.02,0.34,0.58)*ribbon*(0.08+0.12*abs(caustic))+accent.rgb*rim*0.28;
 float halo=exp(-abs(r-0.45)*35.0)*0.18*glow;
 col+=float3(0.0,0.30,0.85)*halo;
 return half4(half3(col),half(clamp(body+halo*0.4,0.0,1.0)));
}
"""
