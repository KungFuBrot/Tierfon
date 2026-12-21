// Schneidet aus den Freesound-Aufnahmen (CC0) die einzelnen Tierlaute für die App.
// Eingabe: Ordner mit den nach WAV umgewandelten Aufnahmen (<Freesound-Nummer>.wav, Mono, 22050 Hz,
// 16 Bit; siehe laden.sh und zu-wav.ps1). Ausgabe: app/assets/tiere/<tier>/<name>.wav
// Aufruf: node scripts/tierlaute/schneiden.js <wav-Ordner>
//
// Namen: antwort-N.wav sind Antworten und Laute "von selbst", freude.wav der Laut beim Antippen,
// schreck.wav der beim Erschrecken. Fehlt einer, rechnet die App ihn wie bisher (Synth).
const fs = require('fs');
const path = require('path');
const RATE = 22050;

// [Freesound-Nummer, von Sekunde, bis Sekunde]; mehrere Stücke werden mit Pause aneinandergehängt
const CLIPS = {
  horse: {
    'antwort-1': [[149024, 3.30, 6.75]],          // Wiehern, lang
    'antwort-2': [[269571, 0.08, 1.40]],          // Wiehern, kurz
    'antwort-3': [[437111, 5.95, 7.05]],          // Schnauben
    'antwort-4': [[347036, 1.15, 3.55]],          // Wiehern
    'antwort-5': [[861234, 0.06, 0.61]],          // leises Brummeln
    'antwort-6': [[437111, 4.25, 4.92]],          // Schnauben
    'antwort-7': [[475483, 0.00, 0.58]],          // Schnauben
    'antwort-8': [[437111, 2.00, 2.48]],          // Schnauben, kurz
    freude: [[861234, 0.06, 0.61], [269571, 0.08, 1.40]],  // Brummeln, dann Wiehern
    schreck: [[437111, 5.95, 7.05]],
  },
  cat: {
    'antwort-1': [[110011, 0.15, 1.20]],          // Miau
    'antwort-2': [[333916, 0.10, 1.35]],          // Miau
    'antwort-3': [[412017, 0.05, 1.40]],          // Miau mit Zittern am Ende
    'antwort-4': [[196251, 0.42, 1.06]],          // Kätzchen
    'antwort-5': [[196251, 1.45, 2.12]],          // Kätzchen
    'antwort-6': [[412016, 1.95, 2.60]],          // kurzes Miau
    'antwort-7': [[196251, 4.75, 5.50]],          // Kätzchen
    'antwort-8': [[260881, 4.50, 7.00]],          // Schnurren
    freude: [[196251, 2.78, 3.40], [260881, 1.50, 3.50]],  // Mi, dann Schnurren
    schreck: [[146963, 0.15, 1.25]],              // Fauchen
  },
  sheep: {
    'antwort-1': [[171151, 0.12, 0.98]],
    'antwort-2': [[362283, 0.20, 0.98]],
    'antwort-3': [[171149, 0.00, 0.72]],
    'antwort-4': [[362283, 4.40, 6.12]],
    'antwort-5': [[171152, 0.03, 0.64]],
    'antwort-6': [[362283, 9.15, 9.98]],
    'antwort-7': [[362283, 1.03, 1.75]],
    'antwort-8': [[362283, 10.70, 11.36]],
    freude: [[182509, 1.12, 2.15]],               // Lamm, hoch
    schreck: [[362283, 11.78, 12.78]],            // lautes Blöken
  },
  rabbit: {
    'antwort-1': [[380890, 49.4, 51.2]],          // Knabbern
    'antwort-2': [[380890, 63.8, 65.6]],          // Knabbern
    'antwort-3': [[205576, 0.50, 0.92]],          // Niesen
    'antwort-4': [[380890, 36.4, 38.2]],          // Knabbern
    schreck: [[386007, 0.55, 0.90], [386007, 3.80, 4.15]],  // klopft zweimal
  },
};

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

// Hochpass zweiter Ordnung bei hz: nimmt Brummen und Wind heraus
function highpass(x, hz) {
  const w = 2 * Math.PI * hz / RATE;
  const a = Math.sin(w) / (2 * 0.707);
  const a0 = 1 + a;
  const b0 = (1 + Math.cos(w)) / 2 / a0, b1 = -(1 + Math.cos(w)) / a0, b2 = b0;
  const a1 = -2 * Math.cos(w) / a0, a2 = (1 - a) / a0;
  let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
  return x.map(v => { const y = b0 * v + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2; x2 = x1; x1 = v; y2 = y1; y1 = y; return y; });
}

const FR = 220; // 10 ms
function frames(x) {
  const d = [];
  for (let i = 0; i + FR <= x.length; i += FR) {
    let s = 0;
    for (let k = 0; k < FR; k++) s += x[i + k] * x[i + k];
    d.push(Math.sqrt(s / FR));
  }
  return d;
}

// Ränder unter -38 dB (bezogen auf den lautesten Moment) abschneiden, weich ein- und ausblenden
function piece(x) {
  const f = frames(x);
  const top = Math.max(...f);
  let a = f.findIndex(v => v > top * 0.0126);
  let b = f.length - 1 - [...f].reverse().findIndex(v => v > top * 0.0126);
  const from = Math.max(0, (a - 2) * FR);
  const to = Math.min(x.length, (b + 3) * FR);
  const y = x.slice(from, to);
  const fin = Math.min(y.length, Math.round(0.012 * RATE));
  const fout = Math.min(y.length, Math.round(0.04 * RATE));
  for (let i = 0; i < fin; i++) y[i] *= 0.5 - 0.5 * Math.cos(Math.PI * i / fin);
  for (let i = 0; i < fout; i++) y[y.length - 1 - i] *= 0.5 - 0.5 * Math.cos(Math.PI * i / fout);
  return y;
}

// Lautheit wie bei den gerechneten Lauten: RMS der lauten Stellen 0,1, Spitze höchstens 0,85
function level(x) {
  const f = frames(x);
  const top = Math.max(...f);
  const loud = f.filter(v => v > top * 0.056);
  const rms = Math.sqrt(loud.reduce((s, v) => s + v * v, 0) / loud.length);
  let peak = 0;
  for (const v of x) peak = Math.max(peak, Math.abs(v));
  const gain = Math.min(0.1 / rms, 0.85 / peak);
  return x.map(v => v * gain);
}

const src = process.argv[2];
const outRoot = path.join(__dirname, '..', '..', 'app', 'assets', 'tiere');
const cache = {};
let total = 0;
for (const [animal, clips] of Object.entries(CLIPS)) {
  const dir = path.join(outRoot, animal);
  fs.rmSync(dir, { recursive: true, force: true });
  fs.mkdirSync(dir, { recursive: true });
  for (const [name, parts] of Object.entries(clips)) {
    const pieces = parts.map(([id, t0, t1]) => {
      cache[id] = cache[id] || highpass(readWav(path.join(src, id + '.wav')), 70);
      return piece(cache[id].slice(Math.round(t0 * RATE), Math.round(t1 * RATE)));
    });
    const gap = new Float32Array(Math.round(0.12 * RATE));
    const joined = Float32Array.from(pieces.flatMap((p, i) => (i ? [...gap, ...p] : [...p])));
    const out = level(joined);
    writeWav(path.join(dir, name + '.wav'), out);
    total += out.length;
    console.log(`${animal}/${name}.wav  ${(out.length / RATE).toFixed(2)} s`);
  }
}
console.log(`zusammen ${(total / RATE).toFixed(1)} s, ${(total * 2 / 1048576).toFixed(2)} MB`);
