(function (global) {
  'use strict';

  var ElAshraf = (global.ElAshraf = global.ElAshraf || {});
  var Data = ElAshraf.Data;
  var ModalsLib = ElAshraf.Modals;

  function esc(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function showToast(message) {
    var root = document.getElementById('toast-root');
    if (!root) return;
    root.innerHTML = '<div class="snackbar-toast">' + esc(message) + '</div>';
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(function () {
      root.innerHTML = '';
    }, 2800);
  }

  function boot() {
    var appRoot = document.getElementById('app');
    var modalRoot = document.getElementById('modal-root');

    var store = ElAshraf.createTourStore();
    var atmosphere = ElAshraf.createAtmosphereAudio();

    var activeStopIndex = 0;
    var isFullMapOverview = false;
    var isCinemaMode = false;
    var isMotionCruisePlaying = false;
    var cruiseTimer = null;
    var showAudioMenu = false;

    var customAudioController = ElAshraf.createCustomAudioController(function () {
      syncDucking();
      renderApp();
      if (modals) modals.render();
    });

    var voiceEngine = ElAshraf.createOfflineVoiceEngine({
      customAudioController: customAudioController,
      resolveMediaUrl: ElAshraf.MediaBlobStore.getObjectUrl,
      onStateChange: function () {
        syncDucking();
        renderApp();
        if (modals) modals.render();
      }
    });

    function syncDucking() {
      var v = voiceEngine.getState();
      var a = customAudioController.getSnapshot();
      atmosphere.setDucked(Boolean(v.isSpeaking || a.isPlaying));
    }

    function stopCruise() {
      isMotionCruisePlaying = false;
      if (cruiseTimer) {
        clearInterval(cruiseTimer);
        cruiseTimer = null;
      }
    }

    function toggleCruise() {
      atmosphere.unlock();
      if (isMotionCruisePlaying) {
        stopCruise();
        renderApp();
        return;
      }
      var stops = store.getState().stops;
      if (stops.length <= 1) return;
      isMotionCruisePlaying = true;
      isFullMapOverview = false;
      renderApp();
      cruiseTimer = setInterval(function () {
        var currentStops = store.getState().stops;
        if (!isMotionCruisePlaying || currentStops.length <= 1) {
          stopCruise();
          return;
        }
        var nextIdx = (activeStopIndex + 1) % currentStops.length;
        selectStopIndex(nextIdx, false, true);
      }, 7500);
    }

    function selectStopIndex(index, stopAutoCruise, fromProgrammatic, suppressAutoNarrate) {
      var state = store.getState();
      var stops = state.stops;
      if (!stops.length) return;
      if (stopAutoCruise) stopCruise();
      var clamped = Math.max(0, Math.min(stops.length - 1, index));
      var changed = clamped !== activeStopIndex;
      activeStopIndex = clamped;
      var stop = stops[clamped];
      store.markStopVisited(stop.id);

      if (changed && state.preferences.autoNarrate && !suppressAutoNarrate && !voiceEngine.getState().isSpeaking) {
        var stopMedia = state.media.filter(function (m) { return m.stopId === stop.id; });
        voiceEngine.playStopNarration(stop, stopMedia, state.preferences.preferredLanguage);
      }

      renderApp();

      // Scroll active storyboard card into view
      if (fromProgrammatic !== false) {
        var card = appRoot.querySelector('[data-story-card-idx="' + clamped + '"]');
        if (card) {
          card.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }
    }

    var modals = ModalsLib.createModalsController({
      modalRoot: modalRoot,
      store: store,
      voiceEngine: voiceEngine,
      audioController: customAudioController,
      atmosphere: atmosphere,
      showToast: showToast,
      getActiveIndex: function () { return activeStopIndex; },
      jumpToStopIndex: function (idx, suppressAuto) { selectStopIndex(idx, true, true, Boolean(suppressAuto)); }
    });

    // Shell structure built once so MapCanvas & Storyboard scroll position stay rock solid
    appRoot.innerHTML =
      '<header class="top-bar" id="top-bar"></header>' +
      '<div class="creator-toolbar liquid-glass" id="creator-toolbar" style="display:none;"></div>' +
      '<main class="main-workspace" id="main-workspace">' +
      '  <section class="map-pane" id="map-pane">' +
      '    <div id="map-canvas-host" style="width:100%;height:100%;"></div>' +
      '    <div class="map-hud" id="map-hud"></div>' +
      '  </section>' +
      '  <section class="story-pane" id="story-pane">' +
      '    <div class="voice-mini-bar liquid-glass highlighted hidden" id="voice-mini-bar"></div>' +
      '    <div class="control-strip" id="control-strip"></div>' +
      '    <div class="storyboard-scroller" id="storyboard-scroller"></div>' +
      '  </section>' +
      '</main>';

    var topBarEl = document.getElementById('top-bar');
    var creatorBarEl = document.getElementById('creator-toolbar');
    var workspaceEl = document.getElementById('main-workspace');
    var mapHudEl = document.getElementById('map-hud');
    var voiceMiniEl = document.getElementById('voice-mini-bar');
    var controlStripEl = document.getElementById('control-strip');
    var scrollerEl = document.getElementById('storyboard-scroller');

    var mapController = ElAshraf.Map.createStreetMapController(
      document.getElementById('map-canvas-host'),
      {
        onToggleOverview: function () {
          isFullMapOverview = !isFullMapOverview;
          renderApp();
        },
        onStopClicked: function (idx) {
          atmosphere.unlock();
          selectStopIndex(idx, true, true);
        },
        onFlightStart: function () {
          atmosphere.playTransitionWhoosh(false);
        }
      }
    );

    // Sync vertical scroll snap to active landmark
    var scrollDebounce = null;
    scrollerEl.addEventListener('scroll', function () {
      clearTimeout(scrollDebounce);
      scrollDebounce = setTimeout(function () {
        var cards = scrollerEl.querySelectorAll('[data-story-card-idx]');
        if (!cards.length) return;
        var containerTop = scrollerEl.getBoundingClientRect().top;
        var bestIdx = activeStopIndex;
        var bestDist = Infinity;
        cards.forEach(function (card) {
          var dist = Math.abs(card.getBoundingClientRect().top - containerTop);
          if (dist < bestDist) {
            bestDist = dist;
            bestIdx = parseInt(card.getAttribute('data-story-card-idx'), 10);
          }
        });
        if (bestIdx !== activeStopIndex) {
          selectStopIndex(bestIdx, true, false);
        }
      }, 140);
    }, { passive: true });

    document.addEventListener('click', function (ev) {
      if (showAudioMenu && !ev.target.closest('#audio-menu-wrapper')) {
        showAudioMenu = false;
        renderHud();
      }
    });

    function syncDocumentDirection(lang) {
      document.documentElement.lang = lang === 'ar' ? 'ar' : 'en';
      document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
    }

    function renderTopBar(state) {
      var prefs = state.preferences;
      var lang = prefs.preferredLanguage;
      var isAr = lang === 'ar';
      var edit = prefs.creatorEditMode;
      var autoN = prefs.autoNarrate;

      topBarEl.className = 'top-bar' + (isCinemaMode ? ' hidden' : '');
      topBarEl.innerHTML =
        '<div class="brand-group">' +
        '  <h1 class="brand-title display-title">' + (isAr ? 'خط سير شارع الأشراف' : 'El Ashraf Street') + '</h1>' +
        '  <p class="brand-subtitle">' + (isAr ? 'مروان • جولة سينمائية حية' : 'Marwan • Live Cinema Tour') + '</p>' +
        '</div>' +
        '<div class="top-actions">' +
        '  <button type="button" class="glass-pill" id="btn-lang-toggle">🌐 <span style="color:var(--cairo-gold)">' + (isAr ? 'EN' : 'عربي') + '</span></button>' +
        '  <button type="button" class="glass-pill ' + (edit ? 'active-neon' : '') + '" id="btn-edit-toggle" style="color:' + (edit ? 'var(--emerald-night)' : 'var(--marwan-neon)') + ';">✎ ' + (isAr ? (edit ? 'إنهاء' : 'تعديل') : (edit ? 'Done' : 'Edit')) + '</button>' +
        '  <button type="button" class="glass-circle sm ' + (autoN ? 'active-neon' : '') + '" id="btn-auto-narrate" title="Toggle auto-narration">' + (autoN ? '🔊' : '🔇') + '</button>' +
        (edit ? '<button type="button" class="glass-circle sm" id="btn-top-add" title="Add Stop">+</button>' : '') +
        '</div>';

      topBarEl.querySelector('#btn-lang-toggle').addEventListener('click', function () {
        atmosphere.unlock();
        store.toggleLanguage();
      });
      topBarEl.querySelector('#btn-edit-toggle').addEventListener('click', function () {
        store.setPref('creatorEditMode', !edit);
        showToast(!edit ? (isAr ? 'تم تفعيل وضع التعديل الكامل' : 'Creator Edit Mode enabled') : (isAr ? 'وضع العرض السينمائي' : 'Tour Viewer Mode active'));
      });
      topBarEl.querySelector('#btn-auto-narrate').addEventListener('click', function () {
        atmosphere.unlock();
        store.setPref('autoNarrate', !autoN);
        if (autoN) voiceEngine.stop();
      });
      var topAdd = topBarEl.querySelector('#btn-top-add');
      if (topAdd) topAdd.addEventListener('click', function () { modals.openStopEditor(null); });

      // Creator Studio Toolbar
      if (edit && !isCinemaMode) {
        creatorBarEl.style.display = 'flex';
        function downloadStandaloneHtml(arMode) {
          if (global.AndroidFileExport && typeof global.AndroidFileExport.requestHtmlDownload === 'function') {
            global.AndroidFileExport.requestHtmlDownload();
            return;
          }
          try {
            var docClone = document.documentElement.cloneNode(true);
            ['app', 'modal-root', 'toast-root'].forEach(function (rid) {
              var node = docClone.querySelector('#' + rid);
              if (node) node.innerHTML = '';
            });
            var htmlOut = '<!DOCTYPE html>\n' + docClone.outerHTML;
            var blob = new Blob([htmlOut], { type: 'text/html;charset=utf-8' });
            var url = URL.createObjectURL(blob);
            var a = document.createElement('a');
            a.href = url;
            a.download = 'el_ashraf_tour_index.html';
            a.click();
            setTimeout(function () { URL.revokeObjectURL(url); }, 1500);
            showToast(arMode ? 'تم تنزيل ملف index.html المستقل' : 'Downloaded standalone index.html');
          } catch (err) {
            showToast((err && err.message) || 'Export failed');
          }
        }

        creatorBarEl.innerHTML =
          '<button type="button" class="glass-pill active-neon" id="ct-add">+ ' + (isAr ? 'إضافة محطة' : 'Add Stop') + '</button>' +
          '<button type="button" class="glass-pill" id="ct-quiz">🏆 ' + (isAr ? 'تعديل الاختبار' : 'Edit Quiz') + '</button>' +
          '<button type="button" class="glass-pill" id="ct-import">📥 ' + (isAr ? 'استيراد ملف لغة' : 'Import Language JSON') + '</button>' +
          '<button type="button" class="glass-pill" id="ct-export">📤 ' + (isAr ? 'تصدير ملف لغة' : 'Export JSON') + '</button>' +
          '<button type="button" class="glass-pill" id="ct-export-html">🌐 ' + (isAr ? 'حفظ index.html' : 'Save index.html') + '</button>' +
          '<button type="button" class="glass-pill" id="ct-restore">↺ ' + (isAr ? 'استعادة الـ ١٠ محطات' : 'Restore 10 Stops') + '</button>';

        creatorBarEl.querySelector('#ct-add').addEventListener('click', function () { modals.openStopEditor(null); });
        creatorBarEl.querySelector('#ct-quiz').addEventListener('click', function () { modals.openPassportQuiz(1, null); });
        creatorBarEl.querySelector('#ct-import').addEventListener('click', function () {
          var input = document.createElement('input');
          input.type = 'file';
          input.accept = '.json,application/json,text/*';
          input.onchange = function () {
            if (!input.files || !input.files[0]) return;
            var reader = new FileReader();
            reader.onload = function () {
              try {
                var count = store.importLanguagePackJson(String(reader.result || ''));
                showToast(isAr ? 'تم استيراد وتحديث ' + count + ' محطة' : 'Imported & updated ' + count + ' stops');
              } catch (err) {
                showToast(err.message || 'Invalid JSON file');
              }
            };
            reader.readAsText(input.files[0]);
          };
          input.click();
        });
        creatorBarEl.querySelector('#ct-export').addEventListener('click', function () {
          var jsonStr = store.exportLanguagePackJson();
          if (global.AndroidFileExport && typeof global.AndroidFileExport.exportJson === 'function') {
            global.AndroidFileExport.exportJson('el_ashraf_bilingual_tour.json', jsonStr);
            showToast(isAr ? 'تم تصدير ملف اللغة' : 'Exported bilingual JSON');
            return;
          }
          var blob = new Blob([jsonStr], { type: 'application/json;charset=utf-8' });
          var url = URL.createObjectURL(blob);
          var a = document.createElement('a');
          a.href = url;
          a.download = 'el_ashraf_bilingual_tour.json';
          a.click();
          setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
          showToast(isAr ? 'تم تصدير ملف اللغة' : 'Exported bilingual JSON');
        });
        creatorBarEl.querySelector('#ct-export-html').addEventListener('click', function () {
          downloadStandaloneHtml(isAr);
        });
        creatorBarEl.querySelector('#ct-restore').addEventListener('click', function () {
          store.restoreDefaultTour();
          activeStopIndex = 0;
          showToast(isAr ? 'تمت استعادة المحطات العشر والاختبار الافتراضي' : 'Restored all 10 stops & default quiz');
        });
      } else {
        creatorBarEl.style.display = 'none';
      }
    }

    function renderHud() {
      var state = store.getState();
      var prefs = state.preferences;
      var stops = state.stops;
      var lang = prefs.preferredLanguage;
      var isAr = lang === 'ar';
      var visitedCount = stops.filter(function (s) { return prefs.visitedStopIds.indexOf(s.id) !== -1; }).length;

      var menuHtml = showAudioMenu
        ? '<div class="audio-dropdown">' +
          '  <button type="button" class="audio-menu-item" id="hud-bgm-item">' +
          '    <span>' + (prefs.backgroundMusicEnabled ? '🎵' : '🔇') + '</span>' +
          '    <div style="flex:1;"><div style="font-size:13px;font-weight:700;">' + (isAr ? 'موسيقى الخلفية' : 'Background Soundtrack') + '</div><div style="font-size:11px;color:var(--cairo-gold);">The City 5</div></div>' +
          '    <span style="color:' + (prefs.backgroundMusicEnabled ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';font-weight:800;">' + (prefs.backgroundMusicEnabled ? 'ON' : 'OFF') + '</span>' +
          '  </button>' +
          '  <div class="audio-menu-divider"></div>' +
          '  <button type="button" class="audio-menu-item" id="hud-sfx-item">' +
          '    <span>💨</span>' +
          '    <div style="flex:1;"><div style="font-size:13px;font-weight:700;">' + (isAr ? 'صوت انتقال مروان' : 'Transition Whoosh') + '</div><div style="font-size:11px;color:var(--cairo-gold);">' + (isAr ? 'تأثير طيران سريع' : 'Whoosh Flight Effect') + '</div></div>' +
          '    <span style="color:' + (prefs.transitionSfxEnabled ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';font-weight:800;">' + (prefs.transitionSfxEnabled ? 'ON' : 'OFF') + '</span>' +
          '  </button>' +
          '  <div class="audio-menu-divider"></div>' +
          '  <button type="button" class="audio-menu-item" id="hud-auto-item">' +
          '    <span>🗣</span>' +
          '    <div style="flex:1;"><div style="font-size:13px;font-weight:700;">' + (isAr ? 'الشرح الصوتي التلقائي' : 'Auto-Narrate Stops') + '</div><div style="font-size:11px;color:var(--cairo-gold);">' + (isAr ? 'تهدئة الموسيقى تلقائياً' : 'Auto-ducks music') + '</div></div>' +
          '    <span style="color:' + (prefs.autoNarrate ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';font-weight:800;">' + (prefs.autoNarrate ? 'ON' : 'OFF') + '</span>' +
          '  </button>' +
          '  <div class="audio-menu-divider"></div>' +
          '  <button type="button" class="audio-menu-item" id="hud-va-item">' +
          '    <span>🎧</span>' +
          '    <div style="flex:1;"><div style="font-size:13px;font-weight:700;">' + (isAr ? 'المساعد الصوتي المدمج' : 'Offline Voice Assistant') + '</div><div style="font-size:11px;color:var(--cairo-gold);">' + (isAr ? 'قراءة الـ ١٠ معالم (عربي / EN)' : 'Read all 10 locations (AR / EN)') + '</div></div>' +
          '  </button>' +
          '  <div class="audio-menu-divider"></div>' +
          '  <button type="button" class="audio-menu-item" id="hud-export-html">' +
          '    <span>🌐</span>' +
          '    <div style="flex:1;"><div style="font-size:13px;font-weight:700;">' + (isAr ? 'حفظ نسخة index.html' : 'Download index.html') + '</div><div style="font-size:11px;color:var(--cairo-gold);">' + (isAr ? 'ملف ويب مستقل شامل الميديا' : 'Standalone self-contained file') + '</div></div>' +
          '  </button>' +
          '</div>'
        : '';

      mapHudEl.innerHTML =
        '<div class="map-hud-group">' +
        '  <button type="button" class="glass-pill" id="hud-search-btn">🔍 <span>' + (isAr ? 'بحث' : 'Map List') + '</span></button>' +
        '  <button type="button" class="glass-pill" id="hud-passport-btn" style="color:var(--marwan-neon);">🏆 <span>' + visitedCount + '/' + stops.length + '</span></button>' +
        '</div>' +
        '<div class="map-hud-group" id="audio-menu-wrapper">' +
        (isCinemaMode ? '<button type="button" class="glass-circle sm" id="hud-cinema-lang">' + (isAr ? 'EN' : 'ع') + '</button>' : '') +
        '  <button type="button" class="glass-circle sm" id="hud-audio-btn" style="color:' + (prefs.backgroundMusicEnabled ? 'var(--marwan-neon)' : 'var(--cairo-gold)') + ';">' + (prefs.backgroundMusicEnabled ? '♫' : '🔇') + '</button>' +
        menuHtml +
        '  <button type="button" class="glass-pill ' + (isCinemaMode ? 'active-neon' : '') + '" id="hud-cinema-btn" style="color:' + (isCinemaMode ? 'var(--emerald-night)' : 'var(--cairo-gold)') + ';">' + (isCinemaMode ? (isAr ? '✕ إنهاء' : '✕ Exit') : (isAr ? '⛶ سينما' : '⛶ Cinema')) + '</button>' +
        '</div>';

      mapHudEl.querySelector('#hud-search-btn').addEventListener('click', function () { modals.openSearchTimeline(); });
      mapHudEl.querySelector('#hud-passport-btn').addEventListener('click', function () { modals.openPassportQuiz(0, null); });
      mapHudEl.querySelector('#hud-audio-btn').addEventListener('click', function (ev) {
        ev.stopPropagation();
        atmosphere.unlock();
        showAudioMenu = !showAudioMenu;
        renderHud();
      });
      mapHudEl.querySelector('#hud-cinema-btn').addEventListener('click', function () {
        isCinemaMode = !isCinemaMode;
        renderApp();
      });
      var cLang = mapHudEl.querySelector('#hud-cinema-lang');
      if (cLang) cLang.addEventListener('click', function () { store.toggleLanguage(); });

      var bgmItem = mapHudEl.querySelector('#hud-bgm-item');
      var sfxItem = mapHudEl.querySelector('#hud-sfx-item');
      var autoItem = mapHudEl.querySelector('#hud-auto-item');
      var vaItem = mapHudEl.querySelector('#hud-va-item');
      if (bgmItem) bgmItem.addEventListener('click', function () {
        atmosphere.unlock();
        store.setPref('backgroundMusicEnabled', !prefs.backgroundMusicEnabled);
      });
      if (sfxItem) sfxItem.addEventListener('click', function () {
        atmosphere.unlock();
        var next = !prefs.transitionSfxEnabled;
        store.setPref('transitionSfxEnabled', next);
        if (next) atmosphere.playTransitionWhoosh(true);
      });
      if (autoItem) autoItem.addEventListener('click', function () {
        store.setPref('autoNarrate', !prefs.autoNarrate);
        if (prefs.autoNarrate) voiceEngine.stop();
      });
      if (vaItem) vaItem.addEventListener('click', function () {
        showAudioMenu = false;
        modals.openVoiceAssistant();
      });
      var exportHtmlItem = mapHudEl.querySelector('#hud-export-html');
      if (exportHtmlItem) exportHtmlItem.addEventListener('click', function () {
        showAudioMenu = false;
        if (global.AndroidFileExport && typeof global.AndroidFileExport.requestHtmlDownload === 'function') {
          global.AndroidFileExport.requestHtmlDownload();
          return;
        }
        try {
          var docClone = document.documentElement.cloneNode(true);
          ['app', 'modal-root', 'toast-root'].forEach(function (rid) {
            var node = docClone.querySelector('#' + rid);
            if (node) node.innerHTML = '';
          });
          var htmlOut = '<!DOCTYPE html>\n' + docClone.outerHTML;
          var blob = new Blob([htmlOut], { type: 'text/html;charset=utf-8' });
          var url = URL.createObjectURL(blob);
          var a = document.createElement('a');
          a.href = url;
          a.download = 'el_ashraf_tour_index.html';
          a.click();
          setTimeout(function () { URL.revokeObjectURL(url); }, 1500);
          showToast(isAr ? 'تم تنزيل ملف index.html المستقل' : 'Downloaded standalone index.html');
        } catch (err) {
          showToast((err && err.message) || 'Export failed');
        }
      });
    }

    function renderVoiceMiniBar(state) {
      var v = voiceEngine.getState();
      var lang = state.preferences.preferredLanguage;
      var isAr = lang === 'ar';
      if (!v.isSpeaking || v.playingSourceLabel !== 'tts') {
        voiceMiniEl.classList.add('hidden');
        voiceMiniEl.innerHTML = '';
        return;
      }
      var stops = state.stops;
      var activeStop = stops[v.activeReadingStopIndex] || stops[activeStopIndex];
      var voiceLang = voiceEngine.effectiveLanguage(lang);
      voiceMiniEl.classList.remove('hidden');
      voiceMiniEl.innerHTML =
        ElAshraf.Map.marwanAvatarSvg(36, true) +
        '<div style="flex:1;min-width:0;">' +
        '  <div style="font-size:13px;font-weight:800;color:var(--cairo-gold);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' +
        (activeStop ? activeStop.orderIndex + '/' + stops.length + ' • ' + esc(voiceLang === 'ar' ? activeStop.titleAr : activeStop.titleEn) : '') +
        '  </div>' +
        '  <div style="font-size:11px;color:var(--marwan-neon);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' +
        esc((v.activeSectionLabel || '') + (voiceLang === 'ar' ? ' • عربي' : ' • EN') + (v.isTourReadingAll ? (isAr ? ' • قراءة الكل' : ' • All 10') : '')) +
        '  </div>' +
        '</div>' +
        '<button type="button" class="glass-circle sm" id="mini-next-btn" title="Next">⏭</button>' +
        '<button type="button" class="glass-circle sm active-neon" id="mini-stop-btn" title="Stop">⏹</button>';

      voiceMiniEl.onclick = function (ev) {
        if (ev.target.closest('button')) return;
        modals.openVoiceAssistant();
      };
      voiceMiniEl.querySelector('#mini-next-btn').addEventListener('click', function () {
        voiceEngine.skipStop(stops, +1, voiceLang, function (idx) { selectStopIndex(idx, true, true); });
      });
      voiceMiniEl.querySelector('#mini-stop-btn').addEventListener('click', function () {
        voiceEngine.stop();
      });
    }

    function renderControlStrip(state) {
      var stops = state.stops;
      var lang = state.preferences.preferredLanguage;
      var isAr = lang === 'ar';
      var v = voiceEngine.getState();
      var vaActive = v.isSpeaking && v.playingSourceLabel === 'tts';

      var chipsHtml = stops.map(function (s, idx) {
        var sel = idx === activeStopIndex;
        return '<button type="button" class="glass-circle sm ' + (sel ? 'active-neon' : '') + '" data-chip-idx="' + idx + '" style="font-weight:800;color:' + (sel ? 'var(--emerald-night)' : '#fff') + ';">' + s.orderIndex + '</button>';
      }).join('');

      controlStripEl.innerHTML =
        '<button type="button" class="glass-pill ' + (isMotionCruisePlaying ? 'active-neon' : 'active-gold') + '" id="cs-cruise-btn">' +
        (isMotionCruisePlaying ? (isAr ? '⏸ إيقاف' : '⏸ Pause') : (isAr ? '▶ تشغيل' : '▶ Play Tour')) +
        '</button>' +
        '<button type="button" class="glass-pill ' + (vaActive ? 'active-neon' : '') + '" id="cs-voice-btn" style="color:' + (vaActive ? 'var(--emerald-night)' : 'var(--cairo-gold)') + ';">🎧 ' + (isAr ? 'المساعد الصوتي' : 'Voice Guide') + '</button>' +
        '<div class="stop-chips-rail">' + chipsHtml + '</div>';

      controlStripEl.querySelector('#cs-cruise-btn').addEventListener('click', toggleCruise);
      controlStripEl.querySelector('#cs-voice-btn').addEventListener('click', function () { modals.openVoiceAssistant(); });
      controlStripEl.querySelectorAll('[data-chip-idx]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          atmosphere.unlock();
          selectStopIndex(parseInt(btn.getAttribute('data-chip-idx'), 10), true, true);
        });
      });
    }

    function renderStoryboard(state) {
      var stops = state.stops;
      var lang = state.preferences.preferredLanguage;
      var isAr = lang === 'ar';
      var edit = state.preferences.creatorEditMode;
      var vState = voiceEngine.getState();

      if (!stops.length) {
        scrollerEl.innerHTML =
          '<div class="liquid-glass" style="padding:28px;text-align:center;display:flex;flex-direction:column;align-items:center;gap:12px;">' +
          ElAshraf.Map.marwanAvatarSvg(80, false) +
          '<div style="font-size:17px;font-weight:800;">' + (isAr ? 'لا توجد محطات في جولتك حالياً' : 'No stops in your El Ashraf Street tour yet') + '</div>' +
          '<button type="button" class="glass-pill active-gold" id="empty-restore-btn">' + (isAr ? 'استعادة الـ ١٠ محطات' : 'Restore 10 Stops') + '</button>' +
          '</div>';
        scrollerEl.querySelector('#empty-restore-btn').addEventListener('click', function () { store.restoreDefaultTour(); });
        return;
      }

      scrollerEl.innerHTML = stops.map(function (stop, page) {
        var stopMedia = state.media.filter(function (m) { return m.stopId === stop.id; });
        var heroUrl = ModalsLib.resolveUrlSync(stop.heroCustomUri) || Data.resolveHeroPhotoUrl(stop);
        var title = isAr ? stop.titleAr : stop.titleEn;
        var era = isAr ? stop.eraAr : stop.eraEn;
        var narr = (isAr ? stop.narrationAr : stop.narrationEn) || (isAr ? stop.descriptionAr : stop.descriptionEn);
        var desc = isAr ? stop.descriptionAr : stop.descriptionEn;
        var speakingHere = vState.isSpeaking && page === activeStopIndex;

        if (isCinemaMode) {
          return (
            '<article class="liquid-glass highlighted story-card cinema-overlay-card" data-story-card-idx="' + page + '">' +
            '  <div class="row-gap">' +
            (heroUrl ? '<div class="cinema-thumb" data-open-detail="' + esc(stop.id) + '"><img src="' + esc(heroUrl) + '" class="ken-burns" alt="' + esc(title) + '"/><div style="position:absolute;top:4px;inset-inline-start:4px;padding:2px 6px;border-radius:999px;background:rgba(11,43,38,0.88);color:var(--marwan-neon);font-size:11px;font-weight:800;">' + stop.orderIndex + '/' + stops.length + '</div></div>' : '') +
            '    <div style="flex:1;min-width:0;">' +
            (era ? '<div style="font-size:11px;color:var(--cairo-gold);font-weight:700;">' + esc(era) + '</div>' : '') +
            '      <div style="font-size:16px;font-weight:800;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(title) + '</div>' +
            '      <div style="font-size:12.5px;color:var(--muted-sage);display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">' + esc(narr) + '</div>' +
            '    </div>' +
            '  </div>' +
            '  <div class="row-between">' +
            '    <div class="row-gap">' +
            '      <button type="button" class="glass-pill ' + (speakingHere ? 'active-neon' : '') + '" data-card-speak="' + page + '">' + (speakingHere ? (isAr ? '⏹ إيقاف' : '⏹ Stop') : (isAr ? '🗣 استمع' : '🗣 Listen')) + '</button>' +
            '      <button type="button" class="glass-pill active-gold" data-open-detail="' + esc(stop.id) + '">' + (isAr ? 'التفاصيل' : 'Details') + '</button>' +
            '    </div>' +
            '    <div class="row-gap">' +
            (page > 0 ? '<button type="button" class="glass-circle sm" data-card-prev="' + page + '">↑</button>' : '') +
            (page < stops.length - 1 ? '<button type="button" class="glass-circle sm active-neon" data-card-next="' + page + '">↓</button>' : '') +
            '    </div>' +
            '  </div>' +
            '</article>'
          );
        }

        var badgeLabel = page === 0
          ? (isAr ? '١ • نقطة البداية' : '#1 • START POINT')
          : (page === stops.length - 1 ? (isAr ? stop.orderIndex + ' • نقطة النهاية' : '#' + stop.orderIndex + ' • END POINT') : (isAr ? 'محطة ' + stop.orderIndex + ' / ' + stops.length : 'STOP ' + stop.orderIndex + ' / ' + stops.length));

        return (
          '<article class="liquid-glass ' + (edit ? 'highlighted ' : '') + (page === activeStopIndex ? 'is-active ' : '') + 'story-card" data-story-card-idx="' + page + '">' +
          (heroUrl
            ? '<div class="story-hero" data-open-detail="' + esc(stop.id) + '">' +
              '  <img src="' + esc(heroUrl) + '" class="ken-burns" ' + (page === activeStopIndex ? '' : 'loading="lazy" ') + 'decoding="async" alt="' + esc(title) + '" />' +
              '  <div class="hero-scrim"></div>' +
              '  <div class="hero-badge-start">' + badgeLabel + '</div>' +
              (stopMedia.length ? '<div class="hero-badge-end">' + stopMedia.length + (isAr ? ' وسائط' : ' Media') + '</div>' : '') +
              '  <div class="hero-overlay-title">' +
              (era ? '<div style="font-size:11.5px;color:var(--cairo-gold);font-weight:700;">' + esc(era) + '</div>' : '') +
              '    <h2 class="display-title" style="margin:0;font-size:20px;color:#fff;">' + esc(title) + '</h2>' +
              '  </div>' +
              '</div>'
            : '') +
          '  <div class="liquid-glass highlighted marwan-bubble">' +
          ElAshraf.Map.marwanAvatarSvg(44, speakingHere) +
          '    <div style="flex:1;min-width:0;display:flex;flex-direction:column;gap:4px;">' +
          '      <div class="row-between">' +
          '        <span style="font-size:13px;font-weight:800;color:var(--marwan-neon);">' + (isAr ? 'مروان يقول:' : 'Marwan explains:') + '</span>' +
          '        <button type="button" class="glass-pill ' + (speakingHere ? 'active-neon' : '') + '" style="min-height:32px;padding:4px 10px;font-size:12px;" data-card-speak="' + page + '">' + (speakingHere ? (isAr ? '⏹ إيقاف' : '⏹ Stop') : (isAr ? '🗣 استمع' : '🗣 Listen')) + '</button>' +
          '      </div>' +
          '      <div style="font-size:13.5px;line-height:1.5;">' + esc(narr) + '</div>' +
          '    </div>' +
          '  </div>' +
          (desc ? '<div class="dossier-box" style="padding:2px 4px;">' + ModalsLib.renderDossierHtml(desc, true) + '</div>' : '') +
          '  <div class="row-gap">' +
          '    <button type="button" class="glass-pill active-gold" style="flex:1;" data-open-detail="' + esc(stop.id) + '">🗂 ' + (edit ? (isAr ? 'الوسائط والاستوديو' : 'Media Studio') : (isAr ? 'الوسائط والتفاصيل' : 'Story & Details')) + '</button>' +
          (edit ? '<button type="button" class="glass-circle" data-card-edit="' + esc(stop.id) + '" title="Edit">✎</button>' : '') +
          (edit && page > 0 ? '<button type="button" class="glass-circle sm" data-card-move-up="' + esc(stop.id) + '" title="Move up">⌃</button>' : '') +
          (edit && page < stops.length - 1 ? '<button type="button" class="glass-circle sm" data-card-move-down="' + esc(stop.id) + '" title="Move down">⌄</button>' : '') +
          (page > 0 ? '<button type="button" class="glass-circle lg" data-card-prev="' + page + '" aria-label="Previous stop">↑</button>' : '') +
          (page < stops.length - 1 ? '<button type="button" class="glass-circle lg active-neon" data-card-next="' + page + '" aria-label="Next stop">↓</button>' : '') +
          '  </div>' +
          '</article>'
        );
      }).join('');

      scrollerEl.querySelectorAll('[data-open-detail]').forEach(function (el) {
        el.addEventListener('click', function () {
          modals.openStopDetail(el.getAttribute('data-open-detail'));
        });
      });

      scrollerEl.querySelectorAll('[data-card-speak]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          atmosphere.unlock();
          var page = parseInt(btn.getAttribute('data-card-speak'), 10);
          var stop = stops[page];
          if (!stop) return;
          if (vState.isSpeaking) {
            voiceEngine.stop();
          } else {
            var stopMedia = state.media.filter(function (m) { return m.stopId === stop.id; });
            voiceEngine.playStopNarration(stop, stopMedia, lang);
          }
        });
      });

      scrollerEl.querySelectorAll('[data-card-prev]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          selectStopIndex(parseInt(btn.getAttribute('data-card-prev'), 10) - 1, true, true);
        });
      });
      scrollerEl.querySelectorAll('[data-card-next]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          selectStopIndex(parseInt(btn.getAttribute('data-card-next'), 10) + 1, true, true);
        });
      });
      scrollerEl.querySelectorAll('[data-card-edit]').forEach(function (btn) {
        btn.addEventListener('click', function () { modals.openStopEditor(btn.getAttribute('data-card-edit')); });
      });
      scrollerEl.querySelectorAll('[data-card-move-up]').forEach(function (btn) {
        btn.addEventListener('click', function () { store.moveStop(btn.getAttribute('data-card-move-up'), true); });
      });
      scrollerEl.querySelectorAll('[data-card-move-down]').forEach(function (btn) {
        btn.addEventListener('click', function () { store.moveStop(btn.getAttribute('data-card-move-down'), false); });
      });
    }

    function renderApp() {
      var state = store.getState();
      var prefs = state.preferences;
      if (state.stops.length && activeStopIndex >= state.stops.length) {
        activeStopIndex = state.stops.length - 1;
      }

      syncDocumentDirection(prefs.preferredLanguage);
      atmosphere.setMusicEnabled(prefs.backgroundMusicEnabled);
      atmosphere.setSfxEnabled(prefs.transitionSfxEnabled);

      workspaceEl.className = 'main-workspace' + (isCinemaMode ? ' cinema-mode' : '');

      renderTopBar(state);
      renderHud();
      renderVoiceMiniBar(state);
      renderControlStrip(state);
      renderStoryboard(state);

      mapController.update({
        stops: state.stops,
        activeStopIndex: activeStopIndex,
        visitedStopIds: prefs.visitedStopIds,
        language: prefs.preferredLanguage,
        isFullMapOverview: isFullMapOverview,
        isCinemaMode: isCinemaMode,
        isSpeaking: voiceEngine.getState().isSpeaking
      });
    }

    store.subscribe(function () {
      renderApp();
      if (modals.isOpen()) modals.render();
    });

    renderApp();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', boot);
  } else {
    boot();
  }
})(window);
