// Klangbearbeitung der Tierlaute für den kleinen Handylautsprecher:
//   1. Hintergrundrauschen senken (spektral, höchstens 14 dB)
//   2. tiefe Laute (Brummeln, Schnurren) mit Obertönen anreichern, sonst hört man sie nicht
//   3. alles gleich laut machen, gemessen an dem, was der Lautsprecher wiedergibt
// schneiden.js benutzt process(). Einzeln aufrufen, um fertige Clips nachzubearbeiten:
//   node scripts/tierlaute/klang.js <Ordner mit Eingabe-Clips> <Ausgabeordner>
// Nur einmal auf dieselben Clips anwenden; die Eingabe sollen immer die unbearbeiteten sein.
const fs = require('fs');
const path = require('path');
const RATE = 22050;

// Tiefe Laute: Anteil der Obertöne, die dazukommen. Bei Laut + Schnurren hilft es dem Schnurren.
const WARM = { 'horse/antwort-5': 1, 'horse/freude': 0.5, 'cat/antwort-8': 0.9, 'cat/freude': 0.6 };
// Reine Geräusche: Hier wäre der Rauschfilter falsch, er nähme den Laut selbst weg.
const NOISY = ['cat/antwort-8', 'cat/freude', 'rabbit/antwort-1', 'rabbit/antwort-2', 'rabbit/antwort-4'];

function biquad(x, hz, high) {
  const w = 2 * Math.PI * hz / RATE;
  const a = Math.sin(w) / (2 * 0.707);
  const a0 = 1 + a;
  const cos = Math.cos(w);
  const b1 = (high ? -(1 + cos) : 1 - cos) / a0;
  const b0 = Math.abs(b1) / 2;
  const a1 = -2 * cos / a0, a2 = (1 - a) / a0;
  let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
  return x.map(v => { const y = b0 * v + b1 * x1 + b0 * x2 - a1 * y1 - a2 * y2; x2 = x1; x1 = v; y2 = y1; y1 = y; return y; });
}
const highpass = (x, hz) => biquad(x, hz, true);
const lowpass = (x, hz) => biquad(x, hz, false);

// In-place-FFT, Länge eine Zweierpotenz; inverse ohne Teilung durch n
function fft(re, im, inverse) {
  const n = re.length;
  for (let i = 1, j = 0; i < n; i++) {
    let bit = n >> 1;
    for (; j & bit; bit >>= 1) j ^= bit;
    j ^= bit;
    if (i < j) { [re[i], re[j]] = [re[j], re[i]]; [im[i], im[j]] = [im[j], im[i]]; }
  }
  for (let len = 2; len <= n; len <<= 1) {
    const ang = (inverse ? 2 : -2) * Math.PI / len;
    for (let k = 0; k < len / 2; k++) {
      const wr = Math.cos(ang * k), wi = Math.sin(ang * k);
      for (let i = k; i < n; i += len) {
        const j = i + len / 2;
        const tr = re[j] * wr - im[j] * wi, ti = re[j] * wi + im[j] * wr;
        re[j] = re[i] - tr; im[j] = im[i] - ti;
        re[i] += tr; im[i] += ti;
      }
    }
  }
}

// Rauschprofil aus den leisesten Fenstern des Clips; leise Anteile darunter werden abgesenkt
function denoise(x) {
  const N = 512, H = 128, floor = 0.2;
  const win = Float64Array.from({ length: N }, (_, i) => 0.5 - 0.5 * Math.cos(2 * Math.PI * i / N));
  const padded = new Float64Array(x.length + 2 * N);
  padded.set(x, N);
  const spec = [];
  for (let s = 0; s + N <= padded.length; s += H) {
    const re = new Float64Array(N), im = new Float64Array(N);
    for (let i = 0; i < N; i++) re[i] = padded[s + i] * win[i];
    fft(re, im);
    let e = 0;
    // Fenster am Rand enthalten Stille und Blenden, sie taugen nicht als Rauschprofil
    const inside = s >= N + 0.03 * RATE && s + N <= N + x.length - 0.05 * RATE;
    for (let i = 0; i < N; i++) e += re[i] * re[i] + im[i] * im[i];
    spec.push({ re, im, e, inside });
  }
  const quiet = spec.filter(f => f.inside).sort((a, b) => a.e - b.e);
  const take = quiet.slice(0, Math.max(3, Math.round(quiet.length * 0.08)));
  const top = quiet.length ? quiet[quiet.length - 1].e : 0;
  // Gibt es keine leise Stelle (Laut durchgehend), ist das Profil kein Rauschen: nichts tun
  if (!take.length || take[take.length - 1].e > top * 0.03) return x;
  const noise = new Float64Array(N / 2 + 1);
  for (const f of take) for (let b = 0; b <= N / 2; b++) noise[b] += (f.re[b] ** 2 + f.im[b] ** 2) / take.length;
  const out = new Float64Array(padded.length);
  let before = new Float64Array(N / 2 + 1).fill(1);
  for (let k = 0; k < spec.length; k++) {
    const { re, im } = spec[k];
    const raw = new Float64Array(N / 2 + 1);
    for (let b = 0; b <= N / 2; b++) {
      const p = re[b] ** 2 + im[b] ** 2 + 1e-12;
      raw[b] = Math.max(floor, Math.sqrt(Math.max(0, 1 - 2.2 * noise[b] / p)));
    }
    const g = new Float64Array(N / 2 + 1);
    for (let b = 0; b <= N / 2; b++) {
      // über Nachbarn glätten und nur langsam schließen, gegen „Klingeln“
      const m = (raw[Math.max(0, b - 1)] + raw[b] * 2 + raw[Math.min(N / 2, b + 1)]) / 4;
      g[b] = Math.max(m, before[b] * 0.8);
      re[b] *= g[b]; im[b] *= g[b];
      if (b > 0 && b < N / 2) { re[N - b] *= g[b]; im[N - b] *= g[b]; }
    }
    before = g;
    fft(re, im, true);
    for (let i = 0; i < N; i++) out[k * H + i] += re[i] / N * win[i] / 1.5;
  }
  return Float32Array.from(out.subarray(N, N + x.length));
}

// Obertöne: das Tiefe übersteuern und nur das neu Entstandene oberhalb von 350 Hz dazumischen
function warm(x, amount) {
  const low = lowpass(x, 500);
  let peak = 1e-6;
  for (const v of low) peak = Math.max(peak, Math.abs(v));
  const over = low.map(v => { const u = 5 * v / peak; return peak * (Math.tanh(u + 0.4) - Math.tanh(0.4)); });
  const extra = lowpass(highpass(highpass(over, 350), 350), 2600);
  return x.map((v, i) => v + 1.6 * amount * extra[i]);
}

const FR = 220; // 10 ms
function loudness(x) {
  const f = [];
  for (let i = 0; i + FR <= x.length; i += FR) {
    let s = 0;
    for (let k = 0; k < FR; k++) s += x[i + k] * x[i + k];
    f.push(Math.sqrt(s / FR));
  }
  const top = Math.max(...f, 1e-9);
  const loud = f.filter(v => v > top * 0.056);
  return Math.sqrt(loud.reduce((s, v) => s + v * v, 0) / Math.max(1, loud.length));
}

// Begrenzer mit 3 ms Vorausschau: Spitzen (Knabbern, Klopfen) weich auf 0,85 zurücknehmen
function limit(x, top) {
  const ahead = Math.round(0.003 * RATE);
  const need = x.map(v => Math.min(1, top / (Math.abs(v) + 1e-9)));
  const out = new Float32Array(x.length);
  let g = 1;
  for (let i = 0; i < x.length; i++) {
    let m = 1;
    for (let k = i; k < Math.min(x.length, i + ahead); k++) m = Math.min(m, need[k]);
    g = m < g ? g + (m - g) * 0.25 : g + (m - g) * 0.002;
    out[i] = Math.max(-top, Math.min(top, x[i] * g));
  }
  return out;
}

// Ziel: -20 dB über 400 Hz (das gibt der Lautsprecher wieder), insgesamt höchstens -14 dB
function level(x) {
  let y = x;
  for (let pass = 0; pass < 2; pass++) {
    const gain = Math.min(0.1 / loudness(highpass(highpass(y, 400), 400)), 0.2 / loudness(y), 14);
    y = limit(y.map(v => v * gain), 0.85);
  }
  return y;
}

/** Bearbeitet einen Clip; name ist z. B. "horse/antwort-5". */
function process_(x, name) {
  let y = highpass(x, 90);
  if (!NOISY.includes(name)) y = denoise(y);
  if (WARM[name]) y = warm(y, WARM[name]);
  y = level(y);
  const fade = Math.min(y.length, Math.round(0.03 * RATE));
  for (let i = 0; i < fade; i++) y[y.length - 1 - i] *= i / fade;
  return y;
}

function readWav(file) {
  const b = fs.readFileSync(file);
  let p = 12;
  let fmt = null;
  while (p + 8 <= b.length) {
    const id = b.toString('ascii', p, p + 4);
    const n = b.readUInt32LE(p + 4);
    if (id === 'fmt ') fmt = [b.readUInt16LE(p + 10), b.readUInt32LE(p + 12), b.readUInt16LE(p + 22)];
    if (id === 'data') {
      if (!fmt || fmt[0] !== 1 || fmt[1] !== RATE || fmt[2] !== 16) throw new Error(file + ': erwartet Mono, 22050 Hz, 16 Bit');
      const x = new Float32Array(n / 2);
      for (let i = 0; i < x.length; i++) x[i] = b.readInt16LE(p + 8 + 2 * i) / 32768;
      return x;
    }
    p += 8 + n + (n & 1);
  }
  throw new Error(file + ': keine Audiodaten');
}

function writeWav(file, x) {
  const b = Buffer.alloc(44 + x.length * 2);
  b.write('RIFF', 0); b.writeUInt32LE(36 + x.length * 2, 4); b.write('WAVEfmt ', 8);
  b.writeUInt32LE(16, 16); b.writeUInt16LE(1, 20); b.writeUInt16LE(1, 22); b.writeUInt32LE(RATE, 24);
  b.writeUInt32LE(RATE * 2, 28); b.writeUInt16LE(2, 32); b.writeUInt16LE(16, 34);
  b.write('data', 36); b.writeUInt32LE(x.length * 2, 40);
  for (let i = 0; i < x.length; i++) b.writeInt16LE(Math.round(Math.max(-1, Math.min(1, x[i])) * 32767), 44 + 2 * i);
  fs.writeFileSync(file, b);
}

module.exports = { RATE, highpass, readWav, writeWav, process: process_ };

if (require.main === module) {
  const [from, to] = process.argv.slice(2);
  if (!from || !to) throw new Error('Aufruf: node klang.js <Eingabe> <Ausgabe>');
  for (const animal of fs.readdirSync(from)) {
    fs.mkdirSync(path.join(to, animal), { recursive: true });
    for (const f of fs.readdirSync(path.join(from, animal)).filter(n => n.endsWith('.wav'))) {
      const x = readWav(path.join(from, animal, f));
      writeWav(path.join(to, animal, f), process_(x, animal + '/' + f.slice(0, -4)));
    }
  }
}
