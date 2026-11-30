package com.example.media

import android.content.Context
import android.opengl.GLES20
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram

/**
 * Hardware-accelerated single-pass GL effect that formats any input video into the requested
 * output dimensions by fitting the crisp video centered over a darkened, softly blurred,
 * cover-scaled copy of the same frame.
 */
@UnstableApi
class BlurredBackdropGlEffect(
    private val targetWidth: Int,
    private val targetHeight: Int
) : GlEffect {

    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return BlurredBackdropShaderProgram(
            useHdr = useHdr,
            targetWidth = targetWidth,
            targetHeight = targetHeight
        )
    }

    override fun isNoOp(inputWidth: Int, inputHeight: Int): Boolean {
        if (inputWidth <= 0 || inputHeight <= 0) return false
        val inRatio = inputWidth.toFloat() / inputHeight.toFloat()
        val outRatio = targetWidth.toFloat() / targetHeight.toFloat()
        return kotlin.math.abs(inRatio - outRatio) < 0.02f &&
            inputWidth == targetWidth &&
            inputHeight == targetHeight
    }
}

@UnstableApi
private class BlurredBackdropShaderProgram(
    useHdr: Boolean,
    private val targetWidth: Int,
    private val targetHeight: Int
) : BaseGlShaderProgram(useHdr, /* texturePoolCapacity= */ 1) {

    private var glProgram: GlProgram? = null
    private var inputAspect: Float = 16f / 9f
    private val outputAspect: Float = targetWidth.toFloat() / targetHeight.toFloat()

    init {
        try {
            glProgram = GlProgram(VERTEX_SHADER, FRAGMENT_SHADER).apply {
                setBufferAttribute(
                    "aFramePosition",
                    GlUtil.getNormalizedCoordinateBounds(),
                    GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
                )
            }
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        if (inputWidth > 0 && inputHeight > 0) {
            inputAspect = inputWidth.toFloat() / inputHeight.toFloat()
        }
        return Size(targetWidth, targetHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        val program = glProgram ?: return
        try {
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            program.setFloatUniform("uInputAspect", inputAspect)
            program.setFloatUniform("uOutputAspect", outputAspect)
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            GlUtil.checkGlError()
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e, presentationTimeUs)
        }
    }

    override fun release() {
        super.release()
        try {
            glProgram?.delete()
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    private companion object {
        private const val VERTEX_SHADER = """
            attribute vec4 aFramePosition;
            varying vec2 vUv;
            void main() {
                gl_Position = aFramePosition;
                vUv = aFramePosition.xy * 0.5 + 0.5;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTexSampler;
            uniform float uInputAspect;
            uniform float uOutputAspect;
            varying vec2 vUv;

            vec2 containUv(vec2 uv, float inAspect, float outAspect) {
                vec2 centered = uv - 0.5;
                if (inAspect > outAspect) {
                    centered.y *= (inAspect / outAspect);
                } else {
                    centered.x *= (outAspect / inAspect);
                }
                return centered + 0.5;
            }

            vec2 coverUv(vec2 uv, float inAspect, float outAspect) {
                vec2 centered = uv - 0.5;
                if (inAspect > outAspect) {
                    centered.x *= (outAspect / inAspect);
                } else {
                    centered.y *= (inAspect / outAspect);
                }
                return centered + 0.5;
            }

            vec4 sampleBlur(vec2 uv) {
                vec4 sum = texture2D(uTexSampler, clamp(uv, 0.01, 0.99)) * 0.20;
                float r1 = 0.018;
                float r2 = 0.036;
                sum += texture2D(uTexSampler, clamp(uv + vec2(r1, 0.0), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv - vec2(r1, 0.0), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv + vec2(0.0, r1), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv - vec2(0.0, r1), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv + vec2(r2, r2), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv + vec2(-r2, r2), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv + vec2(r2, -r2), 0.01, 0.99)) * 0.10;
                sum += texture2D(uTexSampler, clamp(uv + vec2(-r2, -r2), 0.01, 0.99)) * 0.10;
                return vec4(sum.rgb * 0.52, 1.0);
            }

            void main() {
                vec2 fgUv = containUv(vUv, uInputAspect, uOutputAspect);
                if (fgUv.x >= 0.0 && fgUv.x <= 1.0 && fgUv.y >= 0.0 && fgUv.y <= 1.0) {
                    gl_FragColor = texture2D(uTexSampler, fgUv);
                } else {
                    vec2 bgUv = coverUv(vUv, uInputAspect, uOutputAspect);
                    gl_FragColor = sampleBlur(bgUv);
                }
            }
        """
    }
}
