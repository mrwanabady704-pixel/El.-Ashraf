(function (global) {
  'use strict';

  var ElAshraf = (global.ElAshraf = global.ElAshraf || {});

  function marwanAvatarSvg(sizePx, isSpeaking) {
    var glow = isSpeaking ? 'rgba(57,255,110,0.42)' : 'rgba(57,255,110,0.22)';
    var dot = isSpeaking
      ? '<circle cx="85" cy="24" r="4.5" fill="#39FF6E"></circle>'
      : '';
    return (
      '<svg width="' + sizePx + '" height="' + sizePx + '" viewBox="0 0 100 100" aria-hidden="true">' +
      '<circle cx="50" cy="50" r="48" fill="' + glow + '"></circle>' +
      '<path d="M22 96 Q24 66 50 66 Q76 66 78 96 Z" fill="#1A2844"></path>' +
      '<path d="M39 68 L50 79 L61 68" fill="none" stroke="#E9EFF7" stroke-width="3.5" stroke-linecap="round"></path>' +
      '<line x1="42" y1="68" x2="50" y2="85" stroke="#3E8DF5" stroke-width="2.4"></line>' +
      '<line x1="58" y1="68" x2="50" y2="85" stroke="#3E8DF5" stroke-width="2.4"></line>' +
      '<rect x="41.5" y="83" width="17" height="13" rx="2.5" fill="#FDFBF6"></rect>' +
      '<rect x="44.5" y="86" width="11" height="3.5" rx="1" fill="#1A2844"></rect>' +
      '<rect x="43.5" y="56" width="13" height="14" fill="#161A1D"></rect>' +
      '<ellipse cx="50" cy="42" rx="25" ry="21" fill="#1B2024" stroke="#47535C" stroke-width="2"></ellipse>' +
      '<path d="M23 31 Q26 8 50 8 Q74 8 77 31 Z" fill="#6B737A"></path>' +
      '<rect x="21" y="25" width="58" height="10" rx="5" fill="#88929A" stroke="#3E454C" stroke-width="1.8"></rect>' +
      '<ellipse cx="39.25" cy="43.75" rx="7.25" ry="4.75" fill="#39FF6E"></ellipse>' +
      '<ellipse cx="60.75" cy="43.75" rx="7.25" ry="4.75" fill="#39FF6E"></ellipse>' +
      '<circle cx="37" cy="42.5" r="2" fill="#CEFFDA"></circle>' +
      '<circle cx="58.5" cy="42.5" r="2" fill="#CEFFDA"></circle>' +
      dot +
      '</svg>'
    );
  }

  function flyingMarwanSvg(options) {
    var facingLeft = Boolean(options.facingLeft);
    var bankDeg = Math.max(-26, Math.min(26, options.bankDegrees || 0));
    var streak = options.flightSpeed || 0;
    var isFlying = Boolean(options.isFlying);

    var streaksMarkup = '';
    if (isFlying && streak > 0.05) {
      var reach = 14 + 16 * streak;
      streaksMarkup =
        '<line x1="' + (14 - reach) + '" y1="31" x2="24" y2="35" stroke="#CEFFDA" stroke-opacity="' + (0.72 * streak).toFixed(2) + '" stroke-width="2.2" stroke-linecap="round"/>' +
        '<line x1="' + (8 - reach) + '" y1="44" x2="25" y2="49" stroke="#39FF6E" stroke-opacity="' + (0.85 * streak).toFixed(2) + '" stroke-width="3.6" stroke-linecap="round"/>' +
        '<line x1="' + (12 - reach) + '" y1="58" x2="27" y2="63" stroke="#39FF6E" stroke-opacity="' + (0.70 * streak).toFixed(2) + '" stroke-width="3.0" stroke-linecap="round"/>' +
        '<line x1="' + (15 - reach) + '" y1="73" x2="30" y2="77" stroke="#E5A93B" stroke-opacity="' + (0.72 * streak).toFixed(2) + '" stroke-width="2.6" stroke-linecap="round"/>';
    }

    var mirror = facingLeft ? ' scale(-1, 1)' : '';
    return (
      '<svg width="72" height="72" viewBox="0 0 100 100" style="overflow:visible;">' +
      '<defs>' +
      '<radialGradient id="marwanAura" cx="50%" cy="50%" r="50%">' +
      '<stop offset="0%" stop-color="#39FF6E" stop-opacity="0.58"/>' +
      '<stop offset="100%" stop-color="#39FF6E" stop-opacity="0"/>' +
      '</radialGradient>' +
      '</defs>' +
      '<g transform="translate(50,50)' + mirror + ' rotate(' + bankDeg.toFixed(1) + ') translate(-50,-50)">' +
      '<circle cx="52" cy="45" r="46" fill="url(#marwanAura)"/>' +
      streaksMarkup +
      '<line x1="39" y1="61" x2="19" y2="80" stroke="#3B6FA8" stroke-width="11" stroke-linecap="round"/>' +
      '<ellipse cx="17" cy="80.5" rx="8" ry="5.5" fill="#E619A0"/>' +
      '<line x1="47" y1="62" x2="31" y2="86" stroke="#4C87C8" stroke-width="11.5" stroke-linecap="round"/>' +
      '<ellipse cx="30.5" cy="86.5" rx="8.5" ry="5.5" fill="#FF2BB8"/>' +
      '<line x1="49" y1="43" x2="23" y2="36" stroke="#19263F" stroke-width="8.5" stroke-linecap="round"/>' +
      '<ellipse cx="20" cy="35.5" rx="6" ry="4.5" fill="#F3F6FA"/>' +
      '<path d="M36 61 L47 39 L61 44 L50 65 Z" fill="#1A2844"/>' +
      '<line x1="48" y1="40" x2="56" y2="47" stroke="#E9EFF7" stroke-width="2.5" stroke-linecap="round"/>' +
      '<line x1="57" y1="43" x2="81" y2="38" stroke="#213356" stroke-width="8.8" stroke-linecap="round"/>' +
      '<ellipse cx="84.5" cy="37.5" rx="6.5" ry="4.5" fill="#FFFFFF"/>' +
      '<ellipse cx="58" cy="31.5" rx="14" ry="12.5" fill="#191D21" stroke="#47535C" stroke-width="1.5"/>' +
      '<path d="M43 26 Q48 8 61 11 Q72 14 72 26 Z" fill="#6E777E"/>' +
      '<rect x="42" y="22" width="31" height="6.5" rx="3" fill="#8C959D"/>' +
      '<ellipse cx="54.25" cy="33.1" rx="4.25" ry="3.1" fill="#39FF6E"/>' +
      '<ellipse cx="65.25" cy="32.6" rx="4.25" ry="3.1" fill="#39FF6E"/>' +
      '<circle cx="53.5" cy="32" r="1.3" fill="#D8FFE2"/>' +
      '<circle cx="64.5" cy="31.5" r="1.3" fill="#D8FFE2"/>' +
      '</g>' +
      '</svg>'
    );
  }

  function quadPoint(a, b, t) {
    var mx = (a.x + b.x) * 0.5;
    var my = (a.y + b.y) * 0.5;
    var dx = b.x - a.x;
    var dy = b.y - a.y;
    var len = Math.hypot(dx, dy) || 0.001;
    var arc = Math.min(0.14, len * 0.25);
    var cx = mx + (-dy / len) * arc;
    var cy = my + (dx / len) * arc - 0.04;
    var oneMinus = 1 - t;
    return {
      x: oneMinus * oneMinus * a.x + 2 * oneMinus * t * cx + t * t * b.x,
      y: oneMinus * oneMinus * a.y + 2 * oneMinus * t * cy + t * t * b.y
    };
  }

  function buildStreetRoutePaths(stops) {
    if (!stops || stops.length < 2) return { fullPath: '', traveledPath: '' };
    function pathUpTo(limitIdx) {
      var d = 'M ' + (stops[0].mapX * 100).toFixed(2) + ' ' + (stops[0].mapY * 100).toFixed(2);
      for (var i = 1; i <= limitIdx; i++) {
        var prev = stops[i - 1];
        var curr = stops[i];
        var cx1 = (prev.mapX * 100).toFixed(2);
        var cy1 = (((prev.mapY + curr.mapY) * 0.5) * 100).toFixed(2);
        var cx2 = (curr.mapX * 100).toFixed(2);
        var cy2 = cy1;
        d += ' C ' + cx1 + ' ' + cy1 + ', ' + cx2 + ' ' + cy2 + ', ' + (curr.mapX * 100).toFixed(2) + ' ' + (curr.mapY * 100).toFixed(2);
      }
      return d;
    }
    return {
      fullPath: pathUpTo(stops.length - 1),
      traveledPath: ''
    };
  }

  function createStreetMapController(containerEl, callbacks) {
    var fromPos = { x: 0.52, y: 0.18 };
    var toPos = { x: 0.52, y: 0.18 };
    var currentPos = { x: 0.52, y: 0.18 };
    var lastStopId = null;
    var animFrameId = null;
    var flightStartTime = 0;
    var FLIGHT_MS = 820;

    var stateRef = {
      stops: [],
      activeStopIndex: 0,
      visitedSet: {},
      language: 'ar',
      isFullMapOverview: false,
      isCinemaMode: false,
      isSpeaking: false
    };

    var mapBgUrl = ElAshraf.resolveAsset ? ElAshraf.resolveAsset('assets/photos/map_el_ashraf_bg.png') : 'assets/photos/map_el_ashraf_bg.png';
    containerEl.innerHTML =
      '<div class="street-map-stage">' +
      '  <div class="street-map-camera">' +
      '    <img class="street-map-bg" src="' + mapBgUrl + '" alt="El Ashraf Street Map" />' +
      '    <div class="street-map-tint"></div>' +
      '    <svg class="street-map-svg" viewBox="0 0 100 100" preserveAspectRatio="none"></svg>' +
      '    <div class="map-pins-layer"></div>' +
      '    <div class="map-ripples-layer"></div>' +
      '    <div class="marwan-flight-layer"></div>' +
      '  </div>' +
      '  <button type="button" class="glass-circle sm map-overview-toggle" title="Toggle Full Street Overview" aria-label="Toggle Full Street Overview"></button>' +
      '  <div class="liquid-glass map-stop-callout"></div>' +
      '</div>';

    var cameraEl = containerEl.querySelector('.street-map-camera');
    var svgEl = containerEl.querySelector('.street-map-svg');
    var pinsLayerEl = containerEl.querySelector('.map-pins-layer');
    var ripplesEl = containerEl.querySelector('.map-ripples-layer');
    var marwanEl = containerEl.querySelector('.marwan-flight-layer');
    var overviewBtnEl = containerEl.querySelector('.map-overview-toggle');
    var calloutEl = containerEl.querySelector('.map-stop-callout');

    overviewBtnEl.addEventListener('click', function () {
      if (callbacks.onToggleOverview) callbacks.onToggleOverview();
    });

    function spawnSonarRipple(pos) {
      var r = document.createElement('div');
      r.className = 'sonar-ripple';
      r.style.left = (pos.x * 100) + '%';
      r.style.top = (pos.y * 100) + '%';
      ripplesEl.appendChild(r);
      setTimeout(function () {
        if (r.parentNode) r.parentNode.removeChild(r);
      }, 650);
    }

    function applyCamera(pos, flightLift) {
      var baseScale = stateRef.isFullMapOverview ? 1.0 : (stateRef.isCinemaMode ? 1.56 : 1.48);
      var zoomOut = stateRef.isFullMapOverview ? 0 : flightLift * 0.28;
      var scale = Math.max(1.0, baseScale - zoomOut);
      if (scale <= 1.01) {
        cameraEl.style.transform = 'translate(0%, 0%) scale(1)';
        return;
      }
      var tx = (0.5 - pos.x) * 100;
      var ty = (0.5 - pos.y) * 100;
      var maxShift = ((scale - 1) / (2 * scale)) * 100;
      var clampedTx = Math.max(-maxShift, Math.min(maxShift, tx));
      var clampedTy = Math.max(-maxShift, Math.min(maxShift, ty));
      cameraEl.style.transform =
        'scale(' + scale.toFixed(3) + ') translate(' + clampedTx.toFixed(2) + '%, ' + clampedTy.toFixed(2) + '%)';
    }

    function renderMarwan(pos, isFlying, velX, velY, speed, facingLeft, bankDeg) {
      marwanEl.style.left = (pos.x * 100).toFixed(2) + '%';
      marwanEl.style.top = (pos.y * 100).toFixed(2) + '%';
      var ghostHtml = '';
      if (isFlying && speed > 0.08) {
        [
          { lag: 1.0, op: 0.18, blur: 4 },
          { lag: 0.65, op: 0.30, blur: 2.5 },
          { lag: 0.35, op: 0.44, blur: 1.2 }
        ].forEach(function (g) {
          var ox = (-velX * 36 * speed * g.lag).toFixed(1);
          var oy = (-velY * 36 * speed * g.lag).toFixed(1);
          ghostHtml +=
            '<div style="position:absolute;inset:0;transform:translate(' + ox + 'px,' + oy + 'px);opacity:' +
            (g.op * speed).toFixed(2) + ';filter:blur(' + g.blur + 'px);">' +
            flyingMarwanSvg({
              facingLeft: facingLeft,
              bankDegrees: bankDeg,
              isFlying: true,
              flightSpeed: speed * 0.7
            }) +
            '</div>';
        });
      }
      marwanEl.innerHTML =
        ghostHtml +
        '<div style="position:relative;">' +
        flyingMarwanSvg({
          facingLeft: facingLeft,
          bankDegrees: bankDeg,
          isFlying: isFlying,
          flightSpeed: speed
        }) +
        '</div>';
    }

    function startFlightLoop() {
      if (animFrameId) {
        cancelAnimationFrame(animFrameId);
        animFrameId = null;
      }
      flightStartTime = performance.now();

      function tick(now) {
        var rawT = Math.min(1, (now - flightStartTime) / FLIGHT_MS);
        // FastOutSlowIn approximation
        var eased = rawT < 0.5 ? 2 * rawT * rawT : 1 - Math.pow(-2 * rawT + 2, 2) / 2;
        var pos = quadPoint(fromPos, toPos, eased);
        currentPos = pos;
        var lift = Math.sin(eased * Math.PI);
        var dx = toPos.x - fromPos.x;
        var dy = toPos.y - fromPos.y;
        var dist = Math.hypot(dx, dy) || 0.001;
        var velX = dx / dist;
        var velY = dy / dist;
        var facingLeft = dx < -0.015;
        var bankDeg = Math.max(-24, Math.min(24, (Math.atan2(dy, Math.abs(dx)) * 180) / Math.PI * 0.45));
        var isFlying = rawT < 0.99;

        renderMarwan(pos, isFlying, velX, velY, isFlying ? lift : 0, facingLeft, isFlying ? bankDeg : 0);
        applyCamera(pos, isFlying ? lift : 0);

        if (rawT < 1) {
          animFrameId = requestAnimationFrame(tick);
        } else {
          animFrameId = null;
          fromPos = toPos;
          currentPos = toPos;
          spawnSonarRipple(toPos);
        }
      }
      animFrameId = requestAnimationFrame(tick);
    }

    function renderStaticLayers() {
      var stops = stateRef.stops;
      var activeIdx = stateRef.activeStopIndex;
      var activeStop = stops[activeIdx] || null;
      var isAr = stateRef.language === 'ar';

      // SVG curved street route
      var paths = buildStreetRoutePaths(stops);
      var traveledD = '';
      if (stops.length > 1 && activeIdx > 0) {
        traveledD = 'M ' + (stops[0].mapX * 100).toFixed(2) + ' ' + (stops[0].mapY * 100).toFixed(2);
        for (var i = 1; i <= activeIdx; i++) {
          var p = stops[i - 1];
          var c = stops[i];
          var cx = (p.mapX * 100).toFixed(2);
          var cy = (((p.mapY + c.mapY) * 0.5) * 100).toFixed(2);
          traveledD += ' C ' + cx + ' ' + cy + ', ' + (c.mapX * 100).toFixed(2) + ' ' + cy + ', ' + (c.mapX * 100).toFixed(2) + ' ' + (c.mapY * 100).toFixed(2);
        }
      }
      svgEl.innerHTML =
        (paths.fullPath
          ? '<path d="' + paths.fullPath + '" fill="none" stroke="rgba(229,169,59,0.28)" stroke-width="1.2" stroke-dasharray="1.8 1.5" stroke-linecap="round"/>'
          : '') +
        (traveledD
          ? '<path d="' + traveledD + '" fill="none" stroke="rgba(57,255,110,0.75)" stroke-width="1.5" stroke-linecap="round"/>'
          : '');

      // Landmark pins
      pinsLayerEl.innerHTML = '';
      stops.forEach(function (stop, idx) {
        var isActive = idx === activeIdx;
        var isVisited = Boolean(stateRef.visitedSet[stop.id]);
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'map-pin-btn ' + (isActive ? 'active' : (isVisited ? 'visited' : 'unvisited'));
        btn.style.left = (stop.mapX * 100) + '%';
        btn.style.top = (stop.mapY * 100) + '%';
        btn.setAttribute('aria-label', (isAr ? stop.titleAr : stop.titleEn));
        btn.innerHTML =
          '<span>' + stop.orderIndex + '</span>' +
          '<span class="map-pin-label" dir="' + (isAr ? 'rtl' : 'ltr') + '">' +
          escapeHtml(isAr ? stop.titleAr : stop.titleEn) +
          '</span>';
        btn.addEventListener('click', function (ev) {
          ev.stopPropagation();
          if (callbacks.onStopClicked) callbacks.onStopClicked(idx);
        });
        pinsLayerEl.appendChild(btn);
      });

      // Overview icon
      overviewBtnEl.innerHTML = stateRef.isFullMapOverview
        ? '<span style="font-size:16px;" title="Zoom In">⌖</span>'
        : '<span style="font-size:16px;" title="Full Route">⛶</span>';

      // Callout badge
      if (activeStop) {
        calloutEl.style.display = 'block';
        calloutEl.setAttribute('dir', isAr ? 'rtl' : 'ltr');
        calloutEl.innerHTML =
          '<div style="font-size:11px;font-weight:800;color:var(--marwan-neon);">' +
          (isAr ? 'المحطة ' + activeStop.orderIndex + ' من ' + stops.length : 'Stop ' + activeStop.orderIndex + ' of ' + stops.length) +
          '</div>' +
          '<div style="font-size:13px;font-weight:700;color:var(--limestone-cream);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' +
          escapeHtml(isAr ? activeStop.titleAr : activeStop.titleEn) +
          '</div>';
      } else {
        calloutEl.style.display = 'none';
      }
    }

    function update(nextState) {
      stateRef.stops = nextState.stops || [];
      stateRef.activeStopIndex = Math.max(0, Math.min(stateRef.stops.length - 1, nextState.activeStopIndex || 0));
      stateRef.visitedSet = {};
      (nextState.visitedStopIds || []).forEach(function (id) { stateRef.visitedSet[id] = true; });
      stateRef.language = nextState.language || 'ar';
      stateRef.isFullMapOverview = Boolean(nextState.isFullMapOverview);
      stateRef.isCinemaMode = Boolean(nextState.isCinemaMode);
      stateRef.isSpeaking = Boolean(nextState.isSpeaking);

      renderStaticLayers();

      var activeStop = stateRef.stops[stateRef.activeStopIndex];
      if (!activeStop) return;
      var target = { x: activeStop.mapX, y: activeStop.mapY };

      if (!lastStopId) {
        lastStopId = activeStop.id;
        fromPos = target;
        toPos = target;
        currentPos = target;
        renderMarwan(target, false, 0, 0, 0, false, 0);
        applyCamera(target, 0);
        spawnSonarRipple(target);
      } else if (lastStopId !== activeStop.id) {
        lastStopId = activeStop.id;
        fromPos = currentPos;
        toPos = target;
        if (callbacks.onFlightStart) callbacks.onFlightStart();
        startFlightLoop();
      } else if (!animFrameId) {
        toPos = target;
        currentPos = target;
        renderMarwan(target, false, 0, 0, 0, false, 0);
        applyCamera(target, 0);
      }
    }

    return {
      update: update
    };
  }

  function escapeHtml(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  ElAshraf.Map = {
    marwanAvatarSvg: marwanAvatarSvg,
    createStreetMapController: createStreetMapController
  };
})(window);
