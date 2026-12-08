package io.github.weedwhitesandwine.superboard;

import java.nio.charset.StandardCharsets;

/**
 * A small QR code maker for one short text (the address the phone opens): byte mode, medium error
 * correction, versions 1 to 10. Follows ISO/IEC 18004 the way Project Nayuki's reference library lays it out.
 */
final class Qr {
    final int size;
    final boolean[][] dark;            // [y][x]
    private final boolean[][] fixed;   // finder, timing, alignment and format areas

    private static final int[] ECC = {0, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26};
    private static final int[] BLOCKS = {0, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5};

    static Qr of(String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        for (int v = 1; v <= 10; v++) {
            int cap = dataCodewords(v) * 8, need = 4 + (v < 10 ? 8 : 16) + data.length * 8;
            if (need <= cap) return new Qr(v, data);
        }
        throw new IllegalArgumentException("too long for a QR code here");
    }

    private Qr(int ver, byte[] data) {
        size = ver * 4 + 17;
        dark = new boolean[size][size];
        fixed = new boolean[size][size];
        drawFunctions(ver);
        byte[] all = withEcc(ver, encode(ver, data));
        drawCodewords(all);
        int best = 0, bestScore = Integer.MAX_VALUE;
        for (int m = 0; m < 8; m++) {
            mask(m);
            drawFormat(m);
            int sc = penalty();
            if (sc < bestScore) { bestScore = sc; best = m; }
            mask(m);   // undo
        }
        mask(best);
        drawFormat(best);
    }

    // ---------------------------------------------------------------- data
    private static int rawModules(int v) {
        int r = (16 * v + 128) * v + 64;
        if (v >= 2) {
            int n = v / 7 + 2;
            r -= (25 * n - 10) * n - 55;
            if (v >= 7) r -= 36;
        }
        return r;
    }

    private static int dataCodewords(int v) {
        return rawModules(v) / 8 - ECC[v] * BLOCKS[v];
    }

    private static byte[] encode(int ver, byte[] data) {
        int cap = dataCodewords(ver);
        Bits b = new Bits(cap * 8);
        b.add(4, 4);
        b.add(data.length, ver < 10 ? 8 : 16);
        for (byte x : data) b.add(x & 0xFF, 8);
        b.add(0, Math.min(4, cap * 8 - b.n));
        b.add(0, (8 - b.n % 8) % 8);
        for (int pad = 0xEC; b.n < cap * 8; pad ^= 0xEC ^ 0x11) b.add(pad, 8);
        return b.bytes;
    }

    private static final class Bits {
        final byte[] bytes;
        int n;
        Bits(int cap) { bytes = new byte[cap / 8]; }
        void add(int val, int len) {
            for (int i = len - 1; i >= 0; i--, n++) if (((val >>> i) & 1) != 0) bytes[n >>> 3] |= (byte) (0x80 >>> (n & 7));
        }
    }

    private static byte[] withEcc(int ver, byte[] data) {
        int blocks = BLOCKS[ver], eccLen = ECC[ver], raw = rawModules(ver) / 8;
        int shorts = blocks - raw % blocks, shortLen = raw / blocks;
        byte[] div = divisor(eccLen);
        byte[][] bl = new byte[blocks][];
        for (int i = 0, k = 0; i < blocks; i++) {
            int dl = shortLen - eccLen + (i < shorts ? 0 : 1);
            byte[] dat = new byte[dl];
            System.arraycopy(data, k, dat, 0, dl);
            k += dl;
            byte[] ecc = remainder(dat, div);
            byte[] b = new byte[shortLen + 1];
            System.arraycopy(dat, 0, b, 0, dl);
            System.arraycopy(ecc, 0, b, shortLen + 1 - eccLen, eccLen);
            bl[i] = b;
        }
        byte[] out = new byte[raw];
        int o = 0;
        for (int i = 0; i < shortLen + 1; i++)
            for (int j = 0; j < blocks; j++)
                if (i != shortLen - eccLen || j >= shorts) out[o++] = bl[j][i];
        return out;
    }

    private static int mul(int x, int y) {
        int z = 0;
        for (int i = 7; i >= 0; i--) {
            z = (z << 1) ^ ((z >>> 7) * 0x11D);
            z ^= ((y >>> i) & 1) * x;
        }
        return z;
    }

    private static byte[] divisor(int deg) {
        byte[] r = new byte[deg];
        r[deg - 1] = 1;
        int root = 1;
        for (int i = 0; i < deg; i++) {
            for (int j = 0; j < deg; j++) {
                r[j] = (byte) mul(r[j] & 0xFF, root);
                if (j + 1 < deg) r[j] ^= r[j + 1];
            }
            root = mul(root, 0x02);
        }
        return r;
    }

    private static byte[] remainder(byte[] data, byte[] div) {
        byte[] r = new byte[div.length];
        for (byte b : data) {
            int f = (b ^ r[0]) & 0xFF;
            System.arraycopy(r, 1, r, 0, r.length - 1);
            r[r.length - 1] = 0;
            for (int i = 0; i < r.length; i++) r[i] ^= (byte) mul(div[i] & 0xFF, f);
        }
        return r;
    }

    // ---------------------------------------------------------------- the grid
    private void set(int x, int y, boolean on) {
        dark[y][x] = on;
        fixed[y][x] = true;
    }

    private void drawFunctions(int ver) {
        for (int i = 0; i < size; i++) {
            set(6, i, i % 2 == 0);
            set(i, 6, i % 2 == 0);
        }
        finder(3, 3);
        finder(size - 4, 3);
        finder(3, size - 4);
        int[] al = alignPositions(ver);
        int n = al.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (!(i == 0 && j == 0 || i == 0 && j == n - 1 || i == n - 1 && j == 0))
                    for (int dy = -2; dy <= 2; dy++)
                        for (int dx = -2; dx <= 2; dx++) set(al[i] + dx, al[j] + dy, Math.max(Math.abs(dx), Math.abs(dy)) != 1);
        drawFormat(0);   // reserves the format areas
        if (ver >= 7) {
            int rem = ver;
            for (int i = 0; i < 12; i++) rem = (rem << 1) ^ ((rem >>> 11) * 0x1F25);
            int bits = ver << 12 | rem;
            for (int i = 0; i < 18; i++) {
                boolean b = ((bits >>> i) & 1) != 0;
                int a = size - 11 + i % 3, c = i / 3;
                set(a, c, b);
                set(c, a, b);
            }
        }
    }

    private void finder(int x, int y) {
        for (int dy = -4; dy <= 4; dy++)
            for (int dx = -4; dx <= 4; dx++) {
                int d = Math.max(Math.abs(dx), Math.abs(dy)), xx = x + dx, yy = y + dy;
                if (xx >= 0 && xx < size && yy >= 0 && yy < size) set(xx, yy, d != 2 && d != 4);
            }
    }

    private int[] alignPositions(int ver) {
        if (ver == 1) return new int[0];
        int n = ver / 7 + 2;
        int step = (ver * 8 + n * 3 + 5) / (n * 4 - 4) * 2;
        int[] r = new int[n];
        r[0] = 6;
        for (int i = n - 1, pos = size - 7; i >= 1; i--, pos -= step) r[i] = pos;
        return r;
    }

    private void drawFormat(int mask) {
        int data = mask;   // medium error correction has format bits 00
        int rem = data;
        for (int i = 0; i < 10; i++) rem = (rem << 1) ^ ((rem >>> 9) * 0x537);
        int bits = (data << 10 | rem) ^ 0x5412;
        for (int i = 0; i <= 5; i++) set(8, i, bit(bits, i));
        set(8, 7, bit(bits, 6));
        set(8, 8, bit(bits, 7));
        set(7, 8, bit(bits, 8));
        for (int i = 9; i < 15; i++) set(14 - i, 8, bit(bits, i));
        for (int i = 0; i < 8; i++) set(size - 1 - i, 8, bit(bits, i));
        for (int i = 8; i < 15; i++) set(8, size - 15 + i, bit(bits, i));
        set(8, size - 8, true);
    }

    private static boolean bit(int x, int i) {
        return ((x >>> i) & 1) != 0;
    }

    private void drawCodewords(byte[] data) {
        int i = 0;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < size; vert++)
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean up = ((right + 1) & 2) == 0;
                    int y = up ? size - 1 - vert : vert;
                    if (!fixed[y][x] && i < data.length * 8) {
                        dark[y][x] = bit(data[i >>> 3], 7 - (i & 7));
                        i++;
                    }
                }
        }
    }

    private void mask(int m) {
        for (int y = 0; y < size; y++)
            for (int x = 0; x < size; x++) {
                if (fixed[y][x]) continue;
                boolean inv;
                switch (m) {
                    case 0: inv = (x + y) % 2 == 0; break;
                    case 1: inv = y % 2 == 0; break;
                    case 2: inv = x % 3 == 0; break;
                    case 3: inv = (x + y) % 3 == 0; break;
                    case 4: inv = (x / 3 + y / 2) % 2 == 0; break;
                    case 5: inv = x * y % 2 + x * y % 3 == 0; break;
                    case 6: inv = (x * y % 2 + x * y % 3) % 2 == 0; break;
                    default: inv = ((x + y) % 2 + x * y % 3) % 2 == 0;
                }
                if (inv) dark[y][x] = !dark[y][x];
            }
    }

    /** A simplified score (runs, 2×2 blocks, dark balance): any mask reads; this only picks a tidier one. */
    private int penalty() {
        int p = 0, darkN = 0;
        for (int y = 0; y < size; y++) {
            int runX = 1, runY = 1;
            for (int x = 0; x < size; x++) {
                if (dark[y][x]) darkN++;
                if (x > 0) {
                    if (dark[y][x] == dark[y][x - 1]) { if (++runX == 5) p += 3; else if (runX > 5) p++; } else runX = 1;
                    if (dark[x][y] == dark[x - 1][y]) { if (++runY == 5) p += 3; else if (runY > 5) p++; } else runY = 1;
                }
                if (x > 0 && y > 0 && dark[y][x] == dark[y][x - 1] && dark[y][x] == dark[y - 1][x] && dark[y][x] == dark[y - 1][x - 1]) p += 3;
            }
        }
        int total = size * size;
        p += Math.abs(darkN * 20 - total * 10) / total * 10;
        return p;
    }
}
