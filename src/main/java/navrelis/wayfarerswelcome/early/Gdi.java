package navrelis.wayfarerswelcome.early;

import java.nio.IntBuffer;
import org.lwjgl.system.APIUtil;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.SharedLibrary;

/**
 * Puts a software-drawn frame into a window with GDI (a 32-bit top-down DIB section blitted to the window's DC).
 * <p>
 * The early window may open before Sodium's preLaunch has probed the graphics card. Sodium must change the process
 * command line before the first OpenGL context loads the AMD or NVIDIA driver, and its change does nothing until that
 * probe has run, so the early window creates no OpenGL context at all and shows its frames this way.
 * <p>
 * LWJGL has no GDI bindings, so the functions are called through its JNI entry points that take only 64-bit slots. That
 * is exact on 64-bit Windows (x64 and ARM64): every argument travels in its own 64-bit register or stack slot and the
 * callee reads the low 32 bits of an int argument; an int result is the low 32 bits of the returned value.
 */
final class Gdi implements AutoCloseable {
    private static final SharedLibrary USER32 = APIUtil.apiCreateLibrary("user32.dll");
    private static final SharedLibrary GDI32 = APIUtil.apiCreateLibrary("gdi32.dll");
    private static final long GET_DC = APIUtil.apiGetFunctionAddress(USER32, "GetDC"),
            RELEASE_DC = APIUtil.apiGetFunctionAddress(USER32, "ReleaseDC"),
            CREATE_COMPATIBLE_DC = APIUtil.apiGetFunctionAddress(GDI32, "CreateCompatibleDC"),
            DELETE_DC = APIUtil.apiGetFunctionAddress(GDI32, "DeleteDC"),
            CREATE_DIB_SECTION = APIUtil.apiGetFunctionAddress(GDI32, "CreateDIBSection"),
            SELECT_OBJECT = APIUtil.apiGetFunctionAddress(GDI32, "SelectObject"),
            DELETE_OBJECT = APIUtil.apiGetFunctionAddress(GDI32, "DeleteObject"),
            BIT_BLT = APIUtil.apiGetFunctionAddress(GDI32, "BitBlt"),
            GDI_FLUSH = APIUtil.apiGetFunctionAddress(GDI32, "GdiFlush");
    private static final long SRCCOPY = 0x00CC0020L;

    private final long hwnd, dc;
    final long memoryDc;
    private long bitmap, previousBitmap, bits;
    private int width, height;

    /** hwnd 0 draws into a memory DC only (tests). */
    Gdi(long hwnd) {
        this.hwnd = hwnd;
        dc = hwnd == 0L ? 0L : JNI.invokePP(hwnd, GET_DC);
        if (hwnd != 0L && dc == 0L) throw new IllegalStateException("GetDC failed");
        memoryDc = JNI.invokePP(dc, CREATE_COMPATIBLE_DC);
        if (memoryDc == 0L) {
            close();
            throw new IllegalStateException("CreateCompatibleDC failed");
        }
    }

    /**
     * Shows width*height ARGB pixels (row by row, top row first) in the window. False if BitBlt failed, which can happen
     * for a moment (locked screen, display change); the next frame tries again.
     */
    boolean present(int[] argb, int width, int height) {
        if (width != this.width || height != this.height) resize(width, height);
        JNI.invokeI(GDI_FLUSH); // the DIB memory may only be written once GDI is done with it
        MemoryUtil.memIntBuffer(bits, width * height).put(0, argb, 0, width * height);
        return dc == 0L || bitBlt(dc, memoryDc, width, height);
    }

    /**
     * True if the bitmap already holds exactly these width*height pixels at this size, the frame present() put there last,
     * so showing them again would change nothing on screen. The caller still shows a frame after a failed BitBlt or when
     * Windows asks for a repaint, which this cannot know.
     */
    boolean showing(int[] argb, int width, int height) {
        if (bits == 0L || width != this.width || height != this.height) return false;
        JNI.invokeI(GDI_FLUSH); // GDI is done with the DIB memory before it is read
        return same(MemoryUtil.memIntBuffer(bits, width * height), argb);
    }

    /** True if argb starts with exactly the pixels of shown (one vectorised compare, no copy). */
    static boolean same(IntBuffer shown, int[] argb) {
        int n = shown.remaining();
        return argb.length >= n && shown.mismatch(IntBuffer.wrap(argb, 0, n)) < 0;
    }

    /**
     * BitBlt(dst, 0, 0, width, height, src, 0, 0, SRCCOPY). BitBlt takes 9 arguments; LWJGL has no 9-slot entry point,
     * so a tenth (0) is passed, which the callee never reads (the caller owns the argument area on Win64 and ARM64).
     */
    static boolean bitBlt(long dst, long src, int width, int height) {
        return (int) JNI.invokePPPPPPPPPPP(dst, 0, 0, width, height, src, 0, 0, SRCCOPY, 0, BIT_BLT) != 0;
    }

    /** The pixel at x,y of the last frame, as ARGB with alpha 255 (tests). */
    int pixel(int x, int y) {
        JNI.invokeI(GDI_FLUSH);
        return MemoryUtil.memGetInt(bits + 4L * ((long) y * width + x)) | 0xFF000000;
    }

    private void resize(int width, int height) {
        releaseBitmap();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long info = stack.ncalloc(8, 44, 1); // BITMAPINFOHEADER (40 bytes) + one unused RGBQUAD
            MemoryUtil.memPutInt(info, 40);
            MemoryUtil.memPutInt(info + 4, width);
            MemoryUtil.memPutInt(info + 8, -height); // negative: top-down rows, like our pixels
            MemoryUtil.memPutShort(info + 12, (short) 1);
            MemoryUtil.memPutShort(info + 14, (short) 32); // BI_RGB at +16 stays 0: bytes B, G, R, unused = an ARGB int
            long bitsOut = stack.ncalloc(8, 1, 8);
            bitmap = JNI.invokePPPPPPP(memoryDc, info, 0L, bitsOut, 0L, 0L, CREATE_DIB_SECTION); // DIB_RGB_COLORS
            if (bitmap == 0L) throw new IllegalStateException("CreateDIBSection failed for " + width + "x" + height);
            bits = MemoryUtil.memGetAddress(bitsOut);
        }
        previousBitmap = JNI.invokePPP(memoryDc, bitmap, SELECT_OBJECT);
        this.width = width;
        this.height = height;
    }

    private void releaseBitmap() {
        if (bitmap == 0L) return;
        JNI.invokePPP(memoryDc, previousBitmap, SELECT_OBJECT);
        JNI.invokePI(bitmap, DELETE_OBJECT);
        bitmap = 0L;
        bits = 0L;
        width = 0;
        height = 0;
    }

    @Override
    public void close() {
        if (memoryDc != 0L) {
            releaseBitmap();
            JNI.invokePI(memoryDc, DELETE_DC);
        }
        if (dc != 0L) JNI.invokePPI(hwnd, dc, RELEASE_DC);
    }
}
