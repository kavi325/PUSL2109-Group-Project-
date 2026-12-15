/* CircularLoop redesign v2 — auth contour animation (own design).
   Topographic contour lines drift behind login/register. Typing
   pulls the contours tight around the centre (pressure); success
   opens them into rising arcs with the vermilion sun; failure
   shakes them and they settle. Same public API as before:
   setPressure / submitStart / success(done) / fail / reset /
   setEnabled / isEnabled. Animation Off freezes the exact frame;
   On resumes from that point. Reduced motion = one static frame. */
(function () {
  "use strict";
  var reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  var enabled = true;
  try { enabled = localStorage.getItem("circularloopAnimation") !== "off"; } catch (e) {}
  if (reduced) enabled = false;

  var cv = document.createElement("canvas");
  cv.className = "auth-animation-canvas";
  cv.setAttribute("aria-hidden", "true");
  document.body.appendChild(cv);
  var ctx = cv.getContext("2d");
  var W = 0, H = 0, dpr = 1;

  var pressure = 0, pressureTarget = 0, pending = false;
  var mode = "idle";           /* idle | success | fail */
  var modeStart = 0, doneCb = null, doneFired = false;
  var rafId = null, lastNow = 0, clock = 0, lastDraw = 0;

  function lite() { return document.documentElement.dataset.perf === "lite"; }
  function balanced() { return document.documentElement.dataset.perf === "balanced"; }
  function light() { return document.documentElement.dataset.theme === "light"; }

  function resize() {
    dpr = Math.min(window.devicePixelRatio || 1,
      lite() ? 1 : balanced() ? 1.25 : 1.5);
    W = window.innerWidth; H = window.innerHeight;
    cv.width = Math.round(W * dpr); cv.height = Math.round(H * dpr);
    cv.style.width = W + "px"; cv.style.height = H + "px";
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  resize();
  var resizeTimer = null;
  window.addEventListener("resize", function () {
    if (!enabled) return;               /* frozen frame stays exact */
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () { resize(); draw(clock); }, 120);
  });

  function draw(t) {
    ctx.clearRect(0, 0, W, H);
    var lines = lite() ? 14 : balanced() ? 19 : 24;
    var cx = W / 2, cy = H * 0.52;
    var p = pressure;
    var successP = 0, shake = 0;
    if (mode === "success") successP = Math.min(1, (t - modeStart) / 1.25);
    if (mode === "fail") {
      var ft = t - modeStart;
      shake = Math.max(0, 1 - ft / 0.7) * 9 * Math.sin(ft * 55);
    }
    var ease = successP * successP * (3 - 2 * successP);

    for (var i = 0; i < lines; i++) {
      var f = i / (lines - 1);                    /* 0 top .. 1 bottom */
      var baseY = H * (0.06 + 0.88 * f);
      /* pressure pulls every line toward the centre band */
      var y = baseY + (cy - baseY) * p * 0.55;
      /* success opens lines into arcs bowing away from centre */
      var bow = ease * (f - 0.5) * H * 0.55;
      var amp = (10 + 26 * Math.sin(f * Math.PI)) * (1 - p * 0.55) + ease * 30;
      var isSun = i === Math.floor(lines / 2);
      ctx.beginPath();
      var steps = Math.max(34, Math.min(lite() ? 42 : 60, Math.round(W / 28)));
      for (var s = 0; s <= steps; s++) {
        var x = (s / steps) * W;
        var wave = Math.sin(x * 0.004 + t * 0.35 + i * 0.55) * amp
                 + Math.sin(x * 0.011 - t * 0.22 + i * 1.3) * amp * 0.35;
        var arc = Math.sin((s / steps) * Math.PI) * bow;
        var yy = y + wave + arc + shake * Math.sin(f * 9);
        if (s === 0) ctx.moveTo(x, yy); else ctx.lineTo(x, yy);
      }
      if (isSun && ease > 0.05) {
        ctx.strokeStyle = "rgba(228,87,46," + (0.25 + ease * 0.75) + ")";
        ctx.lineWidth = 2.4;
      } else {
        var a = 0.10 + 0.16 * Math.sin(f * Math.PI) + p * 0.10;
        ctx.strokeStyle = light()
          ? "rgba(20,60,45," + a + ")"
          : "rgba(150,190,165," + a + ")";
        ctx.lineWidth = 1.3;
      }
      ctx.stroke();
    }
    /* the sun: one loud dot, rises on success */
    if (ease > 0.02) {
      var sunY = cy + H * 0.20 - ease * H * 0.34;
      ctx.beginPath();
      ctx.arc(cx, sunY, 13 + ease * 9, 0, Math.PI * 2);
      ctx.fillStyle = "rgba(228,87,46," + Math.min(1, ease * 1.4) + ")";
      ctx.fill();
    }
  }

  function frame(now) {
    rafId = requestAnimationFrame(frame);
    if (!lastNow) lastNow = now;
    var dt = Math.min(0.05, (now - lastNow) / 1000);
    lastNow = now;
    clock += dt;
    if (lite() && now - lastDraw < 33) return;    /* 30fps lite */
    lastDraw = now;
    pressure += (pressureTarget - pressure) * Math.min(1, dt * 5);
    draw(clock);
    if (mode === "success" && !doneFired && clock - modeStart > 1.45) {
      doneFired = true;
      if (doneCb) doneCb();
    }
    if (mode === "fail" && clock - modeStart > 0.8) mode = "idle";
  }
  function start() {
    if (rafId === null && enabled) { lastNow = 0; rafId = requestAnimationFrame(frame); }
  }
  function freeze() {
    if (rafId !== null) { cancelAnimationFrame(rafId); rafId = null; }
    lastNow = 0;                                  /* exact frame kept */
  }

  var api = {
    setPressure: function (v) {
      pressureTarget = Math.max(0, Math.min(1, v || 0));
    },
    submitStart: function () { pending = true; pressureTarget = 1; },
    success: function (done) {
      doneCb = done || null; doneFired = false;
      mode = "success"; modeStart = clock; pressureTarget = 0;
      if (!enabled || reduced) { if (doneCb) doneCb(); return; }
      start();
    },
    fail: function () {
      pending = false; mode = "fail"; modeStart = clock;
      pressureTarget = Math.min(pressureTarget, 0.45);
      if (navigator.vibrate) navigator.vibrate(35);
    },
    reset: function () {
      pending = false; mode = "idle"; pressureTarget = 0;
    },
    setEnabled: function (on) {
      enabled = !!on && !reduced;
      if (enabled) { resize(); start(); } else freeze();
    },
    isEnabled: function () { return enabled; }
  };
  window.CircularLoopAuthAnimation = api;

  document.addEventListener("circularloop:theme", function () {
    if (!enabled) draw(clock);
  });
  document.addEventListener("visibilitychange", function () {
    if (document.hidden) freeze(); else start();
  });

  draw(0);
  start();
})();
