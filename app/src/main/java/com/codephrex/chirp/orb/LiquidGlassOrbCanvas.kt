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

float hash(float2 p) {
    p = fract(p * float2(123.34, 345.45));
    p += dot(p, p + 34.345);
    return fract(p.x * p.y);
}
float noise(float2 p) {
    float2 i = floor(p), f = fract(p);
    f = f*f*(3.0-2.0*f);
    return mix(mix(hash(i),hash(i+float2(1.0,0.0)),f.x),
               mix(hash(i+float2(0.0,1.0)),hash(i+float2(1.0,1.0)),f.x),f.y);
}
half4 main(float2 frag) {
    float scale = min(resolution.x,resolution.y);
    float2 p = (frag - resolution*0.5)/scale;
    p.y += 0.008;
    float energy = clamp(tx+rx,0.0,1.0);
    float t = time;
    // Polar tear-drop profile: pointed apex, round belly, elastic left/right contour.
    float a = atan(p.y,p.x);
    float top = max(-sin(a),0.0);
    float bottom = max(sin(a),0.0);
    float taper = pow(top,3.0);
    float radius = 0.365*(1.0-0.25*taper+0.045*bottom);
    float contour = sin(a*3.0+t*1.3+flow)*0.009
                  + sin(a*5.0-t*1.7)*0.004
                  + sin(a*2.0+t*2.1)*energy*0.020;
    radius += contour*deform + (tx-rx)*0.045*cos(a)*deform;
    radius += connecting*0.007*sin(a*4.0+t);
    float rr = length(p);
    float sd = rr-radius;
    float aa = 1.5/scale;
    float body = 1.0-smoothstep(-aa,aa,sd);
    float2 q = p / max(radius,0.001);
    float depth = sqrt(max(0.0,1.0-dot(q,q)*0.76));
    float3 normal = normalize(float3(q.x*0.82,q.y*0.82,depth));
    float3 light = normalize(float3(-0.55,-0.72,0.85));
    float fresnel = pow(1.0-max(dot(normal,float3(0.0,0.0,1.0)),0.0),2.4);
    float diffuse = max(dot(normal,light),0.0);
    float spec = pow(max(dot(reflect(-light,normal),float3(0.0,0.0,1.0)),0.0),38.0);
    float spec2 = pow(max(dot(reflect(-normalize(float3(0.85,-0.2,0.8)),normal),
                         float3(0.0,0.0,1.0)),0.0),65.0);
    float n = noise(q*5.0+float2(t*0.22,-t*0.15));
    float2 lens = q + float2(0.10*sin(q.y*6.0+t),0.06*cos(q.x*7.0-t));
    float caustic = pow(max(sin(lens.x*13.0+lens.y*8.0+t*1.7),0.0),12.0);
    float caustic2 = pow(max(sin(lens.y*16.0-lens.x*5.0-t*1.2),0.0),16.0);
    float3 deep = float3(0.005,0.018,0.075);
    float3 blue = float3(0.012,0.19,0.54);
    float3 cyan = float3(0.05,0.72,1.0);
    float3 col = mix(deep,blue,clamp(0.22+diffuse*0.58+n*0.12,0.0,1.0));
    col += cyan*(caustic*0.21+caustic2*0.14)*(0.5+0.5*depth);
    col += float3(0.76,0.94,1.0)*spec*1.9;
    col += float3(0.42,0.85,1.0)*spec2*0.85;
    col += cyan*fresnel*(0.65+0.24*glow);
    col += accent.rgb*fresnel*0.28;
    col += float3(0.02,0.14,0.35)*depth*0.32;
    // Dark optical core and bright curved sidewalls, without painted wave bands.
    col *= 0.68+0.32*diffuse;
    float rim = exp(-abs(sd)*scale*0.025);
    col += cyan*rim*(0.22+0.16*glow);
    float halo = exp(-max(sd,0.0)*scale*0.043)*0.12*glow;
    float3 outside = cyan*halo;
    float alpha = clamp(body+halo*0.45,0.0,1.0);
    return half4(half3(mix(outside,col,body)),half(alpha));
}
"""
