'use strict';

// On this computer or on the backend's own address the page and the API share an origin.
const LOCAL = /^(localhost|127\.0\.0\.1|.*\.onrender\.com)$/.test(location.hostname);
const API = LOCAL ? '' : 'https://bytekumar-photobench.onrender.com';
const MAX_SIDE = 1200;
const MAX_STEPS = 12;
const CACHE_SIZE = 16;

const $ = id => document.getElementById(id);
const NAMES = {
  sepia: 'Sepia', greyscale: 'Greyscale', blur: 'Blur', sharpen: 'Sharpen',
  'red-component': 'Red channel', 'green-component': 'Green channel', 'blue-component': 'Blue channel',
  'value-component': 'Value', 'luma-component': 'Luma', 'intensity-component': 'Intensity',
  'horizontal-flip': 'Flipped left to right', 'vertical-flip': 'Flipped upside down',
  'color-correct': 'Colour cast fixed', brighten: 'Brightness', compress: 'Compression',
  'levels-adjust': 'Levels', downscale: 'Resized',
};

let photo = null;      // { blob, url, name }
let steps = [];        // the edits, as the backend reads them
let undone = [];       // earlier step lists for redo
let past = [];         // earlier step lists for undo
let shown = null;      // { blob, url, histogram, width, height }
let busy = false;
let awake = false;
let area = null;       // { x, y, w, h } as fractions of the photo
const cache = new Map();

/* ---------- Talking to the backend ---------- */

async function requestEdit(list, format) {
  const query = new URLSearchParams({ steps: list.join(';'), format });
  let response;
  try {
    response = await fetch(`${API}/api/edit?${query}`, { method: 'POST', body: photo.blob, headers: { 'Content-Type': 'application/octet-stream' } });
  } catch {
    throw new Error('Could not reach the server. Check your connection and try again.');
  }
  awake = true;
  if (!response.ok) {
    const type = response.headers.get('Content-Type') || '';
    throw new Error(type.startsWith('text/plain') ? await response.text() : 'The server is not answering right now. Try again in a minute.');
  }
  return { blob: await response.blob(), histogram: response.headers.get('X-Histogram') };
}

async function load(list) {
  const key = list.join(';');
  if (cache.has(key)) return cache.get(key);
  const result = await requestEdit(list, 'jpeg');
  result.url = URL.createObjectURL(result.blob);
  const image = new Image();
  image.src = result.url;
  await image.decode();
  result.width = image.naturalWidth;
  result.height = image.naturalHeight;
  cache.set(key, result);
  if (cache.size > CACHE_SIZE) {
    const oldest = [...cache.keys()].find(k => cache.get(k) !== shown && k !== key);
    URL.revokeObjectURL(cache.get(oldest).url);
    cache.delete(oldest);
  }
  return result;
}

/** Shows the given list of edits. Nothing changes if the backend refuses it. */
async function show(list) {
  if (busy) return false;
  setBusy(true);
  try {
    shown = await load(list);
    steps = list;
    $('toast').hidden = true;
    return true;
  } catch (error) {
    toast(error.message);
    return false;
  } finally {
    setBusy(false);
    if (shown) draw();
  }
}

async function change(list) {
  if (busy) return;
  if (list.length > MAX_STEPS) {
    draw();
    toast(`You can combine up to ${MAX_STEPS} edits. Remove one to add another.`);
    return;
  }
  const previous = steps;
  if (list.join(';') !== previous.join(';') && await show(list)) {
    past.push(previous);
    undone = [];
    draw();
  }
}

const nameOf = step => step.split(/[:@]/)[0];

/** Adds an edit. A slider moved again replaces its own last value instead of stacking. */
function add(step, replace = false) {
  const last = steps[steps.length - 1];
  change([...(replace && last && nameOf(last) === nameOf(step) ? steps.slice(0, -1) : steps), step]);
}

/* ---------- Opening a photo ---------- */

async function open(file, name) {
  if (busy) return;
  let blob;
  try {
    // The browser applies the camera's rotation, shrinks the photo and drops its metadata.
    const bitmap = await createImageBitmap(file);
    const scale = Math.min(1, MAX_SIDE / Math.max(bitmap.width, bitmap.height));
    const canvas = document.createElement('canvas');
    canvas.width = Math.max(1, Math.round(bitmap.width * scale));
    canvas.height = Math.max(1, Math.round(bitmap.height * scale));
    const context = canvas.getContext('2d');
    context.fillStyle = '#fff';
    context.fillRect(0, 0, canvas.width, canvas.height);
    context.imageSmoothingQuality = 'high';
    context.drawImage(bitmap, 0, 0, canvas.width, canvas.height);
    bitmap.close();
    blob = await new Promise(done => canvas.toBlob(done, 'image/jpeg', 0.95));
  } catch {
    toast('This file could not be opened as a photo. Try a JPG or PNG.');
    return;
  }
  cache.forEach(entry => URL.revokeObjectURL(entry.url));
  cache.clear();
  if (photo) URL.revokeObjectURL(photo.url);
  photo = { blob, url: URL.createObjectURL(blob), name: name.replace(/\.[^.]+$/, '') || 'photo' };
  steps = []; past = []; undone = []; shown = null;
  setCompare(false);
  setArea(false);
  document.body.dataset.view = 'editor';
  $('start').hidden = true;
  $('editor').hidden = false;
  $('before').src = photo.url;
  document.querySelectorAll('.looks img').forEach(image => { image.src = photo.url; });
  const image = new Image();
  image.src = photo.url;
  await image.decode();
  // Show the photo at once; the histogram follows when the backend answers.
  $('after').src = photo.url;
  fit(image.naturalWidth, image.naturalHeight);
  drawHistogram(null);
  await show([]);
}

/* ---------- Drawing the page ---------- */

function fit(width, height) {
  const box = $('fit');
  const style = getComputedStyle(box);
  const room = { w: box.clientWidth - parseFloat(style.paddingLeft) * 2, h: box.clientHeight - parseFloat(style.paddingTop) * 2 };
  const scale = Math.min(1, room.w / width, room.h / height);
  $('photo').style.setProperty('--w', `${width * scale}px`);
  $('photo').style.setProperty('--h', `${height * scale}px`);
  $('size').textContent = `${width} x ${height}`;
}

function describe(step) {
  const [call, region] = step.split('@');
  const [name, values] = call.split(':');
  const detail = {
    brighten: values > 0 ? `+${values}` : values,
    compress: `${values}%`,
    'levels-adjust': values && values.replaceAll(',', ', '),
    downscale: values && values.replace(',', ' x '),
  }[name] || (region ? 'part of the photo' : '');
  return { name: NAMES[name], detail };
}

function draw() {
  $('after').src = shown.url;
  fit(shown.width, shown.height);
  drawHistogram(shown.histogram);

  $('steps').replaceChildren(...steps.map((step, index) => {
    const { name, detail } = describe(step);
    const item = document.createElement('li');
    const label = document.createElement('span');
    const small = document.createElement('small');
    const remove = document.createElement('button');
    label.textContent = name;
    small.textContent = detail;
    remove.type = 'button';
    remove.textContent = 'Remove';
    remove.setAttribute('aria-label', `Remove ${name}`);
    remove.onclick = () => change(steps.filter((_, i) => i !== index));
    item.append(label, small, remove);
    return item;
  }));
  $('no-steps').hidden = steps.length > 0;
  $('reset').hidden = steps.length === 0;
  $('undo').disabled = past.length === 0;
  $('redo').disabled = undone.length === 0;
  $('width').value = shown.width;
  $('height').value = shown.height;
  $('width').max = shown.width;
  $('height').max = shown.height;
  syncSliders();
}

/** A slider shows its edit's value while that edit is the last one, and rests otherwise. */
function syncSliders() {
  const last = steps[steps.length - 1] || '';
  const values = (last.split(':')[1] || '').split(',');
  document.querySelectorAll('[data-slider]').forEach(input => {
    input.value = nameOf(last) === input.dataset.slider ? values[0] : 0;
    label(input);
  });
  const levels = nameOf(last) === 'levels-adjust' ? values : [0, 128, 255];
  levelInputs.forEach((input, i) => { input.value = levels[i]; label(input); });
}

function label(input) {
  const value = Number(input.value);
  const text = input.dataset.slider === 'compress' ? `${value}%`
    : input.dataset.slider === 'brighten' && value > 0 ? `+${value}` : String(value);
  input.closest('.slide').querySelector('output').textContent = text;
}

function drawHistogram(packed) {
  const canvas = $('histogram');
  const context = canvas.getContext('2d');
  const { width, height } = canvas;
  context.globalCompositeOperation = 'source-over';
  context.clearRect(0, 0, width, height);
  context.strokeStyle = '#3a352d';
  for (let i = 1; i < 4; i++) {
    context.beginPath();
    context.moveTo(width * i / 4, 0);
    context.lineTo(width * i / 4, height);
    context.stroke();
  }
  if (!packed) return;
  context.globalCompositeOperation = 'screen';
  ['#e0483a', '#3fae5a', '#3f78e0'].forEach((color, channel) => {
    context.beginPath();
    context.moveTo(0, height);
    for (let i = 0; i < 256; i++) {
      const at = (channel * 256 + i) * 2;
      const value = parseInt(packed.slice(at, at + 2), 16) / 255;
      // The square root keeps small counts visible beside one tall peak.
      context.lineTo(i / 255 * width, height - Math.sqrt(value) * (height - 12));
    }
    context.lineTo(width, height);
    context.fillStyle = color;
    context.fill();
  });
}

let waitTimer;
function setBusy(on) {
  busy = on;
  document.body.classList.toggle('is-busy', on);
  document.querySelectorAll('.tools button, .tools input, .steps button, #undo, #redo, #download, #reset').forEach(control => {
    if (control.id !== 'area-toggle') control.disabled = on;
  });
  clearTimeout(waitTimer);
  $('status').textContent = on ? 'Working' : '';
  if (on) {
    waitTimer = setTimeout(() => {
      $('status').textContent = awake ? 'Still working' : 'Waking the server, up to a minute';
    }, 2500);
  }
}

let toastTimer;
function toast(message) {
  $('toast').textContent = message;
  $('toast').hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { $('toast').hidden = true; }, 6000);
}

/* ---------- Compare and area ---------- */

function setCompare(on) {
  $('compare').setAttribute('aria-pressed', on);
  $('before').hidden = $('divider').hidden = !on;
  document.querySelectorAll('.tag').forEach(tag => { tag.hidden = !on; });
  if (on) setArea(false);
}

function setArea(on) {
  $('area-toggle').setAttribute('aria-pressed', on);
  $('area').hidden = !on;
  area = on ? { x: 0.25, y: 0.25, w: 0.5, h: 0.5 } : null;
  if (on) { setCompare(false); drawArea(); }
}

function drawArea() {
  const clamp = (value, low, high) => Math.min(high, Math.max(low, value));
  area.w = clamp(area.w, 0.04, 1);
  area.h = clamp(area.h, 0.04, 1);
  area.x = clamp(area.x, 0, 1 - area.w);
  area.y = clamp(area.y, 0, 1 - area.h);
  Object.assign($('area').style, { left: `${area.x * 100}%`, top: `${area.y * 100}%`, width: `${area.w * 100}%`, height: `${area.h * 100}%` });
}

function areaSuffix() {
  if (!area) return '';
  const x = Math.floor(area.x * shown.width);
  const y = Math.floor(area.y * shown.height);
  return `@${x},${y},${Math.max(1, Math.round(area.w * shown.width))},${Math.max(1, Math.round(area.h * shown.height))}`;
}

$('area').addEventListener('pointerdown', event => {
  const box = $('photo').getBoundingClientRect();
  const start = { ...area, px: event.clientX, py: event.clientY };
  const resizing = event.target.tagName === 'I';
  $('area').setPointerCapture(event.pointerId);
  $('area').onpointermove = move => {
    const dx = (move.clientX - start.px) / box.width;
    const dy = (move.clientY - start.py) / box.height;
    if (resizing) { area.w = Math.min(start.w + dx, 1 - start.x); area.h = Math.min(start.h + dy, 1 - start.y); } else { area.x = start.x + dx; area.y = start.y + dy; }
    drawArea();
  };
  $('area').onpointerup = $('area').onpointercancel = () => { $('area').onpointermove = null; };
});
$('area').addEventListener('keydown', event => {
  const [dx, dy] = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1] }[event.key] || [];
  if (dx === undefined) return;
  event.preventDefault();
  if (event.shiftKey) { area.w += dx * 0.02; area.h += dy * 0.02; } else { area.x += dx * 0.02; area.y += dy * 0.02; }
  drawArea();
});

/* ---------- Controls ---------- */

document.querySelectorAll('[data-step]').forEach(button => {
  button.onclick = () => add(button.dataset.step + (button.hasAttribute('data-filter') ? areaSuffix() : ''));
});
document.querySelectorAll('[data-slider]').forEach(input => {
  input.oninput = () => label(input);
  input.onchange = () => {
    const last = steps[steps.length - 1];
    if (Number(input.value) !== 0) add(`${input.dataset.slider}:${input.value}`, true);
    else if (last && nameOf(last) === input.dataset.slider) change(steps.slice(0, -1));
  };
});

const levelInputs = [...$('levels').querySelectorAll('input')];
levelInputs.forEach((input, index) => {
  input.oninput = () => {
    // Keep black below mid below white by pushing the neighbours along.
    const values = levelInputs.map(item => Number(item.value));
    for (let i = index + 1; i < 3; i++) values[i] = Math.max(values[i], values[i - 1] + 1);
    for (let i = index - 1; i >= 0; i--) values[i] = Math.min(values[i], values[i + 1] - 1);
    levelInputs.forEach((item, i) => { item.value = values[i]; label(item); });
  };
  input.onchange = () => add(`levels-adjust:${levelInputs.map(item => item.value).join(',')}`, true);
});

$('width').oninput = () => { $('height').value = Math.max(1, Math.round($('width').value * shown.height / shown.width)); };
$('height').oninput = () => { $('width').value = Math.max(1, Math.round($('height').value * shown.width / shown.height)); };
$('resize').onsubmit = event => {
  event.preventDefault();
  const width = Number($('width').value);
  const height = Number($('height').value);
  if (!Number.isInteger(width) || !Number.isInteger(height) || width < 1 || height < 1 || width > shown.width || height > shown.height) {
    toast(`Enter a size up to ${shown.width} x ${shown.height}. Photos can only be made smaller.`);
  } else if (width !== shown.width || height !== shown.height) {
    add(`downscale:${width},${height}`);
  }
};

async function travel(from, to) {
  if (busy || !from.length) return;
  const current = steps;
  if (await show(from[from.length - 1])) {
    from.pop();
    to.push(current);
    draw();
  }
}
$('undo').onclick = () => travel(past, undone);
$('redo').onclick = () => travel(undone, past);
$('reset').onclick = () => change([]);
addEventListener('keydown', event => {
  if (!photo || !(event.metaKey || event.ctrlKey) || event.key.toLowerCase() !== 'z' || event.target.type === 'number') return;
  event.preventDefault();
  if (event.shiftKey) travel(undone, past); else travel(past, undone);
});

$('compare').onclick = () => setCompare($('compare').getAttribute('aria-pressed') !== 'true');
$('area-toggle').onclick = () => setArea(!area);
$('divider').oninput = () => $('before').style.setProperty('--cut', `${$('divider').value}%`);

$('download').onclick = async () => {
  if (busy) return;
  const png = $('format').value === 'png';
  let blob = shown && shown.blob;
  if (png || !blob) {
    setBusy(true);
    try {
      blob = (await requestEdit(steps, png ? 'png' : 'jpeg')).blob;
    } catch (error) {
      toast(error.message);
      return;
    } finally {
      setBusy(false);
      if (shown) draw();
    }
  }
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = `${photo.name}-edited.${png ? 'png' : 'jpg'}`;
  link.click();
  setTimeout(() => URL.revokeObjectURL(link.href), 10000);
};

document.querySelectorAll('[data-choose]').forEach(button => { button.onclick = () => $('file').click(); });
$('file').onchange = () => {
  const [file] = $('file').files;
  $('file').value = '';
  if (file) open(file, file.name);
};
$('sample').onclick = async () => {
  try {
    open(await (await fetch('sample.jpg')).blob(), 'skyline.jpg');
  } catch {
    toast('The sample could not be loaded. Check your connection and try again.');
  }
};
addEventListener('dragover', event => { event.preventDefault(); document.body.classList.add('is-dropping'); });
addEventListener('dragleave', event => { if (!event.relatedTarget) document.body.classList.remove('is-dropping'); });
addEventListener('drop', event => {
  event.preventDefault();
  document.body.classList.remove('is-dropping');
  const [file] = event.dataTransfer.files;
  if (file) open(file, file.name);
});
addEventListener('paste', event => {
  const [file] = event.clipboardData.files;
  if (file) open(file, file.name);
});
new ResizeObserver(() => { if (shown) fit(shown.width, shown.height); }).observe($('fit'));

// The free host sleeps when nobody uses it, so wake it while the visitor picks a photo.
fetch(`${API}/api/health`).then(() => { awake = true; }, () => {});
