package com.liquidassistant.app

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

object LiquidGlassSiriShader {
    const val AGSL_CODE = """
        uniform float2 iResolution;
        uniform float iTime;
        uniform float iAudioLevel;
        uniform float iExpand;

        float3 siriPalette(float t) {
            float3 a = float3(0.55, 0.50, 0.58);
            float3 b = float3(0.45, 0.45, 0.45);
            float3 c = float3(1.0, 1.0, 1.0);
            float3 d = float3(0.05, 0.33, 0.67);
            return a + b * cos(6.28318 * (c * t + d));
        }

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / iResolution;
            float2 p = uv * 2.0 - 1.0;
            p.x *= iResolution.x / iResolution.y;

            float r = length(p * float2(0.82, 1.05));
            float mask = smoothstep(0.98, 0.90, r);
            if (mask <= 0.001) return half4(0.0);

            float topDarkness = smoothstep(0.25, -0.55, p.y);
            float3 baseColor = mix(float3(0.06, 0.07, 0.09), float3(0.0, 0.0, 0.0), topDarkness);

            float amp = 0.08 + iAudioLevel * 0.22;
            float wave1 = sin(p.x * 2.8 + iTime * 2.4) * amp;
            float wave2 = cos(p.x * 4.2 - iTime * 3.1) * (amp * 0.6);
            float waveCenter = 0.08 + wave1 + wave2;

            float distToWave = abs(p.y - waveCenter);
            float waveGlow = exp(-distToWave * (6.5 - iAudioLevel * 2.5));
            float waveCore = smoothstep(0.22, 0.0, distToWave);

            float3 rainbow = siriPalette(p.x * 0.45 + iTime * 0.25 + p.y * 0.3);
            float3 waveColor = mix(rainbow, float3(1.0, 0.98, 1.0), waveCore * 0.45);

            float edge = smoothstep(0.68, 0.94, r);
            float3 chromaRim = float3(
                smoothstep(0.76, 0.95, r + 0.015),
                smoothstep(0.76, 0.95, r),
                smoothstep(0.76, 0.95, r - 0.015)
            ) * rainbow * 0.75;

            float3 finalRgb = baseColor;
            finalRgb += waveColor * waveGlow * (0.95 * iExpand);
            finalRgb += chromaRim * iExpand;
            finalRgb += float3(0.85, 0.92, 1.0) * edge * 0.22 * iExpand;

            float alpha = mix(0.62, 0.98, topDarkness);
            alpha = clamp(alpha + waveGlow * 0.35 + edge * 0.25, 0.0, 1.0) * mask;

            return half4(finalRgb, alpha);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun create(): RuntimeShader = RuntimeShader(AGSL_CODE)
}
