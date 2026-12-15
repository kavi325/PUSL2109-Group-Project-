/* CircularLoop shared controls: Theme toggle (every page + Settings)
   and Animation on/off toggle (login/register + Settings). Both are
   sliding pill switches and both choices persist in localStorage. */
(function () {
  "use strict";
  var THEME_KEY = "circularloopTheme";
  var ANIM_KEY = "circularloopAnimation";
  var PERF_KEY = "circularloopPerformance";
  /* Adaptive quality tier set before first paint by the inline head
     script (device memory/cores + connection type + Data Saver).
     Lite keeps the same design/animations with cheaper glass blur,
     fewer canvas segments and deferred photos. */
  function perfTier() {
    return document.documentElement.dataset.perf || "balanced";
  }
  function autoTier() {
    var c = navigator.connection || {};
    if (c.saveData || /^(slow-)?2g$/.test(c.effectiveType || "")
        || (navigator.deviceMemory && navigator.deviceMemory <= 2)
        || (navigator.hardwareConcurrency && navigator.hardwareConcurrency <= 2)) return "lite";
    if ((navigator.deviceMemory && navigator.deviceMemory <= 4)
        || (navigator.hardwareConcurrency && navigator.hardwareConcurrency <= 4)
        || c.effectiveType === "3g") return "balanced";
    return "high";
  }
  window.CircularLoopPerf = { tier: perfTier, autoTier: autoTier };
  var reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  function stored(key) {
    try { return localStorage.getItem(key); } catch (e) { return null; }
  }
  function store(key, value) {
    try { localStorage.setItem(key, value); } catch (e) { /* private mode */ }
  }

  function currentTheme() {
    return document.documentElement.dataset.theme === "light" ? "light" : "dark";
  }
  function applyTheme(theme, announce) {
    document.documentElement.dataset.theme = theme;
    store(THEME_KEY, theme);
    document.querySelectorAll(".theme-toggle").forEach(function (btn) {
      btn.setAttribute("aria-checked", theme === "light" ? "true" : "false");
      btn.querySelector(".toggle-state").textContent = theme === "light" ? "Light" : "Dark";
      btn.setAttribute("aria-label", "Theme: " + theme + ". Switch to " +
        (theme === "light" ? "dark" : "light") + " mode");
    });
    if (announce) {
      document.dispatchEvent(new CustomEvent("circularloop:theme", { detail: theme }));
    }
  }

  function makeToggle(className, label, stateText) {
    var btn = document.createElement("button");
    btn.type = "button";
    btn.className = "cl-toggle " + className;
    btn.setAttribute("role", "switch");
    btn.innerHTML =
      '<span class="toggle-label">' + label + "</span>" +
      '<span class="toggle-track" aria-hidden="true"><span class="toggle-knob"></span></span>' +
      '<span class="toggle-state">' + stateText + "</span>";
    return btn;
  }

  function addThemeToggle(hostEl) {
    if (!hostEl) return;
    var btn = makeToggle("theme-toggle", "Theme",
      currentTheme() === "light" ? "Light" : "Dark");
    btn.addEventListener("click", function () {
      applyTheme(currentTheme() === "light" ? "dark" : "light", true);
    });
    hostEl.appendChild(btn);
  }

  var animOn = stored(ANIM_KEY) !== "off" && !reduced;
  function renderAnim() {
    document.querySelectorAll(".animation-toggle").forEach(function (btn) {
      btn.setAttribute("aria-checked", animOn ? "true" : "false");
      btn.querySelector(".toggle-state").textContent = animOn ? "On" : "Off";
      btn.setAttribute("aria-label", "Login animation: " + (animOn ? "on" : "off") +
        ". Switch " + (animOn ? "off" : "on"));
    });
  }
  function addAnimationToggle(hostEl) {
    if (!hostEl) return;
    var btn = makeToggle("animation-toggle", "Animation", animOn ? "On" : "Off");
    if (reduced) {
      btn.disabled = true;
      btn.title = "Animation is off because your device prefers reduced motion";
    }
    btn.addEventListener("click", function () {
      animOn = !animOn;
      store(ANIM_KEY, animOn ? "on" : "off");
      renderAnim();
      /* On login/register this freezes/resumes the field at once.
         On Settings there is no canvas: the stored choice applies
         next time login/register opens. */
      if (window.CircularLoopAuthAnimation &&
          window.CircularLoopAuthAnimation.setEnabled) {
        window.CircularLoopAuthAnimation.setEnabled(animOn);
      }
      document.dispatchEvent(new CustomEvent("circularloop:animation",
        { detail: animOn }));
    });
    hostEl.appendChild(btn);
  }

  var topbar = document.querySelector(".topbar");
  var nav = topbar ? topbar.querySelector("nav") : null;
  var host = nav || topbar;
  addThemeToggle(host);
  /* Animation toggle in the top bar wherever an animation actually
     runs: login/register (auth field) and home (scroll rings), so a
     remembered "off" can always be switched back on from the page
     that looks frozen instead of hunting through Settings. */
  if (document.querySelector('script[src="auth-animation.js"]') ||
      document.getElementById("scrollRingsCanvas")) {
    addAnimationToggle(host);
  }
  /* Settings page carries its own labelled copies of both toggles. */
  addThemeToggle(document.getElementById("settingsThemeToggle"));
  addAnimationToggle(document.getElementById("settingsAnimationToggle"));
  /* Settings: Performance Auto/Lite sliding toggle, remembered. */
  (function () {
    var hostEl = document.getElementById("settingsPerformanceToggle");
    if (!hostEl) return;
    var lite = stored(PERF_KEY) === "lite";
    var btn = makeToggle("performance-toggle", "Performance", lite ? "Lite" : "Auto");
    function render() {
      btn.setAttribute("aria-checked", lite ? "true" : "false");
      btn.querySelector(".toggle-state").textContent = lite ? "Lite" : "Auto";
      btn.setAttribute("aria-label", "Performance: " + (lite ? "lite" : "auto")
        + ". Switch to " + (lite ? "auto" : "lite"));
    }
    btn.addEventListener("click", function () {
      lite = !lite;
      store(PERF_KEY, lite ? "lite" : "auto");
      document.documentElement.dataset.perf = lite ? "lite" : autoTier();
      render();
      document.dispatchEvent(new CustomEvent("circularloop:performance",
        { detail: document.documentElement.dataset.perf }));
    });
    render();
    hostEl.appendChild(btn);
  })();
  /* Prefetch likely next pages only when it costs the user nothing:
     never on Data Saver / 2G / Lite, and only while the browser is
     idle or the pointer is already heading for a link. */
  (function () {
    var c = navigator.connection || {};
    if (c.saveData || perfTier() === "lite"
        || /^(slow-)?2g$/.test(c.effectiveType || "")) return;
    var seen = {};
    function prefetch(href) {
      if (!href || seen[href]) return;
      seen[href] = 1;
      var link = document.createElement("link");
      link.rel = "prefetch"; link.href = href;
      document.head.appendChild(link);
    }
    document.addEventListener("pointerover", function (e) {
      var a = e.target.closest && e.target.closest('a[href$=".html"],a[href*=".html?"],a[href*=".html#"]');
      if (a) prefetch(a.getAttribute("href").split("#")[0]);
    }, { passive: true });
    var idle = window.requestIdleCallback || function (fn) { setTimeout(fn, 1200); };
    idle(function () {
      if ((location.pathname.split("/").pop() || "index.html") === "index.html") {
        prefetch("browse.html"); prefetch("login.html");
      }
    });
  })();
  applyTheme(currentTheme(), false);
  renderAnim();

  /* Compact mobile header: hide on scroll down, show on scroll up
     (and always near the top or when focus is inside the header). */
  if (topbar) {
    var mobileMq = window.matchMedia("(max-width: 760px)");
    var lastY = window.scrollY || 0;
    var headerTicking = false;
    function updateHeader() {
      var y = window.scrollY || 0;
      if (!mobileMq.matches || y <= 24) {
        topbar.classList.remove("topbar-hidden");
      } else if (y > lastY + 6 && y > 120 &&
                 !topbar.contains(document.activeElement)) {
        topbar.classList.add("topbar-hidden");
      } else if (y < lastY - 6) {
        topbar.classList.remove("topbar-hidden");
      }
      lastY = y;
      headerTicking = false;
    }
    window.addEventListener("scroll", function () {
      if (!headerTicking) {
        headerTicking = true;
        requestAnimationFrame(updateHeader);
      }
    }, { passive: true });
    window.addEventListener("resize", updateHeader);
    topbar.addEventListener("focusin", function () {
      topbar.classList.remove("topbar-hidden");
    });
  }


  /* ---- Full-width layout helpers: useful side rails on wide screens,
     a bottom action bar + top progress line on phones. Content is
     plain links/text (contents, journey, quick actions, posting tips)
     so the sides carry information, not just decoration. ---- */
  var isAuth = !!document.querySelector('script[src="auth-animation.js"]');
  var page = (location.pathname.split("/").pop() || "index.html").toLowerCase();
  if (!isAuth) {
    var contents = page === "browse.html"
      ? '<a href="browse.html?type=donations">Donations</a>' +
        '<a href="browse.html?type=components">Components</a>' +
        '<a href="browse.html?type=facilities">Facilities</a>' +
        '<a href="#post">Post electronics</a>'
      : '<a href="index.html#how">How the loop works</a>' +
        '<a href="index.html#services">Services</a>' +
        '<a href="index.html#passport">Digital Passport</a>' +
        '<a href="index.html#roles">Who does what</a>' +
        '<a href="browse.html">Browse listings</a>';
    var left = document.createElement("aside");
    left.className = "side-rail rail-left";
    left.setAttribute("aria-label", "Contents and journey");
    left.innerHTML =
      '<section class="rail-card"><h2>Contents</h2><nav>' + contents + "</nav></section>" +
      '<section class="rail-card"><h2>The journey</h2><ol class="rail-steps">' +
      "<li>Register the device</li><li>Collection pickup</li>" +
      "<li>Technician assessment</li><li>Repair, donate or harvest parts</li>" +
      "<li>Recycle what remains</li></ol>" +
      "<p>Every step is written to the device passport.</p></section>";
    var right = document.createElement("aside");
    right.className = "side-rail rail-right";
    right.setAttribute("aria-label", "Quick actions");
    right.innerHTML =
      '<section class="rail-card"><h2>Quick actions</h2><nav>' +
      '<a href="browse.html?type=donations">Browse donations</a>' +
      '<a href="browse.html?type=components">Browse components</a>' +
      '<a href="browse.html?type=facilities">Find a facility</a>' +
      '<a href="browse.html#post">Post electronics</a>' +
      '<a href="health.html">System health</a>' +
      '<a href="settings.html">Settings</a></nav></section>' +
      '<section class="rail-card"><h2>Before you post</h2><ul class="rail-tips">' +
      "<li>Add a clear photo of the item.</li>" +
      "<li>Say what works and what does not.</li>" +
      "<li>Add your city and area so people nearby find it.</li>" +
      "<li>Contact details show only after login.</li></ul></section>";
    document.body.appendChild(left);
    document.body.appendChild(right);

    var bar = document.createElement("div");
    bar.className = "scroll-progress";
    bar.setAttribute("aria-hidden", "true");
    bar.innerHTML = '<span id="scrollProgressFill"></span>';
    document.body.appendChild(bar);

    var bottom = document.createElement("nav");
    bottom.className = "mobile-actions";
    bottom.setAttribute("aria-label", "Quick actions");
    bottom.innerHTML =
      '<a href="index.html">Home</a><a href="browse.html">Browse</a>' +
      '<a href="browse.html#post">Post</a>' +
      (stored("username")
        ? '<a href="profile.html">Profile</a>'
        : '<a href="login.html">Login</a>');
    document.body.appendChild(bottom);

    var topFill = document.getElementById("scrollProgressFill");
    var progressTicking = false;
    function updateProgress() {
      var max = document.documentElement.scrollHeight - window.innerHeight;
      var ratio = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0;
      if (topFill) topFill.style.transform = "scaleX(" + ratio + ")";
      progressTicking = false;
    }
    window.addEventListener("scroll", function () {
      if (!progressTicking) {
        progressTicking = true;
        requestAnimationFrame(updateProgress);
      }
    }, { passive: true });
    window.addEventListener("resize", updateProgress);
    updateProgress();
  }

  /* Scroll reveal + ambient drift on pages other than home
     (home already runs its own copy of this). Transform/opacity only;
     fully off under prefers-reduced-motion. No pointer-following
     highlight: hover is a quiet background lighten only. */
  if (document.body.classList.contains("home")) return;

  if (reduced || !("IntersectionObserver" in window)) return;
  var io = new IntersectionObserver(function (entries) {
    entries.forEach(function (entry) {
      if (entry.isIntersecting) {
        entry.target.classList.add("in");
        io.unobserve(entry.target);
      }
    });
  }, { threshold: 0.1, rootMargin: "0px 0px -6% 0px" });

  function watch(el, index) {
    if (el.classList.contains("reveal")) return;
    el.classList.add("reveal");
    el.style.setProperty("--d", Math.min(index || 0, 5) * 80 + "ms");
    io.observe(el);
  }
  document.querySelectorAll(
    ".card,.section,.browse-head,.browse-tabs,.browse-filters,.timeline li"
  ).forEach(function (el, i) { watch(el, i % 4); });

  /* Browse cards are rendered after load; reveal them as they arrive. */
  var grid = document.getElementById("browseGrid");
  if (grid && "MutationObserver" in window) {
    new MutationObserver(function () {
      grid.querySelectorAll(".service-card").forEach(function (el, i) { watch(el, i); });
    }).observe(grid, { childList: true });
  }

  var ticking = false;
  window.addEventListener("scroll", function () {
    if (ticking) return;
    ticking = true;
    requestAnimationFrame(function () {
      document.body.style.setProperty("--ambient-y", (window.scrollY * -0.035) + "px");
      ticking = false;
    });
  }, { passive: true });
})();



/* ---- Redesign v2 home animation: contour field (own design).
   Topographic lines drift behind the homepage; scrolling parts
   them around the middle like a valley opening, pointer adds a
   small parallax. Animation Off freezes the exact frame, On
   resumes. Lite = fewer lines, 30fps, DPR 1. ---- */
(function () {
  "use strict";
  var canvas = document.getElementById("scrollRingsCanvas");
  if (!canvas) return;
  var ctx = canvas.getContext("2d");
  var reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  var enabled = !reduced;
  try { enabled = enabled && localStorage.getItem("circularloopAnimation") !== "off"; } catch (e) {}
  var W = 0, H = 0, rafId = null, lastNow = 0, clock = 0, lastDraw = 0;
  var scrollP = 0, scrollTarget = 0, px = 0, py = 0, tx = 0, ty = 0;
  /* Runtime auto-degrade: if real frames stay slow, step quality
     down (never back up, so no oscillation). Full quality is the
     default; this only fires when the device cannot hold it. */
  var degrade = 0, slowFrames = 0;

  function lite() { return document.documentElement.dataset.perf === "lite"; }
  function balanced() { return document.documentElement.dataset.perf === "balanced"; }
  function light() { return document.documentElement.dataset.theme === "light"; }
  function resize() {
    var cap = lite() ? 1 : balanced() ? 1.25 : 1.5;
    if (degrade >= 2) cap = 1; else if (degrade === 1) cap = Math.min(cap, 1.25);
    var dpr = Math.min(window.devicePixelRatio || 1, cap);
    W = window.innerWidth; H = window.innerHeight;
    canvas.width = Math.round(W * dpr); canvas.height = Math.round(H * dpr);
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  function measureScroll() {
    var max = document.documentElement.scrollHeight - window.innerHeight;
    scrollTarget = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0;
  }
  function draw(t) {
    ctx.clearRect(0, 0, W, H);
    var lines = lite() ? 14 : balanced() ? 20 : 26;
    if (degrade >= 1) lines = Math.max(12, Math.round(lines * 0.7));
    var steps = Math.max(36, Math.min(lite() ? 44 : 64, Math.round(W / 26)));
    for (var i = 0; i < lines; i++) {
      var f = i / (lines - 1);
      var baseY = H * (-0.05 + 1.1 * f) + py * (f - 0.5) * 26;
      var part = scrollP * (f - 0.5) * H * 0.42;   /* valley opens */
      var amp = 14 + 34 * Math.sin(f * Math.PI);
      ctx.beginPath();
      for (var s = 0; s <= steps; s++) {
        var x = (s / steps) * (W + 80) - 40 + px * (f - 0.5) * 34;
        var y = baseY + part
          + Math.sin(x * 0.0035 + t * 0.28 + i * 0.6 + scrollP * 4) * amp
          + Math.sin(x * 0.010 - t * 0.18 + i * 1.4) * amp * 0.32;
        if (s === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
      }
      var mid = Math.sin(f * Math.PI);
      var a = 0.07 + 0.15 * mid;
      ctx.strokeStyle = light()
        ? "rgba(20,60,45," + a + ")"
        : "rgba(150,190,165," + a + ")";
      ctx.lineWidth = 1.3;
      ctx.stroke();
    }
    /* one vermilion contour: the loud line with a job — it marks
       reading progress by travelling down the field as you scroll */
    var f2 = 0.12 + scrollP * 0.76;
    var yBase = H * f2;
    ctx.beginPath();
    for (var s2 = 0; s2 <= steps; s2++) {
      var x2 = (s2 / steps) * (W + 80) - 40;
      var y2 = yBase + Math.sin(x2 * 0.0035 + t * 0.28 + scrollP * 4) * 26
             + Math.sin(x2 * 0.010 - t * 0.18) * 9;
      if (s2 === 0) ctx.moveTo(x2, y2); else ctx.lineTo(x2, y2);
    }
    ctx.strokeStyle = "rgba(228,87,46,.55)";
    ctx.lineWidth = 2;
    ctx.stroke();
  }
  function frame(now) {
    rafId = requestAnimationFrame(frame);
    if (!lastNow) lastNow = now;
    var rawDt = (now - lastNow) / 1000;
    var dt = Math.min(0.05, rawDt);
    lastNow = now; clock += dt;
    if (rawDt > 0.027 && rawDt < 0.25) {
      if (++slowFrames > 90 && degrade < 2) {
        degrade++; slowFrames = 0; resize();
      }
    } else if (slowFrames > 0) slowFrames--;
    scrollP += (scrollTarget - scrollP) * Math.min(1, dt * 3.2);
    px += (tx - px) * Math.min(1, dt * 2.4);
    py += (ty - py) * Math.min(1, dt * 2.4);
    if (lite() && now - lastDraw < 33) return;
    lastDraw = now;
    draw(clock);
  }
  function start() {
    if (enabled && rafId === null) { lastNow = 0; rafId = requestAnimationFrame(frame); }
  }
  function freeze() {
    if (rafId !== null) { cancelAnimationFrame(rafId); rafId = null; }
    lastNow = 0;
  }
  window.addEventListener("scroll", measureScroll, { passive: true });
  window.addEventListener("pointermove", function (e) {
    if (e.pointerType && e.pointerType !== "mouse") return;
    tx = (e.clientX / window.innerWidth - 0.5) * 2;
    ty = (e.clientY / window.innerHeight - 0.5) * 2;
  }, { passive: true });
  var rt = null;
  window.addEventListener("resize", function () {
    if (!enabled) return;
    clearTimeout(rt);
    rt = setTimeout(function () { resize(); measureScroll(); draw(clock); }, 120);
  });
  document.addEventListener("circularloop:animation", function (e) {
    enabled = !!e.detail && !reduced;
    if (enabled) { resize(); measureScroll(); start(); } else freeze();
  });
  document.addEventListener("circularloop:theme", function () {
    if (!enabled) draw(clock);
  });
  document.addEventListener("circularloop:performance", function () {
    resize(); draw(clock);
  });
  document.addEventListener("visibilitychange", function () {
    if (document.hidden) freeze(); else start();
  });
  resize(); measureScroll(); draw(0); start();
})();
