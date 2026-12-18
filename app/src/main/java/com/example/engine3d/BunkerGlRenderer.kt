package com.example.engine3d

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class BunkerGlRenderer(
    private val onStepFrame: (dtSec: Float) -> Unit,
    private val getRenderState: () -> SceneRenderState,
    private val getScreenSnapshot: () -> ScreenTextureSnapshot
) : GLSurfaceView.Renderer {

    private val screenPainter = DynamicScreenPainter()
    private val textureIds = IntArray(4)

    private var programId = 0
    private var aPosLoc = 0
    private var aNormLoc = 0
    private var aUvLoc = 0

    private var uMvpLoc = 0
    private var uMvLoc = 0
    private var uColorLoc = 0
    private var uEmissiveLoc = 0
    private var uUseTexLoc = 0
    private var uTexLoc = 0
    private var uAmbientLoc = 0
    private var uFogColorLoc = 0
    private var uFogDensityLoc = 0
    private var uFlashlightLoc = 0
    private var uRedPulseLoc = 0
    private var uMaterialLoc = 0

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private lateinit var cubeBuffer: FloatBuffer
    private var lastFrameNs = System.nanoTime()
    private var elapsedSec = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.02f, 0.02f, 0.03f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)

        programId = buildShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPosLoc = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormLoc = GLES20.glGetAttribLocation(programId, "aNormal")
        aUvLoc = GLES20.glGetAttribLocation(programId, "aTexCoord")

        uMvpLoc = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uMvLoc = GLES20.glGetUniformLocation(programId, "uMvMatrix")
        uColorLoc = GLES20.glGetUniformLocation(programId, "uColor")
        uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
        uUseTexLoc = GLES20.glGetUniformLocation(programId, "uUseTexture")
        uTexLoc = GLES20.glGetUniformLocation(programId, "uTexture")
        uAmbientLoc = GLES20.glGetUniformLocation(programId, "uAmbient")
        uFogColorLoc = GLES20.glGetUniformLocation(programId, "uFogColor")
        uFogDensityLoc = GLES20.glGetUniformLocation(programId, "uFogDensity")
        uFlashlightLoc = GLES20.glGetUniformLocation(programId, "uFlashlightOn")
        uRedPulseLoc = GLES20.glGetUniformLocation(programId, "uRedPulse")
        uMaterialLoc = GLES20.glGetUniformLocation(programId, "uMaterial")

        cubeBuffer = createCubeBuffer()
        GLES20.glGenTextures(4, textureIds, 0)
        for (id in textureIds) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        }
        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        // Auto-scale FOV between vertical (portrait) and horizontal (landscape) so 3D walls aren't cropped
        val fovY = if (aspect < 1f) {
            (66f / aspect.coerceAtLeast(0.58f)).coerceIn(66f, 92f)
        } else {
            66f
        }
        Matrix.perspectiveM(projMatrix, 0, fovY, aspect, 0.08f, 120f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNs = now
        elapsedSec += dt

        onStepFrame(dt)

        val state = getRenderState()
        val snap = getScreenSnapshot()

        // Upload dynamic screen textures
        uploadTexture(0, screenPainter.drawPrimaryScreen(snap, elapsedSec))
        uploadTexture(1, screenPainter.drawOuterDoorScreen(snap, elapsedSec))
        uploadTexture(2, screenPainter.drawInnerElevatorScreen(snap))
        uploadTexture(3, screenPainter.drawSignScreen(snap))

        GLES20.glClearColor(state.fogR, state.fogG, state.fogB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Camera setup with optional shake
        val shakeX = if (state.shakeIntensity > 0.001f) (Random.nextFloat() - 0.5f) * state.shakeIntensity * 0.28f else 0f
        val shakeY = if (state.shakeIntensity > 0.001f) (Random.nextFloat() - 0.5f) * state.shakeIntensity * 0.28f else 0f

        val yawRad = Math.toRadians(state.yawDeg.toDouble())
        val pitchRad = Math.toRadians(state.pitchDeg.toDouble())
        val dirX = (sin(yawRad) * cos(pitchRad)).toFloat()
        val dirY = sin(pitchRad).toFloat()
        val dirZ = (-cos(yawRad) * cos(pitchRad)).toFloat()

        Matrix.setLookAtM(
            viewMatrix, 0,
            state.camX + shakeX, state.camY + shakeY, state.camZ,
            state.camX + shakeX + dirX, state.camY + shakeY + dirY, state.camZ + dirZ,
            0f, 1f, 0f
        )

        GLES20.glUseProgram(programId)

        // Bind vertex attributes from interleaved cube buffer (8 floats per vertex: x,y,z, nx,ny,nz, u,v)
        val stride = 8 * 4
        cubeBuffer.position(0)
        GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, stride, cubeBuffer)
        GLES20.glEnableVertexAttribArray(aPosLoc)

        cubeBuffer.position(3)
        GLES20.glVertexAttribPointer(aNormLoc, 3, GLES20.GL_FLOAT, false, stride, cubeBuffer)
        GLES20.glEnableVertexAttribArray(aNormLoc)

        cubeBuffer.position(6)
        GLES20.glVertexAttribPointer(aUvLoc, 2, GLES20.GL_FLOAT, false, stride, cubeBuffer)
        GLES20.glEnableVertexAttribArray(aUvLoc)

        GLES20.glUniform3f(uAmbientLoc, state.ambientR, state.ambientG, state.ambientB)
        GLES20.glUniform3f(uFogColorLoc, state.fogR, state.fogG, state.fogB)
        GLES20.glUniform1f(uFogDensityLoc, state.fogDensity)
        GLES20.glUniform1i(uFlashlightLoc, if (state.flashlightOn) 1 else 0)
        GLES20.glUniform1f(uRedPulseLoc, state.redAlertPulse)

        for (box in state.boxes) {
            drawBox(box)
        }

        if (state.monsterVisible) {
            drawMonster(state.monsterX, state.monsterY, state.monsterZ, state.monsterScale)
        }
    }

    private fun drawBox(box: Box3D) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, box.cx, box.cy, box.cz)
        Matrix.scaleM(modelMatrix, 0, box.sx, box.sy, box.sz)
        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)

        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvLoc, 1, false, mvMatrix, 0)
        GLES20.glUniform3f(uColorLoc, box.r, box.g, box.b)
        GLES20.glUniform1f(uEmissiveLoc, box.emissive)
        GLES20.glUniform1i(uMaterialLoc, box.material.ordinal)

        if (box.textureSlot in 0..3) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureIds[box.textureSlot])
            GLES20.glUniform1i(uTexLoc, 0)
            GLES20.glUniform1i(uUseTexLoc, 1)
        } else {
            GLES20.glUniform1i(uUseTexLoc, 0)
        }

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36)
    }

    private fun drawMonster(mx: Float, my: Float, mz: Float, scale: Float) {
        val bob = sin(elapsedSec * 9f) * 0.08f
        // Torso
        drawBox(Box3D(mx, my + 1.05f * scale + bob, mz, 0.72f * scale, 1.35f * scale, 0.48f * scale, 0.07f, 0.03f, 0.04f, MaterialStyle.MONSTER_FLESH, 0.05f))
        // Head
        drawBox(Box3D(mx, my + 1.92f * scale + bob, mz, 0.44f * scale, 0.48f * scale, 0.44f * scale, 0.12f, 0.05f, 0.06f, MaterialStyle.MONSTER_FLESH, 0.08f))
        // Glowing crimson eyes (front & back so visible from any side)
        drawBox(Box3D(mx - 0.11f * scale, my + 1.96f * scale + bob, mz + 0.23f * scale, 0.09f * scale, 0.06f * scale, 0.04f * scale, 1f, 0.08f, 0.08f, MaterialStyle.MONSTER_EYE, 1f))
        drawBox(Box3D(mx + 0.11f * scale, my + 1.96f * scale + bob, mz + 0.23f * scale, 0.09f * scale, 0.06f * scale, 0.04f * scale, 1f, 0.08f, 0.08f, MaterialStyle.MONSTER_EYE, 1f))
        drawBox(Box3D(mx - 0.11f * scale, my + 1.96f * scale + bob, mz - 0.23f * scale, 0.09f * scale, 0.06f * scale, 0.04f * scale, 1f, 0.08f, 0.08f, MaterialStyle.MONSTER_EYE, 1f))
        drawBox(Box3D(mx + 0.11f * scale, my + 1.96f * scale + bob, mz - 0.23f * scale, 0.09f * scale, 0.06f * scale, 0.04f * scale, 1f, 0.08f, 0.08f, MaterialStyle.MONSTER_EYE, 1f))
        // Arms
        drawBox(Box3D(mx - 0.50f * scale, my + 1.0f * scale + bob, mz, 0.22f * scale, 1.15f * scale, 0.24f * scale, 0.08f, 0.03f, 0.04f, MaterialStyle.MONSTER_FLESH, 0.05f))
        drawBox(Box3D(mx + 0.50f * scale, my + 1.0f * scale + bob, mz, 0.22f * scale, 1.15f * scale, 0.24f * scale, 0.08f, 0.03f, 0.04f, MaterialStyle.MONSTER_FLESH, 0.05f))
    }

    private fun uploadTexture(slot: Int, bitmap: Bitmap) {
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureIds[slot])
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
    }

    private fun buildShaderProgram(vsSrc: String, fsSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun createCubeBuffer(): FloatBuffer {
        // Unit cube [-0.5, 0.5], 6 faces * 2 triangles * 3 vertices = 36 vertices
        // Format: x, y, z, nx, ny, nz, u, v
        val v = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 0f, 1f,
            0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 1f, 1f,
            0.5f, 0.5f, 0.5f, 0f, 0f, 1f, 1f, 0f,
            -0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 0f, 1f,
            0.5f, 0.5f, 0.5f, 0f, 0f, 1f, 1f, 0f,
            -0.5f, 0.5f, 0.5f, 0f, 0f, 1f, 0f, 0f,
            // Back (-Z)
            0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 0f, 1f,
            -0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 1f, 1f,
            -0.5f, 0.5f, -0.5f, 0f, 0f, -1f, 1f, 0f,
            0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 0f, 1f,
            -0.5f, 0.5f, -0.5f, 0f, 0f, -1f, 1f, 0f,
            0.5f, 0.5f, -0.5f, 0f, 0f, -1f, 0f, 0f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 1f,
            -0.5f, -0.5f, 0.5f, -1f, 0f, 0f, 1f, 1f,
            -0.5f, 0.5f, 0.5f, -1f, 0f, 0f, 1f, 0f,
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 1f,
            -0.5f, 0.5f, 0.5f, -1f, 0f, 0f, 1f, 0f,
            -0.5f, 0.5f, -0.5f, -1f, 0f, 0f, 0f, 0f,
            // Right (+X)
            0.5f, -0.5f, 0.5f, 1f, 0f, 0f, 0f, 1f,
            0.5f, -0.5f, -0.5f, 1f, 0f, 0f, 1f, 1f,
            0.5f, 0.5f, -0.5f, 1f, 0f, 0f, 1f, 0f,
            0.5f, -0.5f, 0.5f, 1f, 0f, 0f, 0f, 1f,
            0.5f, 0.5f, -0.5f, 1f, 0f, 0f, 1f, 0f,
            0.5f, 0.5f, 0.5f, 1f, 0f, 0f, 0f, 0f,
            // Top (+Y)
            -0.5f, 0.5f, 0.5f, 0f, 1f, 0f, 0f, 1f,
            0.5f, 0.5f, 0.5f, 0f, 1f, 0f, 1f, 1f,
            0.5f, 0.5f, -0.5f, 0f, 1f, 0f, 1f, 0f,
            -0.5f, 0.5f, 0.5f, 0f, 1f, 0f, 0f, 1f,
            0.5f, 0.5f, -0.5f, 0f, 1f, 0f, 1f, 0f,
            -0.5f, 0.5f, -0.5f, 0f, 1f, 0f, 0f, 0f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 0f, 1f,
            0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 1f, 1f,
            0.5f, -0.5f, 0.5f, 0f, -1f, 0f, 1f, 0f,
            -0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 0f, 1f,
            0.5f, -0.5f, 0.5f, 0f, -1f, 0f, 1f, 0f,
            -0.5f, -0.5f, 0.5f, 0f, -1f, 0f, 0f, 0f
        )
        return ByteBuffer.allocateDirect(v.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(v)
                position(0)
            }
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uMvMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec2 aTexCoord;
            varying vec3 vViewPos;
            varying vec3 vViewNormal;
            varying vec2 vTexCoord;
            varying vec3 vLocalPos;
            void main() {
                vec4 viewPos = uMvMatrix * vec4(aPosition, 1.0);
                vViewPos = viewPos.xyz;
                vViewNormal = normalize((uMvMatrix * vec4(aNormal, 0.0)).xyz);
                vTexCoord = aTexCoord;
                vLocalPos = aPosition;
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uColor;
            uniform float uEmissive;
            uniform int uUseTexture;
            uniform sampler2D uTexture;
            uniform vec3 uAmbient;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform int uFlashlightOn;
            uniform float uRedPulse;
            uniform int uMaterial;

            varying vec3 vViewPos;
            varying vec3 vViewNormal;
            varying vec2 vTexCoord;
            varying vec3 vLocalPos;

            void main() {
                vec3 baseColor = uColor;
                if (uUseTexture == 1) {
                    baseColor = texture2D(uTexture, vTexCoord).rgb;
                } else {
                    // Subtle procedural surface shading for 3D depth
                    float grid = abs(sin(vTexCoord.x * 18.84) * sin(vTexCoord.y * 18.84));
                    float panel = step(0.92, abs(vTexCoord.x - 0.5) * 2.0) + step(0.92, abs(vTexCoord.y - 0.5) * 2.0);
                    if (uMaterial == 3 || uMaterial == 4) {
                        baseColor *= (0.88 + 0.12 * (1.0 - min(panel, 1.0)));
                    } else if (uMaterial == 1) {
                        float plank = sin(vTexCoord.x * 36.0) * 0.07;
                        baseColor += vec3(plank, plank * 0.7, plank * 0.4);
                    } else if (uMaterial == 5) {
                        baseColor *= (0.85 + 0.15 * grid);
                    } else {
                        baseColor *= (0.90 + 0.10 * grid);
                    }
                }

                vec3 norm = normalize(vViewNormal);
                vec3 lightDir = normalize(vec3(0.25, 0.9, 0.35));
                float diff = max(dot(norm, lightDir), 0.0) * 0.42;

                vec3 lighting = uAmbient + vec3(diff * 0.55) + vec3(uRedPulse * 0.55, 0.03 * uRedPulse, 0.03 * uRedPulse);

                if (uFlashlightOn == 1) {
                    float dist = length(vViewPos);
                    vec3 toFrag = normalize(-vViewPos);
                    float spot = dot(toFrag, vec3(0.0, 0.0, 1.0));
                    float cone = smoothstep(0.84, 0.97, spot);
                    float atten = 1.0 / (1.0 + 0.06 * dist + 0.018 * dist * dist);
                    lighting += vec3(1.15, 1.08, 0.92) * cone * atten * 1.45;
                }

                vec3 litColor = mix(baseColor * lighting, baseColor, clamp(uEmissive, 0.0, 1.0));

                float dist = length(vViewPos);
                float fogFactor = exp(-uFogDensity * dist);
                fogFactor = clamp(fogFactor, 0.0, 1.0);
                vec3 finalColor = mix(uFogColor, litColor, fogFactor);

                gl_FragColor = vec4(finalColor, 1.0);
            }
        """
    }
}
