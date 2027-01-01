package com.example.premiumcamera.filters

object FilterShader {

    const val VERTEX_SHADER =
        """
        attribute vec4 aPosition;
        attribute vec2 aTexCoord;
        varying vec2 vTexCoord;
        void main() {
            vTexCoord = aTexCoord;
            gl_Position = aPosition;
        }
        """.trimIndent()

    const val FRAGMENT_SHADER =
        """
        precision mediump float;
        varying vec2 vTexCoord;
        uniform sampler2D tex;
        uniform float lut[256 * 4];
        uniform float intensity;
        void main() {
            vec4 color = texture2D(tex, vTexCoord);
            vec3 quantized = floor(color.rgb * 255.0);
            int idx = max(0, min(255, int(quantized.r)));
            float r = lut[idx * 4 + 0];
            float g = lut[idx * 4 + 1];
            float b = lut[idx * 4 + 2];
            float a = lut[idx * 4 + 3];
            vec3 filteredColor = vec3(r, g, b);
            vec3 finalColor = mix(color.rgb, filteredColor, intensity);
            float finalA = mix(color.a, a, intensity);
            gl_FragColor = vec4(finalColor, finalA);
        }
        """.trimIndent()

    fun computeIndex(r: Float, g: Float, b: Float): Int {
        return max(0, min(255, r.toInt()))
    }
}
